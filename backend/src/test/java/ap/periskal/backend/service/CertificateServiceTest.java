package ap.periskal.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.configuration.UserSessionStore;
import ap.periskal.backend.exception.io.IOException;
import ap.periskal.backend.exception.notfound.NotFoundException;
import ap.periskal.backend.model.Certificate;
import ap.periskal.backend.model.CertificateTemplate;
import ap.periskal.backend.model.Exam;
import ap.periskal.backend.model.ExamResult;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.User;
import ap.periskal.backend.model.soap.AuthenticateResult;
import ap.periskal.backend.pdf.CertificateTextProvider;
import ap.periskal.backend.repository.CertificateRepository;
import ap.periskal.backend.repository.CertificateTemplateRepository;
import ap.periskal.backend.repository.ExamResultRepository;
import jakarta.transaction.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@Transactional
public class CertificateServiceTest {

    private final CertificateTemplateRepository certificateTemplateRepository;
    private final ExamResultRepository examResultRepository;
    private final CertificateRepository certificateRepository;

    private ExamResultRepository mockExamResultRepository;
    private UserSessionStore mockUserSessionStore;
    private CertificateTextProvider mockTextProvider;

    private CertificateService certificateService;

    private final CertificateService realCertificateService;

    private static final String TEST_USER_ID = "test-user-123";
    private static final Long TEST_EXAM_ID = 1L;
    private static final Long TEST_TRAINING_ID = 1L;

    public CertificateServiceTest(
            CertificateService certificateService,
            CertificateTemplateRepository certificateTemplateRepository,
            ExamResultRepository examResultRepository,
            CertificateRepository certificateRepository) {

        this.certificateTemplateRepository = certificateTemplateRepository;
        this.examResultRepository = examResultRepository;
        this.certificateRepository = certificateRepository;

        this.realCertificateService = certificateService;
    }

