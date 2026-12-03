package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.MenuItemRequest;
import com.restaurant.reservation.entity.MenuCategory;
import com.restaurant.reservation.entity.MenuItem;
import com.restaurant.reservation.exception.BusinessRuleException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.repository.MenuCategoryRepository;
import com.restaurant.reservation.repository.MenuItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MenuItemService {

    private final MenuItemRepository itemRepository;
    private final MenuCategoryRepository categoryRepository;

    public MenuItemService(MenuItemRepository itemRepository, MenuCategoryRepository categoryRepository) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<MenuItem> findAll(Long categoryId, String search) {
        if (categoryId != null) {
            return itemRepository.findByCategoryCategoryId(categoryId);
        }
        if (search != null && !search.isBlank()) {
            return itemRepository.findByItemNameContainingIgnoreCase(search.trim());
        }
        return itemRepository.findAll();
    }

    @Transactional(readOnly = true)
    public MenuItem findById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item", id));
    }

    public MenuItem create(MenuItemRequest req) {
        String code = req.getItemCode().trim().toUpperCase();
        if (itemRepository.existsByItemCodeIgnoreCase(code)) {
            throw new BusinessRuleException("Item code '" + code + "' already exists", HttpStatus.CONFLICT);
        }
        MenuCategory category = loadCategory(req.getCategoryId());
        if (!category.isActive()) {
            throw new BusinessRuleException("Cannot add an item to an inactive category");
        }
        MenuItem item = new MenuItem();
        apply(item, req, code, category);
        return itemRepository.save(item);
    }

    public MenuItem update(Long id, MenuItemRequest req) {
        MenuItem item = findById(id);
        String code = req.getItemCode().trim().toUpperCase();
        if (itemRepository.existsByItemCodeIgnoreCaseAndMenuItemIdNot(code, id)) {
            throw new BusinessRuleException("Item code '" + code + "' already exists", HttpStatus.CONFLICT);
        }
        MenuCategory category = loadCategory(req.getCategoryId());
        boolean categoryChanged = !category.getCategoryId().equals(item.getCategory().getCategoryId());
        if (categoryChanged && !category.isActive()) {
            throw new BusinessRuleException("Cannot move an item to an inactive category");
        }
        apply(item, req, code, category);
        return itemRepository.save(item);
    }

    public void delete(Long id) {
        itemRepository.delete(findById(id));
    }

    private MenuCategory loadCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu category", categoryId));
    }

    private void apply(MenuItem item, MenuItemRequest req, String code, MenuCategory category) {
        item.setItemCode(code);
        item.setItemName(req.getItemName().trim());
        item.setCategory(category);
        item.setPrice(req.getPrice());
        item.setDietaryLabel(req.getDietaryLabel());
        item.setAvailabilityStatus(req.getAvailabilityStatus() == null ? "AVAILABLE" : req.getAvailabilityStatus());
    }
}
