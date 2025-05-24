package ap.periskal.backend.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.net.SocketException;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.net.ssl.SSLException;

import org.apache.commons.net.PrintCommandListener;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPReply;
import org.apache.commons.net.ftp.FTPSClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowAdminDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.exception.io.FileReadException;
import ap.periskal.backend.exception.io.IOException;
import ap.periskal.backend.exception.notfound.ComponentNotFoundException;
import ap.periskal.backend.exception.notfound.ModuleNotFoundException;
import ap.periskal.backend.exception.notfound.NotFoundException;
import ap.periskal.backend.exception.validation.UnsupportedLanguageException;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Progress;
import ap.periskal.backend.model.User;
import ap.periskal.backend.model.VideoStream;
import ap.periskal.backend.repository.ComponentRepository;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.ProgressRepository;
import ap.periskal.backend.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ComponentService {

    private final ComponentRepository componentRepository;
    private final ModuleRepository moduleRepository;
    private final ProgressRepository progressRepository;
    private final UserRepository userRepository;
    private final FtpService ftpService;
    private static final int BUFFER_SIZE = 1024 * 1024;

    @Value("${upload.dir}/component/video")
    private String uploadDirVideo;

    private static final String VIDEO_BASE64_PREFIX = "data:video/mp4;base64,";
    private static final String IMAGE_BASE64_PREFIX = "data:image/jpeg;base64,";

    public ComponentService(ComponentRepository componentRepository, ModuleRepository moduleRepository,
            ProgressRepository progressRepository, UserRepository userRepository, FtpService ftpService) {
        this.componentRepository = componentRepository;
        this.moduleRepository = moduleRepository;
        this.progressRepository = progressRepository;
        this.userRepository = userRepository;
        this.ftpService = ftpService;
    }

    public ComponentDTO createComponent(ComponentDTO componentDTO,
            Map<String, MultipartFile> images,
            Map<String, MultipartFile> videos) {

        Module module = moduleRepository.findById(componentDTO.getModuleId())
                .orElseThrow(() -> {
                    String message = "Module not found with ID: " + componentDTO.getModuleId();
                    log.error(message);
                    return new ModuleNotFoundException(message);
                });

        Component component = new Component();
        component.setTextEnglish(componentDTO.getTextEnglish());
        component.setActive(componentDTO.isActive());
        component.setTextDutch(componentDTO.getTextDutch());
        component.setTextGerman(componentDTO.getTextGerman());
        component.setTextFrench(componentDTO.getTextFrench());
        component.setModule(module);

        List<String> languages = Arrays.asList("English", "Dutch", "German", "French");
        for (String lang : languages) {
            MultipartFile image = images != null ? images.get(lang) : null;
            if (image != null && !image.isEmpty()) {
                try {
                    switch (lang) {
                        case "English":
                            component.setImageEnglish(image.getBytes());
                            break;
                        case "Dutch":
                            component.setImageDutch(image.getBytes());
                            break;
                        case "German":
                            component.setImageGerman(image.getBytes());
                            break;
                        case "French":
                            component.setImageFrench(image.getBytes());
                            break;
                    }
                } catch (java.io.IOException e) {
                    throw new FileReadException("Failed to read image.");
                }
            }

            MultipartFile video = videos != null ? videos.get(lang) : null;
            if (video != null && !video.isEmpty()) {
                try {

                    String originalName = video.getOriginalFilename();
                    String ext = originalName != null && originalName.contains(".")
                            ? originalName.substring(originalName.lastIndexOf('.'))
                            : "";

                    String uniqueName = UUID.randomUUID().toString() + ext;
                    if (uniqueName == null || uniqueName.isEmpty()) {
                        throw new FileReadException("Invalid video filename for language: " + lang);
                    }

                    ftpService.uploadVideo(uniqueName, video.getInputStream());

                    String storedPath = "groep9/" + uniqueName;

                    switch (lang) {
                        case "English":
                            component.setVideoPathEnglish(storedPath);
                            break;
                        case "Dutch":
                            component.setVideoPathDutch(storedPath);
                            break;
                        case "German":
                            component.setVideoPathGerman(storedPath);
                            break;
                        case "French":
                            component.setVideoPathFrench(storedPath);
                            break;
                    }
                } catch (java.io.IOException e) {
                    throw new FileReadException("Failed to upload video for language: " + lang);
                }
            }
        }

        Component savedComponent = componentRepository.save(component);
        return convertToDTO(savedComponent);
    }

    public ComponentDTO updateComponent(
            ComponentDTO componentDTO,
            Map<String, MultipartFile> images,
            Map<String, MultipartFile> videos) {

        Component component = componentRepository.findById(componentDTO.getId())
                .orElseThrow(() -> {
                    String message = "Component not found with ID: " + componentDTO.getId();
                    log.error(message);
                    return new ComponentNotFoundException(message);
                });

        component.setTextEnglish(componentDTO.getTextEnglish());
        component.setActive(componentDTO.isActive());
        component.setTextDutch(componentDTO.getTextDutch());
        component.setTextGerman(componentDTO.getTextGerman());
        component.setTextFrench(componentDTO.getTextFrench());

        List<String> languages = List.of("English", "Dutch", "German", "French");
        for (String lang : languages) {
            MultipartFile imgFile = images != null ? images.get(lang) : null;
            if (imgFile != null && !imgFile.isEmpty()) {
                try {
                    byte[] bytes = imgFile.getBytes();
                    switch (lang) {
                        case "English" -> component.setImageEnglish(bytes);
                        case "Dutch" -> component.setImageDutch(bytes);
                        case "German" -> component.setImageGerman(bytes);
                        case "French" -> component.setImageFrench(bytes);
                    }
                } catch (java.io.IOException e) {
                    throw new FileReadException("Failed to read image for " + lang);
                }
            } else {
                switch (lang) {
                    case "English" -> component.setImageEnglish(null);
                    case "Dutch" -> component.setImageDutch(null);
                    case "German" -> component.setImageGerman(null);
                    case "French" -> component.setImageFrench(null);
                }
            }

            MultipartFile newVideo = videos != null ? videos.get(lang) : null;
            if (newVideo != null && !newVideo.isEmpty()) {
                String oldPath = switch (lang) {
                    case "English" -> component.getVideoPathEnglish();
                    case "Dutch" -> component.getVideoPathDutch();
                    case "German" -> component.getVideoPathGerman();
                    case "French" -> component.getVideoPathFrench();
                    default -> null;
                };
                if (oldPath != null && !oldPath.isBlank()) {
                    boolean removed = ftpService.deleteFile(oldPath);
                    log.info("Deleted old FTP video '{}': {}", oldPath, removed);
                }

                String originalName = newVideo.getOriginalFilename();
                String ext = (originalName != null && originalName.contains("."))
                        ? originalName.substring(originalName.lastIndexOf('.'))
                        : "";
                String uniqueName = UUID.randomUUID().toString() + ext;
                List<String> updatedFolder;
                try (InputStream in = newVideo.getInputStream()) {
                    updatedFolder = ftpService.uploadVideo(uniqueName, in);
                } catch (java.io.IOException e) {
                    log.error("Error streaming component video to FTP", e);
                    throw new FileReadException("Could not upload component video to FTP");
                }

                log.info("Now in groep9: {}", updatedFolder);

                String remotePath = "groep9/" + uniqueName;
                switch (lang) {
                    case "English" -> component.setVideoPathEnglish(remotePath);
                    case "Dutch" -> component.setVideoPathDutch(remotePath);
                    case "German" -> component.setVideoPathGerman(remotePath);
                    case "French" -> component.setVideoPathFrench(remotePath);
                }
            } else {
                String oldPath = switch (lang) {
                    case "English" -> component.getVideoPathEnglish();
                    case "Dutch" -> component.getVideoPathDutch();
                    case "German" -> component.getVideoPathGerman();
                    case "French" -> component.getVideoPathFrench();
                    default -> null;
                };
                if (oldPath != null && !oldPath.isBlank()) {
                    boolean removed = ftpService.deleteFile(oldPath);
                    log.info("Deleted old FTP video '{}': {}", oldPath, removed);
                }

                // Clear path in the entity
                switch (lang) {
                    case "English" -> component.setVideoPathEnglish(null);
                    case "Dutch" -> component.setVideoPathDutch(null);
                    case "German" -> component.setVideoPathGerman(null);
                    case "French" -> component.setVideoPathFrench(null);
                }
            }
        }

        Component updated = componentRepository.save(component);
        return convertToDTO(updated);
    }

    public List<ComponentShowAdminDTO> getComponentsByModule(Long moduleId) {
        List<ComponentShowAdminDTO> components = componentRepository.findByModuleId(moduleId)
                .stream()
                .map(this::convertToAdminDTO)
                .toList();

        if (components.isEmpty()) {
            String message = "No components found for module ID: " + moduleId;
            log.error(message);
            throw new ComponentNotFoundException(message);
        }
        return components;
    }

    public List<ComponentShowDTO> getActiveComponentsByModule(Long moduleId, String userId, String language) {
        Optional<User> optionalUser = userRepository.findByUserId(userId);

        List<Component> components = componentRepository.findByModuleIdAndActiveTrue(moduleId);

        if (components.isEmpty()) {
            String message = "No components found for module ID: " + moduleId;
            log.error(message);
            throw new ComponentNotFoundException(message);
        }

        Map<Long, Boolean> progressMap;
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            List<Progress> progresses = progressRepository.findByUserAndComponentIn(user, components);
            progressMap = progresses.stream()
                    .collect(Collectors.toMap(p -> p.getComponent().getId(), Progress::isCompleted));
        } else {
            progressMap = Collections.emptyMap();
        }

        return components.stream()
                .map(component -> {
                    ComponentShowDTO dto = convertToShowDTO(component, language);
                    dto.setProgress(progressMap.getOrDefault(component.getId(), false));
                    log.info("Component ID: {}, Progress: {}", component.getId(), dto.getProgress());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public ComponentShowAdminDTO getComponent(Long id) {
        Component component = componentRepository.findById(id)
                .orElseThrow(() -> {
                    String message = "Component not found with ID: " + id;
                    log.error(message);
                    return new ComponentNotFoundException(message);
                });

        return convertToAdminDTO(component);
    }

    public VideoStream streamVideo(Long componentId, String lang, String rangeHeader) throws IOException {
        log.debug("Request to stream video for component ID {} in language {}", componentId, lang);

        Component component = componentRepository.findById(componentId)
                .orElseThrow(() -> {
                    log.error("Component not found with ID: {}", componentId);
                    return new NotFoundException("Component not found with ID: " + componentId);
                });

        String remotePath = getVideoPathByLanguage(component, lang);
        log.debug("Video path: {}", remotePath);

        long fileLength;
        try {
            fileLength = ftpService.getFileSize(remotePath);
            log.debug("File length for {}: {} bytes", remotePath, fileLength);
        } catch (IOException e) {
            log.error("Failed to get file size for {}: {}", remotePath, e.getMessage());
            throw new NotFoundException("Video file not found or inaccessible: " + remotePath);
        }

        long start = 0;
        long end = fileLength - 1;

        if (rangeHeader != null && !rangeHeader.isEmpty()) {
            try {
                log.debug("Processing range header: {}", rangeHeader);
                String[] ranges = rangeHeader.substring("bytes=".length()).split("-");
                start = Long.parseLong(ranges[0]);

                if (ranges.length > 1 && !ranges[1].isEmpty()) {
                    end = Long.parseLong(ranges[1]);
                }

                if (start >= fileLength) {
                    log.warn("Invalid start range ({}) >= file length ({}), resetting to 0", start, fileLength);
                    start = 0;
                }

                if (end >= fileLength) {
                    end = fileLength - 1;
                }

                log.debug("Using range: {}-{} of {} bytes", start, end, fileLength);
            } catch (Exception e) {
                log.warn("Invalid range header: {}, using defaults", rangeHeader, e);
                start = 0;
                end = fileLength - 1;
            }
        }

        long contentLength = end - start + 1;
        log.debug("Content length to stream: {} bytes", contentLength);

        final long finalStart = start;
        final String finalRemotePath = remotePath;

        FtpStream ftpStream = ftpService.getFileStream(finalRemotePath, finalStart);
        InputStream in = ftpStream.inputStream;
        FTPSClient client = ftpStream.client;

        StreamingResponseBody body = out -> {
            byte[] buffer = new byte[BUFFER_SIZE];
            long bytesRemaining = contentLength;
            int bytesRead;
            int totalBytesStreamed = 0;

            try {
                log.debug("Starting streaming for {} from offset {}", finalRemotePath, finalStart);

                while (bytesRemaining > 0 &&
                        (bytesRead = in.read(buffer, 0, (int) Math.min(buffer.length, bytesRemaining))) != -1) {
                    try {
                        out.write(buffer, 0, bytesRead);
                        bytesRemaining -= bytesRead;
                        totalBytesStreamed += bytesRead;

                        if (totalBytesStreamed % (1024 * 1024) == 0) {
                            log.debug("Streamed {} MB of data", totalBytesStreamed / (1024 * 1024));
                        }
                    } catch (Exception e) {
                        log.error("Client connection error while streaming: {}", e.getMessage());
                        break;
                    }
                }

                try {
                    out.flush();
                    log.debug("Completed streaming {} bytes of data", totalBytesStreamed);
                } catch (Exception e) {
                    log.warn("Error flushing output stream: {}", e.getMessage());
                }
            } catch (Exception e) {
                log.error("Error streaming video file: {}: {}", finalRemotePath, e.getMessage());
            } finally {
                try {
                    if (in != null)
                        in.close();
                } catch (Exception e) {
                    log.warn("Error closing input stream: {}", e.getMessage());
                }
                try {
                    if (client != null && client.isConnected()) {
                        client.logout();
                        client.disconnect();
                        log.debug("Disconnected FTP client after stream");
                    }
                } catch (Exception e) {
                    log.warn("Error disconnecting FTP client: {}", e.getMessage());
                }
            }
        };

        MediaType mediaType = MediaTypeFactory.getMediaType(remotePath)
                .orElse(MediaType.APPLICATION_OCTET_STREAM);
        log.debug("Using media type: {}", mediaType);

        return new VideoStream(body, contentLength, start, end, fileLength, mediaType);
    }

    private String getVideoPathByLanguage(Component component, String lang) {
        String remotePath = switch (lang.toLowerCase()) {
            case "en" -> component.getVideoPathEnglish();
            case "nl" -> component.getVideoPathDutch();
            case "de" -> component.getVideoPathGerman();
            case "fr" -> component.getVideoPathFrench();
            default -> throw new UnsupportedLanguageException("Unsupported language: " + lang);
        };

        if (remotePath == null || remotePath.isBlank()) {
            throw new NotFoundException("No video found for language: " + lang);
        }

        return remotePath;
    }

    private ComponentDTO convertToDTO(Component component) {
        return ComponentDTO.builder()
                .id(component.getId())
                .textEnglish(component.getTextEnglish())
                .textDutch(component.getTextDutch())
                .textGerman(component.getTextGerman())
                .textFrench(component.getTextFrench())
                .active(component.getActive())
                .videoPathEnglish(component.getVideoPathEnglish())
                .videoPathDutch(component.getVideoPathDutch())
                .videoPathGerman(component.getVideoPathGerman())
                .videoPathFrench(component.getVideoPathFrench())
                .moduleId(component.getModule().getId())
                .build();
    }

    ComponentShowAdminDTO convertToAdminDTO(Component component) {
        Map<String, String> texts = new HashMap<>();
        Map<String, byte[]> images = new HashMap<>();
        Map<String, String> videos = new HashMap<>();

        texts.put("English", component.getTextEnglish());
        texts.put("Dutch", component.getTextDutch());
        texts.put("German", component.getTextGerman());
        texts.put("French", component.getTextFrench());

        images.put("English", component.getImageEnglish());
        images.put("Dutch", component.getImageDutch());
        images.put("German", component.getImageGerman());
        images.put("French", component.getImageFrench());

        videos.put("English", component.getVideoPathEnglish());
        videos.put("Dutch", component.getVideoPathDutch());
        videos.put("German", component.getVideoPathGerman());
        videos.put("French", component.getVideoPathFrench());

        Map<String, String> base64Media = new HashMap<>();
        String chosenMediaType = null;

        for (String lang : texts.keySet()) {
            byte[] img = images.get(lang);
            if (img != null && img.length > 0) {
                String b64 = Base64.getEncoder().encodeToString(img);
                base64Media.put(lang, IMAGE_BASE64_PREFIX + b64);
                chosenMediaType = "image/jpeg";
                continue;
            }

            String path = videos.get(lang);
            if (path != null && !path.trim().isEmpty()) {
                byte[] vidBytes = ftpService.downloadFile(path);
                if (vidBytes != null && vidBytes.length > 0) {
                    String b64 = Base64.getEncoder().encodeToString(vidBytes);
                    base64Media.put(lang, VIDEO_BASE64_PREFIX + b64);
                    chosenMediaType = "video/mp4";
                    continue;
                } else {
                    log.warn("FTP download returned no data for {} at {}", lang, path);
                }
            }

            base64Media.put(lang, null);
        }

        return ComponentShowAdminDTO.builder()
                .id(component.getId())
                .textEnglish(texts.get("English"))
                .base64MediaEnglish(base64Media.get("English"))
                .textDutch(texts.get("Dutch"))
                .base64MediaDutch(base64Media.get("Dutch"))
                .textGerman(texts.get("German"))
                .base64MediaGerman(base64Media.get("German"))
                .textFrench(texts.get("French"))
                .base64MediaFrench(base64Media.get("French"))
                .mediaType(chosenMediaType)
                .active(component.getActive())
                .moduleId(component.getModule().getId())
                .build();
    }

    private ComponentShowDTO convertToShowDTO(Component component, String lang) {
        String language = getLanguage(lang);

        String text = getComponentField(component, "getText" + language, null);
        if (text == null || text.trim().isEmpty()) {
            text = component.getTextEnglish();
        }

        byte[] imageBytes = null;
        String videoPath = null;
        String mediaType = null;

        switch (language) {
            case "Dutch":
                imageBytes = component.getImageDutch();
                videoPath = component.getVideoPathDutch();
                break;
            case "German":
                imageBytes = component.getImageGerman();
                videoPath = component.getVideoPathGerman();
                break;
            case "French":
                imageBytes = component.getImageFrench();
                videoPath = component.getVideoPathFrench();
                break;
            default:
                imageBytes = component.getImageEnglish();
                videoPath = component.getVideoPathEnglish();
        }
        if ((imageBytes == null || imageBytes.length == 0) &&
                (videoPath == null || videoPath.trim().isEmpty())) {
            imageBytes = component.getImageEnglish();
            videoPath = component.getVideoPathEnglish();
        }

        if (imageBytes != null && imageBytes.length > 0) {
            String b64 = Base64.getEncoder().encodeToString(imageBytes);
            mediaType = "image/jpeg";
            return ComponentShowDTO.builder()
                    .id(component.getId())
                    .text(text)
                    .mediaType(mediaType)
                    .base64Media(IMAGE_BASE64_PREFIX + b64)
                    .active(component.getActive())
                    .moduleId(component.getModule().getId())
                    .build();
        } else if (videoPath != null && !videoPath.trim().isEmpty()) {
            // byte[] vidBytes = ftpService.downloadFile(videoPath);
            mediaType = "video/mp4";
            // if (vidBytes != null && vidBytes.length > 0) {
            // String b64 = Base64.getEncoder().encodeToString(vidBytes);
            return ComponentShowDTO.builder()
                    .id(component.getId())
                    .text(text)
                    .mediaType(mediaType)
                    .base64Media(VIDEO_BASE64_PREFIX)
                    .active(component.getActive())
                    .moduleId(component.getModule().getId())
                    .build();

            // } else {
            // throw new FileReadException("Could not download media file: " + videoPath);
            // }
        }

        return ComponentShowDTO.builder()
                .id(component.getId())
                .text(text)
                .mediaType(mediaType)
                .base64Media(null)
                .active(component.getActive())
                .moduleId(component.getModule().getId())
                .build();
    }

    private String getLanguage(String lang) {
        switch (lang) {
            case "de":
                return "German";
            case "nl":
                return "Dutch";
            case "fr":
                return "French";
            case "en":
                return "English";
            default:
                String message = "Unsupported language: " + lang;
                log.error(message);
                throw new UnsupportedLanguageException(message);
        }
    }

    private String getComponentField(Component component, String methodName, String defaultValue) {
        try {
            Method method = Component.class.getMethod(methodName);
            return (String) method.invoke(component);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public Map<String, String> saveComponentMedia(
            MultipartFile videoFileEnglish,
            MultipartFile videoFileDutch,
            MultipartFile videoFileGerman,
            MultipartFile videoFileFrench) {

        Map<String, String> mediaPaths = new HashMap<>();
        mediaPaths.putAll(
                GlobalService.saveMedia(videoFileEnglish, uploadDirVideo, "English"));
        mediaPaths.putAll(
                GlobalService.saveMedia(videoFileDutch, uploadDirVideo, "Dutch"));
        mediaPaths.putAll(
                GlobalService.saveMedia(videoFileGerman, uploadDirVideo, "German"));
        mediaPaths.putAll(
                GlobalService.saveMedia(videoFileFrench, uploadDirVideo, "French"));

        return mediaPaths;
    }

    public String getMediaType(String base64Media) {
        if (base64Media != null) {
            if (base64Media.startsWith(IMAGE_BASE64_PREFIX)) {
                return "image/jpeg";
            } else if (base64Media.startsWith(VIDEO_BASE64_PREFIX)) {
                return "video/mp4";
            }
        }
        return null;
    }
}
