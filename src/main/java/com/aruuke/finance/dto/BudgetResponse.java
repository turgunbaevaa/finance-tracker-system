package com.aruuke.finance.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class BudgetResponse {
    Long id;
    BigDecimal amount;
    Integer month;
    Integer year;
    Long userId;
    Long categoryId;
}
