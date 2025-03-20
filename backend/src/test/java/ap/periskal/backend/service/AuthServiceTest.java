package ap.periskal.backend.service;

import ap.periskal.backend.model.AuthenticateResponse;
import ap.periskal.backend.model.Credential;
import ap.periskal.backend.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class AuthServiceTest {

    private AuthService authService;
    private SoapClient soapClientMock;
    private JwtService jwtServiceMock;

    @BeforeEach
    void setUp() {
        soapClientMock = mock(SoapClient.class);
        jwtServiceMock = mock(JwtService.class);
        authService = new AuthService(soapClientMock, jwtServiceMock);
    }

    @Test
    void testAuthenticateAndGenerateToken_Success() {
        Credential credential = new Credential("username", "password");
        AuthenticateResponse authenticateResponse = mock(AuthenticateResponse.class);
        AuthenticateResponse.AuthenticateResult result = mock(AuthenticateResponse.AuthenticateResult.class);

        when(soapClientMock.authenticateUser(credential)).thenReturn(authenticateResponse);
        when(authenticateResponse.getAuthenticateResult()).thenReturn(result);
        when(result.getId()).thenReturn("12345");
        when(result.getRole()).thenReturn("USER");
        when(result.getFirstname()).thenReturn("John");
        when(result.getLastname()).thenReturn("Doe");
        when(jwtServiceMock.generateToken("12345", "USER")).thenReturn("mockToken");

        String token = authService.authenticateAndGenerateToken(credential);

        assertNotNull(token);
        assertEquals("mockToken", token);

        verify(soapClientMock).authenticateUser(credential);
        verify(jwtServiceMock).generateToken("12345", "USER");
    }

    @Test
    void testAuthenticateAndGenerateToken_Failure_InvalidCredentials() {

        Credential credential = new Credential("invalidUsername", "invalidPassword");
        when(soapClientMock.authenticateUser(credential)).thenReturn(null);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.authenticateAndGenerateToken(credential);
        });

        assertEquals("Authentication failed: Invalid credentials.", exception.getMessage());

        verify(soapClientMock).authenticateUser(credential);
    }

    @Test
    void testGetCurrentUserData_Success() {

        Credential credential = new Credential("username", "password");
        AuthenticateResponse authenticateResponse = mock(AuthenticateResponse.class);
        AuthenticateResponse.AuthenticateResult result = mock(AuthenticateResponse.AuthenticateResult.class);

        when(soapClientMock.authenticateUser(credential)).thenReturn(authenticateResponse);
        when(authenticateResponse.getAuthenticateResult()).thenReturn(result);
        when(result.getId()).thenReturn("12345");
        when(result.getRole()).thenReturn("USER");
        when(result.getFirstname()).thenReturn("John");
        when(result.getLastname()).thenReturn("Doe");
        when(jwtServiceMock.generateToken("12345", "USER")).thenReturn("mockToken");

        authService.authenticateAndGenerateToken(credential);

        User expectedUser = new User("John Doe", "USER");
        User user = authService.getCurrentUserData();

        assertNotNull(user);
        assertEquals("John Doe", user.getUsername());
        assertEquals("USER", user.getRole());
    }

    @Test
    void testGetCurrentUserData_Failure_UserNotAuthenticated() {

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.getCurrentUserData();
        });

        assertEquals("User not authenticated", exception.getMessage());
    }
}
