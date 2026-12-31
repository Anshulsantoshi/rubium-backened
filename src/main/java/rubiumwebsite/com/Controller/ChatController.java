package rubiumwebsite.com.Controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import rubiumwebsite.com.Service.ChatService;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {
        "https://rubiumai.com",
        "https://www.rubiumai.com",
        "http://localhost:5173",
        "http://localhost:5174",
        "http://127.0.0.1:5173",
        "http://127.0.0.1:4174"
})
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        String conversationId = request.get("conversationId");

        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Message cannot be empty"));
        }

        if (conversationId == null || conversationId.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Conversation ID cannot be empty"));
        }

        String reply = chatService.chatResponse(message, conversationId);
        return ResponseEntity.ok(Map.of("reply", reply));
    }

    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamChat(@RequestBody Map<String, String> request) {
        SseEmitter emitter = new SseEmitter(25_000L);
        String message = request.get("message");
        String conversationId = request.get("conversationId");

        if (message == null || message.isBlank() || conversationId == null || conversationId.isBlank()) {
            try {
                emitter.send(SseEmitter.event().data(Map.of("error", "Message and conversationId are required.")));
            } catch (IOException ignored) {
            }
            emitter.complete();
            return emitter;
        }

        Optional<String> instant = chatService.getInstantReply(message);
        if (instant.isPresent()) {
            try {
                emitter.send(SseEmitter.event().data(Map.of("delta", instant.get())));
                emitter.send(SseEmitter.event().data(Map.of("done", true)));
            } catch (IOException ignored) {
            }
            emitter.complete();
            return emitter;
        }

        chatService.streamChatResponse(message, conversationId).subscribe(
                chunk -> {
                    if (chunk != null && !chunk.isEmpty()) {
                        try {
                            emitter.send(SseEmitter.event().data(Map.of("delta", chunk)));
                        } catch (IOException e) {
                            emitter.completeWithError(e);
                        }
                    }
                },
                error -> {
                    try {
                        emitter.send(SseEmitter.event().data(Map.of("error", "Assistant stream interrupted.")));
                    } catch (IOException ignored) {
                    }
                    emitter.completeWithError(error);
                },
                () -> {
                    try {
                        emitter.send(SseEmitter.event().data(Map.of("done", true)));
                    } catch (IOException ignored) {
                    }
                    emitter.complete();
                }
        );

        return emitter;
    }
}
