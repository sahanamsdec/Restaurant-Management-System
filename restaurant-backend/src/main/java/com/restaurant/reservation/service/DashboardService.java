package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.DashboardSummary;
import com.restaurant.reservation.entity.ReservationStatus;
import com.restaurant.reservation.repository.CustomerRepository;
import com.restaurant.reservation.repository.DiningTableRepository;
import com.restaurant.reservation.repository.MenuItemRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final ReservationRepository reservationRepository;
    private final DiningTableRepository tableRepository;
    private final CustomerRepository customerRepository;
    private final MenuItemRepository menuItemRepository;

    public DashboardService(ReservationRepository reservationRepository,
                            DiningTableRepository tableRepository,
                            CustomerRepository customerRepository,
                            MenuItemRepository menuItemRepository) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
        this.menuItemRepository = menuItemRepository;
    }

    public DashboardSummary summary() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        DashboardSummary s = new DashboardSummary();
        s.setDate(today);
        s.setTotalTables(tableRepository.count());
        s.setActiveTables(tableRepository.findByTableStatus("ACTIVE").size());
        s.setTotalReservationsToday(reservationRepository.countByReservationDate(today));
        s.setBookedToday(reservationRepository.countByReservationDateAndStatus(today, ReservationStatus.BOOKED));
        s.setCheckedInToday(reservationRepository.countByReservationDateAndStatus(today, ReservationStatus.CHECKED_IN));
        s.setCancelledToday(reservationRepository.countByReservationDateAndStatus(today, ReservationStatus.CANCELLED));
        // A table is occupied right now if an active reservation covers the current time.
        s.setOccupiedTablesNow(reservationRepository
                .findBusyTableIds(today, now, now, ReservationService.ACTIVE_STATUSES).size());
        s.setTotalCustomers(customerRepository.count());
        s.setTotalMenuItems(menuItemRepository.count());
        s.setUnavailableMenuItems(menuItemRepository.findAll().stream()
                .filter(i -> "UNAVAILABLE".equals(i.getAvailabilityStatus())).count());
        return s;
    }
}
