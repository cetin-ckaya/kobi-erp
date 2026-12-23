package com.kobierp.sales.identity.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
// application.yml'deki security.jwt.* ayarlarını JwtProperties record'una bağlar.
// Bu satır olmasa JwtProperties bir bean olmaz ve aşağıda parametre olarak istenemez.
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

    /**
     * Gelen her HTTP isteğinin geçtiği güvenlik filtreleri.
     * Spring Security eklenince varsayılan davranış "her şey kilitli"dir; bu bean onu ezer.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF, tarayıcının çerezleri otomatik gönderdiği oturum (session) tabanlı uygulamalara karşı bir saldırıdır.
                // Biz çerez kullanmıyoruz: istemci token'ı her istekte Authorization başlığına kendisi koyacak.
                // Açık kalsaydı Swagger'dan yapılan POST istekleri 403 alırdı.
                .csrf(csrf -> csrf.disable())
                // GEÇİCİ: şimdilik her isteğe izin veriyoruz ki kayıt ve giriş çalışsın.
                // Oturum 4'te: /api/auth/** ve /.well-known/** serbest, geri kalan her şey geçerli JWT ister.
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }

    /**
     * Anahtar çiftimiz, JWK (JSON Web Key) biçiminde.
     * Spring, JwtProperties'i bu metoda parametre olarak kendisi verir (bean'ler arası bağımlılık).
     * PEM dosyalarını RSAPublicKey/RSAPrivateKey nesnelerine çevirme işini de yml bağlama sırasında Spring yaptı.
     */
    @Bean
    public RSAKey rsaKey(JwtProperties properties) {
        return new RSAKey.Builder(properties.publicKey())
                .privateKey(properties.privateKey())
                // kid (key id): token başlığına yazılır. İleride anahtarı değiştirirsek ("sales-2"),
                // doğrulayan servis JWKS'teki anahtarlar arasından doğru olanı bu kimlikle seçer.
                .keyID("sales-1")
                .build();
    }

    /**
     * Token imzalayıcı. JwtService bunu kullanarak RS256 imzalı token üretecek.
     * JWKSet: anahtar listesi (şimdilik tek anahtar).
     * ImmutableJWKSet: o listeyi değişmez bir "anahtar kaynağı" olarak encoder'a verir.
     * Encoder, imzalarken başlıktaki kid'e uyan anahtarı bu kaynaktan bulur ve ÖZEL anahtarla imzalar.
     */
    @Bean
    public JwtEncoder jwtEncoder(RSAKey rsaKey) {
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(rsaKey)));
    }
}
