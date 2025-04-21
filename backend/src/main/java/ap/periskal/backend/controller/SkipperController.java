package ap.periskal.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ap.periskal.backend.dto.UserDTO;
import ap.periskal.backend.model.soap.Client;
import ap.periskal.backend.service.AuthService;  // Assuming the skippers are returned as a list of Clients
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true", allowedHeaders = "Authorization")
@Slf4j
@RestController
@RequestMapping("/skippers")
public class SkipperController {

    private final AuthService authService;

    public SkipperController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<Client>> getSkippers(HttpServletRequest request) {
        
        // log.info("Fetching skippers for user with token '{}'", null);

        // Pass the request to AuthService to extract user info
        UserDTO userDTO = authService.getUserFromRequest(request);
        System.out.println("////////////////"+userDTO.getSkippers());

        // Return skippers from the JWT token (which is already stored there)
        return ResponseEntity.ok(userDTO.getSkippers());  // Assuming skippers are in the UserDTO
    }
}
