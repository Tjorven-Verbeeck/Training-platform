package ap.periskal.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ap.periskal.backend.dto.TrainingBannerAdminDTO;
import ap.periskal.backend.service.TrainingService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/skipper")
public class SkipperController {
    // private final SkipperService skipperService;

    // @GetMapping()
    // public ResponseEntity<List<TrainingBannerAdminDTO>> getAllSkipppers() {
    // List<SkipperDTO> result = skipperService.getAllSkipppers();
    // return ResponseEntity.ok(result);
    // }
}
