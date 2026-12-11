package com.aruuke.finance.dto;

import com.aruuke.finance.entity.Role;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class UserResponse {
    Long id;
    String firstName;
    String lastName;
    String email;
    Role role;
    Instant createdAt;
}
