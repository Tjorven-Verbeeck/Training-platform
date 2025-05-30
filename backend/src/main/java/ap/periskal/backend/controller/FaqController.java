package ap.periskal.backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ap.periskal.backend.dto.FaqDTO;
import ap.periskal.backend.service.FaqService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/faq")
@RequiredArgsConstructor
public class FaqController {

    private final FaqService faqService;

    @GetMapping
    public List<FaqDTO> getFaqs() {
        return faqService.getAllFaqs();
    }

    @PostMapping
    public FaqDTO createFaq(@RequestBody FaqDTO faqDTO) {
        return faqService.createFaq(faqDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteFaq(@PathVariable Long id) {
        faqService.deleteFaq(id);
    }

    @PutMapping("/{id}")
    public FaqDTO updateFaq(@PathVariable Long id, @RequestBody FaqDTO faqDTO) {
        return faqService.updateFaq(id, faqDTO);
    }
}
