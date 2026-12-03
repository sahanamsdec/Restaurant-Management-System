package com.restaurant.reservation.controller;

import com.restaurant.reservation.entity.DiningTable;
import com.restaurant.reservation.service.DiningTableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dining-tables")
public class DiningTableController {

    private final DiningTableService service;

    public DiningTableController(DiningTableService service) {
        this.service = service;
    }

    // Optional filter: ?status=ACTIVE
    @GetMapping
    public List<DiningTable> getAll(@RequestParam(required = false) String status) {
        return service.findAll(status);
    }

    @GetMapping("/{id}")
    public DiningTable getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DiningTable create(@Valid @RequestBody DiningTable table) {
        return service.create(table);
    }

    @PutMapping("/{id}")
    public DiningTable update(@PathVariable Long id, @Valid @RequestBody DiningTable table) {
        return service.update(id, table);
    }

    /** Returns {"action":"DELETED"|"DEACTIVATED","message":...} - see DiningTableService.delete for the rules. */
    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        String action = service.delete(id);
        String message = "DELETED".equals(action)
                ? "Table deleted"
                : "Table has reservation history, so it was deactivated instead of deleted";
        return Map.of("action", action, "message", message);
    }
}
