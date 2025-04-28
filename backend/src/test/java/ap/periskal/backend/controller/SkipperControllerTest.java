package ap.periskal.backend.controller;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ap.periskal.backend.dto.UserDTO;
import ap.periskal.backend.exception.GlobalExceptionHandler;
import ap.periskal.backend.exception.authentication.InvalidTokenException;
import ap.periskal.backend.exception.authentication.MissingTokenException;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.User;
import ap.periskal.backend.model.soap.Client;
import ap.periskal.backend.repository.TrainingRepository;
import ap.periskal.backend.repository.UserRepository;
import ap.periskal.backend.service.AuthService;
import ap.periskal.backend.service.ProgressService;
import jakarta.servlet.http.HttpServletRequest;

public class SkipperControllerTest {

        private MockMvc mockMvc;
        private AuthService authService;
        private UserRepository userRepository;
        private TrainingRepository trainingRepository;
        private ProgressService progressService;

        @BeforeEach
        public void setUp() {
                userRepository = mock(UserRepository.class);
                trainingRepository = mock(TrainingRepository.class);
                progressService = mock(ProgressService.class);
                authService = mock(AuthService.class);
                SkipperController skipperController = new SkipperController(authService, userRepository, trainingRepository, progressService);
                mockMvc = MockMvcBuilders.standaloneSetup(skipperController)
                                .setControllerAdvice(new GlobalExceptionHandler())
                                .build();
        }

        // region GET Tests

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

        @Test
        void givenValidUserWithSkippersAndTrainings_whenGetProgress_thenReturnsProgressDTOs() throws Exception {
                Client skipper = createClient("SKIP001", "captainjoe", "secret", "Joe", "Wave", "Poseidon", "SKIPPER", List.of("Nav"));

                UserDTO manager = new UserDTO("MANAGER1", "adminUser", "FLEET", List.of("Nav"), List.of(skipper));
                when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(manager);

                User skipperUser = new User();
                skipperUser.setUserId("SKIP001");
                skipperUser.setUsername("captainjoe");
                skipperUser.setProducts(List.of("Nav"));
                when(userRepository.findByUserId("SKIP001")).thenReturn(Optional.of(skipperUser));

                Training training = new Training();
                training.setId(999L);
                training.setNameEnglish("Safety Basics");
                training.setDescriptionEnglish("Basic safety onboard");
                training.setProduct("Nav");
                training.setBannerPath("base64string");
                training.setActive(true);
                when(trainingRepository.findByActiveTrue()).thenReturn(List.of(training));

                when(progressService.calculateTrainingProgress(999L, "SKIP001")).thenReturn(75);

                ResultActions result = mockMvc.perform(get("/skipper/progress"));

                result.andExpect(status().isOk())
                        .andExpect(jsonPath("$[0].userId").value("SKIP001"))
                        .andExpect(jsonPath("$[0].trainings[0].progressPercentage").value(75));
        }

