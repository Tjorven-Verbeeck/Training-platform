// package ap.periskal.backend.controller;

// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.ArgumentMatchers.anyMap;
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
// import org.springframework.test.web.servlet.MockMvc;
// import org.springframework.test.web.servlet.ResultActions;
// import org.springframework.test.web.servlet.setup.MockMvcBuilders;

// import ap.periskal.backend.dto.ActiveModuleDTO;
// import ap.periskal.backend.dto.ModuleDTO;
// import ap.periskal.backend.exception.GlobalExceptionHandler;
// import ap.periskal.backend.exception.notfound.ModuleNotFoundException;
// import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
// import ap.periskal.backend.exception.validation.module.InvalidModuleDataException;
// import ap.periskal.backend.service.ModuleService;
// import com.fasterxml.jackson.databind.ObjectMapper;

// import org.springframework.mock.web.MockMultipartFile;

// public class ModuleControllerTest {

//         private MockMvc mockMvc;
//         private ModuleService moduleService;
//         private static final ObjectMapper objectMapper = new ObjectMapper();

//         @BeforeEach
//         public void setUp() {
//                 moduleService = mock(ModuleService.class);
//                 ModuleController moduleController = new ModuleController(moduleService);
//                 mockMvc = MockMvcBuilders.standaloneSetup(moduleController)
//                                 .setControllerAdvice(new GlobalExceptionHandler())
//                                 .build();
//         }

//         // region GET Tests

//         @Test
//         void givenValidId_whenGetModulesForTraining_thenReturnsModules() throws Exception {
//                 Long trainingId = 1L;
//                 ModuleDTO module1 = createModuleDTO(1L, "Module 1", "Description 1", trainingId, false);
//                 ModuleDTO module2 = createModuleDTO(2L, "Module 2", "Description 2", trainingId, false);
//                 List<ModuleDTO> modules = Arrays.asList(module1, module2);
//                 when(moduleService.getModulesForTraining(trainingId)).thenReturn(modules);

//                 ResultActions result = mockMvc.perform(get("/module/all/{id}", trainingId));

//                 result.andExpect(status().isOk())
//                                 .andExpect(content().contentType(MediaType.APPLICATION_JSON))
//                                 .andExpect(jsonPath("$[0].id").value(1))
//                                 .andExpect(jsonPath("$[0].nameEnglish").value("Module 1"))
//                                 .andExpect(jsonPath("$[0].descriptionEnglish").value("Description 1"))
//                                 .andExpect(jsonPath("$[0].trainingID").value(1))
//                                 .andExpect(jsonPath("$[0].active").value(false))
//                                 .andExpect(jsonPath("$[1].id").value(2))
//                                 .andExpect(jsonPath("$[1].nameEnglish").value("Module 2"))
//                                 .andExpect(jsonPath("$[1].descriptionEnglish").value("Description 2"))
//                                 .andExpect(jsonPath("$[1].trainingID").value(1))
//                                 .andExpect(jsonPath("$[1].active").value(false));
//                 verify(moduleService).getModulesForTraining(trainingId);
//         }

//         @Test
//         void givenInvalidId_whenGetModulesForTraining_thenReturnsNotFound() throws Exception {
//                 Long trainingId = 1L;
//                 String errorMessage = "No modules found for training ID: " + trainingId;
//                 when(moduleService.getModulesForTraining(trainingId))
//                                 .thenThrow(new ModuleNotFoundException(errorMessage));

//                 ResultActions result = mockMvc.perform(get("/module/all/{id}", trainingId));

//                 result.andExpect(status().isNotFound())
//                                 .andExpect(jsonPath("$.message").value(errorMessage));
//                 verify(moduleService).getModulesForTraining(trainingId);
//         }

//         @Test
//         void givenValidId_whenGetModule_thenReturnsModule() throws Exception {
//                 Long moduleId = 1L;
//                 ModuleDTO module = createModuleDTO(moduleId, "Module 1", "Description 1", 1L, false);
//                 when(moduleService.getModuleDTO(moduleId)).thenReturn(module);

//                 ResultActions result = mockMvc.perform(get("/module/{id}", moduleId));

//                 result.andExpect(status().isOk())
//                                 .andExpect(content().contentType(MediaType.APPLICATION_JSON))
//                                 .andExpect(jsonPath("$.id").value(1))
//                                 .andExpect(jsonPath("$.nameEnglish").value("Module 1"))
//                                 .andExpect(jsonPath("$.descriptionEnglish").value("Description 1"))
//                                 .andExpect(jsonPath("$.trainingID").value(1))
//                                 .andExpect(jsonPath("$.active").value(false));
//                 verify(moduleService).getModuleDTO(moduleId);
//         }

//         @Test
//         void givenInvalidId_whenGetModule_thenReturnsNotFound() throws Exception {
//                 Long moduleId = 1L;
//                 String errorMessage = "Module not found with ID: " + moduleId;
//                 when(moduleService.getModuleDTO(moduleId)).thenThrow(new ModuleNotFoundException(errorMessage));

