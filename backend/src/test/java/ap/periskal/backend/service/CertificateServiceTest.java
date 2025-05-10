package ap.periskal.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.exception.notfound.NotFoundException;
import ap.periskal.backend.model.CertificateTemplate;
import ap.periskal.backend.repository.CertificateTemplateRepository;
import jakarta.transaction.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@Transactional
public class CertificateServiceTest {

    private final CertificateService certificateService;
    private final CertificateTemplateRepository certificateTemplateRepository;

    public CertificateServiceTest(CertificateService certificateService,
            CertificateTemplateRepository certificateTemplateRepository) {
        this.certificateService = certificateService;
        this.certificateTemplateRepository = certificateTemplateRepository;
    }

    @BeforeEach
    void setUp() {
        certificateTemplateRepository.deleteAll();
    }

    @Test
    void givenValidPdf_whenUpdateTemplate_thenTemplateIsSaved() throws IOException {
        byte[] content = "Test PDF Content".getBytes();
        MultipartFile mockFile = new MockMultipartFile("pdf", "certificate.pdf", "application/pdf", content);

        CertificateTemplate savedTemplate = certificateService.updateTemplate(mockFile);

        Optional<CertificateTemplate> templateInDb = certificateTemplateRepository.findById(1L);

        assertThat(templateInDb).isPresent();
        assertThat(templateInDb.get().getPdfFile()).isEqualTo(content);
        assertThat(savedTemplate.getPdfFile()).isEqualTo(content);
    }

    @Test
    void givenTemplateExists_whenGetTemplate_thenReturnsTemplateBytes() throws IOException {
        byte[] content = "Sample PDF Data".getBytes();
        CertificateTemplate template = new CertificateTemplate();
        template.setId(1L);
        template.setPdfFile(content);
        certificateTemplateRepository.save(template);

        byte[] result = certificateService.getTemplate();

        assertThat(result).isEqualTo(content);
    }

    @Test
    void givenNoTemplateExists_whenGetTemplate_thenThrowsNotFoundException() {
        assertThatThrownBy(() -> certificateService.getTemplate())
                .isInstanceOf(NotFoundException.class)
                .hasMessage("There is no template yet in the database.");
    }

    @Test
    void givenInvalidPdf_whenUpdateTemplateFails_thenThrowTemplateUploadException() throws IOException {
        MultipartFile faultyFile = mock(MultipartFile.class);
        when(faultyFile.getBytes()).thenThrow(new IOException("Simulated I/O failure"));

        assertThatThrownBy(() -> certificateService.updateTemplate(faultyFile))
                .isInstanceOf(ap.periskal.backend.exception.io.IOException.class)
                .hasMessageContaining("Failed to process the uploaded certificate template.");
    }
}
