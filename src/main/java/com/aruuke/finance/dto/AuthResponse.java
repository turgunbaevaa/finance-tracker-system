package com.aruuke.finance.dto;

import com.aruuke.finance.entity.Role;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class AuthResponse {
    String token;
    String firstName;
    String lastName;
    String email;
    Role role;
}
