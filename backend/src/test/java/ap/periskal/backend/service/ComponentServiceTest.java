// package ap.periskal.backend.service;

// import ap.periskal.backend.dto.ComponentDTO;
// import ap.periskal.backend.dto.ComponentShowAdminDTO;
// import ap.periskal.backend.dto.ComponentShowDTO;
// import ap.periskal.backend.dto.EditComponentDTO;
// import ap.periskal.backend.exception.notfound.ComponentNotFoundException;
// import ap.periskal.backend.exception.notfound.ModuleNotFoundException;
// import ap.periskal.backend.exception.validation.UnsupportedLanguageException;
// import ap.periskal.backend.model.Component;
// import ap.periskal.backend.model.Module;
// import ap.periskal.backend.model.Training;
// import ap.periskal.backend.model.User;
// import ap.periskal.backend.repository.ComponentRepository;
// import ap.periskal.backend.repository.ModuleRepository;
// import ap.periskal.backend.repository.TrainingRepository;
// import ap.periskal.backend.repository.UserRepository;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.params.ParameterizedTest;
// import org.junit.jupiter.params.provider.ValueSource;
// import org.mockito.MockedStatic;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.test.context.ActiveProfiles;
// import org.springframework.test.context.TestConstructor;
// import org.springframework.transaction.annotation.Transactional;
// import org.springframework.web.multipart.MultipartFile;

// import java.nio.file.Files;
// import java.nio.file.Paths;
// import java.util.Base64;
// import java.util.List;
// import java.util.Map;

// import static org.assertj.core.api.Assertions.assertThat;
// import static org.assertj.core.api.Assertions.assertThatThrownBy;
// import static org.mockito.ArgumentMatchers.anyString;
// import static org.mockito.ArgumentMatchers.eq;
// import static org.mockito.ArgumentMatchers.isNull;
// import static org.mockito.Mockito.mock;
// import static org.mockito.Mockito.mockStatic;

// @SpringBootTest
// @ActiveProfiles("test")
// @TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
// @Transactional
// public class ComponentServiceTest {

//         private final ComponentService componentService;
//         private final ComponentRepository componentRepository;
//         private final ModuleRepository moduleRepository;
//         private final TrainingRepository trainingRepository;
//         private final UserRepository userRepository;

//         private Training training;
//         private Module module;

//         public ComponentServiceTest(ComponentService componentService, ComponentRepository componentRepository,
//                         ModuleRepository moduleRepository, TrainingRepository trainingRepository,
//                         UserRepository userRepository) {
//                 this.componentService = componentService;
//                 this.componentRepository = componentRepository;
//                 this.moduleRepository = moduleRepository;
//                 this.trainingRepository = trainingRepository;
//                 this.userRepository = userRepository;
//         }

//         @BeforeEach
//         void setUp() {
//                 componentRepository.deleteAll();
//                 moduleRepository.deleteAll();
//                 trainingRepository.deleteAll();
//                 userRepository.deleteAll();

//                 training = createTraining("Test Training", "Description of Test Training");
//                 training = trainingRepository.save(training);

//                 module = createModule("Test Module", "Description of Test Module", training);
//                 module = moduleRepository.save(module);

//                 User user = new User();
//                 user.setUserId("testClient");
//                 user = userRepository.save(user);

//                 componentRepository.saveAll(List.of(
//                                 createComponent("Component 1 EN", "Component 1 NL", "Component 1 DE", "Component 1 FR",
//                                                 true, module,
//                                                 null, null),
//                                 createComponent("Component 2 EN", "Component 2 NL", "Component 2 DE", "Component 2 FR",
//                                                 false, module,
//                                                 null, null)));
//         }

//         // region --- Creation Tests ---

//         @Test
//         void givenValidComponentData_whenCreateComponent_thenReturnCreatedComponent() {
//                 ComponentDTO componentDTO = ComponentDTO.builder()
//                                 .textEnglish("New Component")
//                                 .active(true)
//                                 .moduleId(module.getId())
//                                 .build();

//                 ComponentDTO response = componentService.createComponent(componentDTO);

//                 assertThat(response).isNotNull();
//                 assertThat(response.getId()).isNotNull();
//                 assertThat(response.getTextEnglish()).isEqualTo("New Component");
//                 assertThat(response.isActive()).isTrue();
//                 assertThat(response.getModuleId()).isEqualTo(module.getId());
//         }

