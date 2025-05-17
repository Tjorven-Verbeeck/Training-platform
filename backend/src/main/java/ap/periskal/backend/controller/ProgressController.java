package ap.periskal.backend.controller;

import java.security.Principal;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ap.periskal.backend.dto.ProgressDTO;
import ap.periskal.backend.service.ProgressService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/progress")
public class ProgressController {

    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @PostMapping("/update")
    public ResponseEntity<Map<String, Object>> updateProgress(@RequestBody ProgressDTO dto, Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Unauthorized", "statusCode", 401));
        }
        
        String userId = principal.getName();
        progressService.updateProgress(userId, dto.getComponentId(), dto.isCompleted());
        return ResponseEntity.ok(Map.of("status", "success"));
    }

}
