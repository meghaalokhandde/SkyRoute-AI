package com.skyroute.ai.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/protected")
public class ProtectedController {

    @GetMapping("/profile")
    public Map<String, String> getProfile(Authentication authentication) {
        return Map.of(
                "message", "JWT authentication successful!",
                "email", authentication.getName()
        );
    }
}