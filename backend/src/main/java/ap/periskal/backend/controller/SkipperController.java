package ap.periskal.backend.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ap.periskal.backend.dto.AssignTrainingRequestDTO;
import ap.periskal.backend.dto.SkipperDTO;
import ap.periskal.backend.dto.TrainingBannerDTO;
import ap.periskal.backend.dto.UserDTO;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.TrainingAssignment;
import ap.periskal.backend.model.User;
import ap.periskal.backend.model.soap.Client;
import ap.periskal.backend.repository.TrainingRepository;
import ap.periskal.backend.repository.UserRepository;
import ap.periskal.backend.service.AuthService;
import ap.periskal.backend.service.ProgressService;
import ap.periskal.backend.service.SkipperService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@Slf4j
@RestController
@RequestMapping("/fleet")
public class SkipperController {

    private final AuthService authService;
    private final SkipperService skipperService;

    public SkipperController(AuthService authService, SkipperService skipperService) {
        this.authService = authService;
        this.skipperService = skipperService;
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
    public ResponseEntity<String> postMethodName(@RequestBody AssignTrainingRequestDTO request) {
        skipperService.AssignTraining(request);

        return ResponseEntity.ok("Trainings Assigned to " + request.getUserId());
    }

    @GetMapping("/assign/{id}")
    public ResponseEntity<List<TrainingAssignment>> getMethodName(@PathVariable String id) {
        return ResponseEntity.ok(skipperService.GetAllAssignmentsForUser(id));
    }

}
