package com.contentforge.backend.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

import java.util.Map;

@RestController
public class UserInfoController {

    @GetMapping("/user")
    public Map<String, Object> user(@AuthenticationPrincipal OAuth2User principal) {
        return principal != null ? principal.getAttributes() : null;
    }

    @GetMapping("/api/me")
    public ResponseEntity<?> getCurrentUser(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        return ResponseEntity.ok(principal.getAttributes());
    }

    @PostMapping("/api/logout")
    public ResponseEntity<?> logout() {
        // Spring Security will handle the session invalidation
        // This endpoint can be used to trigger logout from frontend
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }
}
