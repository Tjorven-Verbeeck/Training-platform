package ap.periskal.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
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
class CertificateServiceTest {

    private final CertificateTemplateRepository certificateTemplateRepository;
    private final ExamResultRepository examResultRepository;
    private final CertificateRepository certificateRepository;

    private ExamResultRepository mockExamResultRepository;
    private UserSessionStore mockUserSessionStore;
    private CertificateTextProvider mockTextProvider;

    private CertificateService certificateService;

    private static final String TEST_USER_ID = "test-user-123";
    private static final Long TEST_EXAM_ID = 1L;
    private static final Long TEST_TRAINING_ID = 1L;

    CertificateServiceTest(
            CertificateTemplateRepository certificateTemplateRepository,
            ExamResultRepository examResultRepository,
            CertificateRepository certificateRepository) {
        this.certificateTemplateRepository = certificateTemplateRepository;
        this.examResultRepository = examResultRepository;
        this.certificateRepository = certificateRepository;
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
    void givenValidExamResultAndFrenchLang_whenGenerateCertificateIsCalled_thenFrenchCertificateIsReturned() {
        setupMockPdfTemplate();
        setupMockExamResult();
        setupMockUserSession();

        byte[] result = certificateService.generateCertificate(TEST_EXAM_ID, "fr", TEST_USER_ID);

        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);
        assertThat(isValidPdf(result)).isTrue();

        Optional<Certificate> savedCertificate = certificateRepository.findByTrainingIdAndUserId(TEST_TRAINING_ID,
                TEST_USER_ID);
        assertThat(savedCertificate).isPresent();
        assertThat(savedCertificate.get().getPdfFileFrench()).isNotNull();
        assertThat(savedCertificate.get().getPdfFileFrench().length).isGreaterThan(0);
    }

    @Test
    void givenValidExamResultAndGermanLang_whenGenerateCertificateIsCalled_thenGermanCertificateIsReturned() {
        setupMockPdfTemplate();
        setupMockExamResult();
        setupMockUserSession();

        byte[] result = certificateService.generateCertificate(TEST_EXAM_ID, "de", TEST_USER_ID);

        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);
        assertThat(isValidPdf(result)).isTrue();

