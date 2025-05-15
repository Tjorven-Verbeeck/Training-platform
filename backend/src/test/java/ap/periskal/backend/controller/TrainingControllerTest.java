// package ap.periskal.backend.controller;

// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.ArgumentMatchers.anyMap;
// import static org.mockito.ArgumentMatchers.eq;
// import static org.mockito.ArgumentMatchers.isNull;
// import static org.mockito.Mockito.*;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// import java.security.Principal;
// import java.util.Arrays;
// import java.util.List;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.springframework.http.HttpMethod;
// import org.springframework.http.MediaType;
// import org.springframework.mock.web.MockMultipartFile;
// import org.springframework.test.web.servlet.MockMvc;
// import org.springframework.test.web.servlet.ResultActions;
// import org.springframework.test.web.servlet.setup.MockMvcBuilders;
// import org.springframework.web.multipart.MultipartFile;

// import ap.periskal.backend.dto.ModuleDTO;
// import ap.periskal.backend.dto.TrainingBannerAdminDTO;
// import ap.periskal.backend.dto.TrainingBannerDTO;
// import ap.periskal.backend.dto.TrainingDTO;
// import ap.periskal.backend.exception.GlobalExceptionHandler;
// import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
// import ap.periskal.backend.service.TrainingService;
// import com.fasterxml.jackson.databind.ObjectMapper;

// public class TrainingControllerTest {

//         private MockMvc mockMvc;
//         private TrainingService trainingService;
//         private static final ObjectMapper objectMapper = new ObjectMapper();

//         @BeforeEach
//         public void setUp() {
//                 trainingService = mock(TrainingService.class);
//                 TrainingController trainingController = new TrainingController(trainingService);
//                 mockMvc = MockMvcBuilders.standaloneSetup(trainingController)
//                                 .setControllerAdvice(new GlobalExceptionHandler())
//                                 .build();
//         }

//         // region GET Tests

//         @Test
//         void givenExistingTrainings_whenGetAllTraining_thenReturnsTrainings() throws Exception {
//                 TrainingBannerAdminDTO training1 = createTrainingBannerAdminDTO(1L, true, "Training 1 English",
//                                 "Description of Training 1 in English", "Training 1 Nederlands",
//                                 "Beschrijving van Training 1 in het Nederlands", "Training 1 Deutsch",
//                                 "Beschreibung von Training 1 auf Deutsch", "Formation 1 Français",
//                                 "Description de la formation 1 en français", "");
//                 TrainingBannerAdminDTO training2 = createTrainingBannerAdminDTO(2L, true, "Training 2 English",
//                                 "Description of Training 2 in English", "Training 2 Nederlands",
//                                 "Beschrijving van Training 2 in het Nederlands", "Training 2 Deutsch",
//                                 "Beschreibung von Training 2 auf Deutsch", "Formation 2 Français",
//                                 "Description de la formation 2 en français", "");
//                 List<TrainingBannerAdminDTO> trainings = Arrays.asList(training1, training2);
//                 when(trainingService.getAllTraining()).thenReturn(trainings);

//                 ResultActions result = mockMvc.perform(get("/training"));

//                 result.andExpect(status().isOk())
//                                 .andExpect(content().contentType(MediaType.APPLICATION_JSON))
//                                 .andExpect(jsonPath("$[0].id").value(1))
//                                 .andExpect(jsonPath("$[0].nameEnglish").value("Training 1 English"))
//                                 .andExpect(jsonPath("$[0].descriptionEnglish")
//                                                 .value("Description of Training 1 in English"))
//                                 .andExpect(jsonPath("$[0].active").value(true))
//                                 .andExpect(jsonPath("$[1].id").value(2))
//                                 .andExpect(jsonPath("$[1].nameEnglish").value("Training 2 English"))
//                                 .andExpect(jsonPath("$[1].descriptionEnglish")
//                                                 .value("Description of Training 2 in English"))
//                                 .andExpect(jsonPath("$[1].active").value(true));
//                 verify(trainingService).getAllTraining();
//         }

//         @Test
//         void givenNoTrainings_whenGetAllTraining_thenReturnsNotFound() throws Exception {
//                 String errorMessage = "No trainings found.";
//                 when(trainingService.getAllTraining()).thenThrow(new TrainingNotFoundException(errorMessage));

//                 ResultActions result = mockMvc.perform(get("/training"));

//                 result.andExpect(status().isNotFound())
//                                 .andExpect(jsonPath("$.message").value(errorMessage));
//                 verify(trainingService).getAllTraining();
//         }

