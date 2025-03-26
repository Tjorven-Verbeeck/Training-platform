package ap.periskal.backend.controller;

import ap.periskal.backend.model.Credential;
import ap.periskal.backend.model.User;
import ap.periskal.backend.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody Credential credentials, HttpServletResponse response) {
        try {
            authService.authenticateAndSetCookie(credentials, response);
            log.info("User '{}' successfully logged in", credentials.getUsername());
            return ResponseEntity.ok("Login successful");
        } catch (RuntimeException e) {
            log.error("Authentication failed for user '{}': {}", credentials.getUsername(), e.getMessage());
            return ResponseEntity.status(401).body("Authentication failed: " + e.getMessage());
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletResponse response) {
        authService.clearJwtCookie(response);
        log.info("User logged out successfully");
        return ResponseEntity.ok("Logged out successfully");
    }

    @GetMapping("/user")
    public ResponseEntity<?> getUser(HttpServletRequest request) {
        log.debug("Retrieving user information from request");
        try {
            User user = authService.getUserFromRequest(request);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }
}
