package ap.periskal.backend.service;

import java.util.List;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import ap.periskal.backend.configuration.UserSessionStore;
import ap.periskal.backend.dto.UserDTO;
import ap.periskal.backend.exception.authentication.InvalidCredentialsException;
import ap.periskal.backend.exception.authentication.InvalidTokenException;
import ap.periskal.backend.exception.authentication.MissingTokenException;
import ap.periskal.backend.model.Credential;
import ap.periskal.backend.model.soap.AuthenticateDongleResponse;
import ap.periskal.backend.model.soap.AuthenticateResponse;
import ap.periskal.backend.model.soap.AuthenticateResult;
import ap.periskal.backend.model.soap.Client;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String TOKEN_COOKIE_NAME = "token";
    private static final String SET_COOKIE_HEADER = "Set-Cookie";

    private final SoapClient soapClient;
    private final JwtService jwtService;
    private final UserService userService;
    private final UserSessionStore userSessionStore;

    public void authenticateAndSetCookie(Credential credentials, HttpServletResponse response) {
        AuthenticateResponse authResponse = soapClient.authenticateUser(credentials);

        if (authResponse == null || authResponse.getAuthenticateResult() == null) {
            throw new InvalidCredentialsException("Invalid credentials provided");
        }

        AuthenticateResult result = authResponse.getAuthenticateResult();

        if (authResponse != null && authResponse.getAuthenticateResult() != null) {
            log.info("SOAP authentication successful for user '{}'", credentials.getUsername());

            String userId = authResponse.getAuthenticateResult().getId();
            String role = authResponse.getAuthenticateResult().getRole();
            String name = authResponse.getAuthenticateResult().getFirstname() + " "
                    + authResponse.getAuthenticateResult().getLastname();
            List<String> products = authResponse.getAuthenticateResult().getProducts();
            String token = jwtService.generateToken(userId, name, role, products);

            ResponseCookie jwtCookie = ResponseCookie.from(TOKEN_COOKIE_NAME, token)
                    .httpOnly(true)
                    .path("/")
                    .maxAge(60 * 60)
                    .build();

            response.setHeader(SET_COOKIE_HEADER, jwtCookie.toString());
            log.info("JWT cookie set for user '{}'", userId);
            userSessionStore.store(result.getId(), result);
            if (result.getSkippers() != null && result.getSkippers().getClients() != null) {
                List<Client> skippers = result.getSkippers().getClients();
                for (Client skipper : skippers) {
                    userService.getOrCreateUser(skipper.getId());
                }
            }
        } else {
            throw new InvalidCredentialsException("Invalid credentials provided");
        }
    }

    public void authenticateWithDongleAndSetCookie(String dongleToken, HttpServletResponse response) {
        AuthenticateDongleResponse authResponse = soapClient.authenticateUserWithDongle(dongleToken);
        if (authResponse == null || authResponse.getAuthenticateDongleResult() == null) {
            log.error("Dongle authentication failed for token '{}'", dongleToken);
            throw new InvalidTokenException("Invalid dongle token or authentication failed");
        }
        AuthenticateResult result = authResponse.getAuthenticateDongleResult();
        if (authResponse != null && authResponse.getAuthenticateDongleResult() != null) {
            log.info("SOAP authentication successful for dongle login with token '{}'", dongleToken);

            String userId = authResponse.getAuthenticateDongleResult().getId();
            String role = authResponse.getAuthenticateDongleResult().getRole();
            String name = authResponse.getAuthenticateDongleResult().getFirstname() + " "
                    + authResponse.getAuthenticateDongleResult().getLastname();
            List<String> products = authResponse.getAuthenticateDongleResult().getProducts();
            String jwtToken = jwtService.generateToken(userId, name, role, products);

            userService.getOrCreateUser(userId);

            ResponseCookie jwtCookie = ResponseCookie.from(TOKEN_COOKIE_NAME, jwtToken)
                    .httpOnly(true)
                    .path("/")
                    .maxAge(60 * 60)
                    .build();

            response.setHeader(SET_COOKIE_HEADER, jwtCookie.toString());
            log.info("JWT cookie set for dongle login");
        } else {
            log.error("Dongle authentication failed for token '{}'", dongleToken);
            throw new InvalidTokenException("Invalid dongle token or authentication failed");
        }

        log.info("shipname: " + result.getShipname());
        userSessionStore.store(result.getId(), result);
    }

    public void clearJwtCookie(HttpServletResponse response) {
        ResponseCookie clearCookie = ResponseCookie.from(TOKEN_COOKIE_NAME, "")
                .httpOnly(true)
                .path("/")
                .maxAge(0)
                .build();

        response.addHeader(SET_COOKIE_HEADER, clearCookie.toString());
        log.info("JWT cookie cleared");

    }

    public UserDTO getUserFromRequest(HttpServletRequest request) {
        String token = jwtService.extractTokenFromRequest(request);

        if (token == null) {
            throw new MissingTokenException("No token found");
        }

        String userId = jwtService.extractId(token);
        String userName = jwtService.extractName(token);
        String role = jwtService.extractRole(token);
        List<String> products = jwtService.extractProducts(token);

        if (userName == null || role == null) {
            throw new InvalidTokenException("Invalid token");
        }
        UserDTO userDTO = new UserDTO(userId, userName, role, products, List.of());

        AuthenticateResult result = userSessionStore.get(userId);
        if (result != null && result.getSkippers() != null) {
            userDTO.setSkippers(result.getSkippers().getClients());
        }

        return userDTO;
    }
}
