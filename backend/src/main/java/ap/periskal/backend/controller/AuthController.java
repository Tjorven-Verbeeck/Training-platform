package ap.periskal.backend.controller;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ap.periskal.backend.dto.UserDTO;
import ap.periskal.backend.model.Credential;
import ap.periskal.backend.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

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
        String decodedToken = URLDecoder.decode(token, StandardCharsets.UTF_8);
        System.out.println("\n\n\n\n\n"+token+"\n"+decodedToken+"\n\n\n\n\n\n");
        authService.authenticateWithDongleAndSetCookie(decodedToken, response);
        //authService.authenticateWithDongleAndSetCookie(token, response);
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
