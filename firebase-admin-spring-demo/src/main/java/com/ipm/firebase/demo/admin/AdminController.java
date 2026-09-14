package com.ipm.firebase.demo.admin;

import com.google.firebase.auth.FirebaseAuthException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:5175"}, allowCredentials = "true")
public class AdminController {

    private final AdminRoleService adminRoleService;

    public AdminController(AdminRoleService adminRoleService) {
        this.adminRoleService = adminRoleService;
    }

    /**
     * Endpoint para asignar rol admin a un usuario
     * NOTA: En producción, proteger este endpoint con autenticación de admin superuser
     * @param request Contiene el uid del usuario a promover
     * @return Resultado de la operación
     */
    @PostMapping("/set-admin")
    public ResponseEntity<Map<String, Object>> setAdmin(@RequestBody AdminRoleRequest request) 
            throws FirebaseAuthException {
        
        if (request.uid() == null || request.uid().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "uid es requerido"
            );
        }

        Map<String, Object> result = adminRoleService.setAdminRole(request.uid());
        return ResponseEntity.ok(result);
    }

    /**
     * Endpoint para remover rol admin de un usuario
     * NOTA: En producción, proteger este endpoint con autenticación de admin superuser
     * @param request Contiene el uid del usuario
     * @return Resultado de la operación
     */
    @PostMapping("/remove-admin")
    public ResponseEntity<Map<String, Object>> removeAdmin(@RequestBody AdminRoleRequest request)
            throws FirebaseAuthException {

        if (request.uid() == null || request.uid().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "uid es requerido"
            );
        }

        Map<String, Object> result = adminRoleService.removeAdminRole(request.uid());
        return ResponseEntity.ok(result);
    }

    /**
     * Endpoint protegido: panel de admin
     * Verifica que el token contenga custom claim admin: true
     * El interceptor AdminAuthInterceptor valida el token antes de llegar aquí
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        // El interceptor ya validó que el token es válido y tiene admin: true
        // Aquí simplemente retornamos el dashboard
        return ResponseEntity.ok(Map.of(
                "message", "✓ Bienvenido al panel de administrador",
                "features", new String[]{
                        "Gestionar usuarios",
                        "Ver logs del sistema",
                        "Configuración de seguridad",
                        "Asignar/revocar roles"
                },
                "timestamp", System.currentTimeMillis()
        ));
    }

    @ExceptionHandler(FirebaseAuthException.class)
    public ResponseEntity<Map<String, String>> handleFirebaseAuthException(FirebaseAuthException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", ex.getMessage()));
    }
}
