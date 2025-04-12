package ap.periskal.backend.service;

import ap.periskal.backend.dto.UserDTO;
import ap.periskal.backend.exception.authentication.InvalidCredentialsException;
import ap.periskal.backend.exception.authentication.InvalidTokenException;
import ap.periskal.backend.exception.authentication.MissingTokenException;
import ap.periskal.backend.model.AuthenticateResponse;
import ap.periskal.backend.model.Credential;

import java.util.List;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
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
            log.info("SOAP authentication successful for user '{}'", credentials.getUsername());

            String userId = authResponse.getAuthenticateResult().getId();
            String role = authResponse.getAuthenticateResult().getRole();
            String name = authResponse.getAuthenticateResult().getFirstname() + " "
                    + authResponse.getAuthenticateResult().getLastname();
            List<String> products = authResponse.getAuthenticateResult().getProducts();
            String token = jwtService.generateToken(userId, name, role, products);

            ResponseCookie jwtCookie = ResponseCookie.from("token", token)
                    .httpOnly(true)
                    .path("/")
                    .maxAge(60 * 60)
                    .build();

            response.setHeader("Set-Cookie", jwtCookie.toString());
            log.info("JWT cookie set for user '{}'", userId);

        } else {
            throw new InvalidCredentialsException("Invalid credentials provided");
        }
    }

    public void clearJwtCookie(HttpServletResponse response) {
        ResponseCookie clearCookie = ResponseCookie.from("token", "")
                .httpOnly(true)
                .path("/")
                .maxAge(0)
                .build();

        response.addHeader("Set-Cookie", clearCookie.toString());
        log.info("JWT cookie cleared");

    }

    public UserDTO getUserFromRequest(HttpServletRequest request) {
        String token = jwtService.extractTokenFromRequest(request);

        if (token == null) {
            throw new MissingTokenException("No token found");
        }

        String userName = jwtService.extractName(token);
        String role = jwtService.extractRole(token);
        List<String> products = jwtService.extractProducts(token);

        if (userName == null || role == null) {
            throw new InvalidTokenException("Invalid token");
        }
        return new UserDTO(userName, role, products);
    }
}
