package ap.periskal.backend.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.ActiveModuleDTO;
import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.dto.OptionDTO;
import ap.periskal.backend.dto.QuestionDTO;
import ap.periskal.backend.exception.notfound.ModuleNotFoundException;
import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
import ap.periskal.backend.exception.validation.module.InvalidModuleDataException;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Option;
import ap.periskal.backend.model.Question;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final TrainingRepository trainingRepository;
    private final ProgressService progressService;

    public ModuleService(ModuleRepository moduleRepository, TrainingRepository trainingRepository,
            ProgressService progressService) {
        this.moduleRepository = moduleRepository;
        this.trainingRepository = trainingRepository;
        this.progressService = progressService;
    }

    public ModuleDTO createModule(
            ModuleDTO moduleDTO,
            Map<String, MultipartFile> questionImages) {

        validateModuleDTO(moduleDTO);

        if (moduleDTO.getTrainingID() == null) {
            log.warn("Training ID is null");
            throw new TrainingNotFoundException("Training ID cannot be null");
        }

        Training training = trainingRepository.findById(moduleDTO.getTrainingID())
                .orElseThrow(() -> {
                    String msg = "Training not found with ID: " + moduleDTO.getTrainingID();
                    log.error(msg);
                    return new TrainingNotFoundException(msg);
                });

        Module module = Module.builder()
                .nameEnglish(moduleDTO.getNameEnglish())
                .descriptionEnglish(moduleDTO.getDescriptionEnglish())
                .nameGerman(moduleDTO.getNameGerman())
                .descriptionGerman(moduleDTO.getDescriptionGerman())
                .nameFrench(moduleDTO.getNameFrench())
                .descriptionFrench(moduleDTO.getDescriptionFrench())
                .nameDutch(moduleDTO.getNameDutch())
                .descriptionDutch(moduleDTO.getDescriptionDutch())
                .active(moduleDTO.isActive())
                .training(training)
                .build();

        if (moduleDTO.getComponents() != null && !moduleDTO.getComponents().isEmpty()) {
            List<Component> components = moduleDTO.getComponents().stream()
                    .map(cDto -> Component.builder()
                            .textEnglish(cDto.getTextEnglish())
                            .active(cDto.isActive())
                            .imagePathEnglish(cDto.getImagePathEnglish())
                            .videoPathEnglish(cDto.getVideoPathEnglish())
                            .textDutch(cDto.getTextDutch())
                            .imagePathDutch(cDto.getImagePathDutch())
                            .videoPathDutch(cDto.getVideoPathDutch())
                            .textGerman(cDto.getTextGerman())
                            .imagePathGerman(cDto.getImagePathGerman())
                            .videoPathGerman(cDto.getVideoPathGerman())
                            .textFrench(cDto.getTextFrench())
                            .imagePathFrench(cDto.getImagePathFrench())
                            .videoPathFrench(cDto.getVideoPathFrench())
                            .module(module)
                            .build())
                    .collect(Collectors.toList());
            module.setComponents(components);
        }

        if (moduleDTO.getQuestions() != null && !moduleDTO.getQuestions().isEmpty()) {
            List<Question> questions = new ArrayList<>();
            for (int qIndex = 0; qIndex < moduleDTO.getQuestions().size(); qIndex++) {
                QuestionDTO qDto = moduleDTO.getQuestions().get(qIndex);
                Question.QuestionBuilder qb = Question.builder()
                        .textEnglish(qDto.getTextEnglish())
                        .textGerman(qDto.getTextGerman())
                        .textFrench(qDto.getTextFrench())
                        .textDutch(qDto.getTextDutch())
                        .module(module);

                if (questionImages != null) {
                    String baseKey = String.format("questionImages[%d][%d]", 0, qIndex);
                    MultipartFile en = questionImages.get(baseKey + "[en]");
                    MultipartFile de = questionImages.get(baseKey + "[de]");
                    MultipartFile fr = questionImages.get(baseKey + "[fr]");
                    MultipartFile nl = questionImages.get(baseKey + "[nl]");
                    if (en != null && !en.isEmpty())
                        try {
                            qb.pictureEnglish(toBytes(en));
                        } catch (IOException e) {

                            e.printStackTrace();
                        }
                    if (de != null && !de.isEmpty())
                        try {
                            qb.pictureGerman(toBytes(de));
                        } catch (IOException e) {

                            e.printStackTrace();
                        }
                    if (fr != null && !fr.isEmpty())
                        try {
                            qb.pictureFrench(toBytes(fr));
                        } catch (IOException e) {

                            e.printStackTrace();
                        }
                    if (nl != null && !nl.isEmpty())
                        try {
                            qb.pictureDutch(toBytes(nl));
                        } catch (IOException e) {

                            e.printStackTrace();
                        }
                }

                Question question = qb.build();

                if (qDto.getOptions() != null && !qDto.getOptions().isEmpty()) {
                    List<Option> options = qDto.getOptions().stream()
                            .map(oDto -> Option.builder()
                                    .textEnglish(oDto.getTextEnglish())
                                    .textGerman(oDto.getTextGerman())
                                    .textFrench(oDto.getTextFrench())
                                    .textDutch(oDto.getTextDutch())
                                    .isCorrect(oDto.getIsCorrect())
                                    .question(question)
                                    .build())
                            .collect(Collectors.toList());
                    question.setOptions(options);
                }

                questions.add(question);
            }
            module.setQuestions(questions);
        }

        Module saved = moduleRepository.save(module);
        return convertToDTO(saved);
    }

    public ModuleDTO updateModule(ModuleDTO moduleDTO, Map<String, MultipartFile> questionImages) {
        validateModuleDTO(moduleDTO);

        Module module = moduleRepository.findById(moduleDTO.getId())
                .orElseThrow(() -> {
                    String msg = "Module not found with ID: " + moduleDTO.getId();
                    log.error(msg);
                    return new ModuleNotFoundException(msg);
                });

        module.setNameEnglish(moduleDTO.getNameEnglish());
        module.setDescriptionEnglish(moduleDTO.getDescriptionEnglish());
        module.setNameDutch(moduleDTO.getNameDutch());
        module.setDescriptionDutch(moduleDTO.getDescriptionDutch());
        module.setNameGerman(moduleDTO.getNameGerman());
        module.setDescriptionGerman(moduleDTO.getDescriptionGerman());
        module.setNameFrench(moduleDTO.getNameFrench());
        module.setDescriptionFrench(moduleDTO.getDescriptionFrench());
        module.setQuestionAmount(moduleDTO.getQuestionAmount());
        module.setActive(moduleDTO.isActive());

        if (moduleDTO.getQuestions() != null) {
            module.getQuestions().clear();
            List<Question> updated = new ArrayList<>();
            for (int qIndex = 0; qIndex < moduleDTO.getQuestions().size(); qIndex++) {
                QuestionDTO qDto = moduleDTO.getQuestions().get(qIndex);
                Question.QuestionBuilder qb = Question.builder()
                        .id(qDto.getId())
                        .textEnglish(qDto.getTextEnglish())
                        .textGerman(qDto.getTextGerman())
                        .textFrench(qDto.getTextFrench())
                        .textDutch(qDto.getTextDutch())
                        .pictureEnglish(qDto.getPictureEnglish())
                        .pictureGerman(qDto.getPictureGerman())
                        .pictureFrench(qDto.getPictureFrench())
                        .pictureDutch(qDto.getPictureDutch())
                        .module(module);

                if (questionImages != null) {
                    String baseKey = String.format("questionImages[%d][%d]", 0, qIndex);
                    MultipartFile en = questionImages.get(baseKey + "[en]");
                    if (en != null && !en.isEmpty()) {
                        try {
                            qb.pictureEnglish(toBytes(en));
                        } catch (IOException e) {

                            e.printStackTrace();
                        }
                    }
                    MultipartFile de = questionImages.get(baseKey + "[de]");
                    if (de != null && !de.isEmpty()) {
                        try {
                            qb.pictureGerman(toBytes(de));
                        } catch (IOException e) {

                            e.printStackTrace();
                        }
                    }
                    MultipartFile fr = questionImages.get(baseKey + "[fr]");
                    if (fr != null && !fr.isEmpty()) {
                        try {
                            qb.pictureFrench(toBytes(fr));
                        } catch (IOException e) {

                            e.printStackTrace();
                        }
                    }
                    MultipartFile nl = questionImages.get(baseKey + "[nl]");
                    if (nl != null && !nl.isEmpty()) {
                        try {
                            qb.pictureDutch(toBytes(nl));
                        } catch (IOException e) {

                            e.printStackTrace();
                        }
                    }
                }

                Question question = qb.build();
                if (qDto.getOptions() != null && !qDto.getOptions().isEmpty()) {
                    List<Option> options = qDto.getOptions().stream()
                            .map(oDto -> Option.builder()
                                    .textEnglish(oDto.getTextEnglish())
                                    .textGerman(oDto.getTextGerman())
                                    .textFrench(oDto.getTextFrench())
                                    .textDutch(oDto.getTextDutch())
                                    .isCorrect(oDto.getIsCorrect())
                                    .question(question)
                                    .build())
                            .collect(Collectors.toList());
                    question.setOptions(options);
                }
                updated.add(question);
            }
            module.getQuestions().addAll(updated);
        }

        Module saved = moduleRepository.save(module);
        return convertToDTO(saved);
    }

    public List<ModuleDTO> getModulesForTraining(Long id) {
        List<Module> modules = moduleRepository.findByTraining_id(id);
        if (modules == null || modules.isEmpty()) {
            String message = "No modules found for training ID: " + id;
            log.warn(message);
            throw new ModuleNotFoundException(message);
        }
        return modules.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ActiveModuleDTO> getActiveModulesForTraining(Long id, String lang, String userID) {
        List<Module> modules = moduleRepository.findByTraining_IdAndActiveTrue(id);
        if (modules == null || modules.isEmpty()) {
            throw new IllegalArgumentException("No modules found for training ID: " + id);
        }
        return modules.stream()
                .map(module -> convertToActiveDTO(module, lang, userID))
                .collect(Collectors.toList());
    }

    public ModuleDTO getModuleDTO(Long id) {
        Module module = moduleRepository.findById(id)
                .orElseThrow(() -> {
                    String message = "Module not found with ID: " + id;
                    log.error(message);
                    return new ModuleNotFoundException(message);
                });
        return convertToDTO(module);
    }

    private ModuleDTO convertToDTO(Module module) {
        return ModuleDTO.builder()
                .id(module.getId())
                .active(module.getActive())
                .questionAmount(module.getQuestionAmount())
                .nameEnglish(module.getNameEnglish())
                .descriptionEnglish(module.getDescriptionEnglish())
                .nameGerman(module.getNameGerman())
                .descriptionGerman(module.getDescriptionGerman())
                .nameFrench(module.getNameFrench())
                .descriptionFrench(module.getDescriptionFrench())
                .nameDutch(module.getNameDutch())
                .descriptionDutch(module.getDescriptionDutch())
                .trainingID(module.getTraining().getId())
                .components(module.getComponents().stream()
                        .map(component -> ComponentDTO.builder()
                                .id(component.getId())
                                .textEnglish(component.getTextEnglish())
                                .active(component.getActive())
                                .imagePathEnglish(component.getImagePathEnglish())
                                .videoPathEnglish(component.getVideoPathEnglish())
                                .textDutch(component.getTextDutch())
                                .imagePathDutch(component.getImagePathDutch())
                                .videoPathDutch(component.getVideoPathDutch())
                                .textGerman(component.getTextGerman())
                                .imagePathGerman(component.getImagePathGerman())
                                .videoPathGerman(component.getVideoPathGerman())
                                .textFrench(component.getTextFrench())
                                .imagePathFrench(component.getImagePathFrench())
                                .videoPathFrench(component.getVideoPathFrench())
                                .moduleId(module.getId())
                                .build())
                        .collect(Collectors.toList()))
                .questions(module.getQuestions().stream()
                        .map(question -> QuestionDTO.builder()
                                .id(question.getId())
                                .textEnglish(question.getTextEnglish())
                                .textGerman(question.getTextGerman())
                                .textFrench(question.getTextFrench())
                                .textDutch(question.getTextDutch())
                                .pictureEnglish(question.getPictureEnglish())
                                .pictureGerman(question.getPictureGerman())
                                .pictureFrench(question.getPictureFrench())
                                .pictureDutch(question.getPictureDutch())
                                .options(question.getOptions().stream()
                                        .map(option -> OptionDTO.builder()
                                                .id(option.getId())
                                                .textEnglish(option.getTextEnglish())
                                                .textGerman(option.getTextGerman())
                                                .textFrench(option.getTextFrench())
                                                .textDutch(option.getTextDutch())
                                                .isCorrect(option.getIsCorrect())
                                                .build())
                                        .collect(Collectors.toList()))
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }

    public ActiveModuleDTO convertToActiveDTO(Module module, String lang, String userId) {
        String name = "";
        String description = "";

        switch (lang) {
            case "nl":
                name = module.getNameDutch();
                description = module.getDescriptionDutch();
                break;
            case "de":
                name = module.getNameGerman();
                description = module.getDescriptionGerman();
                break;
            case "fr":
                name = module.getNameFrench();
                description = module.getDescriptionFrench();
                break;
            case "en":
                name = module.getNameEnglish();
                description = module.getDescriptionEnglish();
                break;
            default:
                name = module.getNameEnglish();
                description = module.getDescriptionEnglish();
                break;
        }
        if (name == null || name.isEmpty()) {
            name = module.getNameEnglish();
            description = module.getDescriptionEnglish();
        }
        return ActiveModuleDTO.builder()
                .id(module.getId())
                .active(module.getActive())
                .name(name)
                .description(description)
                .trainingID(module.getTraining().getId())
                .progressPercentage(progressService.calculateModuleProgress(module.getId(), userId))
                .time(progressService.getLatestProgressTimeForModule(module.getId(), userId))
                .build();
    }

    private boolean isLanguageFieldsValid(String name, String description) {
        boolean isNameFilled = !isBlank(name);
        boolean isDescriptionFilled = !isBlank(description);
        return isNameFilled == isDescriptionFilled;
    }

    private void validateModuleDTO(ModuleDTO moduleDTO) {
        if (isBlank(moduleDTO.getNameEnglish())) {
            throw new InvalidModuleDataException("English module name cannot be empty");
        }
        if (isBlank(moduleDTO.getDescriptionEnglish())) {
            throw new InvalidModuleDataException("English module description cannot be empty");
        }
        if (!isLanguageFieldsValid(moduleDTO.getNameDutch(), moduleDTO.getDescriptionDutch())) {
            throw new InvalidModuleDataException("Both name and description must be filled or both empty for Dutch");
        }
        if (!isLanguageFieldsValid(moduleDTO.getNameGerman(), moduleDTO.getDescriptionGerman())) {
            throw new InvalidModuleDataException("Both name and description must be filled or both empty for German");
        }
        if (!isLanguageFieldsValid(moduleDTO.getNameFrench(), moduleDTO.getDescriptionFrench())) {
            throw new InvalidModuleDataException("Both name and description must be filled or both empty for French");
        }

        if (moduleDTO.getQuestions() != null) {
            for (QuestionDTO questionDTO : moduleDTO.getQuestions()) {
                if (isBlank(questionDTO.getTextEnglish())) {
                    throw new InvalidModuleDataException("English question text cannot be empty");
                }
                if (questionDTO.getOptions() != null) {
                    for (OptionDTO optionDTO : questionDTO.getOptions()) {
                        if (isBlank(optionDTO.getTextEnglish())) {
                            throw new InvalidModuleDataException("English option text cannot be empty");
                        }
                    }
                }
            }
        }
    }

    private boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    private Byte[] toBytes(MultipartFile file) throws IOException {
        byte[] raw = file.getBytes();
        Byte[] boxed = new Byte[raw.length];
        for (int i = 0; i < raw.length; i++) {
            boxed[i] = raw[i];
        }
        return boxed;
    }

}