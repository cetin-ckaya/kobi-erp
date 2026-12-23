package com.kobierp.sales.identity.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        //İstemci, token'ın ne zaman yenileneceğini expiresIn'den anlar.
        long expiresIn
) {
}
