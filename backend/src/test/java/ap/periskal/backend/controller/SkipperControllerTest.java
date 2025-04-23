package ap.periskal.backend.controller;

import ap.periskal.backend.dto.UserDTO;
import ap.periskal.backend.exception.GlobalExceptionHandler;
import ap.periskal.backend.exception.authentication.InvalidTokenException;
import ap.periskal.backend.exception.authentication.MissingTokenException;
import ap.periskal.backend.model.soap.Client;
import ap.periskal.backend.service.AuthService;
import ap.periskal.backend.service.ProgressService;
import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import ap.periskal.backend.repository.ProgressRepository;
import ap.periskal.backend.repository.TrainingRepository;
import ap.periskal.backend.repository.UserRepository;

public class SkipperControllerTest {

        private MockMvc mockMvc;
        private AuthService authService;
        private UserRepository userRepository;
        private TrainingRepository trainingRepository;
        private ProgressService progressService;

        @BeforeEach
        public void setUp() {
                authService = mock(AuthService.class);
                SkipperController skipperController = new SkipperController(authService, userRepository, trainingRepository, progressService);
                mockMvc = MockMvcBuilders.standaloneSetup(skipperController)
                                .setControllerAdvice(new GlobalExceptionHandler())
                                .build();
        }

        @Test
        void givenValidUser_whenGetSkippers_thenReturnsSkippers() throws Exception {
                Client skipper1 = createClient("1", "skipper1", "pass123", "John", "Doe", "Ship A", "SKIPPER",
                                List.of("ProductA", "ProductB"));
                Client skipper2 = createClient("2", "skipper2", "pass456", "Jane", "Smith", "Ship B", "SKIPPER",
                                List.of("ProductC"));

                List<Client> skippers = List.of(skipper1, skipper2);
                UserDTO userDTO = new UserDTO("testClient", "username", "ADMIN", List.of("ProductX"), skippers);

                when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(userDTO);

                ResultActions result = mockMvc.perform(get("/skipper"));

                result.andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$[0].id").value("1"))
                                .andExpect(jsonPath("$[0].username").value("skipper1"))
                                .andExpect(jsonPath("$[0].firstname").value("John"))
                                .andExpect(jsonPath("$[1].id").value("2"))
                                .andExpect(jsonPath("$[1].username").value("skipper2"))
                                .andExpect(jsonPath("$[1].firstname").value("Jane"));

                verify(authService).getUserFromRequest(any(HttpServletRequest.class));
        }

        @Test
        void givenMissingToken_whenGetSkippers_thenReturnsUnauthorized() throws Exception {
                when(authService.getUserFromRequest(any(HttpServletRequest.class)))
                                .thenThrow(new MissingTokenException("No token found"));

                ResultActions result = mockMvc.perform(get("/skipper"));

                result.andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.message").value("No token found"));

                verify(authService).getUserFromRequest(any(HttpServletRequest.class));
        }

        @Test
        void givenInvalidToken_whenGetSkippers_thenReturnsUnauthorized() throws Exception {
                when(authService.getUserFromRequest(any(HttpServletRequest.class)))
                                .thenThrow(new InvalidTokenException("Invalid token"));

                ResultActions result = mockMvc.perform(get("/skipper"));

                result.andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.message").value("Invalid token"));

                verify(authService).getUserFromRequest(any(HttpServletRequest.class));
        }

        private Client createClient(String id, String username, String password, String firstname,
                        String lastname, String shipname, String role, List<String> products) {
                Client client = new Client();
                client.setId(id);
                client.setUsername(username);
                client.setPassword(password);
                client.setFirstname(firstname);
                client.setLastname(lastname);
                client.setShipname(shipname);
                client.setRole(role);
                client.setProducts(products);
                return client;
        }

}
