package com.example.opd.auth;

import java.util.Map;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    public static final String DEMO_USERNAME_SESSION_KEY = "opdDemoUsername";

    private final boolean demoMode;

    public AuthController(@Value("${opd.auth.demo-mode:false}") boolean demoMode) {
        this.demoMode = demoMode;
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken csrfToken) {
        return Map.of("token", csrfToken.getToken());
    }

    @GetMapping("/mode")
    public Map<String, Boolean> mode() {
        return Map.of("demoMode", demoMode);
    }

    @GetMapping("/me")
    public AuthUserResponse currentUser(Authentication authentication, HttpSession session) {
        if (demoMode) {
            Object username = session.getAttribute(DEMO_USERNAME_SESSION_KEY);
            if (username instanceof String demoUsername && !demoUsername.isBlank()) {
                return new AuthUserResponse(demoUsername, "DEMO");
            }
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        String role = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority().replaceFirst("^ROLE_", ""))
                .findFirst()
                .orElse("STAFF");
        return new AuthUserResponse(authentication.getName(), role);
    }
}
