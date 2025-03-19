package ap.periskal.backend.service;

import ap.periskal.backend.model.AuthenticateResponse;
import ap.periskal.backend.model.Credential;
import ap.periskal.backend.security.SoapClient;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import ap.periskal.backend.model.User;

@Service
public class AuthService {

    private final SoapClient soapClient;
    private final JwtService jwtService;

    private User currentUser;

    public AuthService(SoapClient soapClient, JwtService jwtService) {
        this.soapClient = soapClient;
        this.jwtService = jwtService;
    }

    public String authenticateAndGenerateToken(Credential credentials) throws RuntimeException {

        AuthenticateResponse response = soapClient.authenticateUser(credentials);

        if (response != null && response.getAuthenticateResult() != null) {
            String userId = response.getAuthenticateResult().getId();
            String role = response.getAuthenticateResult().getRole();
            String name = (response.getAuthenticateResult().getFirstname() + " "
                    + response.getAuthenticateResult().getLastname());
            currentUser = new User(name, role);

            String token = jwtService.generateToken(userId, role);
            return token;
        } else {
            throw new RuntimeException("Authentication failed: Invalid credentials.");
        }
    }

    public User getCurrentUserData() {
        if (currentUser != null) {
            return currentUser;
        }
        throw new RuntimeException("User not authenticated");
    }

}
