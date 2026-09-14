package com.ipm.firebase.demo.notifications;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import com.google.firebase.messaging.TopicManagementResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Servicio para manejar Firebase Cloud Messaging (FCM)
 * Permite enviar notificaciones push a dispositivos/usuarios
 */
@Service
public class NotificationService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    /**
     * Envía una notificación a un device token específico
     * @param deviceToken Token del dispositivo (obtenido en el frontend)
     * @param title Título de la notificación
     * @param body Cuerpo/descripción de la notificación
     * @param data Datos adicionales (opcional)
     * @return ID del mensaje enviado
     */
    public Map<String, Object> sendNotificationToDevice(
            String deviceToken,
            String title,
            String body,
            Map<String, String> data
    ) {
        try {
            Notification notification = Notification.builder()
                    .setTitle(title)
                    .setBody(body)
                    .build();

            Message.Builder messageBuilder = Message.builder()
                    .setNotification(notification)
                    .setToken(deviceToken);

            // Agregar datos adicionales si se proporcionan
            if (data != null && !data.isEmpty()) {
                messageBuilder.putAllData(data);
            }

            Message message = messageBuilder.build();

            String messageId = FirebaseMessaging.getInstance().send(message);
            logger.info("Notificación enviada con éxito. ID: {}", messageId);

            return Map.of(
                    "success", true,
                    "messageId", messageId,
                    "message", "Notificación enviada correctamente"
            );
        } catch (Exception e) {
            logger.error("Error al enviar notificación: {}", e.getMessage(), e);
            return Map.of(
                    "success", false,
                    "error", e.getMessage()
            );
        }
    }

    /**
     * Envía una notificación a todos los dispositivos suscritos a un tema (topic)
     * @param topic Nombre del tema
     * @param title Título
     * @param body Descripción
     * @param data Datos adicionales
     * @return Información del envío
     */
    public Map<String, Object> sendNotificationToTopic(
            String topic,
            String title,
            String body,
            Map<String, String> data
    ) {
        try {
            Notification notification = Notification.builder()
                    .setTitle(title)
                    .setBody(body)
                    .build();

            Message.Builder messageBuilder = Message.builder()
                    .setNotification(notification)
                    .setTopic(topic);

            if (data != null && !data.isEmpty()) {
                messageBuilder.putAllData(data);
            }

            Message message = messageBuilder.build();

            String messageId = FirebaseMessaging.getInstance().send(message);
            logger.info("Notificación enviada al topic '{}'. ID: {}", topic, messageId);

            return Map.of(
                    "success", true,
                    "messageId", messageId,
                    "topic", topic,
                    "message", "Notificación enviada al tema correctamente"
            );
        } catch (Exception e) {
            logger.error("Error al enviar notificación al topic: {}", e.getMessage(), e);
            return Map.of(
                    "success", false,
                    "error", e.getMessage()
            );
        }
    }

    /**
     * Suscribe un dispositivo a un tema
     * @param deviceToken Token del dispositivo
     * @param topic Nombre del tema
     * @return Información de la suscripción
     */
    public Map<String, Object> subscribeToTopic(String deviceToken, String topic) {
        try {
            TopicManagementResponse response = FirebaseMessaging.getInstance()
                    .subscribeToTopic(List.of(deviceToken), topic);

            logger.info("Dispositivo suscrito al topic '{}'. Éxito: {}",
                    topic, response.getSuccessCount());

            return Map.of(
                    "success", true,
                    "topic", topic,
                    "successCount", response.getSuccessCount(),
                    "failureCount", response.getFailureCount(),
                    "message", "Suscripción completada"
            );
        } catch (Exception e) {
            logger.error("Error al suscribir al topic: {}", e.getMessage(), e);
            return Map.of(
                    "success", false,
                    "error", e.getMessage()
            );
        }
    }

    /**
     * Desuscribe un dispositivo de un tema
     * @param deviceToken Token del dispositivo
     * @param topic Nombre del tema
     * @return Información de la desuscripción
     */
    public Map<String, Object> unsubscribeFromTopic(String deviceToken, String topic) {
        try {
            TopicManagementResponse response = FirebaseMessaging.getInstance()
                    .unsubscribeFromTopic(List.of(deviceToken), topic);

            logger.info("Dispositivo desuscrito del topic '{}'. Éxito: {}",
                    topic, response.getSuccessCount());

            return Map.of(
                    "success", true,
                    "topic", topic,
                    "successCount", response.getSuccessCount(),
                    "failureCount", response.getFailureCount(),
                    "message", "Desuscripción completada"
            );
        } catch (Exception e) {
            logger.error("Error al desuscribirse del topic: {}", e.getMessage(), e);
            return Map.of(
                    "success", false,
                    "error", e.getMessage()
            );
        }
    }
}
