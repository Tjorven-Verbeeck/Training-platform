package ap.periskal.backend.service;

import ap.periskal.backend.model.AuthenticateResponse;
import ap.periskal.backend.model.Credential;
import ap.periskal.backend.model.User;
import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
public class AuthServiceTest {

    private AuthService authService;
    private SoapClient soapClientMock;
    private JwtService jwtServiceMock;

    @BeforeEach
    void setUp() {
        soapClientMock = mock(SoapClient.class);
        jwtServiceMock = mock(JwtService.class);

        authService = new AuthService(soapClientMock, jwtServiceMock);
        ReflectionTestUtils.setField(authService, "security", "true");
    }

    @Test
    void testAuthenticateAndSetCookie_Success() {
        Credential credential = new Credential("username", "password");
        AuthenticateResponse authenticateResponse = mock(AuthenticateResponse.class);
        AuthenticateResponse.AuthenticateResult result = mock(AuthenticateResponse.AuthenticateResult.class);

        when(soapClientMock.authenticateUser(credential)).thenReturn(authenticateResponse);
        when(authenticateResponse.getAuthenticateResult()).thenReturn(result);
        when(result.getId()).thenReturn("12345");
        when(result.getRole()).thenReturn("USER");
        when(result.getFirstname()).thenReturn("John");
        when(result.getLastname()).thenReturn("Doe");
        when(jwtServiceMock.generateToken("12345", "John Doe", "USER")).thenReturn("mockToken");

        MockHttpServletResponse response = new MockHttpServletResponse();

        authService.authenticateAndSetCookie(credential, response);

        String cookie = response.getHeader(HttpHeaders.SET_COOKIE);
        assertNotNull(cookie);
        assertTrue(cookie.contains("token="));
        assertTrue(cookie.contains("HttpOnly"));
        assertTrue(cookie.contains("Secure"));
        assertTrue(cookie.contains("SameSite=None"));
    }

    @Test
    void testAuthenticateAndSetCookie_Failure_InvalidCredentials() {
        Credential credential = new Credential("invalidUsername", "invalidPassword");
        when(soapClientMock.authenticateUser(credential)).thenReturn(null);

        MockHttpServletResponse response = new MockHttpServletResponse();

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.authenticateAndSetCookie(credential, response);
        });

        assertEquals("Authentication failed: Invalid credentials.", exception.getMessage());
    }

    @Test
    void testClearJwtCookie() {

        MockHttpServletResponse response = new MockHttpServletResponse();

        authService.clearJwtCookie(response);

        String cookie = response.getHeader(HttpHeaders.SET_COOKIE);
        assertNotNull(cookie);
        assertTrue(cookie.contains("token="));
        assertTrue(cookie.contains("Max-Age=0"));
    }

    @Test
    void testGetUserFromRequest_Success() throws Exception {

        when(jwtServiceMock.extractTokenFromRequest(any())).thenReturn("mockToken");
        when(jwtServiceMock.extractName("mockToken")).thenReturn("John Doe");
        when(jwtServiceMock.extractRole("mockToken")).thenReturn("USER");

        HttpServletRequest request = mock(HttpServletRequest.class);

        User user = authService.getUserFromRequest(request);

        assertNotNull(user);
        assertEquals("John Doe", user.getUsername());
        assertEquals("USER", user.getRole());
    }

    @Test
    void testGetUserFromRequest_Failure_NoToken() {

        when(jwtServiceMock.extractTokenFromRequest(any())).thenReturn(null);

        HttpServletRequest request = mock(HttpServletRequest.class);

        Exception exception = assertThrows(Exception.class, () -> {
            authService.getUserFromRequest(request);
        });

        assertEquals("No token found", exception.getMessage());
    }

    @Test
    void testGetUserFromRequest_Failure_InvalidToken() throws Exception {

        when(jwtServiceMock.extractTokenFromRequest(any())).thenReturn("invalidToken");
        when(jwtServiceMock.extractName("invalidToken")).thenReturn(null);
        when(jwtServiceMock.extractRole("invalidToken")).thenReturn(null);

        HttpServletRequest request = mock(HttpServletRequest.class);

        Exception exception = assertThrows(Exception.class, () -> {
            authService.getUserFromRequest(request);
        });

        assertEquals("Invalid token", exception.getMessage());
    }
}
