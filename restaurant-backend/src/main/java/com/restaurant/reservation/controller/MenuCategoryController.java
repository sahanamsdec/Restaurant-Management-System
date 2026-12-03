package com.restaurant.reservation.controller;

import com.restaurant.reservation.entity.MenuCategory;
import com.restaurant.reservation.service.MenuCategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu-categories")
public class MenuCategoryController {

    private final MenuCategoryService service;

    public MenuCategoryController(MenuCategoryService service) {
        this.service = service;
    }

    @GetMapping
    public List<MenuCategory> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public MenuCategory getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuCategory create(@Valid @RequestBody MenuCategory category) {
        return service.create(category);
    }

    @PutMapping("/{id}")
    public MenuCategory update(@PathVariable Long id, @Valid @RequestBody MenuCategory category) {
        return service.update(id, category);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
