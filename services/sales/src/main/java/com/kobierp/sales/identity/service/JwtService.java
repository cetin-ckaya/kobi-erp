package com.kobierp.sales.identity.service;

import com.kobierp.sales.identity.config.JwtProperties;
import com.kobierp.sales.identity.entity.User;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class JwtService {
    private final JwtEncoder jwtEncoder;

    private final JwtProperties jwtProperties;

    public JwtService(JwtEncoder jwtEncoder, JwtProperties jwtProperties) {
        this.jwtEncoder = jwtEncoder;
        this.jwtProperties = jwtProperties;
    }

    public String generateToken(User user) {
        Instant now = Instant.now();

        //kartın bilgilerini kullanıcının girdiği bilgilere göre veriyoruz
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plus(jwtProperties.ttl()))
                .claim("tenantId", user.getTenantId().toString())
                .claim("roles", List.of(user.getRole().name()))
                .build();

        //headerını yazdırıyor
        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();

        //imzalatıp döndürüyoruz
        Jwt jwt = jwtEncoder.encode(JwtEncoderParameters.from(header, claims));

        return jwt.getTokenValue();


    }


}
