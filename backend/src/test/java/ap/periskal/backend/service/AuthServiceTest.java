package ap.periskal.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;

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
import ap.periskal.backend.model.soap.Skippers;
import jakarta.servlet.http.HttpServletRequest;

@ActiveProfiles("test")
class AuthServiceTest {

    private AuthService authService;
    private SoapClient soapClientMock;
    private JwtService jwtServiceMock;
    private UserService userServiceMock;
    private UserSessionStore userSessionStoreMock;

    @BeforeEach
    void setUp() {
        soapClientMock = mock(SoapClient.class);
        jwtServiceMock = mock(JwtService.class);
        userServiceMock = mock(UserService.class);
        userSessionStoreMock = mock(UserSessionStore.class);
        authService = new AuthService(soapClientMock, jwtServiceMock, userServiceMock, userSessionStoreMock);
    }

    @Test
    void givenValidCredentials_whenAuthenticateAndSetCookie_thenSetJwtCookie() {
        Credential credential = new Credential("username", "password");
        AuthenticateResponse authenticateResponse = mock(AuthenticateResponse.class);
        AuthenticateResult result = mock(AuthenticateResult.class);
        when(soapClientMock.authenticateUser(credential)).thenReturn(authenticateResponse);
        when(authenticateResponse.getAuthenticateResult()).thenReturn(result);
        when(result.getId()).thenReturn("12345");
        when(result.getRole()).thenReturn("USER");
        when(result.getFirstname()).thenReturn("John");
        when(result.getLastname()).thenReturn("Doe");
        when(result.getProducts()).thenReturn(Collections.emptyList());
        when(jwtServiceMock.generateToken(
                eq("12345"),
                eq("John Doe"),
                eq("USER"),
                anyList())).thenReturn("mockToken");
        MockHttpServletResponse response = new MockHttpServletResponse();

        authService.authenticateAndSetCookie(credential, response);

        String cookie = response.getHeader(HttpHeaders.SET_COOKIE);
        assertThat(cookie).isNotNull()
                .contains("token=mockToken")
                .contains("HttpOnly")
                .contains("Max-Age=3600");
    }

    @Test
    void givenValidCredentialsWithSkippers_whenAuthenticateAndSetCookie_thenStoreSkippers() {
        Credential credential = new Credential("username", "password");
        AuthenticateResponse authenticateResponse = mock(AuthenticateResponse.class);
        AuthenticateResult result = mock(AuthenticateResult.class);
        Skippers skippers = mock(Skippers.class);
        Client skipper1 = mock(Client.class);
        Client skipper2 = mock(Client.class);
        when(soapClientMock.authenticateUser(credential)).thenReturn(authenticateResponse);
        when(authenticateResponse.getAuthenticateResult()).thenReturn(result);
        when(result.getId()).thenReturn("12345");
        when(result.getRole()).thenReturn("USER");
        when(result.getFirstname()).thenReturn("John");
        when(result.getLastname()).thenReturn("Doe");
        when(result.getProducts()).thenReturn(Collections.emptyList());
        when(result.getSkippers()).thenReturn(skippers);
        when(skippers.getClients()).thenReturn(Arrays.asList(skipper1, skipper2));
        when(skipper1.getId()).thenReturn("skipper1");
        when(skipper2.getId()).thenReturn("skipper2");
        when(jwtServiceMock.generateToken(
                eq("12345"),
                eq("John Doe"),
                eq("USER"),
                anyList())).thenReturn("mockToken");
        MockHttpServletResponse response = new MockHttpServletResponse();

        authService.authenticateAndSetCookie(credential, response);

        String cookie = response.getHeader(HttpHeaders.SET_COOKIE);
        assertThat(cookie).isNotNull()
                .contains("token=mockToken")
                .contains("HttpOnly")
                .contains("Max-Age=3600");
        verify(userServiceMock).getOrCreateUser("skipper1");
        verify(userServiceMock).getOrCreateUser("skipper2");
    }

