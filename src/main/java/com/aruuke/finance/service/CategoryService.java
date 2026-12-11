package com.aruuke.finance.service;

import com.aruuke.finance.dto.CategoryRequest;
import com.aruuke.finance.dto.CategoryResponse;
import com.aruuke.finance.entity.Category;
import com.aruuke.finance.entity.User;
import com.aruuke.finance.exception.ApiException;
import com.aruuke.finance.repository.BudgetRepository;
import com.aruuke.finance.repository.CategoryRepository;
import com.aruuke.finance.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public List<CategoryResponse> list() {
        User user = currentUserService.requireUser();
        return categoryRepository.findByUserId(user.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        User user = currentUserService.requireUser();
        if (categoryRepository.existsByUserIdAndTypeAndNameIgnoreCase(
                user.getId(), request.getType(), request.getName())) {
            throw new ApiException(HttpStatus.CONFLICT, "Category already exists for this type");
        }

        Category category = new Category();
        category.setUser(user);
        category.setName(request.getName().trim());
        category.setDescription(request.getDescription());
        category.setType(request.getType());
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = requireOwned(id);
        if (categoryRepository.existsByUserIdAndTypeAndNameIgnoreCaseAndIdNot(
                category.getUser().getId(), request.getType(), request.getName(), id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Category already exists for this type");
        }
        category.setName(request.getName().trim());
        category.setDescription(request.getDescription());
        category.setType(request.getType());
        return toResponse(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = requireOwned(id);
        if (transactionRepository.existsByCategoryId(id) || budgetRepository.existsByCategoryId(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Category is used by transactions or budgets");
        }
        categoryRepository.delete(category);
    }

    public Category requireOwned(Long id) {
        User user = currentUserService.requireUser();
        return categoryRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found"));
    }

    private CategoryResponse toResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .type(category.getType())
                .userId(category.getUser().getId())
                .build();
    }
}
