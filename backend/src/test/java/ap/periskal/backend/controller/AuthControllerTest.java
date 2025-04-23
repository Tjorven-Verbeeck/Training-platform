package ap.periskal.backend.controller;

import java.util.Arrays;

import static org.hamcrest.Matchers.containsString;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import ap.periskal.backend.dto.UserDTO;
import ap.periskal.backend.exception.GlobalExceptionHandler;
import ap.periskal.backend.exception.authentication.AuthenticationException;
import ap.periskal.backend.exception.authentication.InvalidTokenException;
import ap.periskal.backend.exception.io.IOException;
import ap.periskal.backend.exception.notfound.NotFoundException;
import ap.periskal.backend.model.Credential;
import ap.periskal.backend.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;

public class AuthControllerTest {

        private AuthController authController;
        private AuthService authService;
        private MockMvc mockMvc;
        private final ObjectMapper objectMapper = new ObjectMapper();

        @BeforeEach
        public void setUp() {
                authService = mock(AuthService.class);
                authController = new AuthController(authService);

                mockMvc = MockMvcBuilders.standaloneSetup(authController)
                                .setControllerAdvice(new GlobalExceptionHandler())
                                .build();
        }

        @Test
        void givenValidCredentials_whenLogin_thenReturnStatusOkAndToken() throws Exception {
                String mockJwtToken = "mock_jwt_token";
                Credential credentials = new Credential("john_doe", "password");
                doAnswer(invocation -> {
                        HttpServletResponse response = invocation.getArgument(1);
                        response.setHeader("Set-Cookie", "token=" + mockJwtToken + "; Path=/; HttpOnly; Secure;");
                        return null;
                }).when(authService).authenticateAndSetCookie(any(Credential.class), any(HttpServletResponse.class));

                ResultActions resultActions = mockMvc.perform(post("/auth/login")
                                .contentType("application/json")
                                .content(objectMapper.writeValueAsString(credentials)));

                resultActions
                                .andExpect(status().isOk())
                                .andExpect(content().string("Login successful"))
                                .andExpect(header().string("Set-Cookie", containsString("token=" + mockJwtToken)))
                                .andExpect(header().string("Set-Cookie", containsString("HttpOnly")))
                                .andExpect(header().string("Set-Cookie", containsString("Secure")))
                                .andExpect(header().string("Set-Cookie", containsString("Path=/")));
        }

        @Test
        void givenInvalidCredentials_whenLogin_thenReturnStatusUnauthorized() throws Exception {
                Credential credentials = new Credential("invalid_user", "wrong_password");
                doThrow(new AuthenticationException("Invalid username or password"))
                                .when(authService)
                                .authenticateAndSetCookie(any(Credential.class), any(HttpServletResponse.class));

                ResultActions resultActions = mockMvc.perform(post("/auth/login")
                                .contentType("application/json")
                                .content(objectMapper.writeValueAsString(credentials)));

                resultActions
                                .andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.message").value("Invalid username or password"))
                                .andExpect(jsonPath("$.statusCode").value(HttpStatus.UNAUTHORIZED.value()));
        }

        @Test
        void givenValidDongleToken_whenDongleLogin_thenReturnStatusOkAndSetCookie() throws Exception {
                String mockJwtToken = "mock_jwt_token";
                String dongleToken = "valid_dongle_token";
                doAnswer(invocation -> {
                        HttpServletResponse response = invocation.getArgument(1);
                        response.setHeader("Set-Cookie", "token=" + mockJwtToken + "; Path=/; HttpOnly; Max-Age=3600");
                        return null;
                }).when(authService).authenticateWithDongleAndSetCookie(anyString(), any(HttpServletResponse.class));

                ResultActions resultActions = mockMvc.perform(post("/auth/dongle-login")
                                .contentType("text/plain")
                                .content(dongleToken));

                resultActions
                                .andExpect(status().isOk())
                                .andExpect(content().string("Login successful"))
                                .andExpect(header().string("Set-Cookie", containsString("token=" + mockJwtToken)))
                                .andExpect(header().string("Set-Cookie", containsString("HttpOnly")))
                                .andExpect(header().string("Set-Cookie", containsString("Max-Age=3600")))
                                .andExpect(header().string("Set-Cookie", containsString("Path=/")));
        }

