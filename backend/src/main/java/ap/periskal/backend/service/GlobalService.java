package ap.periskal.backend.service;

import java.io.File;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class GlobalService {

    public static String createImage(MultipartFile imageFile, String uploadDir) throws Exception {

        String[] allowedExtensions = { ".jpg", ".jpeg", ".png", ".gif" };

        return createFile(imageFile, uploadDir, allowedExtensions);
    }

    public static String createVideo(MultipartFile vidoeFile, String uploadDir) throws Exception {

        String[] allowedExtensions = { ".mp4", ".mov", ".avi", ".wmv", ".avchd", ".webm", ".flv" };

        return createFile(vidoeFile, uploadDir, allowedExtensions);
    }

    public static String createFile(MultipartFile file, String uploadDir, String[] allowedExtensions) throws Exception {
        String fileName = file.getOriginalFilename();
        if (!isValidFileType(fileName, allowedExtensions)) {
            throw new Exception("Invalid file type. Only image files are allowed.");
        }

        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }

        String filePath = uploadDir + fileName;
        File dest = new File(filePath);
        file.transferTo(dest);

        return filePath;
    }

    private static boolean isValidFileType(String fileName, String[] allowedExtensions) {
        for (String extension : allowedExtensions) {
            if (fileName.toLowerCase().endsWith(extension)) {
                return true;
            }
        }
        return false;
    }
}
