package com.kobierp.sales.identity.controller;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Sales'in açık anahtarını standart JWKS formatında (RFC 7517) yayınlar.
// Diğer servisler (Inventory, AI Assistant) token'ın imzasını doğrulamak için
// açık anahtarı buradan bir kez alıp önbelleğe koyar; her istekte Sales'e sormazlar.
// @RequestMapping yok: yol /api/auth altında değil, kökten başlıyor.
@RestController
public class JwksController {

    // SecurityConfig'teki RSAKey bean'i. İÇİNDE ÖZEL ANAHTAR DA VAR,
    // bu yüzden olduğu gibi dışarı verilmemeli.
    private final RSAKey rsaKey;

    public JwksController(RSAKey rsaKey) {
        this.rsaKey = rsaKey;
    }

    // /.well-known/ : "standart bilgiler burada" anlamına gelen web standardı (RFC 8615).
    // Doğrulayan taraf adresi tahmin edebilsin diye bu yolu kullanıyoruz.
    @GetMapping("/.well-known/jwks.json")
    public Map<String, Object> jwks() {
        // toPublicJWK(): özel anahtar parçalarını (d, p, q, dp, dq, qi) atıp
        // sadece açık kısmı (kty, e, n, kid) içeren bir KOPYA döner. Güvenliğin kalbi bu çağrı.
        // new JWKSet(...): JWKS bir anahtar KÜMESİDİR ({"keys":[...]}); anahtar
        // yenilenirken sales-1 ve sales-2 birlikte yayınlanabilsin diye.
        // toJSONObject(): Map'e çevirir, Spring de onu JSON olarak döner.
        return new JWKSet(rsaKey.toPublicJWK()).toJSONObject();
    }
}