//         @Test
//         void givenValidId_whenGetTraining_thenReturnsTraining() throws Exception {
//                 Long id = 1L;
//                 TrainingBannerAdminDTO training = createTrainingBannerAdminDTO(id, true, "Training 1 English",
//                                 "Description of Training 1 in English", "Training 1 Nederlands",
//                                 "Beschrijving van Training 1 in het Nederlands", "Training 1 Deutsch",
//                                 "Beschreibung von Training 1 auf Deutsch", "Formation 1 Français",
//                                 "Description de la formation 1 en français", "");
//                 when(trainingService.getTraining(id)).thenReturn(training);

//                 ResultActions result = mockMvc.perform(get("/training/{id}", id));

//                 result.andExpect(status().isOk())
//                                 .andExpect(content().contentType(MediaType.APPLICATION_JSON))
//                                 .andExpect(jsonPath("$.id").value(1))
//                                 .andExpect(jsonPath("$.nameEnglish").value("Training 1 English"))
//                                 .andExpect(jsonPath("$.descriptionEnglish")
//                                                 .value("Description of Training 1 in English"))
//                                 .andExpect(jsonPath("$.active").value(true));
//                 verify(trainingService).getTraining(id);
//         }

//         @Test
//         void givenInvalidId_whenGetTraining_thenReturnsNotFound() throws Exception {
//                 Long id = 999L;
//                 String errorMessage = "Cannot find training with id: " + id;
//                 when(trainingService.getTraining(id)).thenThrow(new TrainingNotFoundException(errorMessage));

//                 ResultActions result = mockMvc.perform(get("/training/{id}", id));

//                 result.andExpect(status().isNotFound())
//                                 .andExpect(jsonPath("$.message").value(errorMessage));
//                 verify(trainingService).getTraining(id);
//         }

//         @Test
//         void givenActiveTrainings_whenGetActiveTrainingForUser_thenReturnsActiveTrainings()
//                         throws Exception {

//                 TrainingBannerDTO training1 = createTrainingBannerDTO(1L, true, "Training 1 English",
//                                 "Description of Training 1 in English", "");
//                 TrainingBannerDTO training2 = createTrainingBannerDTO(2L, true, "Training 2 English",
//                                 "Description of Training 2 in English", "");
//                 List<TrainingBannerDTO> activeTrainings = Arrays.asList(training1,
//                                 training2);
//                 when(trainingService.getActiveTrainingsForUser("en", "testClient")).thenReturn(activeTrainings);

//                 Principal mockPrincipal = () -> "testClient";
//                 ResultActions result = mockMvc.perform(get("/training/active")
//                                 .header("Accept-Language", "en")
//                                 .principal(mockPrincipal));

//                 result.andExpect(status().isOk())
//                                 .andExpect(content().contentType(MediaType.APPLICATION_JSON))
//                                 .andExpect(jsonPath("$[0].id").value(1))
//                                 .andExpect(jsonPath("$[0].name").value("Training 1 English"))
//                                 .andExpect(jsonPath("$[0].description").value("Description of Training 1 in English"))
//                                 .andExpect(jsonPath("$[0].active").value(true))
//                                 .andExpect(jsonPath("$[1].id").value(2))
//                                 .andExpect(jsonPath("$[1].name").value("Training 2 English"))
//                                 .andExpect(jsonPath("$[1].description").value("Description of Training 2 in English"))
//                                 .andExpect(jsonPath("$[1].active").value(true));
//                 verify(trainingService).getActiveTrainingsForUser("en", "testClient");
//         }

//         @Test
//         void givenActiveTraining_whenGetActiveTrainingForUser_thenReturnsActiveTraining()
//                         throws Exception {

//                 TrainingBannerDTO training1 = createTrainingBannerDTO(1L, true, "Training 1 English",
//                                 "Description of Training 1 in English", "");

//                 when(trainingService.getActiveTrainingForUser(1L, "en", "testClient")).thenReturn(training1);

//                 Principal mockPrincipal = () -> "testClient";
//                 ResultActions result = mockMvc.perform(get("/training/active/1")
//                                 .header("Accept-Language", "en")
//                                 .principal(mockPrincipal));

//                 result.andExpect(status().isOk())
//                                 .andExpect(content().contentType(MediaType.APPLICATION_JSON))
//                                 .andExpect(jsonPath("$.id").value(1L))
//                                 .andExpect(jsonPath("$.name").value("Training 1 English"))
//                                 .andExpect(jsonPath("$.description").value("Description of Training 1 in English"))
//                                 .andExpect(jsonPath("$.active").value(true));
//                 verify(trainingService).getActiveTrainingForUser(1L, "en", "testClient");
//         }

