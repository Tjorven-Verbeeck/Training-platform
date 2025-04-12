package ap.periskal.backend.controller;

import ap.periskal.backend.dto.UserDTO;
import ap.periskal.backend.model.Credential;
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
        authService.authenticateAndSetCookie(credentials, response);
        log.info("User '{}' successfully logged in", credentials.getUsername());
        return ResponseEntity.ok("Login successful");
    }
    
    @PostMapping("/dongle-login")
    public ResponseEntity<String> dongleLogin(@RequestBody String token, HttpServletResponse response) {
        authService.authenticateWithDongleAndSetCookie(token, response);
        log.info("Dongle login successful with token '{}'", token);
        return ResponseEntity.ok("Login successful");
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletResponse response) {
        authService.clearJwtCookie(response);
        log.info("User logged out successfully");
        return ResponseEntity.ok("Logged out successfully");
    }

    @GetMapping("/user")
    public ResponseEntity<UserDTO> getUser(HttpServletRequest request) {
        log.info("Retrieving user information from request");
        UserDTO user = authService.getUserFromRequest(request);
        return ResponseEntity.ok(user);
    }
}
