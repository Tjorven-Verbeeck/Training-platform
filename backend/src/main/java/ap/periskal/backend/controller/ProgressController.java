package ap.periskal.backend.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ap.periskal.backend.dto.ProgressDTO;
import ap.periskal.backend.model.Progress;
import ap.periskal.backend.service.ProgressService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Slf4j
@RestController
@RequestMapping("/progress")
public class ProgressController {

    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @PostMapping("/update")
    public ResponseEntity<?> updateProgress(@RequestBody ProgressDTO dto, Principal principal) {
        String userId = principal.getName();
        progressService.updateProgress(userId, dto.getComponentId(), dto.isCompleted());
        return ResponseEntity.ok().build();
    }

}
