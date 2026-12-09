package com.example.opd.auth;

import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@Profile("demo")
public class DemoAuthController {
    @PostMapping("/login")
    public Map<String, Boolean> login(@RequestParam String username, HttpSession session) {
        String normalizedUsername = username.trim();
        if (normalizedUsername.isEmpty() || normalizedUsername.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a valid username.");
        }

        session.setAttribute(AuthController.DEMO_USERNAME_SESSION_KEY, normalizedUsername);
        return Map.of("authenticated", true);
    }

    @PostMapping("/logout")
    public Map<String, Boolean> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return Map.of("authenticated", false);
    }
}
