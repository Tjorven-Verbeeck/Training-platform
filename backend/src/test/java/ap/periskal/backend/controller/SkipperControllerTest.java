package ap.periskal.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ap.periskal.backend.dto.AssignSkipperRequestDTO;
import ap.periskal.backend.dto.AssignTrainingRequestDTO;
import ap.periskal.backend.dto.ExamResultDetailsDTO;
import ap.periskal.backend.dto.SkipperDTO;
import ap.periskal.backend.dto.TrainingBannerDTO;
import ap.periskal.backend.dto.UserDTO;
import ap.periskal.backend.exception.GlobalExceptionHandler;
import ap.periskal.backend.exception.authentication.InvalidTokenException;
import ap.periskal.backend.exception.authentication.MissingTokenException;
import ap.periskal.backend.model.TrainingAssignment;
import ap.periskal.backend.model.soap.Client;
import ap.periskal.backend.service.AuthService;
import ap.periskal.backend.service.ExamService;
import ap.periskal.backend.service.SkipperService;
import jakarta.servlet.http.HttpServletRequest;

class SkipperControllerTest {

        private MockMvc mockMvc;
        private AuthService authService;
        private SkipperService skipperService;
        private ExamService examService;

        @BeforeEach
        void setUp() {
                authService = mock(AuthService.class);
                skipperService = mock(SkipperService.class);
                examService = mock(ExamService.class);

                SkipperController skipperController = new SkipperController(authService, skipperService, examService);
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
                UserDTO userDTO = new UserDTO("testClient", "username", "ADMIN", List.of("ProductX"), skippers, null);

                when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(userDTO);

                ResultActions result = mockMvc.perform(get("/fleet/skippers"));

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

                ResultActions result = mockMvc.perform(get("/fleet/skippers"));

                result.andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.message").value("No token found"));

                verify(authService).getUserFromRequest(any(HttpServletRequest.class));
        }

        @Test
        void givenInvalidToken_whenGetSkippers_thenReturnsUnauthorized() throws Exception {
                when(authService.getUserFromRequest(any(HttpServletRequest.class)))
                                .thenThrow(new InvalidTokenException("Invalid token"));

                ResultActions result = mockMvc.perform(get("/fleet/skippers"));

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
        void givenSkipperWithMultipleFields_whenGetProgress_thenReturnsAllDetails() throws Exception {
                Client skipper = createClient("1", "skipper1", "pass123", "John", "Doe", "Ship A", "SKIPPER",
                                List.of("ProductA"));
                UserDTO userDTO = new UserDTO("manager1", "manager", "FLEET_MANAGER", List.of("ProductX"),
                                List.of(skipper), null);

                TrainingBannerDTO trainingDTO = TrainingBannerDTO.builder()
                                .id(999L)
                                .name("Safety Training")
                                .description("Stay safe!")
                                .product("ProductA")
                                .bannerBase64("path/to/banner")
                                .active(true)
                                .progressPercentage(80)
                                .build();

                SkipperDTO skipperDTO = SkipperDTO.builder()
                                .userId("1")
                                .username("skipper1")
                                .firstname("John")
                                .lastname("Doe")
                                .shipname("Ship A")
                                .products(List.of("ProductA"))
                                .role("SKIPPER")
                                .trainings(List.of(trainingDTO))
                                .build();

                when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(userDTO);
                when(skipperService.getSkippersWithProgress(anyList())).thenReturn(List.of(skipperDTO));

                SkipperController skipperController = new SkipperController(authService, skipperService, null);
                mockMvc = MockMvcBuilders.standaloneSetup(skipperController)
                                .setControllerAdvice(new GlobalExceptionHandler())
                                .build();

                ResultActions result = mockMvc.perform(get("/fleet/progress"));

                result.andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].userId").value("1"))
                                .andExpect(jsonPath("$[0].username").value("skipper1"))
                                .andExpect(jsonPath("$[0].firstname").value("John"))
                                .andExpect(jsonPath("$[0].trainings[0].name").value("Safety Training"))
                                .andExpect(jsonPath("$[0].trainings[0].progressPercentage").value(80));
        }

        @Test
        void givenManagerWithNoSkippers_whenGetProgress_thenReturnsEmptyList() throws Exception {
                UserDTO manager = new UserDTO("MANAGERX", "admin", "FLEET", List.of("ProductZ"), List.of(), null);
                when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(manager);

                ResultActions result = mockMvc.perform(get("/fleet/progress"));

                result.andExpect(status().isOk())
                                .andExpect(jsonPath("$").isEmpty());
        }

