package ap.periskal.backend.controller;

import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.model.CertificateTemplate;
import ap.periskal.backend.service.CertificateService;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/certificate")
public class CertificateController {

    private final CertificateService certificateService;

    public CertificateController(CertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @PostMapping("/upload")
    public ResponseEntity<CertificateTemplate> updateTemplate(@RequestPart("pdf") MultipartFile file)
            throws IOException {
        return ResponseEntity.ok(certificateService.updateTemplate(file));
    }

    @GetMapping("/template")
    public ResponseEntity<byte[]> getTemplate() {
        return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition", "inline; filename=certificate.pdf")
                .body(certificateService.getTemplate());
    }

}