//         @Test
//         void givenComponentDataWithAllFields_whenCreateComponent_thenReturnCreatedComponent() {
//                 ComponentDTO componentDTO = ComponentDTO.builder()
//                                 .textEnglish("New EN")
//                                 .textDutch("New NL")
//                                 .textGerman("New DE")
//                                 .textFrench("New FR")
//                                 .active(true)
//                                 .imagePathEnglish("/img/en.jpg")
//                                 .videoPathDutch("/vid/nl.mp4")
//                                 .moduleId(module.getId())
//                                 .build();

//                 ComponentDTO response = componentService.createComponent(componentDTO);

//                 assertThat(response).isNotNull();
//                 assertThat(response.getTextEnglish()).isEqualTo("New EN");
//                 assertThat(response.getTextDutch()).isEqualTo("New NL");
//                 assertThat(response.getTextGerman()).isEqualTo("New DE");
//                 assertThat(response.getTextFrench()).isEqualTo("New FR");
//                 assertThat(response.getImagePathEnglish()).isEqualTo("/img/en.jpg");
//                 assertThat(response.getVideoPathDutch()).isEqualTo("/vid/nl.mp4");
//         }

//         @Test
//         void givenInvalidModuleId_whenCreateComponent_thenThrowModuleNotFoundException() {
//                 ComponentDTO componentDTO = ComponentDTO.builder()
//                                 .textEnglish("New Component")
//                                 .active(true)
//                                 .moduleId(999L)
//                                 .build();

//                 assertThatThrownBy(() -> componentService.createComponent(componentDTO))
//                                 .isInstanceOf(ModuleNotFoundException.class)
//                                 .hasMessage("Module not found with ID: 999");
//         }

//         // endregion
//         // region --- Update Tests ---

//         @Test
//         void givenExistingComponentIdAndUpdatedData_whenUpdateComponent_thenReturnUpdatedComponent() {
//                 Component existingComponent = componentRepository.findAll().get(0);
//                 ComponentDTO updateDTO = ComponentDTO.builder()
//                                 .id(existingComponent.getId())
//                                 .textEnglish("Updated Text")
//                                 .active(false)
//                                 .moduleId(module.getId())
//                                 .build();

//                 ComponentDTO response = componentService.updateComponent(updateDTO);

//                 assertThat(response).isNotNull();
//                 assertThat(response.getId()).isEqualTo(existingComponent.getId());
//                 assertThat(response.getTextEnglish()).isEqualTo("Updated Text");
//                 assertThat(response.isActive()).isFalse();
//                 assertThat(response.getModuleId()).isEqualTo(module.getId());

//                 Component updatedComponent = componentRepository.findById(existingComponent.getId()).orElseThrow();
//                 assertThat(updatedComponent.getTextEnglish()).isEqualTo("Updated Text");
//                 assertThat(updatedComponent.getActive()).isFalse();
//         }

//         @Test
//         void givenInvalidComponentId_whenUpdateComponent_thenThrowComponentNotFoundException() {
//                 ComponentDTO componentDTO = ComponentDTO.builder()
//                                 .id(999L)
//                                 .textEnglish("Updated Text")
//                                 .active(true)
//                                 .moduleId(module.getId())
//                                 .build();

//                 assertThatThrownBy(() -> componentService.updateComponent(componentDTO))
//                                 .isInstanceOf(ComponentNotFoundException.class)
//                                 .hasMessage("Component not found with ID: 999");
//         }

//         // endregion
//         // region --- Getter Tests ---

//         @ParameterizedTest
//         @ValueSource(strings = { "en", "nl", "de", "fr" })
//         void givenModuleIdAndLanguageCode_whenGetComponentsByModule_thenReturnComponentsInCorrectLanguage(
//                         String langCode) {
//                 String expectedText1 = switch (langCode) {
//                         case "en" -> "Component 1 EN";
//                         case "nl" -> "Component 1 NL";
//                         case "de" -> "Component 1 DE";
//                         case "fr" -> "Component 1 FR";
//                         default -> throw new IllegalArgumentException("Unsupported language code: " +
//                                         langCode);
//                 };

//                 List<ComponentShowDTO> components = componentService.getActiveComponentsByModule(module.getId(),
//                                 "testClient",
//                                 langCode);

//                 assertThat(components).hasSize(1);
//                 assertThat(components).extracting(ComponentShowDTO::getText)
//                                 .containsExactlyInAnyOrder(expectedText1);
//         }

//         @Test
//         void givenUnsupportedLanguage_whenGetComponentsByModule_thenThrowUnsupportedLanguageException() {
//                 assertThatThrownBy(
//                                 () -> componentService.getActiveComponentsByModule(module.getId(), "testClient", "es"))
//                                 .isInstanceOf(UnsupportedLanguageException.class)
//                                 .hasMessage("Unsupported language: es");
//         }

