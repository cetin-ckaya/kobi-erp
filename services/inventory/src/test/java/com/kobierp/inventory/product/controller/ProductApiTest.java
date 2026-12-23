package com.kobierp.inventory.product.controller;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Gerçek PostgreSQL ve gerçekten imzalanmış token'larla uçtan uca test.
// @Transactional: her testin yazdığı veri test bitince geri alınır.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class ProductApiTest {

    private static final String ISSUER = "kobi-erp-sales";
    private static final String PENCIL = """
            {"sku": "KLM-001", "name": "Kurşun Kalem", "unit": "ADET", "minStock": 10}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    private final String tenantA = UUID.randomUUID().toString();
    private final String tenantB = UUID.randomUUID().toString();

    @Test
    void createdProductIsListed() throws Exception {
        create(validToken(tenantA), PENCIL)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.sku").value("KLM-001"));

        list(validToken(tenantA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Kurşun Kalem"));
    }

    @Test
    void tenantDoesNotSeeOtherTenantsProducts() throws Exception {
        create(validToken(tenantA), PENCIL).andExpect(status().isCreated());

        list(validToken(tenantB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void duplicateSkuIsRejectedOnlyWithinSameTenant() throws Exception {
        create(validToken(tenantA), PENCIL).andExpect(status().isCreated());
        create(validToken(tenantA), PENCIL).andExpect(status().isConflict());
        create(validToken(tenantB), PENCIL).andExpect(status().isCreated());
    }

    @Test
    void invalidBodyIsRejected() throws Exception {
        create(validToken(tenantA), """
                {"sku": "", "name": "Kalem", "unit": "ADET", "minStock": -1}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void requestWithoutTokenIsRejected() throws Exception {
        mockMvc.perform(get("/api/products")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(PENCIL))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        String token = token(jwtEncoder, ISSUER, tenantA, Instant.now().minusSeconds(3600));
        list(token).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenFromUnknownIssuerIsRejected() throws Exception {
        String token = token(jwtEncoder, "someone-else", tenantA, Instant.now().plusSeconds(900));
        list(token).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenWithInvalidTenantIdIsRejected() throws Exception {
        list(validToken("not-a-uuid")).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() throws Exception {
        RSAKey otherKey = new RSAKeyGenerator(2048).generate();
        JwtEncoder otherEncoder = new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(otherKey)));
        String token = token(otherEncoder, ISSUER, tenantA, Instant.now().plusSeconds(900));
        list(token).andExpect(status().isUnauthorized());
    }

    @Test
    void healthIsPublic() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    private ResultActions create(String token, String body) throws Exception {
        return mockMvc.perform(post("/api/products")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions list(String token) throws Exception {
        return mockMvc.perform(get("/api/products").header("Authorization", "Bearer " + token));
    }

    private String validToken(String tenantId) {
        return token(jwtEncoder, ISSUER, tenantId, Instant.now().plusSeconds(900));
    }

    private static String token(JwtEncoder encoder, String issuer, String tenantId, Instant expiresAt) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(UUID.randomUUID().toString())
                .claim("tenantId", tenantId)
                .issuedAt(expiresAt.minusSeconds(900))
                .expiresAt(expiresAt)
                .build();
        return encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(SignatureAlgorithm.RS256).build(), claims)).getTokenValue();
    }
}
