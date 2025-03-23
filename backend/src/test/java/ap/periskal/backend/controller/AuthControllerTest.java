package ap.periskal.backend.controller;

import ap.periskal.backend.model.Credential;
import ap.periskal.backend.model.User;
import ap.periskal.backend.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class AuthControllerTest {

    private AuthController authController;
    private AuthService authService;

    @BeforeEach
    public void setUp() {
        authService = mock(AuthService.class);
        authController = new AuthController(authService);
    }

    @Test
    void givenValidCredentials_whenLogin_thenReturnStatusOkAndToken() {
        // Arrange
        String username = "john_doe";
        String mockJwtToken = "mock_jwt_token";
        Credential credentials = new Credential(username, "password");

        doAnswer(invocation -> {

            HttpServletResponse response = invocation.getArgument(1);
            response.setHeader("Set-Cookie", "token=" + mockJwtToken + "; HttpOnly; Secure; Path=/;");
            return null;
        }).when(authService).authenticateAndSetCookie(any(Credential.class), any(HttpServletResponse.class));

        MockHttpServletResponse response = new MockHttpServletResponse();

        ResponseEntity<String> responseEntity = authController.login(credentials, response);

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals("Login successful", responseEntity.getBody());

        String setCookieHeader = response.getHeader("Set-Cookie");
        assertNotNull(setCookieHeader, "Set-Cookie header should be present");
        assertTrue(setCookieHeader.contains("token=" + mockJwtToken), "Set-Cookie header should contain the JWT token");
    }

    @Test
    void givenInvalidCredentials_whenLogin_thenReturnStatusUnauthorized() {

        String username = "invalid_user";
        Credential credentials = new Credential(username, "wrong_password");

        doThrow(new RuntimeException("Authentication failed")).when(authService)
                .authenticateAndSetCookie(any(Credential.class), any(HttpServletResponse.class));

        MockHttpServletResponse response = new MockHttpServletResponse();

        ResponseEntity<String> responseEntity = authController.login(credentials, response);

        assertEquals(HttpStatus.UNAUTHORIZED, responseEntity.getStatusCode());
        assertEquals("Authentication failed: Authentication failed", responseEntity.getBody());
    }

    @Test
    void givenAuthenticatedUser_whenGetUserData_thenReturnStatusOkAndUserData() throws Exception {

        User user = new User("john_doe", "ADMIN");
        when(authService.getUserFromRequest(any())).thenReturn(user);

        ResponseEntity<?> responseEntity = authController.getUser(new MockHttpServletRequest());

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(user, responseEntity.getBody());
    }

    @Test
    void givenNoAuthenticatedUser_whenGetUserData_thenReturnStatusUnauthorized() throws Exception {
        when(authService.getUserFromRequest(any())).thenThrow(new RuntimeException("User not authenticated"));

        ResponseEntity<?> responseEntity = authController.getUser(new MockHttpServletRequest());

        assertEquals(HttpStatus.UNAUTHORIZED, responseEntity.getStatusCode());
        assertEquals("User not authenticated", responseEntity.getBody());
    }

    @Test
    void whenLogout_thenReturnStatusOk() {

        MockHttpServletResponse response = new MockHttpServletResponse();

        doAnswer(invocation -> {
            response.setHeader("Set-Cookie", "token=; Max-Age=0; Path=/; HttpOnly; Secure;");
            return null;
        }).when(authService).clearJwtCookie(response);

        ResponseEntity<String> responseEntity = authController.logout(response);

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals("Logged out successfully", responseEntity.getBody());

        String setCookieHeader = response.getHeader("Set-Cookie");
        assertNotNull(setCookieHeader, "Set-Cookie header should be present");
        assertTrue(setCookieHeader.contains("Max-Age=0"), "Max-Age should be 0 to clear the cookie");
        assertTrue(setCookieHeader.contains("token="), "Set-Cookie header should clear the 'token' cookie");
    }

}
