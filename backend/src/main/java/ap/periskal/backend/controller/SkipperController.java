package ap.periskal.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ap.periskal.backend.dto.AssignSkipperRequestDTO;
import ap.periskal.backend.dto.AssignTrainingRequestDTO;
import ap.periskal.backend.dto.ExamResultDetailsDTO;
import ap.periskal.backend.dto.SkipperDTO;
import ap.periskal.backend.dto.UserDTO;
import ap.periskal.backend.model.TrainingAssignment;
import ap.periskal.backend.model.soap.Client;
import ap.periskal.backend.service.AuthService;
import ap.periskal.backend.service.ExamService;
import ap.periskal.backend.service.SkipperService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Slf4j
@RestController
@RequestMapping("/fleet")
public class SkipperController {

    private final AuthService authService;
    private final SkipperService skipperService;
    private final ExamService examService;

    public SkipperController(AuthService authService, SkipperService skipperService, ExamService examService) {
        this.authService = authService;
        this.skipperService = skipperService;
        this.examService = examService;
    }

    @GetMapping("/skippers")
    public ResponseEntity<List<Client>> getSkippers(HttpServletRequest request) {

        UserDTO userDTO = authService.getUserFromRequest(request);

        return ResponseEntity.ok(userDTO.getSkippers());
    }

    @GetMapping("/products")
    public ResponseEntity<List<String>> getFleetProducts(HttpServletRequest request) {
        UserDTO userDTO = authService.getUserFromRequest(request);

        if (!"Fleetmanager".equalsIgnoreCase(userDTO.getRole())) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(skipperService.getDistinctProducts(userDTO.getSkippers()));
    }

    @GetMapping("/progress")
    public ResponseEntity<List<SkipperDTO>> getSkippersWithTrainingProgress(HttpServletRequest request) {
        UserDTO dto = authService.getUserFromRequest(request);

        return ResponseEntity.ok(skipperService.getSkippersWithProgress(dto.getSkippers()));
    }

    @PostMapping("/assign")
    public ResponseEntity<String> assignWithTrainingIds(@RequestBody AssignTrainingRequestDTO request) {
        skipperService.AssignTrainingWithTrainingIds(request);

        return ResponseEntity.ok("Trainings assigned to " + request.getUserId());
    }

    @PostMapping("/bulkassign")
    public ResponseEntity<String> assignWithSkipperIds(@RequestBody AssignSkipperRequestDTO request) {
        skipperService.AssignTrainingWithSkipperIds(request);

        return ResponseEntity.ok("Training assigned to users: " + request.getUserIds());
    }

    @GetMapping("/assign/{id}")
    public ResponseEntity<List<TrainingAssignment>> getTrainingsAssigndedToSkipper(@PathVariable String id) {
        return ResponseEntity.ok(skipperService.GetAllAssignmentsForUser(id));
    }

    @GetMapping("/bulkassign/{id}")
    public ResponseEntity<List<TrainingAssignment>> getSkippersAssignedToTraining(@PathVariable Long id) {
        return ResponseEntity.ok(skipperService.GetAllUsersForTraining(id));
    }

    @GetMapping("/skipper/{userId}/results")
    public List<ExamResultDetailsDTO> getResultsForSkipper(@PathVariable String userId) {
        return examService.getResultsForUser(userId);
    }

}
