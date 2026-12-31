package rubiumwebsite.com.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import rubiumwebsite.com.Entity.Client;
import rubiumwebsite.com.Service.ClientService;

import java.util.LinkedHashMap;
import java.util.Map;

@CrossOrigin(origins = {
        "https://rubiumai.com",
        "https://www.rubiumai.com",
        "http://localhost:5173",
        "http://localhost:5174",
        "http://127.0.0.1:5173",
        "http://127.0.0.1:4174"
})
@RestController
@RequestMapping
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @PostMapping("/submit")
    public ResponseEntity<?> submit(
            @Valid @RequestBody Client client,
            @RequestHeader(value = "X-Honeypot", required = false) String honeypotHeader
    ) {
        if (honeypotHeader != null && !honeypotHeader.isBlank()) {
            return ResponseEntity.ok(Map.of("status", "accepted"));
        }
        if (Boolean.FALSE.equals(client.getConsent())) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Consent is required before submitting an enquiry.")
            );
        }

        Client savedClient = clientService.saveContact(client);
        return ResponseEntity.ok(savedClient);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError err : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(err.getField(), err.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "message", "Please review the highlighted fields.",
                "errors", fieldErrors
        ));
    }
}
