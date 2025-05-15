package ap.periskal.backend.service;

import ap.periskal.backend.configuration.UserSessionStore;
import ap.periskal.backend.exception.io.IOException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.awt.Color;
import java.util.Optional;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.text.TextPosition;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.exception.notfound.NotFoundException;
import ap.periskal.backend.model.Certificate;
import ap.periskal.backend.model.CertificateTemplate;
import ap.periskal.backend.model.ExamResult;
import ap.periskal.backend.model.soap.AuthenticateResult;
import ap.periskal.backend.pdf.CertificateTextProvider;
import ap.periskal.backend.pdf.PositionTextStripper;
import ap.periskal.backend.repository.CertificateRepository;
import ap.periskal.backend.repository.CertificateTemplateRepository;
import ap.periskal.backend.repository.ExamResultRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CertificateService {
    private final CertificateTemplateRepository certificateTemplateRepository;
    private final CertificateTextProvider textProvider;
    private final UserSessionStore userSessionStore;
    private final ExamResultRepository examResultRepository;
    private final CertificateRepository certificateRepository;

    public CertificateService(CertificateTemplateRepository certificateTemplateRepository,
            CertificateTextProvider certificateTextProvider, UserSessionStore userSessionStore,
            ExamResultRepository examResultRepository, CertificateRepository certificateRepository) {
        this.certificateTemplateRepository = certificateTemplateRepository;
        this.textProvider = certificateTextProvider;
        this.userSessionStore = userSessionStore;
        this.examResultRepository = examResultRepository;
        this.certificateRepository = certificateRepository;
    }

    public CertificateTemplate updateTemplate(MultipartFile file) {
        try {

            CertificateTemplate template = new CertificateTemplate();
            template.setId(1L);
            template.setPdfFile(file.getBytes());
            return certificateTemplateRepository.save(template);
        } catch (java.io.IOException e) {
            throw new IOException("Failed to process the uploaded certificate template.");
        }

    }

    public byte[] getTemplate() {
        Optional<CertificateTemplate> checkTemplate = certificateTemplateRepository.findById(1L);

        if (checkTemplate.isPresent()) {

            return checkTemplate.get().getPdfFile();
        } else {
            throw new NotFoundException("There is no template yet in the database.");
        }

    }

    public byte[] generateCertificate(Long examId, String lang, String id) {
        AuthenticateResult result = userSessionStore.get(id);
        Optional<ExamResult> examResultOpt = examResultRepository.findByUser_UserIdAndExam_IdAndPassedTrue(id, examId);

        if (examResultOpt.isEmpty()) {
            throw new NotFoundException("Exam result not found or not passed");
        }

        ExamResult examResult = examResultOpt.get();

        Optional<CertificateTemplate> certificateTemplateDb = certificateTemplateRepository.findById(1L);
        if (!certificateTemplateDb.isPresent()) {
            throw new NotFoundException("Certificate template not found.");
        }

        byte[] template = certificateTemplateDb.get().getPdfFile();

        byte[] pdfEn;
        try {
            pdfEn = generateCertificatePdf("en", examResult, result, template);
        } catch (java.io.IOException e) {
            throw new IOException("error In generateCertificatePdf english");
        }
        byte[] pdfFr;
        try {
            pdfFr = generateCertificatePdf("fr", examResult, result, template);
        } catch (java.io.IOException e) {
            throw new IOException("error In generateCertificatePdf french");
        }
        byte[] pdfDe;
        try {
            pdfDe = generateCertificatePdf("de", examResult, result, template);
        } catch (java.io.IOException e) {
            throw new IOException("error In generateCertificatePdf german");
        }
        byte[] pdfNl;
        try {
            pdfNl = generateCertificatePdf("nl", examResult, result, template);
        } catch (java.io.IOException e) {
            throw new IOException("error In generateCertificatePdf dutch");
        }

        Optional<Certificate> checkCertificate = certificateRepository
                .findByTrainingIdAndUserId(examResult.getExam().getTraining().getId(), id);
        if (checkCertificate.isEmpty()) {
            Certificate certificate = new Certificate();
            certificate.setTrainingId(examResult.getExam().getTraining().getId());
            certificate.setUserId(id);
            certificate.setPdfFileEnglish(pdfEn);
            certificate.setPdfFileFrench(pdfFr);
            certificate.setPdfFileGerman(pdfDe);
            certificate.setPdfFileDutch(pdfNl);
            certificateRepository.save(certificate);
        }

        switch (lang.toLowerCase()) {
            case "fr":
                return pdfFr;
            case "de":
                return pdfDe;
            case "nl":
                return pdfNl;
            default:
                return pdfEn;
        }
    }

    private byte[] generateCertificatePdf(String lang, ExamResult examResult, AuthenticateResult result,
            byte[] template) throws java.io.IOException {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        String trainingName = switch (lang.toLowerCase()) {
            case "fr" -> examResult.getExam().getTraining().getNameFrench();
            case "de" -> examResult.getExam().getTraining().getNameGerman();
            case "nl" -> examResult.getExam().getTraining().getNameDutch();
            default -> examResult.getExam().getTraining().getNameEnglish();
        };

        if (trainingName == null || trainingName.isEmpty()) {
            trainingName = examResult.getExam().getTraining().getNameEnglish();
        }

        Map<String, String> placeholders = Map.of(
                "{{product}}", trainingName,
                "{{body_text}}", textProvider.getBodyText(
                        lang,
                        result.getShipname(),
                        trainingName,
                        examResult.getExam().getTraining().getProduct(),
                        examResult.getSubmittedAt().format(formatter)),
                "{{name}}", result.getFirstname() + " " + result.getLastname(),
                "{{date}}", examResult.getSubmittedAt().format(formatter));

        try (PDDocument doc = PDDocument.load(new ByteArrayInputStream(template))) {
            PDPage page = doc.getPage(0);

            PositionTextStripper stripper = new PositionTextStripper();
            Map<String, TextPosition> positions = stripper.findTextPositions(doc, placeholders.keySet());

            try (PDPageContentStream stream = new PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND,
                    true)) {
                int wrapMaxWidth = 400;
                int wrapLineHeight = 14;

                for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                    String placeholder = entry.getKey();
                    String replacement = entry.getValue();
                    TextPosition pos = positions.get(placeholder);

                    if (pos != null) {
                        float x = pos.getXDirAdj();
                        float y = pos.getPageHeight() - pos.getYDirAdj();
                        y += pos.getFontSize() * 0.25f;
                        float fontSize = pos.getFontSize();

                        float placeholderWidth = PDType1Font.HELVETICA_BOLD.getStringWidth(placeholder) / 1000
                                * fontSize;
                        float placeholderHeight = fontSize + 2;

                        stream.setNonStrokingColor(Color.WHITE);
                        stream.addRect(x, y - fontSize * 0.25f, placeholderWidth, placeholderHeight);
                        stream.fill();

                        stream.beginText();
                        stream.setNonStrokingColor(Color.BLACK);

                        if (placeholder.equals("{{name}}")) {
                            float pageWidth = page.getMediaBox().getWidth();
                            float maxAllowedWidth = pageWidth - 100;
                            float textWidth = PDType1Font.HELVETICA_BOLD.getStringWidth(replacement) / 1000 * fontSize;

                            float scaleFactor = maxAllowedWidth / textWidth;
                            float adjustedFontSize = textWidth > maxAllowedWidth ? fontSize * scaleFactor : fontSize;
                            adjustedFontSize = Math.max(adjustedFontSize, 12f);

                            textWidth = PDType1Font.HELVETICA_BOLD.getStringWidth(replacement) / 1000
                                    * adjustedFontSize;
                            float centeredX = (pageWidth - textWidth) / 2;

                            stream.setFont(PDType1Font.HELVETICA_BOLD, adjustedFontSize);
                            stream.newLineAtOffset(centeredX, y);
                            stream.showText(replacement);
                        } else if (placeholder.equals("{{body_text}}") || placeholder.equals("{{product}}")) {
                            stream.setFont(PDType1Font.HELVETICA_BOLD, fontSize);
                            stream.newLineAtOffset(x, y);
                            drawWrappedText(stream, replacement, wrapLineHeight, wrapMaxWidth,
                                    PDType1Font.HELVETICA_BOLD, fontSize);
                        } else {
                            stream.setFont(PDType1Font.HELVETICA_BOLD, fontSize);
                            stream.newLineAtOffset(x, y);
                            stream.showText(replacement);
                        }

                        stream.endText();
                    }
                }
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.save(out);
            return out.toByteArray();
        }
    }

    private void drawWrappedText(PDPageContentStream stream, String text, int lineHeight, int maxWidth,
            PDFont font, float fontSize) {
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        float leading = lineHeight;

        for (String word : words) {
            String testLine = line + word + " ";
            float testLineWidth;
            try {
                testLineWidth = font.getStringWidth(testLine) / 1000 * fontSize;
            } catch (java.io.IOException e) {
                throw new IOException("error In testLineWidth");
            }

            if (testLineWidth > maxWidth) {
                try {
                    stream.showText(line.toString().trim());
                } catch (java.io.IOException e) {
                    throw new IOException("error In showText");
                }
                try {
                    stream.newLineAtOffset(0, -leading);
                } catch (java.io.IOException e) {
                    throw new IOException("error In newLineAtOffset");
                }
                line = new StringBuilder(word + " ");
            } else {
                line.append(word).append(" ");
            }
        }

        if (!line.toString().isEmpty()) {
            try {
                stream.showText(line.toString().trim());
            } catch (java.io.IOException e) {
                throw new IOException("error In showText");
            }
        }
    }

    public List<Map<String, Object>> getAllCertificatesWithMetadataForUser(String userId) {
        List<Certificate> certificates = certificateRepository.findByUserId(userId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Certificate cert : certificates) {
            if (cert != null) {
                Long trainingId = cert.getTrainingId();

                if (cert.getPdfFileEnglish() != null) {
                    result.add(Map.of("trainingId", trainingId, "lang", "en", "pdf", cert.getPdfFileEnglish()));
                }
                if (cert.getPdfFileFrench() != null) {
                    result.add(Map.of("trainingId", trainingId, "lang", "fr", "pdf", cert.getPdfFileFrench()));
                }
                if (cert.getPdfFileGerman() != null) {
                    result.add(Map.of("trainingId", trainingId, "lang", "de", "pdf", cert.getPdfFileGerman()));
                }
                if (cert.getPdfFileDutch() != null) {
                    result.add(Map.of("trainingId", trainingId, "lang", "nl", "pdf", cert.getPdfFileDutch()));
                }
            }
        }

        return result;
    }

}
