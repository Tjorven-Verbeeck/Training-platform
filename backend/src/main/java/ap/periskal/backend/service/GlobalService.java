package ap.periskal.backend.service;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

public final class GlobalService {

    public static Map<String, String> saveMedia(MultipartFile imageFile, MultipartFile videoFile, 
                                                String uploadDirImage, String uploadDirVideo) throws IllegalArgumentException, IOException {
        if (imageFile != null && videoFile != null) {
            throw new IllegalArgumentException("Video and Image cannot both be uploaded at the same time.");
        }

        Map<String, String> mediaPaths = new HashMap<>();

        if (imageFile != null && !imageFile.isEmpty()) {
            mediaPaths.put("imagePath", createImage(imageFile, uploadDirImage));
        }
        if (videoFile != null && !videoFile.isEmpty()) {
            mediaPaths.put("videoPath", createVideo(videoFile, uploadDirVideo));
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

    private static String createFile(MultipartFile file, String uploadDir, String[] allowedExtensions) throws IOException {
        String originalFileName = file.getOriginalFilename();
        if (originalFileName == null || !isValidFileType(originalFileName, allowedExtensions)) {
            throw new IllegalArgumentException("Invalid file type: " + originalFileName);
        }

        String fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
        String newFileName = UUID.randomUUID() + fileExtension;

        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists() && !uploadFolder.mkdirs()) {
            throw new IOException("Failed to create upload directory: " + uploadDir);
        }

        String filePath = uploadDir + File.separator + newFileName;
        File dest = new File(filePath);
        file.transferTo(dest);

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