    @Test
    void givenInvalidCredentials_whenAuthenticateAndSetCookie_thenThrowInvalidCredentialsException() {
        Credential credential = new Credential("invalidUsername", "invalidPassword");
        when(soapClientMock.authenticateUser(credential)).thenReturn(null);
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThatThrownBy(() -> authService.authenticateAndSetCookie(credential, response))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid credentials provided");
    }

    @Test
    void givenValidDongleToken_whenAuthenticateWithDongleAndSetCookie_thenSetJwtCookie() {
        String dongleToken = "valid_dongle_token";
        AuthenticateDongleResponse authResponse = mock(AuthenticateDongleResponse.class);
        AuthenticateResult result = mock(AuthenticateResult.class);
        when(soapClientMock.authenticateUserWithDongle(dongleToken)).thenReturn(authResponse);
        when(authResponse.getAuthenticateDongleResult()).thenReturn(result);
        when(result.getId()).thenReturn("12345");
        when(result.getRole()).thenReturn("USER");
        when(result.getFirstname()).thenReturn("John");
        when(result.getLastname()).thenReturn("Doe");
        when(result.getProducts()).thenReturn(Collections.emptyList());
        when(jwtServiceMock.generateToken(eq("12345"), eq("John Doe"), eq("USER"), anyList()))
                .thenReturn("mockToken");
        MockHttpServletResponse response = new MockHttpServletResponse();

        authService.authenticateWithDongleAndSetCookie(dongleToken, response);

        String cookie = response.getHeader(HttpHeaders.SET_COOKIE);
        assertThat(cookie).isNotNull()
                .contains("token=mockToken")
                .contains("HttpOnly")
                .contains("Max-Age=3600")
                .contains("Path=/");
    }

    @Test
    void givenInvalidDongleToken_whenAuthenticateWithDongleAndSetCookie_thenThrowInvalidTokenException() {
        String dongleToken = "invalid_dongle_token";
        when(soapClientMock.authenticateUserWithDongle(dongleToken)).thenReturn(null);
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThatThrownBy(() -> authService.authenticateWithDongleAndSetCookie(dongleToken, response))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessage("Invalid dongle token or authentication failed");
    }

    @Test
    void givenRequest_whenClearJwtCookie_thenSetClearCookie() {
        MockHttpServletResponse response = new MockHttpServletResponse();

        authService.clearJwtCookie(response);

        String cookie = response.getHeader(HttpHeaders.SET_COOKIE);
        assertThat(cookie).isNotNull()
                .contains("token=")
                .contains("Max-Age=0")
                .contains("HttpOnly");
    }

    @Test
    void givenValidTokenInRequest_whenGetUserFromRequest_thenReturnUserDTO() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(jwtServiceMock.extractTokenFromRequest(any())).thenReturn("mockToken");
        when(jwtServiceMock.extractName("mockToken")).thenReturn("John Doe");
        when(jwtServiceMock.extractRole("mockToken")).thenReturn("USER");
        when(jwtServiceMock.extractId("mockToken")).thenReturn("12345");
        when(jwtServiceMock.extractProducts("mockToken")).thenReturn(Collections.emptyList());

        UserDTO user = authService.getUserFromRequest(request);

        assertThat(user).isNotNull();
        assertThat(user.getUsername()).isEqualTo("John Doe");
        assertThat(user.getRole()).isEqualTo("USER");
    }

    @Test
    void givenNoTokenInRequest_whenGetUserFromRequest_thenThrowMissingTokenException() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(jwtServiceMock.extractTokenFromRequest(any())).thenReturn(null);

        assertThatThrownBy(() -> authService.getUserFromRequest(request))
                .isInstanceOf(MissingTokenException.class)
                .hasMessage("No token found");
    }

    @Test
    void givenInvalidTokenInRequest_whenGetUserFromRequest_thenThrowInvalidTokenException() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(jwtServiceMock.extractTokenFromRequest(any())).thenReturn("invalidToken");
        when(jwtServiceMock.extractName("invalidToken")).thenReturn(null);
        when(jwtServiceMock.extractRole("invalidToken")).thenReturn(null);

        assertThatThrownBy(() -> authService.getUserFromRequest(request))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessage("Invalid token");
    }
}