/*
 * package ap.periskal.backend.controller;
 * 
 * import static org.junit.jupiter.api.Assertions.assertEquals;
 * import static org.mockito.ArgumentMatchers.any;
 * import static org.mockito.Mockito.when;
 * 
 * import java.util.Map;
 * 
 * import ap.periskal.backend.model.Credential;
 * import ap.periskal.backend.model.User;
 * import ap.periskal.backend.service.AuthService;
 * 
 * import org.junit.jupiter.api.BeforeEach;
 * import org.junit.jupiter.api.Test;
 * import org.mockito.Mockito;
 * import org.springframework.http.HttpStatus;
 * import org.springframework.http.ResponseEntity;
 * 
 * public class AuthControllerTest {
 * 
 * private AuthController authController;
 * private AuthService authService;
 * 
 * @BeforeEach
 * public void setUp() {
 * 
 * authService = Mockito.mock(AuthService.class);
 * 
 * authController = new AuthController(authService);
 * }
 * 
 * @Test
 * void givenValidCredentials_whenLogin_thenReturnStatusOkAndToken() {
 * 
 * String username = "john_doe";
 * 
 * String mockJwtToken = "mock_jwt_token";
 * 
 * when(authService.authenticateAndGenerateToken(any())).thenReturn(mockJwtToken
 * );
 * 
 * ResponseEntity<?> response = authController.login(new Credential(username,
 * "password"));
 * 
 * assertEquals(HttpStatus.OK, response.getStatusCode());
 * assertEquals(mockJwtToken, ((Map<String, String>)
 * response.getBody()).get("token"));
 * }
 * 
 * @Test
 * void givenInvalidCredentials_whenLogin_thenReturnStatusUnauthorized() {
 * 
 * String username = "invalid_user";
 * 
 * when(authService.authenticateAndGenerateToken(any())).thenThrow(new
 * RuntimeException("Authentication failed"));
 * 
 * ResponseEntity<?> response = authController.login(new Credential(username,
 * "wrong_password"));
 * 
 * assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
 * }
 * 
 * @Test
 * void givenAuthenticatedUser_whenGetUserData_thenReturnStatusOkAndUserData() {
 * 
 * User user = new User("john_doe", "ADMIN");
 * 
 * when(authService.getCurrentUserData()).thenReturn(user);
 * 
 * ResponseEntity<?> response = authController.getUserData();
 * 
 * assertEquals(HttpStatus.OK, response.getStatusCode());
 * assertEquals(user, response.getBody());
 * }
 * 
 * @Test
 * void givenNoAuthenticatedUser_whenGetUserData_thenReturnStatusUnauthorized()
 * {
 * 
 * when(authService.getCurrentUserData()).thenThrow(new
 * RuntimeException("User not authenticated"));
 * 
 * ResponseEntity<?> response = authController.getUserData();
 * 
 * assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
 * }
 * }
 */