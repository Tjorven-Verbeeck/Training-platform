package ap.periskal.backend.service;

import java.util.List;
import static java.util.stream.Collectors.toList;

import org.springframework.stereotype.Service;

import ap.periskal.backend.dto.FaqDTO;
import ap.periskal.backend.model.Faq;
import ap.periskal.backend.repository.FaqRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FaqService {

    private final FaqRepository faqRepository;

    public List<FaqDTO> getAllFaqs() {
        return faqRepository.findAll().stream()
                .map(faq -> FaqDTO.builder()
                        .id(faq.getId())
                        .question(faq.getFaqEnglish())
                        .answer(faq.getAnswerEnglish())
                        .faqEnglish(faq.getFaqEnglish())
                        .answerEnglish(faq.getAnswerEnglish())
                        .faqDutch(faq.getFaqDutch())
                        .answerDutch(faq.getAnswerDutch())
                        .faqFrench(faq.getFaqFrench())
                        .answerFrench(faq.getAnswerFrench())
                        .faqGerman(faq.getFaqGerman())
                        .answerGerman(faq.getAnswerGerman())
                        .build())
                .collect(toList());
    }

    public FaqDTO createFaq(FaqDTO dto) {
        Faq faq = Faq.builder()
                .question(dto.getFaqEnglish())
                .answer(dto.getAnswerEnglish())
                .faqEnglish(dto.getFaqEnglish())
                .answerEnglish(dto.getAnswerEnglish())
                .faqDutch(dto.getFaqDutch())
                .answerDutch(dto.getAnswerDutch())
                .faqFrench(dto.getFaqFrench())
                .answerFrench(dto.getAnswerFrench())
                .faqGerman(dto.getFaqGerman())
                .answerGerman(dto.getAnswerGerman())
                .build();
        Faq saved = faqRepository.save(faq);
        dto.setId(saved.getId());
        return dto;
    }

    public void deleteFaq(Long id) {
        faqRepository.deleteById(id);
    }

    public FaqDTO updateFaq(Long id, FaqDTO dto) {
        Faq existingFaq = faqRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("FAQ not found with id " + id));

        existingFaq.setFaqEnglish(dto.getFaqEnglish());
        existingFaq.setAnswerEnglish(dto.getAnswerEnglish());
        existingFaq.setFaqDutch(dto.getFaqDutch());
        existingFaq.setAnswerDutch(dto.getAnswerDutch());
        existingFaq.setFaqFrench(dto.getFaqFrench());
        existingFaq.setAnswerFrench(dto.getAnswerFrench());
        existingFaq.setFaqGerman(dto.getFaqGerman());
        existingFaq.setAnswerGerman(dto.getAnswerGerman());

        Faq updated = faqRepository.save(existingFaq);

        return FaqDTO.builder()
            .id(updated.getId())
            .faqEnglish(updated.getFaqEnglish())
            .answerEnglish(updated.getAnswerEnglish())
            .faqDutch(updated.getFaqDutch())
            .answerDutch(updated.getAnswerDutch())
            .faqFrench(updated.getFaqFrench())
            .answerFrench(updated.getAnswerFrench())
            .faqGerman(updated.getFaqGerman())
            .answerGerman(updated.getAnswerGerman())
            .build();
    }
}
