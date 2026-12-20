package Agri.AgriConnect.Controller;

import Agri.AgriConnect.Dto.FarmerDto.ChatRequestDTO;
import Agri.AgriConnect.Dto.FarmerDto.ChatResponseDTO;
import Agri.AgriConnect.Service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping("/send")
    public ResponseEntity<ChatResponseDTO> sendMessage(@RequestBody ChatRequestDTO request) {
        ChatResponseDTO response = chatService.chat(request);
        return ResponseEntity.ok(response);
    }
}
