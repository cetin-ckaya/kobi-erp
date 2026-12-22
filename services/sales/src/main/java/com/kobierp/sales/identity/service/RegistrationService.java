package com.kobierp.sales.identity.service;

import com.kobierp.sales.identity.dto.RegisterRequest;
import com.kobierp.sales.identity.dto.RegisterResponse;
import com.kobierp.sales.identity.entity.Role;
import com.kobierp.sales.identity.entity.Tenant;
import com.kobierp.sales.identity.entity.User;
import com.kobierp.sales.identity.exception.EmailAlreadyUsedException;
import com.kobierp.sales.identity.repository.TenantRepository;
import com.kobierp.sales.identity.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class RegistrationService {
    private final TenantRepository tenantRepository;

    private final PasswordEncoder passwordEncoder;

    private final UserRepository userRepository;

    public RegistrationService(TenantRepository tenantRepository, PasswordEncoder passwordEncoder, UserRepository userRepository) {
        this.tenantRepository = tenantRepository;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest registerRequest) {
        String email = registerRequest.email().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }

        Tenant tenant = new Tenant(
                registerRequest.companyName()
        );

        tenantRepository.save(tenant);

        String password = passwordEncoder.encode(registerRequest.password());

        User user = new User(
                tenant.getId(),
                email,
                password,
                registerRequest.fullName(),
                Role.ADMIN
        );

        userRepository.save(user);

        return new RegisterResponse(
                user.getTenantId(),
                user.getId(),
                email,
                user.getRole()
        );
    }
}
