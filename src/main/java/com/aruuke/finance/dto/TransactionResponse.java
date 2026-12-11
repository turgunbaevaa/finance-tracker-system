package com.aruuke.finance.dto;

import com.aruuke.finance.entity.FinanceType;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Value
@Builder
public class TransactionResponse {
    Long id;
    BigDecimal amount;
    FinanceType type;
    String description;
    LocalDate transactionDate;
    Instant createdAt;
    Long userId;
    Long categoryId;
}
