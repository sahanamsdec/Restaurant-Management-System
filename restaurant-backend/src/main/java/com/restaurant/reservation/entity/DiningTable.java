package com.restaurant.reservation.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "dining_table", uniqueConstraints = @UniqueConstraint(name = "uq_table_number", columnNames = "table_number"))
public class DiningTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long tableId;

    @NotBlank(message = "Table number is required")
    @Size(max = 20, message = "Table number must be at most 20 characters")
    @Column(nullable = false, length = 20)
    private String tableNumber;

    @NotNull(message = "Seating capacity is required")
    @Min(value = 1, message = "Seating capacity must be at least 1")
    @Max(value = 50, message = "Seating capacity must be at most 50")
    @Column(nullable = false)
    private Integer seatingCapacity;

    @Size(max = 50, message = "Section name must be at most 50 characters")
    @Column(length = 50)
    private String sectionName;

    // ACTIVE or INACTIVE
    @NotBlank(message = "Table status is required")
    @Pattern(regexp = "ACTIVE|INACTIVE", message = "Table status must be ACTIVE or INACTIVE")
    @Column(nullable = false, length = 20)
    private String tableStatus = "ACTIVE";

    public DiningTable() {
    }

    public Long getTableId() { return tableId; }
    public void setTableId(Long tableId) { this.tableId = tableId; }

    public String getTableNumber() { return tableNumber; }
    public void setTableNumber(String tableNumber) { this.tableNumber = tableNumber; }

    public Integer getSeatingCapacity() { return seatingCapacity; }
    public void setSeatingCapacity(Integer seatingCapacity) { this.seatingCapacity = seatingCapacity; }

    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }

    public String getTableStatus() { return tableStatus; }
    public void setTableStatus(String tableStatus) { this.tableStatus = tableStatus; }
}
