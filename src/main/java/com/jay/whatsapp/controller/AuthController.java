package com.jay.whatsapp.controller;

import com.jay.whatsapp.dto.request.LoginRequest;
import com.jay.whatsapp.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest request){

        return authService.login(
                request.getEmail(),
                request.getPassword()
        );

    }
}