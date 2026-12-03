package com.restaurant.reservation.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "menu_item", uniqueConstraints = @UniqueConstraint(name = "uq_item_code", columnNames = "item_code"))
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long menuItemId;

    @Column(nullable = false, length = 30)
    private String itemCode;

    @Column(nullable = false, length = 120)
    private String itemName;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private MenuCategory category;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(length = 50)
    private String dietaryLabel;

    // AVAILABLE or UNAVAILABLE
    @Column(nullable = false, length = 20)
    private String availabilityStatus = "AVAILABLE";

    public MenuItem() {
    }

    public Long getMenuItemId() { return menuItemId; }
    public void setMenuItemId(Long menuItemId) { this.menuItemId = menuItemId; }

    public String getItemCode() { return itemCode; }
    public void setItemCode(String itemCode) { this.itemCode = itemCode; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public MenuCategory getCategory() { return category; }
    public void setCategory(MenuCategory category) { this.category = category; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getDietaryLabel() { return dietaryLabel; }
    public void setDietaryLabel(String dietaryLabel) { this.dietaryLabel = dietaryLabel; }

    public String getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(String availabilityStatus) { this.availabilityStatus = availabilityStatus; }
}
