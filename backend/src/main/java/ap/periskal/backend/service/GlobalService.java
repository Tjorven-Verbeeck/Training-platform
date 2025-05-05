package ap.periskal.backend.service;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.exception.io.DirectoryCreationException;
import ap.periskal.backend.exception.io.FileTransferException;
import ap.periskal.backend.exception.validation.media.InvalidFileTypeException;
import ap.periskal.backend.exception.validation.media.MediaUploadConflictException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class GlobalService {

    private GlobalService() {
    }

    public static Map<String, String> saveMedia(MultipartFile imageFile, MultipartFile videoFile,
            String uploadDirImage, String uploadDirVideo,
            String language) {
        if ((imageFile == null || imageFile.isEmpty()) && (videoFile == null || videoFile.isEmpty())) {
            return Map.of();
        }

        if (imageFile != null && !imageFile.isEmpty() && videoFile != null && !videoFile.isEmpty()) {
            throw new MediaUploadConflictException("Video and Image cannot both be uploaded at the same time.");
        }

        Map<String, String> mediaPaths = new HashMap<>();

        if (imageFile != null && !imageFile.isEmpty()) {
            mediaPaths.put("imagePath" + language, createImage(imageFile, uploadDirImage));
        }
        if (videoFile != null && !videoFile.isEmpty()) {
            mediaPaths.put("videoPath" + language, createVideo(videoFile, uploadDirVideo));
        }

        return mediaPaths;
    }

    public static String createImage(MultipartFile imageFile, String uploadDir) {
        String[] allowedExtensions = { ".jpg", ".jpeg", ".png", ".gif" };
        return createFile(imageFile, uploadDir, allowedExtensions);
    }

    public static String createVideo(MultipartFile videoFile, String uploadDir) {
        String[] allowedExtensions = { ".mp4", ".mov", ".avi", ".wmv", ".avchd", ".webm", ".flv" };
        return createFile(videoFile, uploadDir, allowedExtensions);
    }

    private static String createFile(MultipartFile file, String uploadDir, String[] allowedExtensions) {
        String originalFileName = file.getOriginalFilename();
        if (originalFileName != null) {
            originalFileName = originalFileName.trim();
        }
        if (originalFileName == null || !isValidFileType(originalFileName, allowedExtensions)) {
            String error = "Invalid file type: " + originalFileName;
            log.error(error);
            throw new InvalidFileTypeException(error);
        }

        String fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
        String newFileName = UUID.randomUUID() + fileExtension;

        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists() && !uploadFolder.mkdirs()) {
            String message = "Failed to create upload directory: " + uploadDir;
            log.error(message);
            throw new DirectoryCreationException(message);
        }

        String filePath = uploadDir + File.separator + newFileName;
        File dest = new File(filePath);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            String error = "Failed to transfer file to destination: " + filePath;
            log.error(error, e);
            throw new FileTransferException(error);
        }
        log.info("File saved to {}", filePath);

        return filePath;
    }

    public static boolean isImageFile(String fileName) {
        String[] allowedExtensions = { ".jpg", ".jpeg", ".png", ".gif" };
        return isValidFileType(fileName, allowedExtensions);
    }

    public static boolean isVideoFile(String fileName) {
        String[] allowedExtensions = { ".mp4", ".mov", ".avi", ".wmv", ".avchd", ".webm", ".flv" };
        return isValidFileType(fileName, allowedExtensions);
    }

    static boolean isValidFileType(String fileName, String[] allowedExtensions) {
        String lowerCaseFileName = fileName.toLowerCase();
        for (String extension : allowedExtensions) {
            if (lowerCaseFileName.endsWith(extension)) {
                return true;
            }
        }
        return false;
    }

}
