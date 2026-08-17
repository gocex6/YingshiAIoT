package com.ezviz.aiot.safety.ezviz.controller;

import com.ezviz.aiot.safety.ezviz.dto.EzvizTokenStatusResponse;
import com.ezviz.aiot.safety.ezviz.service.EzvizTokenService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ezviz/token")
public class EzvizTokenController {

    private final EzvizTokenService tokenService;

    public EzvizTokenController(EzvizTokenService tokenService) {
        this.tokenService = tokenService;
    }

    @PostMapping("/refresh")
    public EzvizTokenStatusResponse refresh() {
        return tokenService.refreshStatus();
    }
}
