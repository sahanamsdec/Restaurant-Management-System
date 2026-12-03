package com.restaurant.reservation.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class MenuItemRequest {

    @NotBlank(message = "Item code is required")
    @Size(max = 30, message = "Item code must be at most 30 characters")
    private String itemCode;

    @NotBlank(message = "Item name is required")
    @Size(max = 120, message = "Item name must be at most 120 characters")
    private String itemName;

    @NotNull(message = "Category id is required")
    private Long categoryId;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @DecimalMax(value = "99999.99", message = "Price is too large")
    private BigDecimal price;

    @Size(max = 50, message = "Dietary label must be at most 50 characters")
    private String dietaryLabel;

    @Pattern(regexp = "AVAILABLE|UNAVAILABLE", message = "Availability status must be AVAILABLE or UNAVAILABLE")
    private String availabilityStatus = "AVAILABLE";

    public String getItemCode() { return itemCode; }
    public void setItemCode(String itemCode) { this.itemCode = itemCode; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getDietaryLabel() { return dietaryLabel; }
    public void setDietaryLabel(String dietaryLabel) { this.dietaryLabel = dietaryLabel; }

    public String getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(String availabilityStatus) { this.availabilityStatus = availabilityStatus; }
}
