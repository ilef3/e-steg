package tn.steg.esteg.web;

import org.springframework.web.bind.annotation.*;
import tn.steg.esteg.service.AssistantStegService;

import java.util.Map;

@RestController
@RequestMapping("/api/assistant")
public class AssistantApiController {

    private final AssistantStegService assistantStegService;

    public AssistantApiController(AssistantStegService assistantStegService) {
        this.assistantStegService = assistantStegService;
    }

    @PostMapping("/chat")
    public Map<String, String> chat(@RequestBody Map<String, String> payload) {
        String question = payload.get("question");
        String reponse = assistantStegService.repondre(question);
        return Map.of("reponse", reponse);
    }
}
