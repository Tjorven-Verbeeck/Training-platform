package ap.periskal.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ap.periskal.backend.exception.GlobalExceptionHandler;
import ap.periskal.backend.exception.notfound.NotFoundException;
import ap.periskal.backend.model.CertificateTemplate;
import ap.periskal.backend.service.CertificateService;

public class CertificateControllerTest {

    private MockMvc mockMvc;
    private CertificateService certificateService;

    @BeforeEach
    void setUp() {
        certificateService = mock(CertificateService.class);
        CertificateController controller = new CertificateController(certificateService);
        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler()) // Needed for exception mapping
                .build();
    }

    @Test
    void givenTemplateExists_whenGetTemplate_thenReturnsPdfSuccessfully() throws Exception {
        byte[] fakePdf = "fake-pdf-content".getBytes();

        when(certificateService.getTemplate()).thenReturn(fakePdf);

        mockMvc.perform(get("/certificate/template"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().string("Content-Disposition", "inline; filename=certificate.pdf"))
                .andExpect(content().bytes(fakePdf));

        verify(certificateService).getTemplate();
    }

    @Test
    void givenNoTemplateExists_whenGetTemplate_thenReturnsNotFound() throws Exception {
        when(certificateService.getTemplate())
                .thenThrow(new NotFoundException("There is no template yet in the database."));

        mockMvc.perform(get("/certificate/template"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("There is no template yet in the database."))
                .andExpect(jsonPath("$.statusCode").value(404));
    }

    @Test
    void givenValidPdf_whenUploadTemplate_thenReturnsSuccess() throws Exception {
        MockMultipartFile mockFile = new MockMultipartFile(
                "pdf",
                "certificate.pdf",
                "application/pdf",
                "sample-content".getBytes());

        CertificateTemplate fakeTemplate = new CertificateTemplate();
        when(certificateService.updateTemplate(any())).thenReturn(fakeTemplate);

        mockMvc.perform(multipart("/certificate/upload")
                .file(mockFile)
                .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isOk());

        verify(certificateService).updateTemplate(any());
    }

}
