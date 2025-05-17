package ap.periskal.backend.service;

import ap.periskal.backend.exception.io.FileTransferException;
import ap.periskal.backend.exception.validation.media.InvalidFileTypeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GlobalServiceTest {

    private MultipartFile mockVideoFile;
    private String uploadDirVideo = "/uploads/videos";
    private String language = "English";

    @BeforeEach
    void setUp() {
        mockVideoFile = Mockito.mock(MultipartFile.class);
    }

    // region --- saveMedia Tests ---

    @Test
    void givenValidVideo_whenSaveMedia_thenReturnVideoPath() throws IOException {
        when(mockVideoFile.isEmpty()).thenReturn(false);
        when(mockVideoFile.getOriginalFilename()).thenReturn("video.mp4");
        doNothing().when(mockVideoFile).transferTo(any(File.class));

        Map<String, String> mediaPaths = GlobalService.saveMedia(mockVideoFile, uploadDirVideo, language);

        assertThat(mediaPaths)
            .containsKey("videoPath" + language)
            .extracting(m -> m.get("videoPath" + language))
            .satisfies(path -> {
                assertThat(path).asString().startsWith(uploadDirVideo);
                assertThat(path).asString().endsWith(".mp4");
            });
    }

    @Test
    void givenNoVideo_whenSaveMedia_thenReturnEmptyMap() {
        Map<String, String> mediaPaths = GlobalService.saveMedia(null, uploadDirVideo, language);
        assertThat(mediaPaths).isEmpty();
    }

    @Test
    void givenEmptyVideo_whenSaveMedia_thenReturnEmptyMap() throws IOException {
        when(mockVideoFile.isEmpty()).thenReturn(true);
        Map<String, String> mediaPaths = GlobalService.saveMedia(mockVideoFile, uploadDirVideo, language);
        assertThat(mediaPaths).isEmpty();
    }

    @Test
    void givenInvalidVideoFileType_whenSaveMedia_thenThrowInvalidFileTypeException() {
        when(mockVideoFile.getOriginalFilename()).thenReturn("video.txt");

        assertThatThrownBy(() -> GlobalService.saveMedia(mockVideoFile, uploadDirVideo, language))
                .isInstanceOf(InvalidFileTypeException.class)
                .hasMessage("Invalid file type: video.txt");
    }

    @Test
    void givenFileTransferFails_whenSaveMedia_thenThrowFileTransferException() throws IOException {
        when(mockVideoFile.getOriginalFilename()).thenReturn("video.mp4");
        doThrow(new IOException("Transfer failed")).when(mockVideoFile).transferTo(any(File.class));

        assertThatThrownBy(() -> GlobalService.saveMedia(mockVideoFile, uploadDirVideo, language))
                .isInstanceOf(FileTransferException.class)
                .hasMessageStartingWith("Failed to transfer file to destination: " + uploadDirVideo + File.separator)
                .hasMessageEndingWith(".mp4");
    }

    // endregion
    // region --- validation Tests ---

    @Test
    void givenValidFileName_whenIsValidFileType_thenReturnTrue() {
        String fileName = "image.jpg";
        String[] allowedExtensions = {".jpg", ".png"};

        boolean isValid = GlobalService.isValidFileType(fileName, allowedExtensions);

        assertThat(isValid).isTrue();
    }

    @Test
    void givenInvalidFileName_whenIsValidFileType_thenReturnFalse() {
        String fileName = "image.txt";
        String[] allowedExtensions = {".jpg", ".png"};

        boolean isValid = GlobalService.isValidFileType(fileName, allowedExtensions);

        assertThat(isValid).isFalse();
    }

    @Test
    void givenFileNameWithoutExtension_whenIsValidFileType_thenReturnFalse() {
        String fileName = "image";
        String[] allowedExtensions = {".jpg", ".png"};

        boolean isValid = GlobalService.isValidFileType(fileName, allowedExtensions);

        assertThat(isValid).isFalse();
    }

    @Test
    void givenValidVideoFileName_whenIsVideoFile_thenReturnTrue() {
        String fileName = "video.mp4";
        boolean isValid = GlobalService.isVideoFile(fileName);
        assertThat(isValid).isTrue();
    }

    @Test
    void givenInvalidFileName_whenIsVideoFile_thenReturnFalse() {
        String fileName = "image.jpg";
        boolean isValid = GlobalService.isVideoFile(fileName);
        assertThat(isValid).isFalse();
    }

    // endregion
}