//         @Test
//         void givenModuleIdWithNoComponents_whenGetComponentsByModule_thenThrowComponentNotFoundException() {
//                 Module newModule = createModule("Empty Module", "No components", training);
//                 Module savedModule = moduleRepository.save(newModule);

//                 assertThatThrownBy(() -> componentService.getActiveComponentsByModule(savedModule.getId(), "testClient",
//                                 "en"))
//                                 .isInstanceOf(ComponentNotFoundException.class)
//                                 .hasMessage("No components found for module ID: " + savedModule.getId());
//         }

//         @Test
//         void givenExistingComponentId_whenGetComponent_thenReturnComponent() {
//                 Component existingComponent = componentRepository.findAll().get(0);
//                 String expectedText = "Component 1 EN";

//                 EditComponentDTO response = componentService.getComponent(existingComponent.getId());

//                 assertThat(response).isNotNull();
//                 assertThat(response.getId()).isEqualTo(existingComponent.getId());
//                 assertThat(response.getTextEnglish()).isEqualTo(expectedText);
//                 assertThat(response.getModuleId()).isEqualTo(module.getId());
//         }

//         @Test
//         void givenNonExistingComponentId_whenGetComponent_thenThrowComponentNotFoundException() {
//                 Long nonExistingId = 999L;

//                 assertThatThrownBy(() -> componentService.getComponent(nonExistingId))
//                                 .isInstanceOf(ComponentNotFoundException.class)
//                                 .hasMessage("Component not found with ID: 999");
//         }

//         @Test
//         void givenComponentWithImagePath_whenGetComponent_thenReturnComponentWithBase64Image() {
//                 Component component = componentRepository.findAll().get(0);
//                 String imagePath = "/test/image.jpg";
//                 component.setImagePathEnglish(imagePath);
//                 componentRepository.save(component);

//                 byte[] mockImageBytes = "mock image".getBytes();
//                 try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
//                         mockedFiles.when(() -> Files.readAllBytes(Paths.get(imagePath))).thenReturn(mockImageBytes);

//                         EditComponentDTO response = componentService.getComponent(component.getId());

//                         String expectedBase64 = "data:image/jpeg;base64,"
//                                         + Base64.getEncoder().encodeToString(mockImageBytes);
//                         assertThat(response.getBase64MediaEnglish()).isEqualTo(expectedBase64);
//                         assertThat(response.getMediaType()).isEqualTo("image/jpeg");
//                 }
//         }

//         @Test
//         void givenComponentWithVideoPath_whenGetComponent_thenReturnComponentWithBase64Video() {
//                 Component component = componentRepository.findAll().get(0);
//                 String videoPath = "/test/video.mp4";
//                 component.setVideoPathEnglish(videoPath);
//                 componentRepository.save(component);

//                 byte[] mockVideoBytes = "mock video".getBytes();
//                 try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
//                         mockedFiles.when(() -> Files.readAllBytes(Paths.get(videoPath))).thenReturn(mockVideoBytes);

//                         EditComponentDTO response = componentService.getComponent(component.getId());

//                         String expectedBase64 = "data:video/mp4;base64,"
//                                         + Base64.getEncoder().encodeToString(mockVideoBytes);
//                         assertThat(response.getBase64MediaEnglish()).isEqualTo(expectedBase64);
//                         assertThat(response.getMediaType()).isEqualTo("video/mp4");
//                 }
//         }

//         @Test
//         void givenModuleWithInactiveComponents_whenGetActiveComponentsByModule_thenFilterOutInactiveComponents() {
//                 List<ComponentShowDTO> components = componentService.getActiveComponentsByModule(module.getId(),
//                                 "testClient", "en");
//                 assertThat(components).hasSize(1);
//                 assertThat(components.get(0).getText()).isEqualTo("Component 1 EN");
//         }

//         @Test
//         void givenModuleWithComponents_whenGetComponentsByModule_thenReturnComponentShowAdminDTOList() {
//                 List<ComponentShowAdminDTO> response = componentService.getComponentsByModule(module.getId());

//                 assertThat(response).isNotEmpty();
//                 assertThat(response.get(0).getModuleId()).isEqualTo(module.getId());
//         }

//         @Test
//         void givenModuleWithoutComponents_whenGetComponentsByModule_thenThrowComponentNotFoundException() {
//                 Module emptyModule = createModule("Empty Module", "No components", training);
//                 moduleRepository.save(emptyModule);

