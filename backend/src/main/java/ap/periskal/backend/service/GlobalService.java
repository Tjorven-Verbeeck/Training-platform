package ap.periskal.backend.service;

import java.io.File;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class GlobalService {

    public static String createImage(MultipartFile imageFile, String uploadDir) throws Exception {

        String[] allowedExtensions = { ".jpg", ".jpeg", ".png", ".gif" };

        String fileName = imageFile.getOriginalFilename();
        if (!isValidFileType(fileName, allowedExtensions)) {
            throw new Exception("Invalid file type. Only image files are allowed.");
        }

        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }

        String filePath = uploadDir + fileName;
        File dest = new File(filePath);
        imageFile.transferTo(dest);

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