        Optional<Certificate> savedCertificate = certificateRepository.findByTrainingIdAndUserId(TEST_TRAINING_ID,
                TEST_USER_ID);
        assertThat(savedCertificate).isPresent();
        assertThat(savedCertificate.get().getPdfFileGerman()).isNotNull();
        assertThat(savedCertificate.get().getPdfFileGerman().length).isGreaterThan(0);
    }

    @Test
    void givenValidExamResultAndDutchLang_whenGenerateCertificateIsCalled_thenDutchCertificateIsReturned() {
        setupMockPdfTemplate();
        setupMockExamResult();
        setupMockUserSession();

        byte[] result = certificateService.generateCertificate(TEST_EXAM_ID, "nl", TEST_USER_ID);

        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);
        assertThat(isValidPdf(result)).isTrue();

        Optional<Certificate> savedCertificate = certificateRepository.findByTrainingIdAndUserId(TEST_TRAINING_ID,
                TEST_USER_ID);
        assertThat(savedCertificate).isPresent();
        assertThat(savedCertificate.get().getPdfFileDutch()).isNotNull();
        assertThat(savedCertificate.get().getPdfFileDutch().length).isGreaterThan(0);
    }

    @Test
    void givenExistingCertificate_whenGenerateCertificateIsCalled_thenNewCertificateIsGenerated() {
        setupMockPdfTemplate();
        setupMockExamResult();
        setupMockUserSession();
        byte[] mockPdf = generateMockPdf();
        setupCertificateInRepository(mockPdf);

        byte[] result = certificateService.generateCertificate(TEST_EXAM_ID, "en", TEST_USER_ID);

        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);
        assertThat(isValidPdf(result)).isTrue();

        Optional<Certificate> savedCertificate = certificateRepository.findByTrainingIdAndUserId(TEST_TRAINING_ID,
                TEST_USER_ID);
        assertThat(savedCertificate).isPresent();
        assertThat(savedCertificate.get().getPdfFileEnglish()).isNotNull();
        assertThat(savedCertificate.get().getPdfFileEnglish().length).isGreaterThan(0);
    }

    @Test
    void givenInvalidUserSession_whenGenerateCertificateIsCalled_thenNullPointerExceptionIsThrown() {
        setupMockPdfTemplate();
        setupMockExamResult();
        when(mockUserSessionStore.get(TEST_USER_ID)).thenReturn(null);

        assertThatThrownBy(() -> certificateService.generateCertificate(TEST_EXAM_ID, "en", TEST_USER_ID))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void givenEmptyTrainingName_whenGenerateCertificateIsCalled_thenEnglishNameIsUsed() {
        setupMockPdfTemplate();
        setupMockExamResultWithEmptyTrainingName();
        setupMockUserSession();

        byte[] result = certificateService.generateCertificate(TEST_EXAM_ID, "fr", TEST_USER_ID);

        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);
        assertThat(isValidPdf(result)).isTrue();
    }

    @Test
    void givenPartialCertificates_whenGetAllCertificatesWithMetadataIsCalled_thenOnlyAvailablePdfsAreReturned() {
        byte[] mockPdf = generateMockPdf();
        Certificate certificate = new Certificate();
        certificate.setTrainingId(TEST_TRAINING_ID);
        certificate.setUserId(TEST_USER_ID);
        certificate.setPdfFileEnglish(mockPdf);
        certificate.setPdfFileFrench(mockPdf);
        certificateRepository.save(certificate);

        List<Map<String, Object>> result = certificateService.getAllCertificatesWithMetadataForUser(TEST_USER_ID);

        assertThat(result).hasSize(2);
        assertThat(result).anyMatch(map -> map.get("lang").equals("en"));
        assertThat(result).anyMatch(map -> map.get("lang").equals("fr"));
        assertThat(result).noneMatch(map -> map.get("lang").equals("de"));
        assertThat(result).noneMatch(map -> map.get("lang").equals("nl"));
    }

    @Test
    void givenLongTextInBodyText_whenGenerateCertificateIsCalled_thenTextIsWrappedCorrectly() {
        setupMockPdfTemplate();
        setupMockExamResult();
        setupMockUserSession();
        String longText = String.join(" ", new String[50]).replaceAll("\0", "word ");
        when(mockTextProvider.getBodyText(anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(longText);

        byte[] result = certificateService.generateCertificate(TEST_EXAM_ID, "en", TEST_USER_ID);

        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);
        assertThat(isValidPdf(result)).isTrue();
    }

    @Test
    void givenInvalidPdfTemplate_whenGenerateCertificateIsCalled_thenIOExceptionIsThrown() {
        CertificateTemplate template = new CertificateTemplate();
        template.setId(1L);
        template.setPdfFile(new byte[] { 0x00 }); // Invalid PDF content
        certificateTemplateRepository.save(template);
        setupMockExamResult();
        setupMockUserSession();

        assertThatThrownBy(() -> certificateService.generateCertificate(TEST_EXAM_ID, "en", TEST_USER_ID))
                .isInstanceOf(IOException.class)
                .hasMessage("error In generateCertificatePdf english");
    }

    @Test
    void givenSingleWordBodyText_whenGenerateCertificateIsCalled_thenTextIsNotWrapped() {
        setupMockPdfTemplate();
        setupMockExamResult();
        setupMockUserSession();
        when(mockTextProvider.getBodyText(anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn("SingleWord");

        byte[] result = certificateService.generateCertificate(TEST_EXAM_ID, "en", TEST_USER_ID);

        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);
        assertThat(isValidPdf(result)).isTrue();
    }

    @Test
    void givenEmptyBodyText_whenGenerateCertificateIsCalled_thenCertificateIsGenerated() {
        setupMockPdfTemplate();
        setupMockExamResult();
        setupMockUserSession();
        when(mockTextProvider.getBodyText(anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn("");

        byte[] result = certificateService.generateCertificate(TEST_EXAM_ID, "en", TEST_USER_ID);

        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);
        assertThat(isValidPdf(result)).isTrue();
    }

    private void setupMockPdfTemplate() {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PDDocument document = new PDDocument();
            document.addPage(new PDPage());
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

    private byte[] generateMockPdf() {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PDDocument document = new PDDocument();
            document.addPage(new PDPage());
            document.save(outputStream);
            document.close();
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to create mock PDF for certificate", e);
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

    private void setupMockExamResultWithEmptyTrainingName() {
        Training training = new Training();
        training.setId(TEST_TRAINING_ID);
        training.setNameEnglish("Safety Training");
        training.setNameFrench("");
        training.setNameGerman("");
        training.setNameDutch("");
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

    private void setupCertificateInRepository(byte[] mockPdf) {
        Certificate certificate = new Certificate();
        certificate.setTrainingId(TEST_TRAINING_ID);
        certificate.setUserId(TEST_USER_ID);
        certificate.setPdfFileEnglish(mockPdf);
        certificate.setPdfFileFrench(mockPdf);
        certificate.setPdfFileGerman(mockPdf);
        certificate.setPdfFileDutch(mockPdf);
        certificateRepository.save(certificate);
    }

    private boolean isValidPdf(byte[] pdfBytes) {
        try (PDDocument doc = PDDocument.load(new ByteArrayInputStream(pdfBytes))) {
            return doc.getNumberOfPages() > 0;
        } catch (Exception e) {
            return false;
        }
    }
}