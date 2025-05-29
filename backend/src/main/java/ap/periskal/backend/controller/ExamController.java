package ap.periskal.backend.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ap.periskal.backend.dto.ExamDTO;
import ap.periskal.backend.dto.ExamGenerationRequestDTO;
import ap.periskal.backend.dto.ExamRequestDTO;
import ap.periskal.backend.dto.ExamResultDTO;
import ap.periskal.backend.dto.SubmittedExamDTO;
import ap.periskal.backend.service.ExamService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/exam")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    @PostMapping()
    public ResponseEntity<ExamDTO> generateExam(@RequestBody ExamGenerationRequestDTO request) {
        ExamDTO exam = examService.generateExam(request.getTrainingId(), request.getUserId());
        return ResponseEntity.ok(exam);
    }

    @PostMapping("/grade")
    public ResponseEntity<ExamResultDTO> submitExam(@RequestBody SubmittedExamDTO dto) {
        return ResponseEntity.ok(examService.evaluateAndSaveResult(dto));
    }

    @PostMapping("/request")
    public ResponseEntity<Map<String, String>> requestExam(@RequestBody ExamRequestDTO dto) {
        return ResponseEntity.ok(examService.saveAndSendEmail(dto));
    }

    @PostMapping("/multi-request")
    public ResponseEntity<Map<String, String>> requestMultiExams(@RequestBody ExamRequestDTO dto) {
        return ResponseEntity.ok(examService.saveAndSendEmailForMulti(dto));
    }
    
    @PostMapping("/bulk-skipper-request")
    public ResponseEntity<Map<String, String>> requestBulkSkipperExams(@RequestBody ExamRequestDTO dto) {
        return ResponseEntity.ok(examService.saveAndSendEmailForBulkSkippers(dto));
    }
}