//         @Test
//         void givenNoActiveTrainings_whenGetActiveTrainingForUser_thenReturnsNotFound()
//                         throws Exception {
//                 String errorMessage = "No active trainings found.";
//                 when(trainingService.getActiveTrainingsForUser("en", "testClient"))
//                                 .thenThrow(new TrainingNotFoundException(errorMessage));

//                 Principal mockPrincipal = () -> "testClient";
//                 ResultActions result = mockMvc.perform(get("/training/active")
//                                 .header("Accept-Language", "en")
//                                 .principal(mockPrincipal));

//                 result.andExpect(status().isNotFound())
//                                 .andExpect(jsonPath("$.message").value(errorMessage));
//                 verify(trainingService).getActiveTrainingsForUser("en", "testClient");
//         }

//         // endregion
//         // region POST Tests

//         @Test
//         void givenValidTrainingWithoutFile_whenCreateTraining_thenReturnsCreated()
//                         throws Exception {
//                 TrainingDTO inputTraining = createTrainingDTO(null, false, "New Training",
//                                 "Description of new training", "",
//                                 null, null, null, null, null, null, null);
//                 TrainingDTO savedTraining = createTrainingDTO(1L, false, "New Training",
//                                 "Description of new training",
//                                 "",
//                                 null, null, null, null, null, null, null);
//                 when(trainingService.createTraining(any(TrainingDTO.class),
//                                 isNull(), anyMap())).thenReturn(savedTraining);

//                 MockMultipartFile trainingPart = new MockMultipartFile("training", "",
//                                 "application/json",
//                                 objectMapper.writeValueAsString(inputTraining).getBytes());

//                 ResultActions result = mockMvc.perform(multipart("/training")
//                                 .file(trainingPart)
//                                 .contentType(MediaType.MULTIPART_FORM_DATA));

//                 result.andExpect(status().isCreated())
//                                 .andExpect(content().contentType(MediaType.APPLICATION_JSON))
//                                 .andExpect(jsonPath("$.id").value(1))
//                                 .andExpect(jsonPath("$.nameEnglish").value("New Training"))
//                                 .andExpect(jsonPath("$.descriptionEnglish").value("Description of new training"))
//                                 .andExpect(jsonPath("$.active").value(false));
//                 verify(trainingService).createTraining(any(TrainingDTO.class), isNull(), anyMap());
//         }

//         @Test
//         void givenValidTrainingWithFile_whenCreateTraining_thenReturnsCreated()
//                         throws Exception {
//                 TrainingDTO inputTraining = createTrainingDTO(null, false, "New Training",
//                                 "Description of new training", "",
//                                 null, null, null, null, null, null, null);
//                 TrainingDTO savedTraining = createTrainingDTO(1L, false, "New Training",
//                                 "Description of new training",
//                                 "",
//                                 null, null, null, null, null, null, null);
//                 MockMultipartFile imageFile = new MockMultipartFile("imageFile", "image.jpg",
//                                 "image/jpeg",
//                                 "fake image content".getBytes());
//                 when(trainingService.createTraining(any(TrainingDTO.class),
//                                 any(MultipartFile.class), anyMap()))
//                                 .thenReturn(savedTraining);

//                 MockMultipartFile trainingPart = new MockMultipartFile("training", "",
//                                 "application/json",
//                                 objectMapper.writeValueAsString(inputTraining).getBytes());

//                 ResultActions result = mockMvc.perform(multipart("/training")
//                                 .file(trainingPart)
//                                 .file(imageFile)
//                                 .contentType(MediaType.MULTIPART_FORM_DATA));

//                 result.andExpect(status().isCreated())
//                                 .andExpect(content().contentType(MediaType.APPLICATION_JSON))
//                                 .andExpect(jsonPath("$.id").value(1))
//                                 .andExpect(jsonPath("$.nameEnglish").value("New Training"))
//                                 .andExpect(jsonPath("$.descriptionEnglish").value("Description of new training"))
//                                 .andExpect(jsonPath("$.active").value(false));
//                 verify(trainingService).createTraining(any(TrainingDTO.class),
//                                 any(MultipartFile.class), anyMap());
//         }

//         // endregion
//         // region PUT Tests

//         @Test
//         void givenValidTraining_whenUpdateTraining_thenReturnsUpdatedTraining() throws Exception {
//                 Long id = 1L;
//                 TrainingDTO inputTraining = createTrainingDTO(id, false, "Updated Training", "Updated Description", "",
//                                 null,
//                                 null, null, null, null, null, null);
//                 TrainingDTO updatedTraining = createTrainingDTO(id, false, "Updated Training", "Updated Description",
//                                 "", null,
//                                 null, null, null, null, null, null);
//                 when(trainingService.updateTraining(eq(id), any(TrainingDTO.class), isNull()))
//                                 .thenReturn(updatedTraining);

