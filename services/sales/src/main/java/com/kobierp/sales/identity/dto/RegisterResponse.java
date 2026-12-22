package com.kobierp.sales.identity.dto;

import com.kobierp.sales.identity.entity.Role;

import java.util.UUID;

public record RegisterResponse(
        UUID tenantId,
        UUID userId,
        String email,
        Role role
) {
}