//                 assertThatThrownBy(() -> componentService.getComponentsByModule(emptyModule.getId()))
//                                 .isInstanceOf(ComponentNotFoundException.class)
//                                 .hasMessage("No components found for module ID: " + emptyModule.getId());
//         }

//         @Test
//         void givenComponentWithVideo_whenConvertToAdminDTO_thenReturnBase64EncodedVideo() {

//                 Component component = componentRepository.findAll().get(0);
//                 component.setImagePathEnglish(null);
//                 component.setVideoPathEnglish("/test/video.mp4");
//                 componentRepository.save(component);

//                 byte[] mockVideoBytes = "mock video".getBytes();

//                 try (MockedStatic<Files> mockedFiles = mockStatic(Files.class);
//                                 MockedStatic<GlobalService> mockedGlobalService = mockStatic(GlobalService.class)) {

//                         mockedFiles.when(() -> Files.readAllBytes(Paths.get("/test/video.mp4")))
//                                         .thenReturn(mockVideoBytes);

//                         mockedGlobalService.when(() -> GlobalService.isVideoFile("/test/video.mp4")).thenReturn(true);

//                         ComponentShowAdminDTO response = componentService.convertToAdminDTO(component);

//                         assertThat(response.getBase64MediaEnglish()).isEqualTo(
//                                         "data:video/mp4;base64," + Base64.getEncoder().encodeToString(mockVideoBytes));
//                 }
//         }

//         @Test
//         void givenComponentWithImage_whenConvertToAdminDTO_thenReturnBase64EncodedImage() {

//                 Component component = componentRepository.findAll().get(0);
//                 component.setVideoPathEnglish(null);
//                 component.setImagePathEnglish("/test/image.jpg");
//                 componentRepository.save(component);

//                 byte[] mockImageBytes = "mock image".getBytes();

//                 try (MockedStatic<Files> mockedFiles = mockStatic(Files.class);
//                                 MockedStatic<GlobalService> mockedGlobalService = mockStatic(GlobalService.class)) {

//                         mockedFiles.when(() -> Files.readAllBytes(Paths.get("/test/image.jpg")))
//                                         .thenReturn(mockImageBytes);

//                         mockedGlobalService.when(() -> GlobalService.isImageFile("/test/image.jpg")).thenReturn(true);

//                         ComponentShowAdminDTO response = componentService.convertToAdminDTO(component);

//                         assertThat(response.getBase64MediaEnglish()).isEqualTo(
//                                         "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(mockImageBytes));
//                 }
//         }

//         @Test
//         void givenComponentWithAllMedia_whenConvertToAdminDTO_thenReturnBase64EncodedMedia() {

//                 Module mockModule = new Module();
//                 mockModule.setId(1L);

//                 Component component = new Component();
//                 component.setImagePathDutch("/test/dutch_image.jpg");
//                 component.setVideoPathDutch(null);
//                 component.setImagePathGerman("/test/german_image.jpg");
//                 component.setVideoPathGerman(null);
//                 component.setImagePathFrench("/test/french_image.jpg");
//                 component.setVideoPathFrench(null);
//                 component.setImagePathEnglish("/test/english_image.jpg");
//                 component.setVideoPathEnglish(null);
//                 component.setModule(mockModule);

//                 byte[] mockImageBytes = "mock image".getBytes();

//                 try (MockedStatic<Files> mockedFiles = mockStatic(Files.class);
//                                 MockedStatic<GlobalService> mockedGlobalService = mockStatic(GlobalService.class)) {

//                         mockedFiles.when(() -> Files.readAllBytes(Paths.get("/test/dutch_image.jpg")))
//                                         .thenReturn(mockImageBytes);
//                         mockedFiles.when(() -> Files.readAllBytes(Paths.get("/test/german_image.jpg")))
//                                         .thenReturn(mockImageBytes);
//                         mockedFiles.when(() -> Files.readAllBytes(Paths.get("/test/french_image.jpg")))
//                                         .thenReturn(mockImageBytes);
//                         mockedFiles.when(() -> Files.readAllBytes(Paths.get("/test/english_image.jpg")))
//                                         .thenReturn(mockImageBytes);

//                         mockedGlobalService.when(() -> GlobalService.isImageFile("/test/dutch_image.jpg"))
//                                         .thenReturn(true);
//                         mockedGlobalService.when(() -> GlobalService.isImageFile("/test/german_image.jpg"))
//                                         .thenReturn(true);
//                         mockedGlobalService.when(() -> GlobalService.isImageFile("/test/french_image.jpg"))
//                                         .thenReturn(true);
//                         mockedGlobalService.when(() -> GlobalService.isImageFile("/test/english_image.jpg"))
//                                         .thenReturn(true);