//                 MockMultipartFile trainingPart = new MockMultipartFile("training", "", "application/json",
//                                 objectMapper.writeValueAsString(inputTraining).getBytes());

//                 ResultActions result = mockMvc.perform(multipart(HttpMethod.PUT, "/training/{id}", id)
//                                 .file(trainingPart)
//                                 .contentType(MediaType.MULTIPART_FORM_DATA));

//                 result.andExpect(status().isOk())
//                                 .andExpect(content().contentType(MediaType.APPLICATION_JSON))
//                                 .andExpect(jsonPath("$.id").value(1))
//                                 .andExpect(jsonPath("$.nameEnglish").value("Updated Training"))
//                                 .andExpect(jsonPath("$.descriptionEnglish").value("Updated Description"))
//                                 .andExpect(jsonPath("$.active").value(false));
//                 verify(trainingService).updateTraining(eq(id), any(TrainingDTO.class), isNull());
//         }

//         @Test
//         void givenInvalidId_whenUpdateTraining_thenReturnsNotFound() throws Exception {
//                 Long id = 999L;
//                 String errorMessage = "Training with ID " + id + " not found";
//                 TrainingDTO inputTraining = createTrainingDTO(id, false, "Updated Training", "Updated Description", "",
//                                 null,
//                                 null, null, null, null, null, null);

//                 when(trainingService.updateTraining(eq(id), any(TrainingDTO.class), isNull()))
//                                 .thenThrow(new TrainingNotFoundException(errorMessage));

//                 MockMultipartFile trainingPart = new MockMultipartFile("training", "", "application/json",
//                                 objectMapper.writeValueAsString(inputTraining).getBytes());

//                 ResultActions result = mockMvc.perform(multipart(HttpMethod.PUT, "/training/{id}", id)
//                                 .file(trainingPart)
//                                 .contentType(MediaType.MULTIPART_FORM_DATA));

//                 result.andExpect(status().isNotFound())
//                                 .andExpect(jsonPath("$.message").value(errorMessage));
//                 verify(trainingService).updateTraining(eq(id), any(TrainingDTO.class), isNull());
//         }

//         // endregion
//         // region Helper Methods

//         private TrainingBannerAdminDTO createTrainingBannerAdminDTO(Long id, boolean active, String nameEnglish,
//                         String descriptionEnglish, String nameDutch, String descriptionDutch, String nameGerman,
//                         String descriptionGerman, String nameFrench, String descriptionFrench, String bannerBase64) {
//                 return TrainingBannerAdminDTO.builder()
//                                 .id(id)
//                                 .active(active)
//                                 .nameEnglish(nameEnglish)
//                                 .descriptionEnglish(descriptionEnglish)
//                                 .nameDutch(nameDutch)
//                                 .descriptionDutch(descriptionDutch)
//                                 .nameGerman(nameGerman)
//                                 .descriptionGerman(descriptionGerman)
//                                 .nameFrench(nameFrench)
//                                 .descriptionFrench(descriptionFrench)
//                                 .bannerBase64(bannerBase64)
//                                 .build();
//         }

//         private TrainingBannerDTO createTrainingBannerDTO(Long id, boolean active, String name, String description,
//                         String bannerBase64) {
//                 return TrainingBannerDTO.builder()
//                                 .id(id)
//                                 .active(active)
//                                 .name(name)
//                                 .description(description)
//                                 .bannerBase64(bannerBase64)
//                                 .build();
//         }

//         private TrainingDTO createTrainingDTO(Long id, boolean active, String nameEnglish, String descriptionEnglish,
//                         String bannerPath, String nameDutch, String descriptionDutch, String nameGerman,
//                         String descriptionGerman,
//                         String nameFrench, String descriptionFrench, List<ModuleDTO> modules) {
//                 return TrainingDTO.builder()
//                                 .id(id)
//                                 .active(active)
//                                 .nameEnglish(nameEnglish)
//                                 .descriptionEnglish(descriptionEnglish)
//                                 .nameDutch(nameDutch)
//                                 .descriptionDutch(descriptionDutch)
//                                 .nameGerman(nameGerman)
//                                 .descriptionGerman(descriptionGerman)
//                                 .nameFrench(nameFrench)
//                                 .descriptionFrench(descriptionFrench)
//                                 .modules(modules)
//                                 .build();
//         }
//         // endregion
// }