package ap.periskal.backend.controller;

import ap.periskal.backend.model.AuthenticateResponse;
import ap.periskal.backend.model.Credential;
import ap.periskal.backend.security.SoapClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final SoapClient soapClient;

    public AuthController(SoapClient soapClient) {
        this.soapClient = soapClient;
    }

    @PostMapping("/login")
    public AuthenticateResponse login(@RequestBody Credential credentials) {
        try {
            return soapClient.authenticateUser(credentials);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Authentication failed");
        }
    }
}
