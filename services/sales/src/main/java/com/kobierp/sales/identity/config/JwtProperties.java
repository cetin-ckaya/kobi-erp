package com.kobierp.sales.identity.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

//ayarları Java nesnesine çeviren kutu
@ConfigurationProperties(prefix = "security.jwt")
public record JwtProperties(
        String issuer,

        //"15m" metnini 15 dakikalık süre nesnesine çevirir
        java.time.Duration ttl,
        //herkeste olan key sadece doğrulamayı sağlar imzayalayamaz
        java.security.interfaces.RSAPublicKey publicKey,

        //sadece saleste olan key kullanıcının rolünü imzalar
        java.security.interfaces.RSAPrivateKey privateKey
) {
}
