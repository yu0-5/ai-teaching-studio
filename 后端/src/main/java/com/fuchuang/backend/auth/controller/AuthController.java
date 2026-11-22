package com.fuchuang.backend.auth.controller;

import com.fuchuang.backend.auth.dto.LoginRequest;
import com.fuchuang.backend.auth.dto.LoginResponse;
import com.fuchuang.backend.auth.dto.MeResponse;
import com.fuchuang.backend.auth.dto.RegisterRequest;
import com.fuchuang.backend.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    public LoginResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @GetMapping("/me")
    public MeResponse me() {
        return authService.me();
    }
}
