package ap.periskal.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ap.periskal.backend.dto.AssignSkipperRequestDTO;
import ap.periskal.backend.dto.AssignTrainingRequestDTO;
import ap.periskal.backend.dto.SkipperDTO;
import ap.periskal.backend.dto.TrainingBannerDTO;
import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
import ap.periskal.backend.exception.notfound.UserNotFoundException;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.TrainingAssignment;
import ap.periskal.backend.model.User;
import ap.periskal.backend.model.soap.Client;
import ap.periskal.backend.repository.TrainingAssignmentRepository;
import ap.periskal.backend.repository.TrainingRepository;
import ap.periskal.backend.repository.UserRepository;

class SkipperServiceTest {

    private UserRepository userRepository;
    private TrainingRepository trainingRepository;
    private ProgressService progressService;
    private SkipperService skipperService;
    private TrainingAssignmentRepository trainingAssignmentRepository;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        trainingRepository = mock(TrainingRepository.class);
        progressService = mock(ProgressService.class);
        trainingAssignmentRepository = mock(TrainingAssignmentRepository.class);
        skipperService = new SkipperService(userRepository, trainingRepository,
                progressService, trainingAssignmentRepository);
    }

    // Test for getDistinctProducts
    @Test
    void getDistinctProducts_returnsUniqueProductsFromAllSkippers() {
        Client skipper1 = new Client();
        skipper1.setId("1");
        skipper1.setUsername("s1");
        skipper1.setPassword("p1");
        skipper1.setFirstname("A");
        skipper1.setLastname("B");
        skipper1.setShipname("Ship1");
        skipper1.setRole("SKIPPER");
        skipper1.setProducts(List.of("A", "B"));

        Client skipper2 = new Client();
        skipper2.setId("2");
        skipper2.setUsername("s2");
        skipper2.setPassword("p2");
        skipper2.setFirstname("C");
        skipper2.setLastname("D");
        skipper2.setShipname("Ship2");
        skipper2.setRole("Skipper");
        skipper2.setProducts(List.of("B", "C"));

        List<String> result = skipperService.getDistinctProducts(List.of(skipper1, skipper2));

        assertEquals(3, result.size());
        assertTrue(result.containsAll(List.of("A", "B", "C")));
    }

    // Test for getSkippersWithProgress with progress
    @Test
    void getSkippersWithProgress_returnsSkipperWithTrainingProgress() {
        Client skipper = new Client();
        skipper.setId("1");
        skipper.setUsername("s1");
        skipper.setPassword("p1");
        skipper.setFirstname("A");
        skipper.setLastname("B");
        skipper.setShipname("Ship1");
        skipper.setRole("Skipper");
        skipper.setProducts(List.of("X"));

        User user = new User();
        user.setUserId("1");
        user.setUsername("s1");
        user.setProducts(List.of("X"));

        Training training = new Training();
        training.setId(100L);
        training.setNameEnglish("Nav Basics");
        training.setDescriptionEnglish("Intro to Nav");
        training.setProduct("X");
        training.setActive(true);
        training.setBannerImage(null); // No banner image for simplicity

        when(userRepository.findByUserId("1")).thenReturn(Optional.of(user));
        when(trainingRepository.findByActiveTrue()).thenReturn(List.of(training));
        when(progressService.calculateTrainingProgress(100L, "1")).thenReturn(50);

        List<SkipperDTO> result = skipperService.getSkippersWithProgress(List.of(skipper));

        assertEquals(1, result.size());
        SkipperDTO dto = result.get(0);
        assertEquals("1", dto.getUserId());
        assertEquals("s1", dto.getUsername());
        assertEquals(1, dto.getTrainings().size());

        TrainingBannerDTO t = dto.getTrainings().get(0);
        assertEquals(50, t.getProgressPercentage());
        assertEquals("Nav Basics", t.getName());
        assertEquals(null, t.getBannerBase64()); // No banner image
    }

    // Test for getSkippersWithProgress when user not in DB
    @Test
    void getSkippersWithProgress_skipsTrainingIfNoUserInDB() {
        Client skipper = new Client();
        skipper.setId("999");
        skipper.setUsername("ghost");
        skipper.setPassword("pass");
        skipper.setFirstname("G");
        skipper.setLastname("H");
        skipper.setShipname("ShipX");
        skipper.setRole("SKIPPER");
        skipper.setProducts(List.of("Z"));

        when(userRepository.findByUserId("999")).thenReturn(Optional.empty());
        when(trainingRepository.findByActiveTrue()).thenReturn(Collections.emptyList());

        List<SkipperDTO> result = skipperService.getSkippersWithProgress(List.of(skipper));

        assertEquals(1, result.size());
        assertEquals("999", result.get(0).getUserId());
        assertTrue(result.get(0).getTrainings().isEmpty());
    }

    // Test for getDistinctProducts with empty list
    @Test
    void getDistinctProducts_emptySkippersList_returnsEmptyList() {
        List<String> result = skipperService.getDistinctProducts(Collections.emptyList());
        assertTrue(result.isEmpty());
    }

    // Test for getSkippersWithProgress with empty list
    @Test
    void getSkippersWithProgress_emptySkippersList_returnsEmptyList() {
        List<SkipperDTO> result = skipperService.getSkippersWithProgress(Collections.emptyList());
        assertTrue(result.isEmpty());
    }

    // Test for AssignTrainingWithTrainingIds with null userId
    @Test
    void assignTraining_throwsException_whenUserIdIsEmpty() {
        AssignTrainingRequestDTO dto = new AssignTrainingRequestDTO();
        dto.setUserId(null);
        dto.setTrainingIds(List.of(1L, 2L));

        assertThrows(UserNotFoundException.class, () -> {
            skipperService.AssignTrainingWithTrainingIds(dto);
        });

        // Test with empty string as well, since service checks for both null and empty
        dto.setUserId("");
        assertThrows(UserNotFoundException.class, () -> {
            skipperService.AssignTrainingWithTrainingIds(dto);
        });
    }

    // Test for AssignTrainingWithTrainingIds success case
    @Test
    void assignTraining_savesAllAssignments_withDefaultAttemptsRemaining() {
        AssignTrainingRequestDTO dto = new AssignTrainingRequestDTO();
        dto.setUserId("123");
        dto.setTrainingIds(List.of(10L, 20L));

        ArgumentCaptor<TrainingAssignment> assignmentCaptor = ArgumentCaptor.forClass(TrainingAssignment.class);

        skipperService.AssignTrainingWithTrainingIds(dto);

        verify(trainingAssignmentRepository, times(2)).save(assignmentCaptor.capture());

        List<TrainingAssignment> capturedAssignments = assignmentCaptor.getAllValues();
        assertEquals(2, capturedAssignments.size());

        // Verify the first assignment
        TrainingAssignment assignment1 = capturedAssignments.get(0);
        assertEquals("123", assignment1.getSkipperId());
        assertEquals(10L, assignment1.getTrainingId());
        assertEquals(2, assignment1.getAttemptsRemaining()); // Default value
        assertTrue(assignment1.getDate() != null);

        // Verify the second assignment
        TrainingAssignment assignment2 = capturedAssignments.get(1);
        assertEquals("123", assignment2.getSkipperId());
        assertEquals(20L, assignment2.getTrainingId());
        assertEquals(2, assignment2.getAttemptsRemaining()); // Default value
        assertTrue(assignment2.getDate() != null);
    }

    // Test for AssignTrainingWithSkipperIds with null trainingId
    @Test
    void assignTraining_throwsException_whenTrainingIdIsEmpty() {
        AssignSkipperRequestDTO dto = new AssignSkipperRequestDTO();
        dto.setTrainingId(null);
        dto.setUserIds(List.of("1", "2"));

        assertThrows(TrainingNotFoundException.class, () -> {
            skipperService.AssignTrainingWithSkipperIds(dto);
        });
    }

    // Test for AssignTrainingWithSkipperIds success case
    @Test
    void assignSkipper_savesAllAssignments_withDefaultAttemptsRemaining() {
        AssignSkipperRequestDTO dto = new AssignSkipperRequestDTO();
        dto.setTrainingId(1L);
        dto.setUserIds(List.of("user123", "user456"));

        ArgumentCaptor<TrainingAssignment> assignmentCaptor = ArgumentCaptor.forClass(TrainingAssignment.class);

        skipperService.AssignTrainingWithSkipperIds(dto);

        verify(trainingAssignmentRepository, times(2)).save(assignmentCaptor.capture());

        List<TrainingAssignment> capturedAssignments = assignmentCaptor.getAllValues();
        assertEquals(2, capturedAssignments.size());

        // Verify the first assignment
        TrainingAssignment assignment1 = capturedAssignments.get(0);
        assertEquals("user123", assignment1.getSkipperId());
        assertEquals(1L, assignment1.getTrainingId());
        assertEquals(2, assignment1.getAttemptsRemaining()); // Default value
        assertTrue(assignment1.getDate() != null);

        // Verify the second assignment
        TrainingAssignment assignment2 = capturedAssignments.get(1);
        assertEquals("user456", assignment2.getSkipperId());
        assertEquals(1L, assignment2.getTrainingId());
        assertEquals(2, assignment2.getAttemptsRemaining()); // Default value
        assertTrue(assignment2.getDate() != null);
    }

    // Test for GetAllAssignmentsForUser
    @Test
    void getAllAssignmentsForUser_returnsAssignmentsFromRepo_withAttemptsRemaining() {
        String userId = "123";
        List<TrainingAssignment> mockAssignments = List.of(
                new TrainingAssignment(1L, 10L, userId, 2, LocalDateTime.now()),
                new TrainingAssignment(2L, 20L, userId, 1, LocalDateTime.now()));

        when(trainingAssignmentRepository.findBySkipperId(userId)).thenReturn(mockAssignments);

        List<TrainingAssignment> result = skipperService.GetAllAssignmentsForUser(userId);

        assertEquals(2, result.size());
        assertEquals(10L, result.get(0).getTrainingId());
        assertEquals(2, result.get(0).getAttemptsRemaining());
        assertEquals(20L, result.get(1).getTrainingId());
        assertEquals(1, result.get(1).getAttemptsRemaining());
        verify(trainingAssignmentRepository).findBySkipperId(userId);
    }

    // Test for GetAllUsersForTraining
    @Test
    void getAllUsersForTraining_returnsAssignmentsFromRepo_withAttemptsRemaining() {
        Long trainingId = 10L;
        List<TrainingAssignment> mockAssignments = List.of(
                new TrainingAssignment(1L, trainingId, "user1", 2, LocalDateTime.now()),
                new TrainingAssignment(2L, trainingId, "user2", 0, LocalDateTime.now()));

        when(trainingAssignmentRepository.findByTrainingId(trainingId)).thenReturn(mockAssignments);

        List<TrainingAssignment> result = skipperService.GetAllUsersForTraining(trainingId);

        assertEquals(2, result.size());
        assertEquals("user1", result.get(0).getSkipperId());
        assertEquals(2, result.get(0).getAttemptsRemaining());
        assertEquals("user2", result.get(1).getSkipperId());
        assertEquals(0, result.get(1).getAttemptsRemaining());
        verify(trainingAssignmentRepository).findByTrainingId(trainingId);
    }
}