        @Test
        void givenSkipperWithMultipleFields_whenGetProgress_thenReturnsAllDetails() throws Exception {
                Client skipper = createClient("1", "skipper1", "pass123", "John", "Doe", "Ship A", "SKIPPER", List.of("ProductA"));
                UserDTO userDTO = new UserDTO("manager1", "manager", "FLEET_MANAGER", List.of("ProductX"), List.of(skipper));
                User user = new User();
                user.setUserId("1");
                user.setUsername("skipper1");
                user.setProducts(List.of("ProductA"));

                Training training = new Training();
                training.setId(999L);
                training.setNameEnglish("Safety Training");
                training.setDescriptionEnglish("Stay safe!");
                training.setProduct("ProductA");
                training.setBannerPath("path/to/banner");
                training.setActive(true);

                when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(userDTO);
                when(userRepository.findByUserId("1")).thenReturn(Optional.of(user));
                when(trainingRepository.findByActiveTrue()).thenReturn(List.of(training));
                when(progressService.calculateTrainingProgress(999L, "1")).thenReturn(80);

                ResultActions result = mockMvc.perform(get("/skipper/progress"));

                result.andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value("1"))
                .andExpect(jsonPath("$[0].username").value("skipper1"))
                .andExpect(jsonPath("$[0].firstname").value("John"))
                .andExpect(jsonPath("$[0].trainings[0].name").value("Safety Training"))
                .andExpect(jsonPath("$[0].trainings[0].progressPercentage").value(80));
        }

        @Test
        void givenManagerWithNoSkippers_whenGetProgress_thenReturnsEmptyList() throws Exception {
                UserDTO manager = new UserDTO("MANAGERX", "admin", "FLEET", List.of("ProductZ"), List.of());
                when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(manager);

                ResultActions result = mockMvc.perform(get("/skipper/progress"));

                result.andExpect(status().isOk())
                        .andExpect(jsonPath("$").isEmpty());
        }

        @Test
        void givenSkipperWithMultipleTrainings_whenGetProgress_thenReturnsAllTrainings() throws Exception {
                Client skipper = createClient("SKIPX", "multisailor", "123", "Alice", "Waves", "Bluebird", "SKIPPER", List.of("A"));

                UserDTO userDTO = new UserDTO("managerZ", "manz", "FLEET", List.of("A"), List.of(skipper));
                User user = new User();
                user.setUserId("SKIPX");
                user.setUsername("multisailor");
                user.setProducts(List.of("A"));

                Training training1 = new Training();
                training1.setId(999L);
                training1.setNameEnglish("Intro Nav");
                training1.setDescriptionEnglish("Intro Course");
                training1.setProduct("A");
                training1.setBannerPath("img1");
                training1.setActive(true);

                Training training2 = new Training();
                training2.setId(9999L);
                training2.setNameEnglish("Advanced Nav");
                training2.setDescriptionEnglish("Advanced Course");
                training2.setProduct("A");
                training2.setBannerPath("img2");
                training2.setActive(true);

                when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(userDTO);
                when(userRepository.findByUserId("SKIPX")).thenReturn(Optional.of(user));
                when(trainingRepository.findByActiveTrue()).thenReturn(List.of(training1, training2));
                when(progressService.calculateTrainingProgress(999L, "SKIPX")).thenReturn(30);
                when(progressService.calculateTrainingProgress(9999L, "SKIPX")).thenReturn(70);

                ResultActions result = mockMvc.perform(get("/skipper/progress"));

                result.andExpect(status().isOk())
                        .andExpect(jsonPath("$[0].trainings.length()").value(2))
                        .andExpect(jsonPath("$[0].trainings[0].progressPercentage").value(30))
                        .andExpect(jsonPath("$[0].trainings[1].progressPercentage").value(70));
        }

        @Test
        void givenSkipperWithNoUserInDB_whenGetProgress_thenReturnsEmptyTrainingList() throws Exception {
                Client skipper = createClient("42", "ghostskip", "nopass", "Ghost", "Rider", "Phantom", "SKIPPER", List.of("GhostProduct"));
                UserDTO userDTO = new UserDTO("managerX", "ghostmgr", "FLEET", List.of("GhostProduct"), List.of(skipper));

                when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(userDTO);
                when(userRepository.findByUserId("42")).thenReturn(Optional.empty());

                ResultActions result = mockMvc.perform(get("/skipper/progress"));

                result.andExpect(status().isOk())
                        .andExpect(jsonPath("$[0].userId").value("42"))
                        .andExpect(jsonPath("$[0].trainings").isEmpty());
        }

        @Test
        void givenMissingToken_whenGetProgress_thenReturnsUnauthorized() throws Exception {
                when(authService.getUserFromRequest(any(HttpServletRequest.class)))
                        .thenThrow(new MissingTokenException("No token found"));

                ResultActions result = mockMvc.perform(get("/skipper/progress"));

                result.andExpect(status().isUnauthorized())
                        .andExpect(jsonPath("$.message").value("No token found"));
        }

        @Test
        void givenInvalidToken_whenGetProgress_thenReturnsUnauthorized() throws Exception {
                when(authService.getUserFromRequest(any(HttpServletRequest.class)))
                        .thenThrow(new InvalidTokenException("Invalid token"));

                ResultActions result = mockMvc.perform(get("/skipper/progress"));

                result.andExpect(status().isUnauthorized())
                        .andExpect(jsonPath("$.message").value("Invalid token"));
        }

        @Test
        void givenFleetmanagerWithSkippers_whenGetFleetProducts_thenReturnsDistinctProducts() throws Exception {
            Client skipper1 = createClient("1", "skipper1", "pass123", "John", "Doe", "Ship A", "SKIPPER",
                            List.of("ProductA", "ProductB"));
            Client skipper2 = createClient("2", "skipper2", "pass456", "Jane", "Smith", "Ship B", "SKIPPER",
                            List.of("ProductB", "ProductC"));
        
            UserDTO fleetManager = new UserDTO("manager1", "fleetmanager", "Fleetmanager", List.of(), List.of(skipper1, skipper2));
        
            when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(fleetManager);
        
            ResultActions result = mockMvc.perform(get("/skipper/fleetproducts"));
        
            result.andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$", hasSize(3)))
                    .andExpect(jsonPath("$", containsInAnyOrder("ProductA", "ProductB", "ProductC")));
        }
        
        @Test
        void givenNonFleetmanager_whenGetFleetProducts_thenReturnsForbidden() throws Exception {
            UserDTO skipper = new UserDTO("skipper1", "normaluser", "Skipper", List.of("ProductX"), List.of());
        
            when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(skipper);
        
            ResultActions result = mockMvc.perform(get("/skipper/fleetproducts"));
        
            result.andExpect(status().isForbidden());
        }

        @Test
        void givenInvalidToken_whenGetFleetProducts_thenReturnsUnauthorized() throws Exception {
            when(authService.getUserFromRequest(any(HttpServletRequest.class)))
                    .thenThrow(new InvalidTokenException("Invalid token"));
        
            ResultActions result = mockMvc.perform(get("/skipper/fleetproducts"));
        
            result.andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Invalid token"));
        }

        @Test
        void givenFleetmanagerWithSkippersButNoProducts_whenGetFleetProducts_thenReturnsEmptyList() throws Exception {
            Client skipperWithNoProducts = createClient("1", "skipper1", "pass123", "John", "Doe", "Ship A", "SKIPPER", null);
        
            UserDTO userDTO = new UserDTO("manager1", "manager", "Fleetmanager", List.of("ProductX"), List.of(skipperWithNoProducts));
        
            when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(userDTO);
        
            ResultActions result = mockMvc.perform(get("/skipper/fleetproducts"));
        
            result.andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }
        
        @Test
        void givenFleetmanagerWithNoSkippers_whenGetFleetProducts_thenReturnsEmptyList() throws Exception {
            UserDTO fleetManager = new UserDTO("manager1", "fleetmanager", "Fleetmanager", List.of(), List.of()); // no clients
        
            when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(fleetManager);
        
            ResultActions result = mockMvc.perform(get("/skipper/fleetproducts"));
        
            result.andExpect(status().isOk())
                  .andExpect(jsonPath("$.length()").value(0));
        }

        // endregion
}
