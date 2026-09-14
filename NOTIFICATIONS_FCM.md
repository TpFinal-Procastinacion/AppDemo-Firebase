# 🔔 Firebase Cloud Messaging (FCM) - Notificaciones Push

## Descripción

Este módulo implementa **Firebase Cloud Messaging (FCM)** para enviar notificaciones push a los usuarios de la app.

**Características:**
- ✅ Envío de notificaciones a dispositivos específicos
- ✅ Envío a temas (topics) para múltiples usuarios
- ✅ Suscripción/desuscripción a temas
- ✅ Manejo de notificaciones en foreground y background
- ✅ Service Worker para recibir notificaciones cuando la app está cerrada
- ✅ Panel interactivo de prueba en el frontend

---

## Arquitectura

### Backend (Spring Boot)

**Componentes:**
- `NotificationService.java` - Lógica para enviar notificaciones via Firebase Admin SDK
- `NotificationController.java` - Endpoints REST para operaciones de notificación
- DTOs: `SendNotificationRequest`, `SendTopicNotificationRequest`, `TopicSubscriptionRequest`

### Frontend (Vite)

**Componentes:**
- `firebase.js` - Inicialización de Firebase Messaging
- `firebase-messaging-sw.js` - Service Worker para notificaciones en background
- `notificationPanel.js` - Módulo de UI y gestión de notificaciones
- `main.js` - Integración con la app principal
- `styles.css` - Estilos para el panel

---

## 🚀 Endpoints disponibles

### 1. Enviar notificación a dispositivo específico

```http
POST /api/notifications/send-to-device
Content-Type: application/json

{
  "deviceToken": "token-del-dispositivo-aqui",
  "title": "Título de la notificación",
  "body": "Descripción de la notificación",
  "data": {
    "key": "value",
    "action": "open_app"
  }
}
```

**Respuesta exitosa (200):**
```json
{
  "success": true,
  "messageId": "1234567890",
  "message": "Notificación enviada correctamente"
}
```

---

### 2. Enviar notificación a un tema

```http
POST /api/notifications/send-to-topic
Content-Type: application/json

{
  "topic": "announcements",
  "title": "📢 Anuncio importante",
  "body": "Mensaje para todos los suscriptores",
  "data": {
    "priority": "high"
  }
}
```

**Respuesta exitosa (200):**
```json
{
  "success": true,
  "messageId": "9876543210",
  "topic": "announcements",
  "message": "Notificación enviada al tema correctamente"
}
```

---

### 3. Suscribirse a un tema

```http
POST /api/notifications/subscribe
Content-Type: application/json

{
  "deviceToken": "token-del-dispositivo",
  "topic": "announcements"
}
```

**Respuesta (200):**
```json
{
  "success": true,
  "topic": "announcements",
  "successCount": 1,
  "failureCount": 0,
  "message": "Suscripción completada"
}
```

---

### 4. Desuscribirse de un tema

```http
POST /api/notifications/unsubscribe
Content-Type: application/json

{
  "deviceToken": "token-del-dispositivo",
  "topic": "announcements"
}
```

---

## 🎯 Cómo usar - Guía paso a paso

### Paso 1: Obtener VAPID Key

La clave VAPID (Voluntary Application Server Identification) es necesaria para Firebase Messaging.

**Obtenerla desde Firebase Console:**
1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Selecciona tu proyecto (`tpfinal-demo`)
3. Ve a **Configuración del proyecto** (engranaje) → **Cloud Messaging**
4. En "Certificados de Web push", verás el **Clave pública (VAPID)**
5. Copia esa clave

**Agregarla al `.env.local`:**
```bash
VITE_FIREBASE_VAPID_KEY=tu-vapid-key-aqui
```

### Paso 2: Habilitar notificaciones en el navegador

1. Abre la app en `http://localhost:5173`
2. Registrate/Login
3. Baja hasta el panel de **Notificaciones Firebase**
4. Presiona el navegador solicitará permiso para notificaciones
5. **Acepta el permiso**
6. Se mostrará tu **Device Token** (token único para este dispositivo/navegador)

### Paso 3: Probar envío de notificaciones

**Opción A: Desde el panel de prueba (Frontend)**
1. Escribe un título y mensaje en la sección "Enviar Notificación"
2. Presiona **"Enviar Notificación"**
3. Verás la respuesta con el ID del mensaje

**Opción B: Desde cURL (Backend)**
```bash
# Reemplaza YOUR_DEVICE_TOKEN con tu token real
curl -X POST http://localhost:8080/api/notifications/send-to-device \
  -H "Content-Type: application/json" \
  -d '{
    "deviceToken": "YOUR_DEVICE_TOKEN",
    "title": "Hola!",
    "body": "Este es un mensaje de prueba desde cURL"
  }'
```

---

## 🧪 Escenarios de prueba

### Escenario 1: Notificación en Foreground (app abierta)

