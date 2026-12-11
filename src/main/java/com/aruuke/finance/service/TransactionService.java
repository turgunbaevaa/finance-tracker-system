package com.aruuke.finance.service;

import com.aruuke.finance.dto.TransactionRequest;
import com.aruuke.finance.dto.TransactionResponse;
import com.aruuke.finance.entity.Category;
import com.aruuke.finance.entity.Transaction;
import com.aruuke.finance.entity.User;
import com.aruuke.finance.exception.ApiException;
import com.aruuke.finance.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryService categoryService;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public List<TransactionResponse> list() {
        User user = currentUserService.requireUser();
        return transactionRepository.findByUserIdOrderByTransactionDateDesc(user.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        User user = currentUserService.requireUser();
        Category category = requireMatchingCategory(request);
        Transaction transaction = new Transaction();
        apply(transaction, request, user, category);
        return toResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponse update(Long id, TransactionRequest request) {
        User user = currentUserService.requireUser();
        Transaction transaction = transactionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Transaction not found"));
        Category category = requireMatchingCategory(request);
        apply(transaction, request, user, category);
        return toResponse(transaction);
    }

    @Transactional
    public void delete(Long id) {
        User user = currentUserService.requireUser();
        Transaction transaction = transactionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Transaction not found"));
        transactionRepository.delete(transaction);
    }

    private Category requireMatchingCategory(TransactionRequest request) {
        Category category = categoryService.requireOwned(request.getCategoryId());
        if (category.getType() != request.getType()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Transaction type must match category type");
        }
        return category;
    }

    private void apply(Transaction transaction, TransactionRequest request, User user, Category category) {
        transaction.setAmount(request.getAmount());
        transaction.setType(request.getType());
        transaction.setDescription(request.getDescription());
        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setUser(user);
        transaction.setCategory(category);
    }

    private TransactionResponse toResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .amount(transaction.getAmount())
                .type(transaction.getType())
                .description(transaction.getDescription())
                .transactionDate(transaction.getTransactionDate())
                .createdAt(transaction.getCreatedAt())
                .userId(transaction.getUser().getId())
                .categoryId(transaction.getCategory().getId())
                .build();
    }
}
