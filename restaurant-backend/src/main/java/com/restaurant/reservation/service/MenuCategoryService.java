package com.restaurant.reservation.service;

import com.restaurant.reservation.entity.MenuCategory;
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
public class MenuCategoryService {

    private final MenuCategoryRepository categoryRepository;
    private final MenuItemRepository itemRepository;

    public MenuCategoryService(MenuCategoryRepository categoryRepository, MenuItemRepository itemRepository) {
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional(readOnly = true)
    public List<MenuCategory> findAll() {
        return categoryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public MenuCategory findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu category", id));
    }

    public MenuCategory create(MenuCategory category) {
        category.setCategoryId(null);
        category.setCategoryName(category.getCategoryName().trim());
        if (categoryRepository.existsByCategoryNameIgnoreCase(category.getCategoryName())) {
            throw new BusinessRuleException("A category named '" + category.getCategoryName() + "' already exists",
                    HttpStatus.CONFLICT);
        }
        return categoryRepository.save(category);
    }

    public MenuCategory update(Long id, MenuCategory input) {
        MenuCategory existing = findById(id);
        String name = input.getCategoryName().trim();
        if (categoryRepository.existsByCategoryNameIgnoreCaseAndCategoryIdNot(name, id)) {
            throw new BusinessRuleException("A category named '" + name + "' already exists", HttpStatus.CONFLICT);
        }
        existing.setCategoryName(name);
        existing.setDescription(input.getDescription());
        existing.setActive(input.isActive());
        return categoryRepository.save(existing);
    }

    /**
     * Rule: a category that still has menu items cannot be deleted.
     * Set active=false (PUT) to deactivate it instead.
     */
    public void delete(Long id) {
        MenuCategory existing = findById(id);
        if (itemRepository.countByCategoryCategoryId(id) > 0) {
            throw new BusinessRuleException(
                    "Category has menu items and cannot be deleted. Deactivate it (active=false) or remove its items first.",
                    HttpStatus.CONFLICT);
        }
        categoryRepository.delete(existing);
    }
}
