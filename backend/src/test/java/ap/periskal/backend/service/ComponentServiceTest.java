package ap.periskal.backend.service;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowAdminDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.exception.io.FileReadException;
import ap.periskal.backend.exception.notfound.ComponentNotFoundException;
import ap.periskal.backend.exception.notfound.ModuleNotFoundException;
import ap.periskal.backend.exception.notfound.NotFoundException;
import ap.periskal.backend.exception.validation.UnsupportedLanguageException;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.User;
import ap.periskal.backend.model.VideoStream;
import ap.periskal.backend.repository.ComponentRepository;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;
import ap.periskal.backend.repository.UserRepository;
import org.apache.commons.net.ftp.FTPSClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ComponentServiceTest {

        private ComponentService componentService;
        private ComponentRepository componentRepository;
        private ModuleRepository moduleRepository;
        private TrainingRepository trainingRepository;
        private UserRepository userRepository;
        private FtpService ftpService;

        private Training training;
        private Module module;
        private Component activeComponent;
        private Component inactiveComponent;

        @BeforeEach
        void setUp() {
                componentRepository = mock(ComponentRepository.class);
                moduleRepository = mock(ModuleRepository.class);
                trainingRepository = mock(TrainingRepository.class);
                userRepository = mock(UserRepository.class);
                ftpService = mock(FtpService.class);
                componentService = new ComponentService(componentRepository, moduleRepository, ftpService);

                training = createTraining("Test Training", "Description of Test Training");
                module = createModule("Test Module", "Description of Test Module", training);
                module.setId(1L);
                User user = new User();
                user.setUserId("testClient");
                activeComponent = createComponent(
                                "Component 1 EN", "Component 1 NL", "Component 1 DE", "Component 1 FR", true, module);
                activeComponent.setVideoPathEnglish("groep9/video1.mp4");
                inactiveComponent = createComponent(
                                "Component 2 EN", "Component 2 NL", "Component 2 DE", "Component 2 FR", false, module);

                when(trainingRepository.save(any(Training.class))).thenReturn(training);
                when(moduleRepository.save(any(Module.class))).thenReturn(module);
                when(moduleRepository.findById(module.getId())).thenReturn(Optional.of(module));
                when(moduleRepository.findById(999L)).thenReturn(Optional.empty());
                when(userRepository.save(any(User.class))).thenReturn(user);
                when(componentRepository.saveAll(anyList()))
                                .thenReturn(List.of(activeComponent, inactiveComponent));
                when(componentRepository.save(any(Component.class))).thenAnswer(invocation -> {
                        Component component = invocation.getArgument(0);
                        if (component.getId() == null) {
                                component.setId(1L);
                        }
                        return component;
                });
                when(componentRepository.findAll()).thenReturn(List.of(activeComponent, inactiveComponent));
                when(componentRepository.findById(activeComponent.getId())).thenReturn(Optional.of(activeComponent));
                when(componentRepository.findById(inactiveComponent.getId()))
                                .thenReturn(Optional.of(inactiveComponent));
                when(componentRepository.findById(999L)).thenReturn(Optional.empty());
                when(componentRepository.findByModuleId(module.getId()))
                                .thenReturn(List.of(activeComponent, inactiveComponent));
                when(componentRepository.findByModuleIdAndActiveTrue(module.getId()))
                                .thenReturn(List.of(activeComponent));
                when(componentRepository.findByModuleId(999L)).thenReturn(List.of());
                when(componentRepository.findByModuleIdAndActiveTrue(999L)).thenReturn(List.of());

                byte[] testVideoData = new byte[1024];
                for (int i = 0; i < testVideoData.length; i++) {
                        testVideoData[i] = (byte) (i % 256);
                }
                when(ftpService.getFileSize("groep9/video1.mp4")).thenReturn(1024L);
                when(ftpService.getFileStream(anyString(), anyLong()))
                                .thenReturn(new FtpStream(new ByteArrayInputStream(testVideoData),
                                                mock(FTPSClient.class)));
        }

        // region Helper Methods
        private Training createTraining(String nameEnglish, String descriptionEnglish) {
                return Training.builder()
                                .active(false)
                                .nameEnglish(nameEnglish)
                                .descriptionEnglish(descriptionEnglish)
                                .build();
        }

        private Module createModule(String nameEnglish, String descriptionEnglish, Training training) {
                return Module.builder()
                                .active(true)
                                .nameEnglish(nameEnglish)
                                .descriptionEnglish(descriptionEnglish)
                                .training(training)
                                .build();
        }

        private Component createComponent(String textEnglish, String textDutch, String textGerman, String textFrench,
                        boolean active, Module module) {
                Component component = Component.builder()
                                .textEnglish(textEnglish)
                                .textDutch(textDutch)
                                .textGerman(textGerman)
                                .textFrench(textFrench)
                                .active(active)
                                .module(module)
                                .build();
                component.setId(active ? 1L : 2L);
                return component;
        }

        // region Create Component Tests
        @Test
        void givenValidComponentData_whenCreateComponent_thenReturnCreatedComponent() {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .textEnglish("New Component")
                                .active(true)
                                .moduleId(module.getId())
                                .build();

                ComponentDTO response = componentService.createComponent(componentDTO, null, null);

                assertThat(response).isNotNull();
                assertThat(response.getId()).isNotNull();
                assertThat(response.getTextEnglish()).isEqualTo("New Component");
                assertThat(response.isActive()).isTrue();
                assertThat(response.getModuleId()).isEqualTo(module.getId());
                assertThat(response.getVideoPathEnglish()).isNull();
        }

        @Test
        void givenComponentDataWithAllFields_whenCreateComponent_thenReturnCreatedComponent() {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .textEnglish("New EN")
                                .textDutch("New NL")
                                .textGerman("New DE")
                                .textFrench("New FR")
                                .active(true)
                                .moduleId(module.getId())
                                .build();

                ComponentDTO response = componentService.createComponent(componentDTO, null, null);

                assertThat(response).isNotNull();
                assertThat(response.getTextEnglish()).isEqualTo("New EN");
                assertThat(response.getTextDutch()).isEqualTo("New NL");
                assertThat(response.getTextGerman()).isEqualTo("New DE");
                assertThat(response.getTextFrench()).isEqualTo("New FR");
                assertThat(response.isActive()).isTrue();
                assertThat(response.getModuleId()).isEqualTo(module.getId());
                assertThat(response.getVideoPathDutch()).isNull();
        }

        @Test
        void givenInvalidModuleId_whenCreateComponent_thenThrowModuleNotFoundException() {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .textEnglish("New Component")
                                .active(true)
                                .moduleId(999L)
                                .build();

                assertThatThrownBy(() -> componentService.createComponent(componentDTO, null, null))
                                .isInstanceOf(ModuleNotFoundException.class)
                                .hasMessageContaining("Module not found with ID: 999");
        }

        @Test
        void givenComponentWithImageAndVideo_whenCreateComponent_thenUploadAndSaveSuccessfully() throws IOException {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .textEnglish("New Component")
                                .active(true)
                                .moduleId(module.getId())
                                .build();

                MultipartFile mockImage = mock(MultipartFile.class);
                MultipartFile mockVideo = mock(MultipartFile.class);
                when(mockImage.isEmpty()).thenReturn(false);
                when(mockImage.getBytes()).thenReturn(new byte[] { 1, 2, 3 });
                when(mockVideo.isEmpty()).thenReturn(false);
                when(mockVideo.getOriginalFilename()).thenReturn("video.mp4");
                when(mockVideo.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[] { 4, 5, 6 }));
                when(ftpService.uploadVideo(anyString(), any(InputStream.class))).thenReturn(List.of("video.mp4"));

                Map<String, MultipartFile> images = Map.of("English", mockImage);
                Map<String, MultipartFile> videos = Map.of("English", mockVideo);

                ComponentDTO response = componentService.createComponent(componentDTO, images, videos);

                assertThat(response).isNotNull();
                assertThat(response.getTextEnglish()).isEqualTo("New Component");
                assertThat(response.getVideoPathEnglish()).isNotNull();
                assertThat(response.getVideoPathEnglish()).contains("groep9/");
        }

        @Test
        void givenImagesAndVideosForAllLanguages_whenCreateComponent_thenSaveAllMedia() throws IOException {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .textEnglish("New EN")
                                .textDutch("New NL")
                                .textGerman("New DE")
                                .textFrench("New FR")
                                .active(true)
                                .moduleId(module.getId())
                                .build();

                Map<String, MultipartFile> images = new HashMap<>();
                Map<String, MultipartFile> videos = new HashMap<>();
                List<String> languages = List.of("English", "Dutch", "German", "French");

                for (String lang : languages) {
                        MultipartFile mockImage = mock(MultipartFile.class);
                        when(mockImage.isEmpty()).thenReturn(false);
                        when(mockImage.getBytes()).thenReturn(new byte[] { 1, 2, 3 });

                        MultipartFile mockVideo = mock(MultipartFile.class);
                        when(mockVideo.isEmpty()).thenReturn(false);
                        when(mockVideo.getOriginalFilename()).thenReturn(lang.toLowerCase() + "_video.mp4");
                        when(mockVideo.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[] { 4, 5, 6 }));
                        when(ftpService.uploadVideo(anyString(), any(InputStream.class)))
                                        .thenReturn(List.of(lang.toLowerCase() + "_video.mp4"));

                        images.put(lang, mockImage);
                        videos.put(lang, mockVideo);
                }

                ComponentDTO response = componentService.createComponent(componentDTO, images, videos);

                assertThat(response).isNotNull();
                assertThat(response.getTextEnglish()).isEqualTo("New EN");
                assertThat(response.getTextDutch()).isEqualTo("New NL");
                assertThat(response.getTextGerman()).isEqualTo("New DE");
                assertThat(response.getTextFrench()).isEqualTo("New FR");
                assertThat(response.getVideoPathEnglish()).startsWith("groep9/").endsWith(".mp4");
                assertThat(response.getVideoPathDutch()).startsWith("groep9/").endsWith(".mp4");
                assertThat(response.getVideoPathGerman()).startsWith("groep9/").endsWith(".mp4");
                assertThat(response.getVideoPathFrench()).startsWith("groep9/").endsWith(".mp4");
                assertThat(response.getVideoPathEnglish())
                                .matches("groep9/[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.mp4");
        }

        @Test
        void givenFtpUploadFailure_whenCreateComponent_thenThrowUncheckedIOException() throws IOException {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .textEnglish("New Component")
                                .active(true)
                                .moduleId(module.getId())
                                .build();

                MultipartFile mockVideo = mock(MultipartFile.class);
                when(mockVideo.isEmpty()).thenReturn(false);
                when(mockVideo.getOriginalFilename()).thenReturn("video.mp4");
                when(mockVideo.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[] { 4, 5, 6 }));
                doThrow(new UncheckedIOException(new IOException("FTP error")))
                                .when(ftpService).uploadVideo(anyString(), any(InputStream.class));
                Map<String, MultipartFile> videos = Map.of("English", mockVideo);

                assertThatThrownBy(() -> componentService.createComponent(componentDTO, null, videos))
                                .isInstanceOf(UncheckedIOException.class)
                                .hasMessageContaining("FTP error");
        }

        @Test
        void givenImageIOException_whenCreateComponent_thenThrowFileReadException() throws IOException {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .textEnglish("New Component")
                                .active(true)
                                .moduleId(module.getId())
                                .build();

                MultipartFile mockImage = mock(MultipartFile.class);
                when(mockImage.isEmpty()).thenReturn(false);
                when(mockImage.getBytes()).thenThrow(new IOException("Image read error"));
                Map<String, MultipartFile> images = Map.of("English", mockImage);

                assertThatThrownBy(() -> componentService.createComponent(componentDTO, images, null))
                                .isInstanceOf(FileReadException.class)
                                .hasMessageContaining("Failed to read image");
        }

        // region Update Component Tests
        @Test
        void givenExistingComponentIdAndUpdatedData_whenUpdateComponent_thenReturnUpdatedComponent() {
                ComponentDTO updateDTO = ComponentDTO.builder()
                                .id(activeComponent.getId())
                                .textEnglish("Updated Text")
                                .active(false)
                                .moduleId(module.getId())
                                .build();

                ComponentDTO response = componentService.updateComponent(updateDTO, null, null);

                assertThat(response)
                                .isNotNull()
                                .extracting(ComponentDTO::getId, ComponentDTO::getTextEnglish, ComponentDTO::isActive,
                                                ComponentDTO::getModuleId)
                                .containsExactly(activeComponent.getId(), "Updated Text", false, module.getId());
        }

        @Test
        void givenInvalidComponentId_whenUpdateComponent_thenThrowComponentNotFoundException() {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .id(999L)
                                .textEnglish("Updated Text")
                                .active(true)
                                .moduleId(module.getId())
                                .build();

                assertThatThrownBy(() -> componentService.updateComponent(componentDTO, null, null))
                                .isInstanceOf(ComponentNotFoundException.class)
                                .hasMessageContaining("Component not found with ID: 999");
        }

        @Test
        void givenExistingComponentWithNewImageAndVideo_whenUpdateComponent_thenUpdateSuccessfully()
                        throws IOException {
                ComponentDTO updateDTO = ComponentDTO.builder()
                                .id(activeComponent.getId())
                                .textEnglish("Updated Text")
                                .active(true)
                                .moduleId(module.getId())
                                .build();

                MultipartFile mockImage = mock(MultipartFile.class);
                MultipartFile mockVideo = mock(MultipartFile.class);
                when(mockImage.isEmpty()).thenReturn(false);
                when(mockImage.getBytes()).thenReturn(new byte[] { 7, 8, 9 });
                when(mockVideo.isEmpty()).thenReturn(false);
                when(mockVideo.getOriginalFilename()).thenReturn("new_video.mp4");
                when(mockVideo.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[] { 10, 11, 12 }));
                when(ftpService.deleteFile(anyString())).thenReturn(true);
                when(ftpService.uploadVideo(anyString(), any(InputStream.class))).thenReturn(List.of("new_video.mp4"));

                Map<String, MultipartFile> images = Map.of("English", mockImage);
                Map<String, MultipartFile> videos = Map.of("English", mockVideo);

                ComponentDTO response = componentService.updateComponent(updateDTO, images, videos);

                assertThat(response).isNotNull();
                assertThat(response.getTextEnglish()).isEqualTo("Updated Text");
                assertThat(response.getVideoPathEnglish()).contains("groep9/");
        }

        @Test
        void givenExistingComponentWithEmptyVideo_whenUpdateComponent_thenClearVideoPath() throws IOException {
                ComponentDTO updateDTO = ComponentDTO.builder()
                                .id(activeComponent.getId())
                                .textEnglish("Updated Text")
                                .active(true)
                                .moduleId(module.getId())
                                .build();

                MultipartFile mockVideo = mock(MultipartFile.class);
                when(mockVideo.isEmpty()).thenReturn(true);
                when(ftpService.deleteFile(anyString())).thenReturn(true);
                Map<String, MultipartFile> videos = Map.of("English", mockVideo);

                ComponentDTO response = componentService.updateComponent(updateDTO, null, videos);

                assertThat(response).isNotNull();
                assertThat(response.getVideoPathEnglish()).isNull();
        }

        @Test
        void givenFailedVideoDeletion_whenUpdateComponent_thenLogAndContinue() throws IOException {
                ComponentDTO updateDTO = ComponentDTO.builder()
                                .id(activeComponent.getId())
                                .textEnglish("Updated Text")
                                .active(true)
                                .moduleId(module.getId())
                                .build();

                MultipartFile mockVideo = mock(MultipartFile.class);
                when(mockVideo.isEmpty()).thenReturn(false);
                when(mockVideo.getOriginalFilename()).thenReturn("new_video.mp4");
                when(mockVideo.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[] { 10, 11, 12 }));
                when(ftpService.deleteFile(anyString())).thenReturn(false);
                when(ftpService.uploadVideo(anyString(), any(InputStream.class))).thenReturn(List.of("new_video.mp4"));

                Map<String, MultipartFile> videos = Map.of("English", mockVideo);

                ComponentDTO response = componentService.updateComponent(updateDTO, null, videos);

                assertThat(response).isNotNull();
                assertThat(response.getVideoPathEnglish()).contains("groep9/");
        }

        // region Stream Video Tests
        @Test
        void givenValidComponentIdAndLanguage_whenStreamVideo_thenReturnVideoStream() throws IOException {
                when(componentRepository.findById(activeComponent.getId())).thenReturn(Optional.of(activeComponent));

                String language = "en";
                String rangeHeader = "bytes=0-511";

                VideoStream result = componentService.streamVideo(activeComponent.getId(), language, rangeHeader);

                assertThat(result).isNotNull();
                assertThat(result.contentLength).isEqualTo(512L);
                assertThat(result.rangeStart).isEqualTo(0L);
                assertThat(result.rangeEnd).isEqualTo(511L);
                assertThat(result.fileLength).isEqualTo(1024L);
                assertThat(result.mediaType).isEqualTo(MediaType.parseMediaType("video/mp4"));

                ByteArrayOutputStream output = new ByteArrayOutputStream();
                result.body.writeTo(output);
                assertThat(output.size()).isEqualTo(512);
        }

        @Test
        void givenInvalidComponentId_whenStreamVideo_thenThrowNotFoundException() {
                String language = "en";
                Long invalidId = 999L;

                assertThatThrownBy(() -> componentService.streamVideo(invalidId, language, null))
                                .isInstanceOf(NotFoundException.class)
                                .hasMessageContaining("Component not found with ID: " + invalidId);
        }

        @Test
        void givenUnsupportedLanguage_whenStreamVideo_thenThrowUnsupportedLanguageException() {
                String invalidLanguage = "es";

                assertThatThrownBy(() -> componentService.streamVideo(activeComponent.getId(), invalidLanguage, null))
                                .isInstanceOf(UnsupportedLanguageException.class)
                                .hasMessageContaining("Unsupported language: " + invalidLanguage);
        }

        @Test
        void givenNoVideoForLanguage_whenStreamVideo_thenThrowNotFoundException() {
                String language = "en";

                assertThatThrownBy(() -> componentService.streamVideo(inactiveComponent.getId(), language, null))
                                .isInstanceOf(NotFoundException.class)
                                .hasMessageContaining("No video found for language: " + language);
        }

        @Test
        void givenInvalidRangeHeader_whenStreamVideo_thenUseFullRange() throws IOException {
                when(componentRepository.findById(activeComponent.getId())).thenReturn(Optional.of(activeComponent));

                String language = "en";
                String invalidRangeHeader = "bytes=invalid";

                VideoStream result = componentService.streamVideo(activeComponent.getId(), language,
                                invalidRangeHeader);

                assertThat(result).isNotNull();
                assertThat(result.contentLength).isEqualTo(1024L);
                assertThat(result.rangeStart).isEqualTo(0L);
                assertThat(result.rangeEnd).isEqualTo(1023L);
                assertThat(result.fileLength).isEqualTo(1024L);
        }

        @Test
        void givenEmptyRangeHeader_whenStreamVideo_thenStreamFullFile() throws IOException {
                when(componentRepository.findById(activeComponent.getId())).thenReturn(Optional.of(activeComponent));

                String language = "en";
                String emptyRangeHeader = "";

                VideoStream result = componentService.streamVideo(activeComponent.getId(), language, emptyRangeHeader);

                assertThat(result).isNotNull();
                assertThat(result.contentLength).isEqualTo(1024L);
                assertThat(result.rangeStart).isEqualTo(0L);
                assertThat(result.rangeEnd).isEqualTo(1023L);
                assertThat(result.fileLength).isEqualTo(1024L);
        }

        @Test
        void givenRangeExceedingFileSize_whenStreamVideo_thenAdjustToFullFile() throws IOException {
                when(componentRepository.findById(activeComponent.getId())).thenReturn(Optional.of(activeComponent));
                String language = "en";
                String rangeHeader = "bytes=1000-2000";

                VideoStream result = componentService.streamVideo(activeComponent.getId(), language, rangeHeader);

                assertThat(result).isNotNull();
                assertThat(result.contentLength).isEqualTo(24L);
                assertThat(result.rangeStart).isEqualTo(1000L);
                assertThat(result.rangeEnd).isEqualTo(1023L);
        }

        @Test
        void givenFtpIOException_whenStreamVideo_thenThrowUncheckedIOException() {
                when(componentRepository.findById(activeComponent.getId())).thenReturn(Optional.of(activeComponent));
                when(ftpService.getFileSize("groep9/video1.mp4"))
                                .thenThrow(new UncheckedIOException(new IOException("FTP error")));
                String language = "en";

                assertThatThrownBy(() -> componentService.streamVideo(activeComponent.getId(), language, null))
                                .isInstanceOf(UncheckedIOException.class)
                                .hasMessageContaining("FTP error");
        }

        @Test
        void givenFtpClientDisconnectFailure_whenStreamVideo_thenLogWarningAndContinue() throws IOException {
                when(componentRepository.findById(activeComponent.getId())).thenReturn(Optional.of(activeComponent));
                when(ftpService.getFileSize("groep9/video1.mp4")).thenReturn(1024L);
                FTPSClient mockFtpClient = mock(FTPSClient.class);
                when(mockFtpClient.isConnected()).thenReturn(true);
                doThrow(new IOException("Disconnect error")).when(mockFtpClient).logout();
                when(ftpService.getFileStream(anyString(), anyLong()))
                                .thenReturn(new FtpStream(new ByteArrayInputStream(new byte[1024]), mockFtpClient));

                String language = "en";

                VideoStream result = componentService.streamVideo(activeComponent.getId(), language, null);

                assertThat(result).isNotNull();
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                result.body.writeTo(output);
                assertThat(output.size()).isEqualTo(1024);
        }

        // region Get Component Tests
        @ParameterizedTest
        @ValueSource(strings = { "en", "nl", "de", "fr" })
        void givenModuleIdAndLanguageCode_whenGetActiveComponentsByModule_thenReturnComponentsInCorrectLanguage(
                        String langCode) {
                String expectedText = switch (langCode) {
                        case "en" -> "Component 1 EN";
                        case "nl" -> "Component 1 NL";
                        case "de" -> "Component 1 DE";
                        case "fr" -> "Component 1 FR";
                        default -> throw new IllegalArgumentException("Unsupported language code: " + langCode);
                };

                List<ComponentShowDTO> components = componentService.getActiveComponentsByModule(module.getId(),
                                langCode);

                assertThat(components).hasSize(1);
                assertThat(components).extracting(ComponentShowDTO::getText)
                                .containsExactlyInAnyOrder(expectedText);
        }

        @Test
        void givenUnsupportedLanguage_whenGetActiveComponentsByModule_thenThrowUnsupportedLanguageException() {
                assertThatThrownBy(() -> componentService.getActiveComponentsByModule(module.getId(), "es"))
                                .isInstanceOf(UnsupportedLanguageException.class)
                                .hasMessageContaining("Unsupported language: es");
        }

        @Test
        void givenModuleIdWithNoComponents_whenGetActiveComponentsByModule_thenThrowComponentNotFoundException() {
                Module newModule = createModule("Empty Module", "No components", training);
                newModule.setId(2L);
                when(moduleRepository.save(newModule)).thenReturn(newModule);
                when(moduleRepository.findById(newModule.getId())).thenReturn(Optional.of(newModule));
                when(componentRepository.findByModuleIdAndActiveTrue(newModule.getId())).thenReturn(List.of());

                assertThatThrownBy(() -> componentService.getActiveComponentsByModule(newModule.getId(), "en"))
                                .isInstanceOf(ComponentNotFoundException.class)
                                .hasMessageContaining("No components found for module ID: " + newModule.getId());
        }

        @Test
        void givenExistingComponentId_whenGetComponent_thenReturnComponent() {
                ComponentShowAdminDTO response = componentService.getComponent(activeComponent.getId());

                assertThat(response).isNotNull();
                assertThat(response.getId()).isEqualTo(activeComponent.getId());
                assertThat(response.getTextEnglish()).isEqualTo("Component 1 EN");
                assertThat(response.getModuleId()).isEqualTo(module.getId());
        }

        @Test
        void givenNonExistingComponentId_whenGetComponent_thenThrowComponentNotFoundException() {
                Long nonExistingId = 999L;

                assertThatThrownBy(() -> componentService.getComponent(nonExistingId))
                                .isInstanceOf(ComponentNotFoundException.class)
                                .hasMessageContaining("Component not found with ID: 999");
        }

        @Test
        void givenModuleWithInactiveComponents_whenGetActiveComponentsByModule_thenFilterOutInactiveComponents() {
                List<ComponentShowDTO> components = componentService.getActiveComponentsByModule(module.getId(), "en");
                assertThat(components).hasSize(1);
                assertThat(components).extracting(ComponentShowDTO::getText)
                                .containsExactlyInAnyOrder("Component 1 EN");
        }

        @Test
        void givenModuleWithComponents_whenGetComponentsByModule_thenReturnComponentShowAdminDTOList() {
                List<ComponentShowAdminDTO> response = componentService.getComponentsByModule(module.getId());

                assertThat(response).isNotEmpty();
                assertThat(response.get(0).getModuleId()).isEqualTo(module.getId());
        }

        @Test
        void givenModuleWithoutComponents_whenGetComponentsByModule_thenThrowComponentNotFoundException() {
                Module emptyModule = createModule("Empty Module", "No components", training);
                emptyModule.setId(2L);
                when(moduleRepository.save(emptyModule)).thenReturn(emptyModule);
                when(componentRepository.findByModuleId(emptyModule.getId())).thenReturn(List.of());

                assertThatThrownBy(() -> componentService.getComponentsByModule(emptyModule.getId()))
                                .isInstanceOf(ComponentNotFoundException.class)
                                .hasMessageContaining("No components found for module ID: " + emptyModule.getId());
        }

        @Test
        void givenActiveComponentsByModule_userNotFound_progressMapIsEmpty() {
                List<ComponentShowDTO> result = componentService.getActiveComponentsByModule(module.getId(), "en");

                assertThat(result).isNotEmpty();
                assertThat(result).allSatisfy(dto -> assertThat(dto.getActive()).isTrue());
        }

        // region DTO Conversion Tests
        @Test
        void givenComponentWithMissingDutchText_whenConvertToShowDTO_thenFallbackToEnglish() {
                Component component = createComponent("English Text", "", "German Text", "French Text", true, module);
                component.setId(3L);
                when(componentRepository.findById(component.getId())).thenReturn(Optional.of(component));

                ComponentShowDTO result = componentService.convertToShowDTO(component, "nl");

                assertThat(result).isNotNull();
                assertThat(result.getText()).isEqualTo("English Text");
        }

        @Test
        void givenComponentWithImageAndNoVideo_whenConvertToShowDTO_thenReturnImageDTO() {
                Component component = createComponent("English Text", "Dutch Text", "German Text", "French Text", true,
                                module);
                component.setId(3L);
                component.setImageEnglish(new byte[] { 1, 2, 3 });
                when(componentRepository.findById(component.getId())).thenReturn(Optional.of(component));

                ComponentShowDTO result = componentService.convertToShowDTO(component, "en");

                assertThat(result).isNotNull();
                assertThat(result.getMediaType()).isEqualTo("image/jpeg");
                assertThat(result.getBase64Media()).startsWith("data:image/jpeg;base64,");
        }

        @Test
        void givenComponentWithNoMedia_whenConvertToShowDTO_thenReturnDTOWithNullMedia() {
                Component component = createComponent("English Text", "Dutch Text", "German Text", "French Text", true,
                                module);
                component.setId(3L);
                component.setImageEnglish(null);
                component.setVideoPathEnglish(null);
                when(componentRepository.findById(component.getId())).thenReturn(Optional.of(component));

                ComponentShowDTO result = componentService.convertToShowDTO(component, "en");

                assertThat(result).isNotNull();
                assertThat(result.getText()).isEqualTo("English Text");
                assertThat(result.getBase64Media()).isNull();
                assertThat(result.getMediaType()).isNull();
        }

        @Test
        void givenComponentWithPartialMedia_whenConvertToAdminDTO_thenReturnCorrectDTO() {
                Component component = createComponent("English Text", "Dutch Text", "", "", true, module);
                component.setId(3L);
                component.setImageEnglish(new byte[] { 1, 2, 3 });
                component.setVideoPathDutch("groep9/video2.mp4");
                when(componentRepository.findById(component.getId())).thenReturn(Optional.of(component));

                ComponentShowAdminDTO result = componentService.convertToAdminDTO(component);

                assertThat(result).isNotNull();
                assertThat(result.getBase64MediaEnglish()).startsWith("data:image/jpeg;base64,");
                assertThat(result.getBase64MediaDutch()).isNull();
                assertThat(result.getVideoPathDutch()).isEqualTo("groep9/video2.mp4");
                assertThat(result.getTextGerman()).isEmpty();
        }

        @Test
        void givenBase64Media_whenGetMediaType_thenReturnCorrectType() {
                assertThat(componentService.getMediaType("data:image/jpeg;base64,abc")).isEqualTo("image/jpeg");
                assertThat(componentService.getMediaType("data:video/mp4;base64,abc")).isEqualTo("video/mp4");
                assertThat(componentService.getMediaType(null)).isNull();
                assertThat(componentService.getMediaType("invalid")).isNull();
        }

        @Test
        void givenInvalidBase64Prefix_whenGetMediaType_thenReturnNull() {
                assertThat(componentService.getMediaType("data:invalid;base64,abc")).isNull();
        }

        @Test
        void givenInvalidMethodName_whenGetComponentField_thenReturnDefaultValue() {
                Component component = createComponent("English Text", "Dutch Text", "German Text", "French Text", true,
                                module);

                String result = componentService.getComponentField(component, "getInvalidField", "Default");

                assertThat(result).isEqualTo("Default");
        }
}