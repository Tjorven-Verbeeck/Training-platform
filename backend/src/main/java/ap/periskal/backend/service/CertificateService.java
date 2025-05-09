package ap.periskal.backend.service;

import java.io.IOException;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.exception.notfound.NotFoundException;
import ap.periskal.backend.model.CertificateTemplate;
import ap.periskal.backend.repository.CertificateTemplateRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CertificateService {
    private final CertificateTemplateRepository certificateTemplateRepository;

    public CertificateService(CertificateTemplateRepository certificateTemplateRepository) {
        this.certificateTemplateRepository = certificateTemplateRepository;
    }

    public CertificateTemplate updateTemplate(MultipartFile file) throws IOException {
        CertificateTemplate template = new CertificateTemplate();
        template.setId(1L);
        template.setPdfFile(file.getBytes());
        return certificateTemplateRepository.save(template);

    }

    public byte[] getTemplate() {
        Optional<CertificateTemplate> checkTemplate = certificateTemplateRepository.findById(1L);

        if (checkTemplate.isPresent()) {

            return checkTemplate.get().getPdfFile();
        } else {
            throw new NotFoundException("There is no template yet in the database.");
        }

    }
}