    @BeforeEach
    void setUp() {

        certificateTemplateRepository.deleteAll();
        certificateRepository.deleteAll();
        examResultRepository.deleteAll();

        mockExamResultRepository = mock(ExamResultRepository.class);
        mockUserSessionStore = mock(UserSessionStore.class);
        mockTextProvider = mock(CertificateTextProvider.class);

        when(mockTextProvider.getBodyText(anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn("Certificate body text for testing");

        certificateService = new CertificateService(
                certificateTemplateRepository,
                mockTextProvider,
                mockUserSessionStore,
                mockExamResultRepository,
                certificateRepository);
    }

    @Test
    void givenValidPdf_whenTemplateIsUploaded_thenTemplateIsUpdated() {

        byte[] content = "Test PDF Content".getBytes();
        MultipartFile mockFile = new MockMultipartFile("pdf", "certificate.pdf", "application/pdf", content);

        CertificateTemplate savedTemplate = realCertificateService.updateTemplate(mockFile);

        Optional<CertificateTemplate> templateInDb = certificateTemplateRepository.findById(1L);

        assertThat(templateInDb).isPresent();
        assertThat(templateInDb.get().getPdfFile()).isEqualTo(content);
        assertThat(savedTemplate.getPdfFile()).isEqualTo(content);
    }

    @Test
    void givenTemplateExists_whenGetTemplateIsCalled_thenTemplateBytesAreReturned() {

        byte[] content = "Sample PDF Data".getBytes();
        CertificateTemplate template = new CertificateTemplate();
        template.setId(1L);
        template.setPdfFile(content);
        certificateTemplateRepository.save(template);

        byte[] result = realCertificateService.getTemplate();

        assertThat(result).isEqualTo(content);
    }

    @Test
    void givenNoTemplate_whenGetTemplateIsCalled_thenNotFoundExceptionIsThrown() {

        assertThatThrownBy(() -> realCertificateService.getTemplate())
                .isInstanceOf(NotFoundException.class)
                .hasMessage("There is no template yet in the database.");
    }

    @Test
    void givenInvalidPdf_whenTemplateIsUploaded_thenIOExceptionIsThrown() throws java.io.IOException {

        MultipartFile faultyFile = mock(MultipartFile.class);
        when(faultyFile.getBytes()).thenThrow(new java.io.IOException("Simulated I/O failure"));

        assertThatThrownBy(() -> realCertificateService.updateTemplate(faultyFile))
                .isInstanceOf(IOException.class)
                .hasMessageContaining("Failed to process the uploaded certificate template.");
    }

    @Test
    void givenValidExamResult_whenGenerateCertificateIsCalled_thenCertificateBytesAreReturned() {

        setupMockPdfTemplate();
        setupMockExamResult();
        setupMockUserSession();

        byte[] result = certificateService.generateCertificate(TEST_EXAM_ID, "en", TEST_USER_ID);

        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);

        Optional<Certificate> savedCertificate = certificateRepository.findByTrainingIdAndUserId(TEST_TRAINING_ID,
                TEST_USER_ID);
        assertThat(savedCertificate).isPresent();
        assertThat(savedCertificate.get().getPdfFileEnglish()).isNotNull();
        assertThat(savedCertificate.get().getPdfFileEnglish().length).isGreaterThan(0);
    }

    @Test
    void givenNoPassedExamResult_whenGenerateCertificateIsCalled_thenNotFoundExceptionIsThrown() {

        setupMockPdfTemplate();
        setupMockUserSession();

        assertThatThrownBy(() -> certificateService.generateCertificate(TEST_EXAM_ID, "en", TEST_USER_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Exam result not found or not passed");
    }

    @Test
    void givenNoTemplate_whenGenerateCertificateIsCalled_thenNotFoundExceptionIsThrown() {

        setupMockExamResult();
        setupMockUserSession();

        assertThatThrownBy(() -> certificateService.generateCertificate(TEST_EXAM_ID, "en", TEST_USER_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Certificate template not found.");
    }

    @Test
    void givenUserHasCertificates_whenGetAllCertificatesWithMetadataIsCalled_thenCertificatesAreReturned() {

        setupCertificateInRepository();

        List<Map<String, Object>> result = realCertificateService.getAllCertificatesWithMetadataForUser(TEST_USER_ID);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(4);

        Map<String, Object> firstCert = result.get(0);
        assertThat(firstCert).containsKey("trainingId");
        assertThat(firstCert).containsKey("lang");
        assertThat(firstCert).containsKey("pdf");
    }

    @Test
    void givenUserHasNoCertificates_whenGetAllCertificatesWithMetadataIsCalled_thenEmptyListIsReturned() {

        List<Map<String, Object>> result = realCertificateService.getAllCertificatesWithMetadataForUser(TEST_USER_ID);

        assertThat(result).isEmpty();
    }

    private void setupMockPdfTemplate() {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            org.apache.pdfbox.pdmodel.PDDocument document = new org.apache.pdfbox.pdmodel.PDDocument();
            document.addPage(new org.apache.pdfbox.pdmodel.PDPage());
            document.save(outputStream);
            document.close();

            byte[] validPdf = outputStream.toByteArray();

            CertificateTemplate template = new CertificateTemplate();
            template.setId(1L);
            template.setPdfFile(validPdf);

            certificateTemplateRepository.save(template);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create valid mock PDF template for test", e);
        }
    }

    private void setupMockExamResult() {

        Training training = new Training();
        training.setId(TEST_TRAINING_ID);
        training.setNameEnglish("Safety Training");
        training.setNameFrench("Formation de Sécurité");
        training.setNameGerman("Sicherheitstraining");
        training.setNameDutch("Veiligheidstraining");
        training.setProduct("Maritime Safety");

        Exam exam = new Exam();
        exam.setId(TEST_EXAM_ID);
        exam.setTraining(training);

        User user = new User();
        user.setUserId(TEST_USER_ID);

        ExamResult examResult = new ExamResult();
        examResult.setExam(exam);
        examResult.setUser(user);
        examResult.setPassed(true);
        examResult.setSubmittedAt(LocalDateTime.now());

        when(mockExamResultRepository.findByUser_UserIdAndExam_IdAndPassedTrue(TEST_USER_ID, TEST_EXAM_ID))
                .thenReturn(Optional.of(examResult));
    }

    private void setupMockUserSession() {

        AuthenticateResult authResult = new AuthenticateResult();
        authResult.setFirstname("John");
        authResult.setLastname("Doe");
        authResult.setShipname("Test Ship");

        when(mockUserSessionStore.get(TEST_USER_ID)).thenReturn(authResult);
    }

    private void setupCertificateInRepository() {
        Certificate certificate = new Certificate();
        certificate.setTrainingId(TEST_TRAINING_ID);
        certificate.setUserId(TEST_USER_ID);
        certificate.setPdfFileEnglish("English Certificate".getBytes());
        certificate.setPdfFileFrench("French Certificate".getBytes());
        certificate.setPdfFileGerman("German Certificate".getBytes());
        certificate.setPdfFileDutch("Dutch Certificate".getBytes());

        certificateRepository.save(certificate);
    }

}
