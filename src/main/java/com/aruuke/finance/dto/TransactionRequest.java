package com.aruuke.finance.dto;

import com.aruuke.finance.entity.FinanceType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TransactionRequest {

    @NotNull
    @DecimalMin(value = "0.0001", message = "amount must be greater than 0")
    private BigDecimal amount;

    @NotNull
    private FinanceType type;

    @Size(max = 255)
    private String description;

    @NotNull
    private LocalDate transactionDate;

    @NotNull
    private Long categoryId;
}
