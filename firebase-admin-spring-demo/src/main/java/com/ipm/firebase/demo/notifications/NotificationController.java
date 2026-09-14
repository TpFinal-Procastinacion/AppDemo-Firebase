package com.ipm.firebase.demo.notifications;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/**
 * Controlador para manejar notificaciones Firebase Cloud Messaging (FCM)
 * Endpoints disponibles:
 * - POST /api/notifications/send-to-device: Envía notificación a un dispositivo específico
 * - POST /api/notifications/send-to-topic: Envía notificación a todos en un tema
 * - POST /api/notifications/subscribe: Suscribe dispositivo a un tema
 * - POST /api/notifications/unsubscribe: Desuscribe dispositivo de un tema
 */
@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:5175"}, allowCredentials = "true")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Envía una notificación push a un dispositivo específico
     * @param request Contiene: deviceToken, title, body, data (opcional)
     * @return Resultado del envío (messageId si fue exitoso)
     */
    @PostMapping("/send-to-device")
    public ResponseEntity<Map<String, Object>> sendToDevice(
            @RequestBody SendNotificationRequest request
    ) {
        validateNotificationRequest(request);
        
        Map<String, Object> result = notificationService.sendNotificationToDevice(
                request.deviceToken(),
                request.title(),
                request.body(),
                request.data()
        );
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    /**
     * Envía una notificación a todos los dispositivos suscritos a un tema
     * @param request Contiene: topic, title, body, data (opcional)
     * @return Resultado del envío
     */
    @PostMapping("/send-to-topic")
    public ResponseEntity<Map<String, Object>> sendToTopic(
            @RequestBody SendTopicNotificationRequest request
    ) {
        validateTopicNotificationRequest(request);
        
        Map<String, Object> result = notificationService.sendNotificationToTopic(
                request.topic(),
                request.title(),
                request.body(),
                request.data()
        );
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    /**
     * Suscribe un dispositivo a un tema
     * @param request Contiene: deviceToken, topic
     * @return Información de la suscripción
     */
    @PostMapping("/subscribe")
    public ResponseEntity<Map<String, Object>> subscribe(
            @RequestBody TopicSubscriptionRequest request
    ) {
        validateSubscriptionRequest(request);
        
        Map<String, Object> result = notificationService.subscribeToTopic(
                request.deviceToken(),
                request.topic()
        );
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    /**
     * Desuscribe un dispositivo de un tema
     * @param request Contiene: deviceToken, topic
     * @return Información de la desuscripción
     */
    @PostMapping("/unsubscribe")
    public ResponseEntity<Map<String, Object>> unsubscribe(
            @RequestBody TopicSubscriptionRequest request
    ) {
        validateSubscriptionRequest(request);
        
        Map<String, Object> result = notificationService.unsubscribeFromTopic(
                request.deviceToken(),
                request.topic()
        );
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    // Métodos de validación
    private void validateNotificationRequest(SendNotificationRequest request) {
        if (request.deviceToken() == null || request.deviceToken().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "deviceToken es requerido");
        }
        if (request.title() == null || request.title().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title es requerido");
        }
        if (request.body() == null || request.body().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "body es requerido");
        }
    }

    private void validateTopicNotificationRequest(SendTopicNotificationRequest request) {
        if (request.topic() == null || request.topic().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "topic es requerido");
        }
        if (request.title() == null || request.title().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title es requerido");
        }
        if (request.body() == null || request.body().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "body es requerido");
        }
    }

    private void validateSubscriptionRequest(TopicSubscriptionRequest request) {
        if (request.deviceToken() == null || request.deviceToken().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "deviceToken es requerido");
        }
        if (request.topic() == null || request.topic().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "topic es requerido");
        }
    }
}