//                 ResultActions result = mockMvc.perform(get("/module/{id}", moduleId));

//                 result.andExpect(status().isNotFound())
//                                 .andExpect(jsonPath("$.message").value(errorMessage));
//                 verify(moduleService).getModuleDTO(moduleId);
//         }

//         @Test
//         void givenValidIdAndLanguage_whenGetActiveModulesForTraining_thenReturnsActiveModules()
//                         throws Exception {
//                 Long trainingId = 1L;
//                 String language = "en";

//                 ActiveModuleDTO module1 = new ActiveModuleDTO(1L, true, "Active Module 1", "Active Description 1", 1L,
//                                 0, null);
//                 ActiveModuleDTO module2 = new ActiveModuleDTO(2L, true, "Active Module 2",
//                                 "Active Description 2", 2L, 0, null);

//                 List<ActiveModuleDTO> activeModules = Arrays.asList(module1, module2);

//                 when(moduleService.getActiveModulesForTraining(trainingId,
//                                 language, "testClient")).thenReturn(activeModules);

//                 Principal mockPrincipal = () -> "testClient";
//                 ResultActions result = mockMvc.perform(get("/module/active/{id}", trainingId)
//                                 .header("Accept-Language", language)
//                                 .principal(mockPrincipal));

//                 result.andExpect(status().isOk())
//                                 .andExpect(content().contentType(MediaType.APPLICATION_JSON))
//                                 .andExpect(jsonPath("$[0].id").value(1))
//                                 .andExpect(jsonPath("$[0].name").value("Active Module 1"))
//                                 .andExpect(jsonPath("$[0].description").value("Active Description 1"))
//                                 .andExpect(jsonPath("$[1].id").value(2))
//                                 .andExpect(jsonPath("$[1].name").value("Active Module 2"))
//                                 .andExpect(jsonPath("$[1].description").value("Active Description 2"));

//                 verify(moduleService).getActiveModulesForTraining(trainingId, language, "testClient");
//         }
//         // endregion
//         // region POST Tests

//         @Test
//         void givenValidData_whenCreateModule_thenReturnsCreated() throws Exception {
//                 ModuleDTO inputModule = createModuleDTO(null, "New Module", "New Description", 1L, false);
//                 ModuleDTO createdModule = createModuleDTO(1L, "New Module", "New Description", 1L, false);

//                 MockMultipartFile modulePart = new MockMultipartFile(
//                                 "module",
//                                 "module.json",
//                                 MediaType.APPLICATION_JSON_VALUE,
//                                 objectMapper.writeValueAsBytes(inputModule));
//                 when(moduleService.createModule(any(ModuleDTO.class), anyMap()))
//                                 .thenReturn(createdModule);

//                 mockMvc.perform(multipart("/module")
//                                 .file(modulePart)
//                                 .contentType(MediaType.MULTIPART_FORM_DATA))
//                                 .andExpect(status().isCreated())
//                                 .andExpect(content().contentType(MediaType.APPLICATION_JSON))
//                                 .andExpect(jsonPath("$.id").value(1))
//                                 .andExpect(jsonPath("$.nameEnglish").value("New Module"))
//                                 .andExpect(jsonPath("$.descriptionEnglish").value("New Description"))
//                                 .andExpect(jsonPath("$.trainingID").value(1))
//                                 .andExpect(jsonPath("$.active").value(false));

//                 verify(moduleService).createModule(any(ModuleDTO.class), anyMap());
//         }

//         @Test
//         void givenInvalidData_whenCreateModule_thenReturnsBadRequest() throws Exception {

//                 ModuleDTO invalidModule = createModuleDTO(null, null, "Description", 1L, false);
//                 String json = objectMapper.writeValueAsString(invalidModule);
//                 MockMultipartFile modulePart = new MockMultipartFile(
//                                 "module",
//                                 "module.json",
//                                 MediaType.APPLICATION_JSON_VALUE,
//                                 json.getBytes());

//                 String errorMessage = "English module name cannot be empty";
//                 when(moduleService.createModule(any(ModuleDTO.class), anyMap()))
//                                 .thenThrow(new InvalidModuleDataException(errorMessage));

//                 mockMvc.perform(multipart("/module")
//                                 .file(modulePart)
//                                 .contentType(MediaType.MULTIPART_FORM_DATA))
//                                 .andExpect(status().isBadRequest())
//                                 .andExpect(jsonPath("$.message").value(errorMessage));

//                 verify(moduleService).createModule(any(ModuleDTO.class), anyMap());
//         }

//         @Test
//         void givenInvalidTrainingId_whenCreateModule_thenReturnsNotFound() throws Exception {
//                 Long invalidTrainingId = 999L;
//                 ModuleDTO module = createModuleDTO(null, "New Module", "Description", invalidTrainingId, false);
//                 String errorMessage = "Training not found with ID: " + invalidTrainingId;