//                         ComponentShowAdminDTO response = componentService.convertToAdminDTO(component);

//                         assertThat(response.getBase64MediaDutch())
//                                         .isEqualTo("data:image/jpeg;base64,"
//                                                         + Base64.getEncoder().encodeToString(mockImageBytes));
//                         assertThat(response.getBase64MediaGerman())
//                                         .isEqualTo("data:image/jpeg;base64,"
//                                                         + Base64.getEncoder().encodeToString(mockImageBytes));
//                         assertThat(response.getBase64MediaFrench())
//                                         .isEqualTo("data:image/jpeg;base64,"
//                                                         + Base64.getEncoder().encodeToString(mockImageBytes));
//                         assertThat(response.getBase64MediaEnglish())
//                                         .isEqualTo("data:image/jpeg;base64,"
//                                                         + Base64.getEncoder().encodeToString(mockImageBytes));
//                 }
//         }

//         @Test
//         void getActiveComponentsByModule_userNotFound_progressMapIsEmpty() {

//                 List<ComponentShowDTO> result = componentService.getActiveComponentsByModule(
//                                 module.getId(), "unknownUser", "en");

//                 assertThat(result).isNotEmpty();
//                 assertThat(result).allSatisfy(dto -> {
//                         assertThat(dto.getActive()).isTrue();
//                         assertThat(dto.getProgress()).isFalse();
//                 });
//         }

//         // endregion
//         // region --- Media Test ---

//         @Test
//         void givenMediaFiles_whenSaveComponentMedia_thenReturnMediaPaths() {
//                 MultipartFile mockImageFile = mock(MultipartFile.class);
//                 MultipartFile mockVideoFile = mock(MultipartFile.class);

//                 try (MockedStatic<GlobalService> mockedGlobalService = mockStatic(GlobalService.class)) {
//                         mockedGlobalService
//                                         .when(() -> GlobalService.saveMedia(eq(mockImageFile), isNull(), anyString(),
//                                                         anyString(),
//                                                         eq("English")))
//                                         .thenReturn(Map.of("imagePathEnglish", "/path/to/image.jpg"));
//                         mockedGlobalService
//                                         .when(() -> GlobalService.saveMedia(isNull(), eq(mockVideoFile), anyString(),
//                                                         anyString(),
//                                                         eq("Dutch")))
//                                         .thenReturn(Map.of("videoPathDutch", "/path/to/video.mp4"));
//                         mockedGlobalService
//                                         .when(() -> GlobalService.saveMedia(isNull(), isNull(), anyString(),
//                                                         anyString(), eq("German")))
//                                         .thenReturn(Map.of());
//                         mockedGlobalService
//                                         .when(() -> GlobalService.saveMedia(isNull(), isNull(), anyString(),
//                                                         anyString(), eq("French")))
//                                         .thenReturn(Map.of());

//                         Map<String, String> mediaPaths = componentService.saveComponentMedia(
//                                         mockImageFile, null,
//                                         null, mockVideoFile,
//                                         null, null,
//                                         null, null);

//                         assertThat(mediaPaths).containsEntry("imagePathEnglish", "/path/to/image.jpg");
//                         assertThat(mediaPaths).containsEntry("videoPathDutch", "/path/to/video.mp4");
//                         assertThat(mediaPaths).doesNotContainKey("imagePathGerman");
//                 }
//         }

//         // endregion
//         // region --- Helper Methods ---

//         private Training createTraining(String nameEnglish, String descriptionEnglish) {
//                 return Training.builder()
//                                 .active(false)
//                                 .nameEnglish(nameEnglish)
//                                 .descriptionEnglish(descriptionEnglish)
//                                 .build();
//         }

//         private Module createModule(String nameEnglish, String descriptionEnglish, Training training) {
//                 return Module.builder()
//                                 .active(true)
//                                 .nameEnglish(nameEnglish)
//                                 .descriptionEnglish(descriptionEnglish)
//                                 .training(training)
//                                 .build();
//         }

//         private Component createComponent(String textEnglish, String textDutch, String textGerman, String textFrench,
//                         boolean active, Module module, String imagePathEnglish, String videoPathEnglish) {
//                 return Component.builder()
//                                 .textEnglish(textEnglish)
//                                 .textDutch(textDutch)
//                                 .textGerman(textGerman)
//                                 .textFrench(textFrench)
//                                 .active(active)
//                                 .module(module)
//                                 .imagePathEnglish(imagePathEnglish)
//                                 .videoPathEnglish(videoPathEnglish)
//                                 .build();
//         }
//         // endregion
// }