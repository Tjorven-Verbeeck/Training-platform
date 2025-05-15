// package ap.periskal.backend.service;

// import ap.periskal.backend.exception.io.FileTransferException;
// import ap.periskal.backend.exception.validation.media.InvalidFileTypeException;
// import ap.periskal.backend.exception.validation.media.MediaUploadConflictException;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.mockito.Mockito;
// import org.springframework.web.multipart.MultipartFile;

// import java.io.File;
// import java.io.IOException;
// import java.util.Map;

// import static org.assertj.core.api.Assertions.assertThat;
// import static org.assertj.core.api.Assertions.assertThatThrownBy;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.Mockito.*;

// public class GlobalServiceTest {

//     private MultipartFile mockImageFile;
//     private MultipartFile mockVideoFile;
//     private String uploadDirImage = "/uploads/images";
//     private String uploadDirVideo = "/uploads/videos";
//     private String language = "English";

//     @BeforeEach
//     void setUp() {
//         mockImageFile = Mockito.mock(MultipartFile.class);
//         mockVideoFile = Mockito.mock(MultipartFile.class);
//     }

//     @Test
//     void givenBothImageAndVideo_whenSaveMedia_thenThrowMediaUploadConflictException() {
//         when(mockImageFile.isEmpty()).thenReturn(false);
//         when(mockVideoFile.isEmpty()).thenReturn(false);

//         assertThatThrownBy(() -> GlobalService.saveMedia(mockImageFile, mockVideoFile, uploadDirImage, uploadDirVideo, language))
//                 .isInstanceOf(MediaUploadConflictException.class)
//                 .hasMessage("Video and Image cannot both be uploaded at the same time.");
//     }

//     @Test
//     void givenOnlyImage_whenSaveMedia_thenReturnImagePath() throws IOException {
//         when(mockImageFile.isEmpty()).thenReturn(false);
//         when(mockImageFile.getOriginalFilename()).thenReturn("image.jpg");
//         doNothing().when(mockImageFile).transferTo(any(File.class));

//         Map<String, String> mediaPaths = GlobalService.saveMedia(mockImageFile, null, uploadDirImage, uploadDirVideo, language);

//         assertThat(mediaPaths).containsKey("imagePath" + language);
//         assertThat(mediaPaths.get("imagePath" + language)).startsWith(uploadDirImage);
//     }

//     @Test
//     void givenOnlyVideo_whenSaveMedia_thenReturnVideoPath() throws IOException {
//         when(mockVideoFile.isEmpty()).thenReturn(false);
//         when(mockVideoFile.getOriginalFilename()).thenReturn("video.mp4");
//         doNothing().when(mockVideoFile).transferTo(any(File.class));

//         Map<String, String> mediaPaths = GlobalService.saveMedia(null, mockVideoFile, uploadDirImage, uploadDirVideo, language);

//         assertThat(mediaPaths).containsKey("videoPath" + language);
//         assertThat(mediaPaths.get("videoPath" + language)).startsWith(uploadDirVideo);
//     }

//     @Test
//     void givenNeitherImageNorVideo_whenSaveMedia_thenReturnEmptyMap() {
//         when(mockImageFile.isEmpty()).thenReturn(true);
//         when(mockVideoFile.isEmpty()).thenReturn(true);

//         Map<String, String> mediaPaths = GlobalService.saveMedia(mockImageFile, mockVideoFile, uploadDirImage, uploadDirVideo, language);

//         assertThat(mediaPaths).isEmpty();
//     }

//     @Test
//     void givenValidImageFile_whenCreateImage_thenReturnImagePath() throws IOException {
//         when(mockImageFile.getOriginalFilename()).thenReturn("image.jpg");
//         doNothing().when(mockImageFile).transferTo(any(File.class));

//         String imagePath = GlobalService.createImage(mockImageFile, uploadDirImage);

//         assertThat(imagePath).startsWith(uploadDirImage);
//         assertThat(imagePath).endsWith(".jpg");
//     }

//     @Test
//     void givenValidVideoFile_whenCreateVideo_thenReturnVideoPath() throws IOException {
//         when(mockVideoFile.getOriginalFilename()).thenReturn("video.mp4");
//         doNothing().when(mockVideoFile).transferTo(any(File.class));

//         String videoPath = GlobalService.createVideo(mockVideoFile, uploadDirVideo);

//         assertThat(videoPath).startsWith(uploadDirVideo);
//         assertThat(videoPath).endsWith(".mp4");
//     }

//     @Test
//     void givenInvalidImageFileType_whenCreateImage_thenThrowInvalidFileTypeException() {
//         when(mockImageFile.getOriginalFilename()).thenReturn("image.txt");

//         assertThatThrownBy(() -> GlobalService.createImage(mockImageFile, uploadDirImage))
//                 .isInstanceOf(InvalidFileTypeException.class)
//                 .hasMessage("Invalid file type: image.txt");
//     }

//     @Test
//     void givenInvalidVideoFileType_whenCreateVideo_thenThrowInvalidFileTypeException() {
//         when(mockVideoFile.getOriginalFilename()).thenReturn("video.txt");

//         assertThatThrownBy(() -> GlobalService.createVideo(mockVideoFile, uploadDirVideo))
//                 .isInstanceOf(InvalidFileTypeException.class)
//                 .hasMessage("Invalid file type: video.txt");
//     }

//     @Test
//     void givenFileTransferFails_whenCreateImage_thenThrowFileTransferException() throws IOException {
//         when(mockImageFile.getOriginalFilename()).thenReturn("image.jpg");
//         doThrow(new IOException("Transfer failed")).when(mockImageFile).transferTo(any(File.class));

//         assertThatThrownBy(() -> GlobalService.createImage(mockImageFile, uploadDirImage))
//                 .isInstanceOf(FileTransferException.class)
//                 .hasMessageStartingWith("Failed to transfer file to destination: " + uploadDirImage + File.separator)
//                 .hasMessageEndingWith(".jpg");
//     }

//     @Test
//     void givenValidFileName_whenIsValidFileType_thenReturnTrue() {
//         String fileName = "image.jpg";
//         String[] allowedExtensions = {".jpg", ".png"};

//         boolean isValid = GlobalService.isValidFileType(fileName, allowedExtensions);

//         assertThat(isValid).isTrue();
//     }

//     @Test
//     void givenInvalidFileName_whenIsValidFileType_thenReturnFalse() {
//         String fileName = "image.txt";
//         String[] allowedExtensions = {".jpg", ".png"};

//         boolean isValid = GlobalService.isValidFileType(fileName, allowedExtensions);

//         assertThat(isValid).isFalse();
//     }

//     @Test
//     void givenFileNameWithoutExtension_whenIsValidFileType_thenReturnFalse() {
//         String fileName = "image";
//         String[] allowedExtensions = {".jpg", ".png"};

//         boolean isValid = GlobalService.isValidFileType(fileName, allowedExtensions);

//         assertThat(isValid).isFalse();
//     }
// }