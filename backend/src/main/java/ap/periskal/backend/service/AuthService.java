package ap.periskal.backend.service;

import ap.periskal.backend.model.AuthenticateResponse;
import ap.periskal.backend.model.Credential;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class AuthService {

    private final SoapClient soapClient;
    private final JwtService jwtService;

    public AuthService(SoapClient soapClient, JwtService jwtService) {
        this.soapClient = soapClient;
        this.jwtService = jwtService;
    }

    public void authenticateAndSetCookie(Credential credentials, HttpServletResponse response) {
        AuthenticateResponse authResponse = soapClient.authenticateUser(credentials);

        if (authResponse != null && authResponse.getAuthenticateResult() != null) {
            String userId = authResponse.getAuthenticateResult().getId();
            String role = authResponse.getAuthenticateResult().getRole();
            String token = jwtService.generateToken(userId, role);

            // Set JWT as HttpOnly Secure Cookie
            ResponseCookie jwtCookie = ResponseCookie.from("token", token)
                    .httpOnly(true)
                    .secure(true)
                    .path("/")
                    .maxAge(7 * 24 * 60 * 60) // 7 days
                    .sameSite("Strict")
                    .build();

            response.setHeader("Set-Cookie", jwtCookie.toString());
        } else {
            throw new RuntimeException("Authentication failed: Invalid credentials.");
        }
    }

    public void clearJwtCookie(HttpServletResponse response) {
        ResponseCookie clearCookie = ResponseCookie.from("token", "")
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(0) // Expire immediately
                .sameSite("Strict")
                .build();

        response.setHeader("Set-Cookie", clearCookie.toString());
    }
}
