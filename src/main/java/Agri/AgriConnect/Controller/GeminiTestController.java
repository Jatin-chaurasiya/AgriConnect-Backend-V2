package Agri.AgriConnect.Controller;

import Agri.AgriConnect.Service.GeminiService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gemini")
public class GeminiTestController {

    private final GeminiService geminiService;

    public GeminiTestController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @GetMapping("/test")
    public String testGemini() {

        String prompt =
                "Explain in simple words why soil type is important for crop selection.";

        return geminiService.generateText(prompt);
    }
}