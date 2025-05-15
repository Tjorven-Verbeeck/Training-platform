package ap.periskal.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import ap.periskal.backend.exception.GlobalExceptionHandler;
import ap.periskal.backend.exception.notfound.NotFoundException;
import ap.periskal.backend.model.CertificateTemplate;
import ap.periskal.backend.service.CertificateService;

public class CertificateControllerTest {

        private MockMvc mockMvc;
        private CertificateService certificateService;
        private ObjectMapper objectMapper;

        @Mock
        private Principal mockPrincipal;

        @BeforeEach
        void setUp() {
                certificateService = mock(CertificateService.class);
                mockPrincipal = mock(Principal.class);
                when(mockPrincipal.getName()).thenReturn("testUser");

                CertificateController controller = new CertificateController(certificateService);
                objectMapper = new ObjectMapper();

                mockMvc = MockMvcBuilders
                                .standaloneSetup(controller)
                                .setControllerAdvice(new GlobalExceptionHandler())
                                .build();
        }

        @Test
        void givenTemplateExists_whenGetTemplate_thenReturnsPdfSuccessfully() throws Exception {
                byte[] fakePdf = "fake-pdf-content".getBytes();

                when(certificateService.getTemplate()).thenReturn(fakePdf);

                mockMvc.perform(get("/certificate"))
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

                mockMvc.perform(get("/certificate"))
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

                mockMvc.perform(multipart("/certificate")
                                .file(mockFile)
                                .contentType(MediaType.MULTIPART_FORM_DATA))
                                .andExpect(status().isOk());

                verify(certificateService).updateTemplate(any());
        }

        @Test
        void givenValidExamId_whenGenerateCertificate_thenReturnsPdfSuccessfully() throws Exception {
                byte[] fakeCertificatePdf = "fake-certificate-content".getBytes();
                Long examId = 123L;
                String language = "en";

                when(certificateService.generateCertificate(eq(examId), eq(language), eq("testUser")))
                                .thenReturn(fakeCertificatePdf);

                mockMvc.perform(post("/certificate/generate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(examId))
                                .header("Accept-Language", language)
                                .principal(mockPrincipal))
                                .andExpect(status().isOk())
                                .andExpect(header().string("Content-Type", "application/pdf"))
                                .andExpect(header().string("Content-Disposition",
                                                "inline; filename=\"certificate.pdf\""))
                                .andExpect(content().bytes(fakeCertificatePdf));

                verify(certificateService).generateCertificate(eq(examId), eq(language), eq("testUser"));
        }

        @Test
        void givenInvalidExamId_whenGenerateCertificate_thenReturnsNotFound() throws Exception {
                Long examId = 999L;
                String language = "en";

                when(certificateService.generateCertificate(anyLong(), anyString(), anyString()))
                                .thenThrow(new NotFoundException("Exam not found"));

                mockMvc.perform(post("/certificate/generate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(examId))
                                .header("Accept-Language", language)
                                .principal(mockPrincipal))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.message").value("Exam not found"))
                                .andExpect(jsonPath("$.statusCode").value(404));
        }

        @Test
        void givenUserHasCertificates_whenGetAllCertificates_thenReturnsListSuccessfully() throws Exception {
                List<Map<String, Object>> certificatesData = new ArrayList<>();

                Map<String, Object> cert1 = new HashMap<>();
                cert1.put("trainingId", 1L);
                cert1.put("lang", "en");
                cert1.put("pdf", "pdf-content-1".getBytes());

                Map<String, Object> cert2 = new HashMap<>();
                cert2.put("trainingId", 2L);
                cert2.put("lang", "fr");
                cert2.put("pdf", "pdf-content-2".getBytes());

                certificatesData.add(cert1);
                certificatesData.add(cert2);

                when(certificateService.getAllCertificatesWithMetadataForUser("testUser"))
                                .thenReturn(certificatesData);

                mockMvc.perform(get("/certificate/all")
                                .principal(mockPrincipal))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(2))
                                .andExpect(jsonPath("$[0].trainingId").value(1))
                                .andExpect(jsonPath("$[0].lang").value("en"))
                                .andExpect(jsonPath("$[0].pdf").isString())
                                .andExpect(jsonPath("$[1].trainingId").value(2))
                                .andExpect(jsonPath("$[1].lang").value("fr"))
                                .andExpect(jsonPath("$[1].pdf").isString());

                verify(certificateService).getAllCertificatesWithMetadataForUser("testUser");
        }

        @Test
        void givenUserHasNoCertificates_whenGetAllCertificates_thenReturnsEmptyList() throws Exception {
                when(certificateService.getAllCertificatesWithMetadataForUser("testUser"))
                                .thenReturn(List.of());

                mockMvc.perform(get("/certificate/all")
                                .principal(mockPrincipal))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(0));

                verify(certificateService).getAllCertificatesWithMetadataForUser("testUser");
        }
}