package ap.periskal.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ap.periskal.backend.dto.ExamDTO;
import ap.periskal.backend.dto.ExamGenerationRequestDTO;
import ap.periskal.backend.service.ExamService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/exam")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    @PostMapping("/generate")
    public ResponseEntity<ExamDTO> generateExam(@RequestBody ExamGenerationRequestDTO request) {
        System.out.println("\n\n\n\n\n\n\n\n\n\n\n"+request.getUserId()+"\n\n\n\n\n\n\n");
        ExamDTO exam = examService.generateExam(request.getTrainingId(), request.getUserId());
        return ResponseEntity.ok(exam);
    }
}
