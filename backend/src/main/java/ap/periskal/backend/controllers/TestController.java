package ap.periskal.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import ap.periskal.backend.model.TestMessage;
import ap.periskal.backend.repository.TestMessageRepo;

import java.util.List;

@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private TestMessageRepo messageRepository;

    @GetMapping
    public List<TestMessage> getAllMessages() {
        return messageRepository.findAll();
    }

    @PostMapping
    public TestMessage saveMessage(@RequestBody TestMessage message) {
        return messageRepository.save(message);
    }
}