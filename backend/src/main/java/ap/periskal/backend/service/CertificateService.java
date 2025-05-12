package ap.periskal.backend.service;

import ap.periskal.backend.dto.CertificateRequestDTO;
import ap.periskal.backend.exception.io.IOException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Map;
import java.awt.Color;
import java.util.Optional;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.text.TextPosition;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.exception.notfound.NotFoundException;
import ap.periskal.backend.model.CertificateTemplate;
import ap.periskal.backend.pdf.CertificateTextProvider;
import ap.periskal.backend.pdf.PositionTextStripper;
import ap.periskal.backend.repository.CertificateTemplateRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CertificateService {
    private final CertificateTemplateRepository certificateTemplateRepository;
    private final CertificateTextProvider textProvider;

    public CertificateService(CertificateTemplateRepository certificateTemplateRepository,
            CertificateTextProvider certificateTextProvider) {
        this.certificateTemplateRepository = certificateTemplateRepository;
        this.textProvider = certificateTextProvider;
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

    public byte[] generateCertificate(CertificateRequestDTO certificateRequestDTO, String lang)
            throws java.io.IOException {

        Map<String, String> placeholders = Map.of(
                "{{name}}", certificateRequestDTO.getName(),
                "{{product}}", certificateRequestDTO.getProduct(),
                "{{body_text}}", textProvider.getBodyText(lang));

        Optional<CertificateTemplate> certificateTemplateDb = certificateTemplateRepository.findById(1L);
        if (!certificateTemplateDb.isPresent()) {
            throw new IllegalArgumentException("Certificate template not found.");
        }

        byte[] template = certificateTemplateDb.get().getPdfFile();

        try (PDDocument doc = PDDocument.load(new ByteArrayInputStream(template))) {
            PDPage page = doc.getPage(0);

            PositionTextStripper stripper = new PositionTextStripper();
            Map<String, TextPosition> positions = stripper.findTextPositions(doc, placeholders.keySet());

            try (PDPageContentStream stream = new PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND,
                    true)) {

                for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                    String placeholder = entry.getKey();
                    String replacement = entry.getValue();

                    TextPosition pos = positions.get(placeholder);

                    if (pos != null) {
                        float x = pos.getXDirAdj();
                        float y = pos.getYDirAdj();

                        stream.setNonStrokingColor(Color.WHITE);
                        stream.addRect(x, y - 2, 400, 15);
                        stream.fill();

                        stream.beginText();
                        stream.setNonStrokingColor(Color.BLACK);
                        stream.setFont(PDType1Font.HELVETICA_BOLD, 12);
                        stream.newLineAtOffset(x, y);

                        if (placeholder.equals("{{body_text}}")) {

                            drawWrappedText(stream, replacement, 14, 400);
                        } else {

                            stream.showText(replacement);
                        }

                        stream.endText();
                    } else {
                        log.warn("Placeholder not found in PDF: {}", placeholder);
                    }
                }
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.save(out);
            return out.toByteArray();
        }
    }

    private void drawWrappedText(PDPageContentStream stream, String text, int lineHeight, int maxWidth)
            throws java.io.IOException {
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();

        for (String word : words) {
            String testLine = line + word + " ";
            float width = PDType1Font.HELVETICA_BOLD.getStringWidth(testLine) / 1000 * 12;

            if (width > maxWidth) {
                stream.showText(line.toString());
                stream.newLineAtOffset(0, -lineHeight);
                line = new StringBuilder(word + " ");
            } else {
                line.append(word).append(" ");
            }
        }

        if (!line.toString().isEmpty()) {
            stream.showText(line.toString());
        }
    }
}
