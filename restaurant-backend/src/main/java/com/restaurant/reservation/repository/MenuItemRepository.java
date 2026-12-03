package com.restaurant.reservation.repository;

import com.restaurant.reservation.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    boolean existsByItemCodeIgnoreCase(String itemCode);

    boolean existsByItemCodeIgnoreCaseAndMenuItemIdNot(String itemCode, Long menuItemId);

    List<MenuItem> findByCategoryCategoryId(Long categoryId);

    long countByCategoryCategoryId(Long categoryId);

    List<MenuItem> findByItemNameContainingIgnoreCase(String itemName);
}
