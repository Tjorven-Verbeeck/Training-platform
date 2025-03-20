package ap.periskal.backend.controller;

import ap.periskal.backend.model.Credential;
import ap.periskal.backend.model.User;
import ap.periskal.backend.service.AuthService;
import ap.periskal.backend.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    // Constructor injection of AuthService
    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    // Endpoint to handle login (authentication) and set JWT cookie
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody Credential credentials, HttpServletResponse response) {
        try {
            // Authenticate user and set the JWT token as a cookie
            authService.authenticateAndSetCookie(credentials, response);

            // Return successful login response
            return ResponseEntity.ok("Login successful");
        } catch (RuntimeException e) {
            // If authentication fails
            return ResponseEntity.status(401).body("Authentication failed: " + e.getMessage());
        }
    }

    // Endpoint to handle logout and clear JWT cookie
    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletResponse response) {
        // Clear the JWT cookie upon logout
        authService.clearJwtCookie(response);

        // Return successful logout response
        return ResponseEntity.ok("Logged out successfully");
    }

    @GetMapping("/user")
    public ResponseEntity<?> getUser(HttpServletRequest request) {
        String token = jwtService.extractTokenFromRequest(request);

        if (token == null) {
            return ResponseEntity.status(401).body("Unauthorized: No token found");
        }

        String userName = jwtService.extractName(token);
        String role = jwtService.extractRole(token);

        if (userName == null || role == null) {
            return ResponseEntity.status(401).body("Unauthorized: Invalid token");
        }

        User user = new User(userName, role);
        return ResponseEntity.ok(user);
    }
}