        @Test
        void givenSkipperWithMultipleTrainings_whenGetProgress_thenReturnsAllTrainings() throws Exception {
                Client skipper = createClient("SKIPX", "multisailor", "123", "Alice", "Waves", "Bluebird", "SKIPPER",
                                List.of("A"));
                UserDTO userDTO = new UserDTO("managerZ", "manz", "FLEET", List.of("A"), List.of(skipper), null);
                when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(userDTO);
                SkipperService skipperService = mock(SkipperService.class);
                List<TrainingBannerDTO> trainingDTOs = List.of(
                                TrainingBannerDTO.builder()
                                                .id(999L)
                                                .name("Intro Nav")
                                                .description("Intro Course")
                                                .product("A")
                                                .bannerBase64("data:image/jpeg;base64,/9j/4AAQSkZJRgABAQEAYABgAAD...")
                                                .active(true)
                                                .progressPercentage(30)
                                                .build(),
                                TrainingBannerDTO.builder()
                                                .id(9999L)
                                                .name("Advanced Nav")
                                                .description("Advanced Course")
                                                .product("A")
                                                .bannerBase64("data:image/jpeg;base64,/9j/4AAQSkZJRgABAQEAYABgAAD...")
                                                .active(true)
                                                .progressPercentage(70)
                                                .build());
                SkipperDTO skipperDTO = SkipperDTO.builder()
                                .userId("SKIPX")
                                .username("multisailor")
                                .firstname("Alice")
                                .lastname("Waves")
                                .shipname("Bluebird")
                                .products(List.of("A"))
                                .role("SKIPPER")
                                .trainings(trainingDTOs)
                                .build();
                when(skipperService.getSkippersWithProgress(anyList())).thenReturn(List.of(skipperDTO));
                SkipperController skipperController = new SkipperController(authService, skipperService, null);
                mockMvc = MockMvcBuilders.standaloneSetup(skipperController)
                                .setControllerAdvice(new GlobalExceptionHandler())
                                .build();

                ResultActions result = mockMvc.perform(get("/fleet/progress"));

                result.andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].trainings.length()").value(2))
                                .andExpect(jsonPath("$[0].trainings[0].progressPercentage").value(30))
                                .andExpect(jsonPath("$[0].trainings[1].progressPercentage").value(70));
        }

        @Test
        void givenMissingToken_whenGetProgress_thenReturnsUnauthorized() throws Exception {
                when(authService.getUserFromRequest(any(HttpServletRequest.class)))
                                .thenThrow(new MissingTokenException("No token found"));

                ResultActions result = mockMvc.perform(get("/fleet/progress"));

                result.andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.message").value("No token found"));
        }

        @Test
        void givenInvalidToken_whenGetProgress_thenReturnsUnauthorized() throws Exception {
                when(authService.getUserFromRequest(any(HttpServletRequest.class)))
                                .thenThrow(new InvalidTokenException("Invalid token"));

                ResultActions result = mockMvc.perform(get("/fleet/progress"));

                result.andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.message").value("Invalid token"));
        }

        @Test
        void givenFleetmanagerWithSkippers_whenGetFleetProducts_thenReturnsDistinctProducts() throws Exception {
                Client skipper1 = createClient("1", "skipper1", "pass123", "John", "Doe", "Ship A", "SKIPPER",
                                List.of("ProductA", "ProductB"));
                Client skipper2 = createClient("2", "skipper2", "pass456", "Jane", "Smith", "Ship B", "SKIPPER",
                                List.of("ProductB", "ProductC"));

                UserDTO fleetManager = new UserDTO("manager1", "fleetmanager", "Fleetmanager", List.of(),
                                List.of(skipper1, skipper2), null);

                when(skipperService.getDistinctProducts(anyList()))
                                .thenReturn(List.of("ProductA", "ProductB", "ProductC"));
                when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(fleetManager);

                SkipperController skipperController = new SkipperController(authService, skipperService, null);

                mockMvc = MockMvcBuilders.standaloneSetup(skipperController)
                                .setControllerAdvice(new GlobalExceptionHandler())
                                .build();

                ResultActions result = mockMvc.perform(get("/fleet/products"));

                result.andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$", hasSize(3)))
                                .andExpect(jsonPath("$", containsInAnyOrder("ProductA", "ProductB", "ProductC")));
        }

        @Test
        void givenNonFleetmanager_whenGetFleetProducts_thenReturnsForbidden() throws Exception {
                UserDTO skipper = new UserDTO("skipper1", "normaluser", "Skipper", List.of("ProductX"), List.of(),
                                null);

                when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(skipper);

                ResultActions result = mockMvc.perform(get("/fleet/products"));

                result.andExpect(status().isForbidden());
        }

        @Test
        void givenInvalidToken_whenGetFleetProducts_thenReturnsUnauthorized() throws Exception {
                when(authService.getUserFromRequest(any(HttpServletRequest.class)))
                                .thenThrow(new InvalidTokenException("Invalid token"));

                ResultActions result = mockMvc.perform(get("/fleet/products"));

                result.andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.message").value("Invalid token"));
        }

        @Test
        void givenFleetmanagerWithSkippersButNoProducts_whenGetFleetProducts_thenReturnsEmptyList() throws Exception {
                Client skipperWithNoProducts = createClient("1", "skipper1", "pass123", "John", "Doe", "Ship A",
                                "SKIPPER", null);

                UserDTO userDTO = new UserDTO("manager1", "manager", "Fleetmanager", List.of("ProductX"),
                                List.of(skipperWithNoProducts), null);

                when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(userDTO);

                ResultActions result = mockMvc.perform(get("/fleet/products"));

                result.andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        void givenFleetmanagerWithNoSkippers_whenGetFleetProducts_thenReturnsEmptyList() throws Exception {
                UserDTO fleetManager = new UserDTO("manager1", "fleetmanager", "Fleetmanager", List.of(), List.of(),
                                null); // no
                                       // clients

                when(authService.getUserFromRequest(any(HttpServletRequest.class))).thenReturn(fleetManager);

                ResultActions result = mockMvc.perform(get("/fleet/products"));

                result.andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        void givenValidRequest_whenAssignTraining_thenReturnsSuccessMessage() throws Exception {
                AssignTrainingRequestDTO requestDTO = new AssignTrainingRequestDTO();
                requestDTO.setUserId("user123");
                requestDTO.setTrainingIds(List.of(1L, 2L));

                // No need to mock return for void method, just verify later

                mockMvc.perform(post("/fleet/assign")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                    "userId": "user123",
                                                    "trainingIds": [1, 2]
                                                }
                                                """))
                                .andExpect(status().isOk())
                                .andExpect(content().string("Trainings assigned to user123"));

                verify(skipperService).AssignTrainingWithTrainingIds(any(AssignTrainingRequestDTO.class));
        }

        @Test
        void givenUserId_whenGetAssignments_thenReturnsTrainingAssignments() throws Exception {
                TrainingAssignment assignment1 = new TrainingAssignment();
                assignment1.setSkipperId("user123");
                assignment1.setTrainingId(1L);

                TrainingAssignment assignment2 = new TrainingAssignment();
                assignment2.setSkipperId("user123");
                assignment2.setTrainingId(2L);

                when(skipperService.GetAllAssignmentsForUser("user123")).thenReturn(List.of(assignment1, assignment2));

                mockMvc.perform(get("/fleet/assign/user123"))
                                .andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$[0].skipperId").value("user123"))
                                .andExpect(jsonPath("$[0].trainingId").value(1))
                                .andExpect(jsonPath("$[1].trainingId").value(2));

                verify(skipperService).GetAllAssignmentsForUser("user123");
        }

        @Test
        void givenValidRequest_whenAssignTrainings_thenReturnsSuccessMessage() throws Exception {
                AssignSkipperRequestDTO requestDTO = new AssignSkipperRequestDTO();
                requestDTO.setTrainingId(2L);
                requestDTO.setUserIds(List.of("1L", "2L"));

                // No need to mock return for void method, just verify later

                mockMvc.perform(post("/fleet/bulkassign")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                    "trainingId": 2,
                                                    "userIds": ["1L", "2L"]
                                                }
                                                """))
                                .andExpect(status().isOk())
                                .andExpect(content().string("Training assigned to users: [1L, 2L]"));

                verify(skipperService).AssignTrainingWithSkipperIds(any(AssignSkipperRequestDTO.class));
        }

        @Test
        void givenTrainingId_whenGetUsers_thenReturnsTrainingAssignments() throws Exception {
                TrainingAssignment assignment1 = new TrainingAssignment();
                assignment1.setSkipperId("user123");
                assignment1.setTrainingId(1L);

                TrainingAssignment assignment2 = new TrainingAssignment();
                assignment2.setSkipperId("user123456789");
                assignment2.setTrainingId(1L);

                when(skipperService.GetAllUsersForTraining(1L)).thenReturn(List.of(assignment1,
                                assignment2));

                mockMvc.perform(get("/fleet/bulkassign/1"))
                                .andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$[0].trainingId").value(1L))
                                .andExpect(jsonPath("$[0].skipperId").value("user123"))
                                .andExpect(jsonPath("$[1].skipperId").value("user123456789"));

                verify(skipperService).GetAllUsersForTraining(1L);
        }

        @Test
        void givenValidUserId_whenGetResultsForSkipper_thenReturnsExamResults() throws Exception {
                String userId = "user123";
                ExamResultDetailsDTO result1 = ExamResultDetailsDTO.builder()
                                .examId(1L)
                                .trainingNameEnglish("Safety Exam")
                                .score(85)
                                .passed(true)
                                .build();
                ExamResultDetailsDTO result2 = ExamResultDetailsDTO.builder()
                                .examId(2L)
                                .trainingNameEnglish("Navigation Exam")
                                .score(72)
                                .passed(false)
                                .build();

                when(examService.getResultsForUser(userId)).thenReturn(List.of(result1, result2));

                mockMvc.perform(get("/fleet/skipper/{userId}/results", userId))
                                .andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$[0].examId").value(1))
                                .andExpect(jsonPath("$[0].trainingNameEnglish").value("Safety Exam"))
                                .andExpect(jsonPath("$[0].passed").value(true))
                                .andExpect(jsonPath("$[1].examId").value(2))
                                .andExpect(jsonPath("$[1].passed").value(false));

                verify(examService).getResultsForUser(userId);
        }

        // endregion
}
