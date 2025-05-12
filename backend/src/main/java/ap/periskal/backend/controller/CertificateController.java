package ap.periskal.backend.controller;

import java.io.IOException;
import java.util.Locale;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.CertificateRequestDTO;
import ap.periskal.backend.model.CertificateTemplate;
import ap.periskal.backend.service.CertificateService;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@RestController
@RequestMapping("/certificate")
public class CertificateController {

    private final CertificateService certificateService;

    public CertificateController(CertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @PostMapping()
    public ResponseEntity<CertificateTemplate> updateTemplate(@RequestPart("pdf") MultipartFile file)
            throws IOException {
        return ResponseEntity.ok(certificateService.updateTemplate(file));
    }

    @GetMapping()
    public ResponseEntity<byte[]> getTemplate() {
        return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition", "inline; filename=certificate.pdf")
                .body(certificateService.getTemplate());
    }

    @PostMapping("/generate")
    public ResponseEntity<byte[]> generateCertificate(
            @RequestBody CertificateRequestDTO requestDTO, @RequestHeader("Accept-Language") String language)
            throws ap.periskal.backend.exception.io.IOException, IOException {

        byte[] generatedCertificate = certificateService.generateCertificate(requestDTO, language);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline().filename("certificate.pdf").build());
        return new ResponseEntity<>(generatedCertificate, headers, HttpStatus.OK);

    }
}
