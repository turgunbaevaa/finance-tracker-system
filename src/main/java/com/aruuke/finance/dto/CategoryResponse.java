package com.aruuke.finance.dto;

import com.aruuke.finance.entity.FinanceType;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CategoryResponse {
    Long id;
    String name;
    String description;
    FinanceType type;
    Long userId;
}
