package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.MenuItemRequest;
import com.restaurant.reservation.entity.MenuItem;
import com.restaurant.reservation.service.MenuItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu-items")
public class MenuItemController {

    private final MenuItemService service;

    public MenuItemController(MenuItemService service) {
        this.service = service;
    }

    // Optional filters: ?categoryId=1  or  ?search=paneer
    @GetMapping
    public List<MenuItem> getAll(@RequestParam(required = false) Long categoryId,
                                 @RequestParam(required = false) String search) {
        return service.findAll(categoryId, search);
    }

    @GetMapping("/{id}")
    public MenuItem getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItem create(@Valid @RequestBody MenuItemRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public MenuItem update(@PathVariable Long id, @Valid @RequestBody MenuItemRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
