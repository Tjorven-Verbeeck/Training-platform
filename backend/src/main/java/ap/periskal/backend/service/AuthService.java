package ap.periskal.backend.service;

import ap.periskal.backend.model.AuthenticateResponse;
import ap.periskal.backend.model.Credential;
import ap.periskal.backend.service.JwtService;
import ap.periskal.backend.security.SoapClient;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final SoapClient soapClient;
    private final JwtService jwtService;

    public AuthService(SoapClient soapClient, JwtService jwtService) {
        this.soapClient = soapClient;
        this.jwtService = jwtService;
    }

    public String authenticateAndGenerateToken(Credential credentials) throws RuntimeException {
        AuthenticateResponse response = soapClient.authenticateUser(credentials);

        if (response != null && response.getAuthenticateResult() != null) {
            String uniqueId = response.getAuthenticateResult().getId(); // Assume we get a unique ID
            String role = response.getAuthenticateResult().getRole();

            UserDetails userDetails = User.builder()
                    .username(uniqueId) // Use the unique ID for username
                    .password(credentials.getPassword()) // Can use any placeholder as the password is not really needed
                    .roles(role) // Use the role mapped
                    .build();

            return jwtService.generateToken(userDetails);
        } else {
            throw new RuntimeException("Authentication failed: Invalid credentials.");
        }
    }
}
