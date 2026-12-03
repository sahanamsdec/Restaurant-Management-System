package com.restaurant.reservation.service;

import com.restaurant.reservation.entity.DiningTable;
import com.restaurant.reservation.entity.ReservationStatus;
import com.restaurant.reservation.exception.BusinessRuleException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.repository.DiningTableRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class DiningTableService {

    private final DiningTableRepository tableRepository;
    private final ReservationRepository reservationRepository;

    public DiningTableService(DiningTableRepository tableRepository, ReservationRepository reservationRepository) {
        this.tableRepository = tableRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional(readOnly = true)
    public List<DiningTable> findAll(String status) {
        if (status != null && !status.isBlank()) {
            return tableRepository.findByTableStatus(status.trim().toUpperCase());
        }
        return tableRepository.findAll();
    }

    @Transactional(readOnly = true)
    public DiningTable findById(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dining table", id));
    }

    public DiningTable create(DiningTable table) {
        table.setTableId(null);
        table.setTableNumber(table.getTableNumber().trim());
        if (tableRepository.existsByTableNumberIgnoreCase(table.getTableNumber())) {
            throw new BusinessRuleException("Table number '" + table.getTableNumber() + "' already exists",
                    HttpStatus.CONFLICT);
        }
        return tableRepository.save(table);
    }

    public DiningTable update(Long id, DiningTable input) {
        DiningTable existing = findById(id);
        String number = input.getTableNumber().trim();
        if (tableRepository.existsByTableNumberIgnoreCaseAndTableIdNot(number, id)) {
            throw new BusinessRuleException("Table number '" + number + "' already exists", HttpStatus.CONFLICT);
        }
        // Rule: a table with upcoming reservations cannot be switched to INACTIVE.
        if ("INACTIVE".equals(input.getTableStatus()) && hasFutureActiveReservations(id)) {
            throw new BusinessRuleException(
                    "Table has upcoming reservations. Cancel or move them before deactivating the table.",
                    HttpStatus.CONFLICT);
        }
        existing.setTableNumber(number);
        existing.setSeatingCapacity(input.getSeatingCapacity());
        existing.setSectionName(input.getSectionName());
        existing.setTableStatus(input.getTableStatus());
        return tableRepository.save(existing);
    }

    /**
     * Delete rules:
     *  1. Table with upcoming (BOOKED / CHECKED_IN, today or later) reservations -> rejected (409).
     *  2. Table with only past / cancelled reservations -> kept for history and set to INACTIVE.
     *  3. Table with no reservations at all -> deleted.
     * Returns "DELETED" or "DEACTIVATED" so the caller can tell which happened.
     */
    public String delete(Long id) {
        DiningTable table = findById(id);
        if (hasFutureActiveReservations(id)) {
            throw new BusinessRuleException(
                    "Table has upcoming reservations and cannot be deleted. Cancel them first.",
                    HttpStatus.CONFLICT);
        }
        if (reservationRepository.existsByDiningTableTableId(id)) {
            table.setTableStatus("INACTIVE");
            tableRepository.save(table);
            return "DEACTIVATED";
        }
        tableRepository.delete(table);
        return "DELETED";
    }

    private boolean hasFutureActiveReservations(Long tableId) {
        return reservationRepository.existsByDiningTableTableIdAndStatusInAndReservationDateGreaterThanEqual(
                tableId, List.of(ReservationStatus.BOOKED, ReservationStatus.CHECKED_IN), LocalDate.now());
    }
}
