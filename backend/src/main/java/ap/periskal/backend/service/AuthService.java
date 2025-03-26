package ap.periskal.backend.service;

import ap.periskal.backend.model.AuthenticateResponse;
import ap.periskal.backend.model.Credential;
import ap.periskal.backend.model.User;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AuthService {
    @Value("${security}")
    private String security;

    private final SoapClient soapClient;
    private final JwtService jwtService;

    public AuthService(SoapClient soapClient, JwtService jwtService) {
        this.soapClient = soapClient;
        this.jwtService = jwtService;
    }

    public void authenticateAndSetCookie(Credential credentials, HttpServletResponse response) {
        Boolean securityBoolean = Boolean.parseBoolean(security.trim());
        AuthenticateResponse authResponse = soapClient.authenticateUser(credentials);

        if (authResponse != null && authResponse.getAuthenticateResult() != null) {
            log.info("SOAP authentication successful for user '{}'", credentials.getUsername());

            String userId = authResponse.getAuthenticateResult().getId();
            String role = authResponse.getAuthenticateResult().getRole();
            String name = authResponse.getAuthenticateResult().getFirstname() + " "
                    + authResponse.getAuthenticateResult().getLastname();
            String token = jwtService.generateToken(userId, name, role);

            ResponseCookie jwtCookie = ResponseCookie.from("token", token)
                    .httpOnly(true)
                    .secure(securityBoolean)
                    .path("/")
                    .maxAge(60 * 60)
                    .sameSite("None")
                    .build();

            response.setHeader("Set-Cookie", jwtCookie.toString());
            log.info("JWT cookie set for user '{}'", userId);

        } else {
            throw new RuntimeException("Authentication failed: Invalid credentials.");
        }
    }

    public void clearJwtCookie(HttpServletResponse response) {
        Boolean securityBoolean = Boolean.parseBoolean(security.trim());
        ResponseCookie clearCookie = ResponseCookie.from("token", "")
                .httpOnly(true)
                .secure(securityBoolean)
                .path("/")
                .maxAge(0)
                .sameSite("None")
                .build();

        response.setHeader("Set-Cookie", clearCookie.toString());
        log.info("JWT cookie cleared");

    }

    public User getUserFromRequest(HttpServletRequest request) throws Exception {
        String token = jwtService.extractTokenFromRequest(request);

        if (token == null) {
            throw new Exception("No token found");
        }

        String userName = jwtService.extractName(token);
        String role = jwtService.extractRole(token);

        if (userName == null || role == null) {
            throw new Exception("Invalid token");
        }

        return new User(userName, role);
    }
}
