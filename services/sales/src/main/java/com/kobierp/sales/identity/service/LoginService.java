package com.kobierp.sales.identity.service;

import com.kobierp.sales.identity.config.JwtProperties;
import com.kobierp.sales.identity.dto.LoginRequest;
import com.kobierp.sales.identity.dto.LoginResponse;
import com.kobierp.sales.identity.entity.User;
import com.kobierp.sales.identity.exception.InvalidCredentialsException;
import com.kobierp.sales.identity.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class LoginService {
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    private final JwtProperties jwtProperties;


    public LoginService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, JwtProperties jwtProperties) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest loginRequest)  {
        String email = loginRequest.email().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email).orElseThrow(InvalidCredentialsException::new);

        boolean isValid = passwordEncoder.matches(loginRequest.password(), user.getPasswordHash());

         if (!isValid) {
            throw new InvalidCredentialsException();
        }

        String token = jwtService.generateToken(user);

         return new LoginResponse(
                 token,
                 "Bearer",
                 jwtProperties.ttl().toSeconds());
    }
}
