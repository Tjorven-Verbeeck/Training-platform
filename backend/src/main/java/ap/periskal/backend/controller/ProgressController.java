package ap.periskal.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import ap.periskal.backend.dto.ProgressDTO;
import ap.periskal.backend.service.ProgressService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
public class ProgressController {

    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @PostMapping
    public ResponseEntity<?> updateProgress(@RequestBody ProgressDTO dto) {
        progressService.updateProgress(dto.getUserId(), dto.getComponentId(), dto.isCompleted());
        return ResponseEntity.ok().build();
    }

}
