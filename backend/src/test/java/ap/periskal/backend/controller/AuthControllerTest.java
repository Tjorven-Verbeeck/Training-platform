package ap.periskal.backend.controller;

import ap.periskal.backend.dto.UserDTO;
import ap.periskal.backend.model.Credential;
import ap.periskal.backend.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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

        assertThat(responseEntity.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(responseEntity.getBody()).isEqualTo("Login successful");
        assertThat(response.getHeader("Set-Cookie"))
                .isNotNull()
                .contains("token=" + mockJwtToken);
    }

    @Test
    void givenInvalidCredentials_whenLogin_thenReturnStatusUnauthorized() {

        String username = "invalid_user";
        Credential credentials = new Credential(username, "wrong_password");
        doThrow(new RuntimeException("Authentication failed")).when(authService)
                .authenticateAndSetCookie(any(Credential.class), any(HttpServletResponse.class));
        MockHttpServletResponse response = new MockHttpServletResponse();

        ResponseEntity<String> responseEntity = authController.login(credentials, response);

        assertThat(responseEntity.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(responseEntity.getBody()).isEqualTo("Authentication failed: Authentication failed");
    }

    @Test
    void givenAuthenticatedUser_whenGetUserData_thenReturnStatusOkAndUserData() throws Exception {

        UserDTO user = new UserDTO("john_doe", "ADMIN");
        when(authService.getUserFromRequest(any())).thenReturn(user);

        ResponseEntity<?> responseEntity = authController.getUser(new MockHttpServletRequest());

        assertThat(responseEntity.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(responseEntity.getBody()).isEqualTo(user);
    }

    @Test
    void givenNoAuthenticatedUser_whenGetUserData_thenReturnStatusUnauthorized() throws Exception {
        when(authService.getUserFromRequest(any())).thenThrow(new RuntimeException("User not authenticated"));

        ResponseEntity<?> responseEntity = authController.getUser(new MockHttpServletRequest());

        assertThat(responseEntity.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(responseEntity.getBody()).isEqualTo("User not authenticated");
    }

    @Test
    void whenLogout_thenReturnStatusOk() {

        MockHttpServletResponse response = new MockHttpServletResponse();
        doAnswer(invocation -> {
            response.setHeader("Set-Cookie", "token=; Max-Age=0; Path=/; HttpOnly; Secure;");
            return null;
        }).when(authService).clearJwtCookie(response);

        ResponseEntity<String> responseEntity = authController.logout(response);

        assertThat(responseEntity.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(responseEntity.getBody()).isEqualTo("Logged out successfully");
        String setCookieHeader = response.getHeader("Set-Cookie");
        assertThat(setCookieHeader).isNotNull();
        assertThat(setCookieHeader).contains("Max-Age=0", "token=");
    }

}
