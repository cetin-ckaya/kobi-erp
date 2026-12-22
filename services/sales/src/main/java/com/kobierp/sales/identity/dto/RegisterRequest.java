package com.kobierp.sales.identity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank
        @Size(max = 255)
        String companyName,

        @NotBlank
        @Size(max = 255)
        String fullName,

        @NotBlank
        @Size(max = 255)
        @Email
        String email,

        @NotBlank
        @Size(max = 72, min = 8)
        String password
) {}
