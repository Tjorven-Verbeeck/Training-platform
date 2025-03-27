package ap.periskal.backend.service;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class GlobalService {

    private GlobalService() {}

    public static Map<String, String> saveMedia(MultipartFile imageFile, MultipartFile videoFile,
            String uploadDirImage, String uploadDirVideo,
            String language) throws IllegalArgumentException, IOException {
        if (imageFile != null && videoFile != null) {
            throw new IllegalArgumentException("Video and Image cannot both be uploaded at the same time.");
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

    public static String createImage(MultipartFile imageFile, String uploadDir) throws IOException {
        String[] allowedExtensions = { ".jpg", ".jpeg", ".png", ".gif" };
        return createFile(imageFile, uploadDir, allowedExtensions);
    }

    public static String createVideo(MultipartFile videoFile, String uploadDir) throws IOException {
        String[] allowedExtensions = { ".mp4", ".mov", ".avi", ".wmv", ".avchd", ".webm", ".flv" };
        return createFile(videoFile, uploadDir, allowedExtensions);
    }

    private static String createFile(MultipartFile file, String uploadDir, String[] allowedExtensions)
            throws IOException {
        String originalFileName = file.getOriginalFilename();
        if (originalFileName != null) {
            originalFileName = originalFileName.trim();
        }
        if (originalFileName == null || !isValidFileType(originalFileName, allowedExtensions)) {
            String error = "Invalid file type: " + originalFileName;
            log.error(error);
            throw new IllegalArgumentException(error);
        }

        String fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
        String newFileName = UUID.randomUUID() + fileExtension;

        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists() && !uploadFolder.mkdirs()) {
            String error = "Failed to create upload directory: " + uploadDir;
            log.error(error);
            throw new IOException(error);
        }

        String filePath = uploadDir + File.separator + newFileName;
        File dest = new File(filePath);
        file.transferTo(dest);
        log.info("File saved to {}", filePath);

        return filePath;
    }

    private static boolean isValidFileType(String fileName, String[] allowedExtensions) {
        String lowerCaseFileName = fileName.toLowerCase();
        for (String extension : allowedExtensions) {
            if (lowerCaseFileName.endsWith(extension)) {
                return true;
            }
        }
        return false;
    }
}
