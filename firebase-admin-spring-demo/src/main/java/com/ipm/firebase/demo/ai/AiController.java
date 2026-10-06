package com.ipm.firebase.demo.ai;

import com.google.firebase.auth.FirebaseAuthException;
import com.ipm.firebase.demo.audit.AuditService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

/** Protegido por AdminAuthInterceptor (/api/ai/** requiere admin: true). */
@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:5175"}, allowCredentials = "true")
public class AiController {

    public record AiCommandRequest(String prompt, Boolean dryRun) {}

    private final AiCommandService service;
    private final AuditService audit;

    public AiController(AiCommandService service, AuditService audit) {
        this.service = service;
        this.audit = audit;
    }

    @PostMapping("/command")
    public ResponseEntity<Map<String, Object>> command(@RequestBody AiCommandRequest body, HttpServletRequest req)
            throws FirebaseAuthException {
        if (body == null || body.prompt() == null || body.prompt().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "prompt es requerido");
        }
        String uid = (String) req.getAttribute("user_uid");
        boolean dryRun = body.dryRun() == null || body.dryRun(); // por defecto: solo vista previa
        return ResponseEntity.ok(service.handle(uid, body.prompt(), dryRun, uid));
    }

    @GetMapping("/audit")
    public List<Map<String, Object>> audit(@RequestParam(defaultValue = "50") int limit) {
        return audit.latest(Math.max(1, Math.min(limit, 200)));
    }

    @ExceptionHandler(FirebaseAuthException.class)
    public ResponseEntity<Map<String, String>> handleFirebase(FirebaseAuthException ex) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of("error", ex.getMessage()));
    }
}
