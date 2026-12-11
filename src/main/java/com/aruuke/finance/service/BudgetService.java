package com.aruuke.finance.service;

import com.aruuke.finance.dto.BudgetRequest;
import com.aruuke.finance.dto.BudgetResponse;
import com.aruuke.finance.entity.Budget;
import com.aruuke.finance.entity.Category;
import com.aruuke.finance.entity.FinanceType;
import com.aruuke.finance.entity.User;
import com.aruuke.finance.exception.ApiException;
import com.aruuke.finance.repository.BudgetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryService categoryService;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public List<BudgetResponse> list() {
        User user = currentUserService.requireUser();
        return budgetRepository.findByUserIdOrderByYearDescMonthDesc(user.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public BudgetResponse create(BudgetRequest request) {
        User user = currentUserService.requireUser();
        Category category = requireExpenseCategory(request.getCategoryId());
        if (budgetRepository.existsByUserIdAndCategoryIdAndMonthAndYear(
                user.getId(), category.getId(), request.getMonth(), request.getYear())) {
            throw new ApiException(HttpStatus.CONFLICT, "Budget already exists for this category and month");
        }
        Budget budget = new Budget();
        apply(budget, request, user, category);
        return toResponse(budgetRepository.save(budget));
    }

    @Transactional
    public BudgetResponse update(Long id, BudgetRequest request) {
        User user = currentUserService.requireUser();
        Budget budget = budgetRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Budget not found"));
        Category category = requireExpenseCategory(request.getCategoryId());
        if (budgetRepository.existsByUserIdAndCategoryIdAndMonthAndYearAndIdNot(
                user.getId(), category.getId(), request.getMonth(), request.getYear(), id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Budget already exists for this category and month");
        }
        apply(budget, request, user, category);
        return toResponse(budget);
    }

    @Transactional
    public void delete(Long id) {
        User user = currentUserService.requireUser();
        Budget budget = budgetRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Budget not found"));
        budgetRepository.delete(budget);
    }

    private Category requireExpenseCategory(Long categoryId) {
        Category category = categoryService.requireOwned(categoryId);
        if (category.getType() != FinanceType.EXPENSE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Budget can only be set for EXPENSE categories");
        }
        return category;
    }

    private void apply(Budget budget, BudgetRequest request, User user, Category category) {
        budget.setAmount(request.getAmount());
        budget.setMonth(request.getMonth());
        budget.setYear(request.getYear());
        budget.setUser(user);
        budget.setCategory(category);
    }

    private BudgetResponse toResponse(Budget budget) {
        return BudgetResponse.builder()
                .id(budget.getId())
                .amount(budget.getAmount())
                .month(budget.getMonth())
                .year(budget.getYear())
                .userId(budget.getUser().getId())
                .categoryId(budget.getCategory().getId())
                .build();
    }
}
