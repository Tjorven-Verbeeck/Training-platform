package ap.periskal.backend.controller;

import ap.periskal.backend.model.Credential;
import ap.periskal.backend.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody Credential credentials, HttpServletResponse response) {
        authService.authenticateAndSetCookie(credentials, response);
        return ResponseEntity.ok("Login successful");
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletResponse response) {
        authService.clearJwtCookie(response);
        return ResponseEntity.ok("Logged out successfully");
    }
}
