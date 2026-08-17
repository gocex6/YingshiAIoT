package com.ezviz.aiot.safety.auth.controller;

import com.ezviz.aiot.safety.auth.dto.AuthUserResponse;
import com.ezviz.aiot.safety.auth.dto.LoginRequest;
import com.ezviz.aiot.safety.auth.dto.LoginResponse;
import com.ezviz.aiot.safety.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public AuthUserResponse me() {
        return authService.me();
    }
}