**Cómo:**
1. Ten la app abierta en el navegador
2. Envía una notificación desde el panel
3. **Resultado esperado:** La notificación aparece en el panel (sin sonido de sistema)

---

### Escenario 2: Notificación en Background (app cerrada)

**Cómo:**
1. Cierra completamente la pestaña del navegador
2. Envía una notificación desde el panel (en otra ventana)
3. **Resultado esperado:** 
   - El navegador muestra una **notificación del sistema** (en la bandeja)
   - El Service Worker captura la notificación
   - Si haces click, abre la app

---

### Escenario 3: Temas (Topics)

**Cómo:**
1. Abre la app en **dos navegadores/pestañas** diferentes
2. En la primera, ve a **"Temas"** y suscribete a `announcements`
3. En la segunda, ve a **"Enviar a Tema"** y envía una notificación a `announcements`
4. **Resultado esperado:**
   - La primera pestaña recibe la notificación
   - Ambas están suscritas al mismo tema

---

## 🔧 Configuración técnica

### CORS habilitado en NotificationController

```java
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:5175"}, 
             allowCredentials = "true")
```

Esto permite que Vite (puerto 5173-5175) se comunique con Spring Boot (puerto 8080).

### Service Worker en `public/firebase-messaging-sw.js`

Registra automáticamente notificaciones cuando:
- La app está en **background** (cerrada/minimizada)
- Recibe un mensaje push desde Firebase

### Firebase Messaging inicialización

En `firebase.js`:
```javascript
const messaging = getMessaging(app);
```

En `main.js` cuando el usuario se loguea:
```javascript
await initNotifications();
```

---

## 📊 Flujo de datos

```
┌─────────────┐
│   Usuario   │
│  (Navegador)│
└──────┬──────┘
       │
       │ 1. Solicita permiso para notificaciones
       │    y obtiene Device Token
       ▼
┌──────────────────┐
│ Frontend (Vite)  │ ← Almacena Device Token
│ /api/notif panel │
└────────┬─────────┘
         │
         │ 2. Envía Device Token + Message
         │    al backend
         ▼
┌──────────────────────────┐
│ Backend (Spring Boot)    │
│ NotificationController   │
│ NotificationService      │
└────────┬─────────────────┘
         │
         │ 3. Usa Firebase Admin SDK para
         │    enviar notificación vía FCM
         ▼
┌──────────────────┐
│ Firebase Cloud   │
│ Messaging (FCM)  │
└────────┬─────────┘
         │
         │ 4. Entrega la notificación
         │    al navegador del usuario
         ▼
┌──────────────────────┐
│ Navegador del Usuario│
│ - En foreground: UI  │
│ - En background:     │
│   Service Worker →   │
│   Notificación sistema│
└──────────────────────┘
```

---

## ⚠️ Limitaciones y notas

- **Permisos requeridos:** El usuario debe aceptar notificaciones en el navegador
- **HTTPS recomendado:** Para producción, Firebase Messaging requiere HTTPS
- **Service Worker:** Debe estar en la raíz pública (`/firebase-messaging-sw.js`)
- **Device Token único:** Cada navegador/dispositivo tiene su propio token
- **Temas:** Son una forma eficiente de enviar a múltiples usuarios

---

## 🐛 Troubleshooting

| Problema | Causa | Solución |
|----------|-------|----------|
| "No se obtiene Device Token" | Permisos denegados | Autoriza notificaciones en el navegador |
| "Error 400 - deviceToken required" | Token no enviado | Copia el token desde el panel |
| "Error 400 - title required" | Campo vacío | Completa todos los campos |
| "Notificación no aparece" | App debe estar abierta/SW registrado | Verifica Service Worker en DevTools |
| "VAPID Key inválida" | Variable de entorno incorrecta | Obtén la clave real de Firebase Console |

---

## 📚 Archivos del módulo

```
firebase-auth-demo/
├── src/
│   ├── firebase.js                    ← Inicialización de Messaging
│   ├── notificationPanel.js           ← Módulo principal
│   ├── main.js                        ← Integración
│   └── styles.css                     ← Estilos (expandido)
└── public/
    └── firebase-messaging-sw.js       ← Service Worker

firebase-admin-spring-demo/
└── src/main/java/com/ipm/firebase/demo/notifications/
    ├── NotificationService.java       ← Lógica de FCM
    ├── NotificationController.java    ← Endpoints
    ├── SendNotificationRequest.java   ← DTO
    ├── SendTopicNotificationRequest.java
    └── TopicSubscriptionRequest.java
```

---

## 🎓 Próximos pasos

1. **Obtener VAPID Key real** desde Firebase Console
2. **Actualizar `.env.local`** con la clave
3. **Testear en diferentes navegadores** (Chrome, Firefox, Edge)
4. **Implementar persistencia** de Device Tokens en base de datos
5. **Agregar autenticación** a los endpoints de notificaciones

---

**Estado:** ✅ Módulo funcional y listo para pruebas  
**Última actualización:** 10-09-2026
