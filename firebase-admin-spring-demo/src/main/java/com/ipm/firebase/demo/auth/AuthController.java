package com.ipm.firebase.demo.auth;

import com.google.firebase.auth.FirebaseAuthException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:5175"}, allowCredentials = "true")
public class AuthController {

    private final TokenVerifierService tokenVerifierService;

    public AuthController(TokenVerifierService tokenVerifierService) {
        this.tokenVerifierService = tokenVerifierService;
    }

    @PostMapping("/verify")
    public VerifyTokenResponse verify(
            @RequestBody(required = false) VerifyTokenRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) throws FirebaseAuthException {
        String idToken = resolveToken(request, authorization);
        return tokenVerifierService.verify(idToken);
    }

    private String resolveToken(VerifyTokenRequest request, String authorization) {
        if (request != null && StringUtils.hasText(request.idToken())) {
            return request.idToken().trim();
        }

        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            String bearerToken = authorization.substring(7).trim();
            if (StringUtils.hasText(bearerToken)) {
                return bearerToken;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debes enviar idToken en body o Authorization: Bearer <token>"
        );
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @ExceptionHandler(FirebaseAuthException.class)
    public ResponseEntity<Map<String, String>> handleFirebaseAuthException(FirebaseAuthException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("valid", "false", "error", ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleIllegalState(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "valid", "false",
                        "error", "Firebase Admin no está inicializado. Configurá FIREBASE_SERVICE_ACCOUNT_PATH o GOOGLE_APPLICATION_CREDENTIALS.",
                        "details", ex.getMessage()
                ));
    }
}