//                 when(moduleService.createModule(any(ModuleDTO.class), anyMap()))
//                                 .thenThrow(new TrainingNotFoundException(errorMessage));

//                 MockMultipartFile modulePart = new MockMultipartFile(
//                                 "module",
//                                 "module.json",
//                                 MediaType.APPLICATION_JSON_VALUE,
//                                 objectMapper.writeValueAsBytes(module));

//                 mockMvc.perform(multipart("/module")
//                                 .file(modulePart)
//                                 .contentType(MediaType.MULTIPART_FORM_DATA))
//                                 .andExpect(status().isNotFound())
//                                 .andExpect(jsonPath("$.message").value(errorMessage));

//                 verify(moduleService).createModule(any(ModuleDTO.class), anyMap());
//         }

//         // endregion

//         // region PUT Tests

//         @Test
//         void givenValidData_whenUpdateModule_thenReturnsUpdatedModule() throws Exception {
//                 ModuleDTO inputModule = createModuleDTO(1L, "Updated Module", "Updated Description", 1L, true);
//                 ModuleDTO updatedModule = createModuleDTO(1L, "Updated Module", "Updated Description", 1L, true);

//                 when(moduleService.updateModule(any(ModuleDTO.class), anyMap()))
//                                 .thenReturn(updatedModule);

//                 MockMultipartFile modulePart = new MockMultipartFile(
//                                 "module",
//                                 "module.json",
//                                 MediaType.APPLICATION_JSON_VALUE,
//                                 objectMapper.writeValueAsBytes(inputModule));

//                 mockMvc.perform(multipart(HttpMethod.PUT, "/module")
//                                 .file(modulePart)
//                                 .contentType(MediaType.MULTIPART_FORM_DATA))
//                                 .andExpect(status().isOk())
//                                 .andExpect(content().contentType(MediaType.APPLICATION_JSON))
//                                 .andExpect(jsonPath("$.id").value(1))
//                                 .andExpect(jsonPath("$.nameEnglish").value("Updated Module"))
//                                 .andExpect(jsonPath("$.descriptionEnglish").value("Updated Description"))
//                                 .andExpect(jsonPath("$.trainingID").value(1))
//                                 .andExpect(jsonPath("$.active").value(true));

//                 verify(moduleService).updateModule(any(ModuleDTO.class), anyMap());
//         }

//         @Test
//         void givenInvalidId_whenUpdateModule_thenReturnsNotFound() throws Exception {
//                 Long invalidModuleId = 999L;
//                 ModuleDTO module = createModuleDTO(invalidModuleId, "Updated Module", "Description", 1L, false);
//                 String errorMessage = "Module not found with ID: " + invalidModuleId;

//                 when(moduleService.updateModule(any(ModuleDTO.class), anyMap()))
//                                 .thenThrow(new ModuleNotFoundException(errorMessage));

//                 MockMultipartFile modulePart = new MockMultipartFile(
//                                 "module",
//                                 "module.json",
//                                 MediaType.APPLICATION_JSON_VALUE,
//                                 objectMapper.writeValueAsBytes(module));

//                 mockMvc.perform(multipart(HttpMethod.PUT, "/module")
//                                 .file(modulePart)
//                                 .contentType(MediaType.MULTIPART_FORM_DATA))
//                                 .andExpect(status().isNotFound())
//                                 .andExpect(jsonPath("$.message").value(errorMessage));

//                 verify(moduleService).updateModule(any(ModuleDTO.class), anyMap());
//         }

//         @Test
//         void givenInvalidData_whenUpdateModule_thenReturnsBadRequest() throws Exception {
//                 ModuleDTO invalidModule = createModuleDTO(1L, null, "Description", 1L, false);
//                 String errorMessage = "English module name cannot be empty";

//                 when(moduleService.updateModule(any(ModuleDTO.class), anyMap()))
//                                 .thenThrow(new InvalidModuleDataException(errorMessage));

//                 MockMultipartFile modulePart = new MockMultipartFile(
//                                 "module",
//                                 "module.json",
//                                 MediaType.APPLICATION_JSON_VALUE,
//                                 objectMapper.writeValueAsBytes(invalidModule));

//                 mockMvc.perform(multipart(HttpMethod.PUT, "/module")
//                                 .file(modulePart)
//                                 .contentType(MediaType.MULTIPART_FORM_DATA))
//                                 .andExpect(status().isBadRequest())
//                                 .andExpect(jsonPath("$.message").value(errorMessage));

//                 verify(moduleService).updateModule(any(ModuleDTO.class), anyMap());
//         }

//         // endregion
//         // Helper Methods

//         private ModuleDTO createModuleDTO(Long id, String name, String description, Long trainingId, boolean active) {
//                 return ModuleDTO.builder()
//                                 .id(id)
//                                 .nameEnglish(name)
//                                 .descriptionEnglish(description)
//                                 .trainingID(trainingId)
//                                 .active(active)
//                                 .build();
//         }
//         // endregion

// }