package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.ReservationRequest;
import com.restaurant.reservation.entity.Customer;
import com.restaurant.reservation.entity.DiningTable;
import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.entity.ReservationStatus;
import com.restaurant.reservation.exception.BusinessRuleException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.repository.CustomerRepository;
import com.restaurant.reservation.repository.DiningTableRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class ReservationService {

    /** Statuses that occupy a table. CANCELLED and COMPLETED free it. */
    public static final List<ReservationStatus> ACTIVE_STATUSES =
            List.of(ReservationStatus.BOOKED, ReservationStatus.CHECKED_IN);

    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final SecureRandom random = new SecureRandom();

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final DiningTableRepository tableRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              CustomerRepository customerRepository,
                              DiningTableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
    }

    // ---------- Read ----------

    @Transactional(readOnly = true)
    public List<Reservation> findAll(LocalDate date, ReservationStatus status, Long customerId) {
        List<Reservation> list = (date != null)
                ? reservationRepository.findByReservationDateOrderByStartTime(date)
                : reservationRepository.findAll();
        return list.stream()
                .filter(r -> status == null || r.getStatus() == status)
                .filter(r -> customerId == null || r.getCustomer().getCustomerId().equals(customerId))
                .sorted(Comparator.comparing(Reservation::getReservationDate)
                        .thenComparing(Reservation::getStartTime))
                .toList();
    }

    @Transactional(readOnly = true)
    public Reservation findById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    /** Active tables that fit the party and are free for the whole requested window. */
    @Transactional(readOnly = true)
    public List<DiningTable> findAvailableTables(LocalDate date, LocalTime start, LocalTime end, Integer guests) {
        validateTimes(start, end);
        int needed = (guests == null) ? 1 : guests;
        if (needed < 1) {
            throw new BusinessRuleException("Guest count must be at least 1");
        }
        List<Long> busy = reservationRepository.findBusyTableIds(date, start, end, ACTIVE_STATUSES);
        return tableRepository.findByTableStatus("ACTIVE").stream()
                .filter(t -> t.getSeatingCapacity() >= needed)
                .filter(t -> !busy.contains(t.getTableId()))
                .sorted(Comparator.comparing(DiningTable::getSeatingCapacity))
                .toList();
    }

    // ---------- Create ----------

    public Reservation create(ReservationRequest req) {
        if (req.getReservationDate().isBefore(LocalDate.now())) {
            throw new BusinessRuleException("Reservation date cannot be in the past");
        }
        if (req.getStatus() != null && req.getStatus() != ReservationStatus.BOOKED) {
            throw new BusinessRuleException("A new reservation must start with status BOOKED");
        }
        Customer customer = loadCustomer(req.getCustomerId());
        DiningTable table = loadTable(req.getTableId());
        validateBooking(req, table, null);

        Reservation r = new Reservation();
        r.setReservationCode(generateCode(req.getReservationDate()));
        r.setCustomer(customer);
        r.setDiningTable(table);
        r.setReservationDate(req.getReservationDate());
        r.setStartTime(req.getStartTime());
        r.setEndTime(req.getEndTime());
        r.setGuestCount(req.getGuestCount());
        r.setStatus(ReservationStatus.BOOKED);
        r.setSpecialRequest(req.getSpecialRequest());
        return reservationRepository.save(r);
    }

    // ---------- Update ----------

    public Reservation update(Long id, ReservationRequest req) {
        Reservation r = findById(id);
        if (!ACTIVE_STATUSES.contains(r.getStatus())) {
            throw new BusinessRuleException(
                    "A " + r.getStatus() + " reservation can no longer be edited", HttpStatus.CONFLICT);
        }
        if (!req.getReservationDate().equals(r.getReservationDate())
                && req.getReservationDate().isBefore(LocalDate.now())) {
            throw new BusinessRuleException("Reservation date cannot be moved to the past");
        }
        ReservationStatus target = (req.getStatus() == null) ? r.getStatus() : req.getStatus();
        checkTransition(r.getStatus(), target);

        Customer customer = loadCustomer(req.getCustomerId());
        DiningTable table = loadTable(req.getTableId());
        // Only a reservation that stays active needs the table / overlap checks.
        if (ACTIVE_STATUSES.contains(target)) {
            validateBooking(req, table, id);
        } else {
            validateTimes(req.getStartTime(), req.getEndTime());
        }

        r.setCustomer(customer);
        r.setDiningTable(table);
        r.setReservationDate(req.getReservationDate());
        r.setStartTime(req.getStartTime());
        r.setEndTime(req.getEndTime());
        r.setGuestCount(req.getGuestCount());
        r.setStatus(target);
        r.setSpecialRequest(req.getSpecialRequest());
        return reservationRepository.save(r);
    }

    // ---------- Status actions ----------

    public Reservation checkIn(Long id) {
        return changeStatus(id, ReservationStatus.CHECKED_IN);
    }

    public Reservation cancel(Long id) {
        return changeStatus(id, ReservationStatus.CANCELLED);
    }

    public Reservation complete(Long id) {
        return changeStatus(id, ReservationStatus.COMPLETED);
    }

    private Reservation changeStatus(Long id, ReservationStatus target) {
        Reservation r = findById(id);
        checkTransition(r.getStatus(), target);
        r.setStatus(target);
        return reservationRepository.save(r);
    }

    // ---------- Delete ----------

    /**
     * Only BOOKED or CANCELLED reservations can be deleted.
     * CHECKED_IN and COMPLETED ones are service history and are kept.
     */
    public void delete(Long id) {
        Reservation r = findById(id);
        if (r.getStatus() == ReservationStatus.CHECKED_IN || r.getStatus() == ReservationStatus.COMPLETED) {
            throw new BusinessRuleException(
                    "A " + r.getStatus() + " reservation is service history and cannot be deleted",
                    HttpStatus.CONFLICT);
        }
        reservationRepository.delete(r);
    }

    // ---------- Rules ----------

    private void validateBooking(ReservationRequest req, DiningTable table, Long excludeId) {
        validateTimes(req.getStartTime(), req.getEndTime());
        if (!"ACTIVE".equals(table.getTableStatus())) {
            throw new BusinessRuleException("Table " + table.getTableNumber() + " is inactive and cannot be reserved");
        }
        if (req.getGuestCount() > table.getSeatingCapacity()) {
            throw new BusinessRuleException("Guest count " + req.getGuestCount() + " exceeds the capacity of table "
                    + table.getTableNumber() + " (" + table.getSeatingCapacity() + " seats)");
        }
        // -1 matches no real id, so a new booking excludes nothing
        long ignoreId = (excludeId == null) ? -1L : excludeId;
        long clashes = reservationRepository.countOverlapping(table.getTableId(), req.getReservationDate(),
                req.getStartTime(), req.getEndTime(), ACTIVE_STATUSES, ignoreId);
        if (clashes > 0) {
            throw new BusinessRuleException("Table " + table.getTableNumber()
                    + " is already reserved for an overlapping time slot on " + req.getReservationDate(),
                    HttpStatus.CONFLICT);
        }
    }

    private void validateTimes(LocalTime start, LocalTime end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new BusinessRuleException("End time must be after start time");
        }
    }

    /** BOOKED -> CHECKED_IN | CANCELLED ; CHECKED_IN -> COMPLETED | CANCELLED ; CANCELLED / COMPLETED are final. */
    private void checkTransition(ReservationStatus from, ReservationStatus to) {
        if (from == to) {
            return;
        }
        boolean allowed = switch (from) {
            case BOOKED -> to == ReservationStatus.CHECKED_IN || to == ReservationStatus.CANCELLED;
            case CHECKED_IN -> to == ReservationStatus.COMPLETED || to == ReservationStatus.CANCELLED;
            case CANCELLED, COMPLETED -> false;
        };
        if (!allowed) {
            throw new BusinessRuleException("Cannot change reservation status from " + from + " to " + to,
                    HttpStatus.CONFLICT);
        }
    }

    private Customer loadCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    private DiningTable loadTable(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dining table", id));
    }

    private String generateCode(LocalDate date) {
        String prefix = "RSV-" + date.format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        String code;
        do {
            StringBuilder sb = new StringBuilder(prefix);
            for (int i = 0; i < 4; i++) {
                sb.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
            }
            code = sb.toString();
        } while (reservationRepository.existsByReservationCode(code));
        return code;
    }
}