        @Test
        void givenInvalidDongleToken_whenDongleLogin_thenReturnStatusUnauthorized() throws Exception {
                String dongleToken = "invalid_dongle_token";
                doThrow(new InvalidTokenException("Invalid dongle token or authentication failed"))
                                .when(authService)
                                .authenticateWithDongleAndSetCookie(anyString(), any(HttpServletResponse.class));

                ResultActions resultActions = mockMvc.perform(post("/auth/dongle-login")
                                .contentType("text/plain")
                                .content(dongleToken));

                resultActions
                                .andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.message").value("Invalid dongle token or authentication failed"))
                                .andExpect(jsonPath("$.statusCode").value(HttpStatus.UNAUTHORIZED.value()));
        }

        @Test
        void givenUserNotFound_whenGetUserData_thenReturnStatusNotFound() throws Exception {
                when(authService.getUserFromRequest(any())).thenThrow(new NotFoundException("User not found"));

                ResultActions resultActions = mockMvc.perform(get("/auth/user"));

                resultActions
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.message").value("User not found"))
                                .andExpect(jsonPath("$.statusCode").value(HttpStatus.NOT_FOUND.value()));
        }

        @Test
        void givenAuthenticatedUser_whenGetUserData_thenReturnStatusOkAndUserData()
                        throws Exception {
                UserDTO user = new UserDTO("123", "john_doe", "ADMIN", Arrays.asList("AES",
                                "Pilot"), null);
                when(authService.getUserFromRequest(any())).thenReturn(user);

                ResultActions resultActions = mockMvc.perform(get("/auth/user"));

                resultActions
                                .andExpect(status().isOk())
                                .andExpect(content().json(objectMapper.writeValueAsString(user)));
        }

        @Test
        void givenNoAuthenticatedUser_whenGetUserData_thenReturnStatusUnauthorized() throws Exception {
                when(authService.getUserFromRequest(any()))
                                .thenThrow(new AuthenticationException("User not authenticated"));

                ResultActions resultActions = mockMvc.perform(get("/auth/user"));

                resultActions
                                .andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.message").value("User not authenticated"))
                                .andExpect(jsonPath("$.statusCode").value(HttpStatus.UNAUTHORIZED.value()));
        }

        @Test
        void givenIOExceptionOccurs_whenLogin_thenReturnInternalServerError() throws Exception {
                Credential credentials = new Credential("user", "password");
                doThrow(new IOException("Database connection failed"))
                                .when(authService)
                                .authenticateAndSetCookie(any(Credential.class), any(HttpServletResponse.class));

                ResultActions resultActions = mockMvc.perform(post("/auth/login")
                                .contentType("application/json")
                                .content(objectMapper.writeValueAsString(credentials)));

                resultActions
                                .andExpect(status().isInternalServerError())
                                .andExpect(jsonPath("$.message")
                                                .value("An internal server error occurred: Database connection failed"))
                                .andExpect(jsonPath("$.statusCode").value(HttpStatus.INTERNAL_SERVER_ERROR.value()));
        }

        @Test
        void whenLogout_thenReturnStatusOk() throws Exception {
                doAnswer(invocation -> {
                        HttpServletResponse response = invocation.getArgument(0);
                        response.setHeader("Set-Cookie", "token=; Path=/; HttpOnly; Secure; Max-Age=0;");
                        return null;
                }).when(authService).clearJwtCookie(any(HttpServletResponse.class));

                ResultActions resultActions = mockMvc.perform(post("/auth/logout"));

                resultActions
                                .andExpect(status().isOk())
                                .andExpect(content().string("Logged out successfully"))
                                .andExpect(header().string("Set-Cookie", containsString("token=;")))
                                .andExpect(header().string("Set-Cookie", containsString("HttpOnly")))
                                .andExpect(header().string("Set-Cookie", containsString("Secure")))
                                .andExpect(header().string("Set-Cookie", containsString("Max-Age=0")))
                                .andReturn();
        }
}