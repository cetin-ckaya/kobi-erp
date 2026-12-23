package com.kobierp.inventory.security;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPublicKey;

// SADECE yerel geliştirme: sales'in login'i hazır olana kadar deneme token'ı üretir.
// Anahtar çifti her açılışta bellekte yeniden oluşur, hiçbir yere yazılmaz.
@Configuration
@Profile("dev")
public class DevTokenConfig {

    @Bean
    KeyPair devKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    @Bean
    RSAPublicKey jwtPublicKey(KeyPair devKeyPair) {
        return (RSAPublicKey) devKeyPair.getPublic();
    }

    @Bean
    JwtEncoder jwtEncoder(KeyPair devKeyPair, RSAPublicKey jwtPublicKey) {
        RSAKey key = new RSAKey.Builder(jwtPublicKey).privateKey(devKeyPair.getPrivate()).build();
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(key)));
    }

    @Bean
    @Order(1)
    SecurityFilterChain devTokenSecurity(HttpSecurity http) throws Exception {
        return http
                .securityMatcher("/api/dev/**")
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .build();
    }
}
