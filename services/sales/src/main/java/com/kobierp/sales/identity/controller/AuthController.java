package com.kobierp.sales.identity.controller;

import com.kobierp.sales.identity.dto.LoginRequest;
import com.kobierp.sales.identity.dto.LoginResponse;
import com.kobierp.sales.identity.dto.RegisterRequest;
import com.kobierp.sales.identity.dto.RegisterResponse;
import com.kobierp.sales.identity.service.LoginService;
import com.kobierp.sales.identity.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final RegistrationService registrationService;

    private final LoginService loginService;

    public AuthController(RegistrationService registrationService, LoginService loginService) {
        this.registrationService = registrationService;
        this.loginService = loginService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {

        RegisterResponse register =  registrationService.register(registerRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(register);

    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(@Valid @RequestBody LoginRequest loginRequest) {
        LoginResponse login = loginService.login(loginRequest);

        return ResponseEntity.ok(login);
    }



}
