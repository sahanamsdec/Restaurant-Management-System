package com.restaurant.reservation.repository;

import com.restaurant.reservation.entity.DiningTable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiningTableRepository extends JpaRepository<DiningTable, Long> {

    boolean existsByTableNumberIgnoreCase(String tableNumber);

    boolean existsByTableNumberIgnoreCaseAndTableIdNot(String tableNumber, Long tableId);

    List<DiningTable> findByTableStatus(String tableStatus);
}
