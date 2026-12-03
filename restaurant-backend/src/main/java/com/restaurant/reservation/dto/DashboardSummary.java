package com.restaurant.reservation.dto;

import java.time.LocalDate;

public class DashboardSummary {

    private LocalDate date;
    private long totalTables;
    private long activeTables;
    private long totalReservationsToday;
    private long bookedToday;
    private long checkedInToday;
    private long cancelledToday;
    private long occupiedTablesNow;
    private long totalCustomers;
    private long totalMenuItems;
    private long unavailableMenuItems;

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public long getTotalTables() { return totalTables; }
    public void setTotalTables(long totalTables) { this.totalTables = totalTables; }

    public long getActiveTables() { return activeTables; }
    public void setActiveTables(long activeTables) { this.activeTables = activeTables; }

    public long getTotalReservationsToday() { return totalReservationsToday; }
    public void setTotalReservationsToday(long totalReservationsToday) { this.totalReservationsToday = totalReservationsToday; }

    public long getBookedToday() { return bookedToday; }
    public void setBookedToday(long bookedToday) { this.bookedToday = bookedToday; }

    public long getCheckedInToday() { return checkedInToday; }
    public void setCheckedInToday(long checkedInToday) { this.checkedInToday = checkedInToday; }

    public long getCancelledToday() { return cancelledToday; }
    public void setCancelledToday(long cancelledToday) { this.cancelledToday = cancelledToday; }

    public long getOccupiedTablesNow() { return occupiedTablesNow; }
    public void setOccupiedTablesNow(long occupiedTablesNow) { this.occupiedTablesNow = occupiedTablesNow; }

    public long getTotalCustomers() { return totalCustomers; }
    public void setTotalCustomers(long totalCustomers) { this.totalCustomers = totalCustomers; }

    public long getTotalMenuItems() { return totalMenuItems; }
    public void setTotalMenuItems(long totalMenuItems) { this.totalMenuItems = totalMenuItems; }

    public long getUnavailableMenuItems() { return unavailableMenuItems; }
    public void setUnavailableMenuItems(long unavailableMenuItems) { this.unavailableMenuItems = unavailableMenuItems; }
}
