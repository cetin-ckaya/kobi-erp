package com.kobierp.inventory.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.io.IOException;
import java.io.InputStream;
import java.security.interfaces.RSAPublicKey;
import java.util.UUID;

@Configuration
public class JwtConfig {

    // Token'ı biz üretmiyoruz: sales gizli anahtarla imzalar, biz açık anahtarla doğrularız.
    @Bean
    @Profile("!dev")
    RSAPublicKey jwtPublicKey(@Value("${inventory.jwt.public-key-location}") String location,
                              ResourceLoader resourceLoader) throws IOException {
        if (location.isBlank()) {
            throw new IllegalStateException(
                    "INVENTORY_JWT_PUBLIC_KEY is not set. For local work, run with the 'dev' profile.");
        }
        try (InputStream in = resourceLoader.getResource(location).getInputStream()) {
            return RsaKeyConverters.x509().convert(in);
        }
    }

    @Bean
    JwtDecoder jwtDecoder(RSAPublicKey jwtPublicKey, @Value("${inventory.jwt.issuer}") String issuer) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(jwtPublicKey)
                .signatureAlgorithm(SignatureAlgorithm.RS256)
                .build();
        // İmza dışında kontrol edilenler: süre (exp), üreten (iss) ve geçerli bir tenantId.
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(issuer),
                new JwtClaimValidator<Object>("exp", exp -> exp != null),
                new JwtClaimValidator<Object>("tenantId", JwtConfig::isUuid)
        ));
        return decoder;
    }

    private static boolean isUuid(Object value) {
        if (!(value instanceof String text)) {
            return false;
        }
        try {
            UUID.fromString(text);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
