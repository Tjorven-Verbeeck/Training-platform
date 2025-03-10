package ap.periskal.backend.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.repository.ComponentRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ComponentService {

    private final ComponentRepository componentRepository;

    @Value("${upload.dir}/component/video") // de "/" voor component kan fout zijn.
    private String uploadDirVideo;
    @Value("${upload.dir}/component/image")
    private String uploadDirImage;

    public Component createComponent(ComponentDTO componentDTO, MultipartFile imageFile, MultipartFile videoFile)
            throws Exception {
        if (imageFile != null && videoFile != null) {
            throw new IllegalArgumentException("Module video and image cannot both be filled in at the same time");
        }
        if (componentDTO.getModule() == null) {
            throw new IllegalArgumentException("Component must be associated with a module");
        }

        if (imageFile != null && !imageFile.isEmpty()) {
            String imagePath = GlobalService.createImage(imageFile, uploadDirImage);
            componentDTO.setImagePath(imagePath);
        }
        if (videoFile != null && !videoFile.isEmpty()) {
            String videoPath = GlobalService.createVideo(videoFile, uploadDirVideo);
            componentDTO.setVideoPath(videoPath);
        }

        Component component = Component.builder()
                .imagePath(componentDTO.getImagePath())
                .videoPath(componentDTO.getVideoPath())
                .text(componentDTO.getText())
                .module(componentDTO.getModule())
                .build();
        return component;
    }
}
