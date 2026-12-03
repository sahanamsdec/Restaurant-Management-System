package com.restaurant.reservation.repository;

import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByReservationCode(String reservationCode);

    List<Reservation> findByReservationDateOrderByStartTime(LocalDate date);

    long countByReservationDate(LocalDate date);

    long countByReservationDateAndStatus(LocalDate date, ReservationStatus status);

    // Is there any reservation of this customer/table that is still active from the given date onwards?
    boolean existsByCustomerCustomerIdAndStatusInAndReservationDateGreaterThanEqual(
            Long customerId, Collection<ReservationStatus> statuses, LocalDate fromDate);

    boolean existsByDiningTableTableIdAndStatusInAndReservationDateGreaterThanEqual(
            Long tableId, Collection<ReservationStatus> statuses, LocalDate fromDate);

    // Any reservation at all (history included) linked to the customer / table
    boolean existsByCustomerCustomerId(Long customerId);

    boolean existsByDiningTableTableId(Long tableId);

    // Overlap check: two intervals overlap when existing.start < new.end AND existing.end > new.start.
    // Touching intervals (one ends exactly when the next starts) are allowed.
    @Query("select count(r) from Reservation r "
            + "where r.diningTable.tableId = :tableId "
            + "and r.reservationDate = :date "
            + "and r.status in :activeStatuses "
            + "and r.startTime < :endTime and r.endTime > :startTime "
            + "and r.reservationId <> :excludeId")
    long countOverlapping(@Param("tableId") Long tableId,
                          @Param("date") LocalDate date,
                          @Param("startTime") LocalTime startTime,
                          @Param("endTime") LocalTime endTime,
                          @Param("activeStatuses") Collection<ReservationStatus> activeStatuses,
                          @Param("excludeId") Long excludeId);

    // Table ids that are busy in the given window
    @Query("select distinct r.diningTable.tableId from Reservation r "
            + "where r.reservationDate = :date "
            + "and r.status in :activeStatuses "
            + "and r.startTime < :endTime and r.endTime > :startTime")
    List<Long> findBusyTableIds(@Param("date") LocalDate date,
                                @Param("startTime") LocalTime startTime,
                                @Param("endTime") LocalTime endTime,
                                @Param("activeStatuses") Collection<ReservationStatus> activeStatuses);
}
