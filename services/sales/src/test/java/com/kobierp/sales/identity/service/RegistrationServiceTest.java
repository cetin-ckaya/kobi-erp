package com.kobierp.sales.identity.service;

import com.kobierp.sales.identity.dto.RegisterRequest;
import com.kobierp.sales.identity.entity.Role;
import com.kobierp.sales.identity.entity.Tenant;
import com.kobierp.sales.identity.entity.User;
import com.kobierp.sales.identity.exception.EmailAlreadyUsedException;
import com.kobierp.sales.identity.repository.TenantRepository;
import com.kobierp.sales.identity.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
// Dikkat: any() Mockito'nun ArgumentMatchers sınıfından gelmeli.
// net.bytebuddy...ElementMatchers.any de aynı adı taşıyor ama bambaşka bir şey.
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Spring'i hiç ayağa kaldırmıyoruz: veritabanı yok, uygulama yok.
// MockitoExtension sadece @Mock ve @InjectMocks alanlarını hazırlar, test milisaniyede biter.
@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

    // Sahte bağımlılıklar: biz ne söylersek onu yaparlar, söylemezsek null/false dönerler.
    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    // Gerçek servis. Constructor'ına yukarıdaki üç mock verilir.
    @InjectMocks
    private RegistrationService registrationService;

    @Test
    void register_hashesPasswordAndCreatesAdmin() {
        // ---------- 1. HAZIRLIK (given) ----------
        // Kurallar, metot çağrılmadan ÖNCE tanımlanmalı. Mockito çağrı anında bu kurallara bakar.

        // E-posta bilerek büyük harfli: servisteki toLowerCase(Locale.ROOT) gerçekten çalışıyor mu?
        RegisterRequest request = new RegisterRequest(
                "Yıldız Kırtasiye",
                "Ayşe Yıldız",
                "AYSE@YILDIZ.COM",
                "test12345"
        );

        // Gerçek BCrypt yerine sabit bir değer: sonucu kesin olarak bilelim ki karşılaştırabilelim.
        when(passwordEncoder.encode("test12345")).thenReturn("hashed");

        // save, kendisine verilen Tenant'ı geri dönsün (gerçek JpaRepository de böyle davranır).
        // Bunu yazmasak mock null döner ve serviste saved.getId() NullPointerException fırlatır.
        when(tenantRepository.save(any(Tenant.class))).thenAnswer(inv -> inv.getArgument(0));

        // userRepository.existsByEmail için kural yazmadık: mock varsayılan olarak false döner,
        // yani "bu e-posta kayıtlı değil" senaryosu kendiliğinden kurulmuş oluyor.

        // ---------- 2. ÇALIŞTIR (when) ----------
        registrationService.register(request);

        // ---------- 3. KONTROL (then) ----------
        // Servis User nesnesini kendi içinde new ile oluşturuyor, testte ona doğrudan erişemiyoruz.
        // ArgumentCaptor, userRepository.save'e GİDEN nesneyi yakalar: veritabanına ne yazılacaktı?
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());   // save tam bir kez çağrıldı mı + parametreyi yakala
        User savedUser = userCaptor.getValue();

        // Asıl kanıt: veritabanına düz şifre değil, encoder'ın ürettiği hash gidiyor.
        assertEquals("hashed", savedUser.getPasswordHash());
        // Kaydolan kişi her zaman kendi şirketinin ADMIN'i olur (rolü istemci seçemez).
        assertEquals(Role.ADMIN, savedUser.getRole());
        // E-posta küçük harfe çevrilmiş olmalı.
        assertEquals("ayse@yildiz.com", savedUser.getEmail());
    }

    @Test
    void register_rejectsDuplicateEmail() {
        // ---------- 1. HAZIRLIK ----------
        RegisterRequest request = new RegisterRequest(
                "Yıldız Kırtasiye",
                "Ayşe Yıldız",
                "ayse@yildiz.com",
                "test12345"
        );

        // Bu sefer e-posta zaten kayıtlı olsun.
        when(userRepository.existsByEmail("ayse@yildiz.com")).thenReturn(true);

        // ---------- 2. ÇALIŞTIR + 3. KONTROL ----------
        // assertThrows, lambda içindeki çağrının bu exception'ı fırlatmasını bekler.
        // Fırlatmazsa (ya da başka bir exception fırlatırsa) test kırmızı olur.
        assertThrows(EmailAlreadyUsedException.class, () -> registrationService.register(request));

        // Hata erken fırlatılmalı: ne şirket ne kullanıcı kaydedilmiş olmalı.
        // Böylece veritabanında sahipsiz bir kiracı kalmaz.
        verify(tenantRepository, never()).save(any());
        verify(userRepository, never()).save(any());
        // Şifre gereksiz yere hash'lenmemeli (BCrypt bilerek yavaştır).
        verify(passwordEncoder, never()).encode(any());
    }
}
