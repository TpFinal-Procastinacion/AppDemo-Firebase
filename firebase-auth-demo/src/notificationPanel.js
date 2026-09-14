/**
 * notificationPanel.js - Módulo de notificaciones
 * Gestiona:
 * - Solicitar permisos de notificación
 * - Obtener device token
 * - Enviar notificaciones de prueba
 * - Suscribirse a temas
 */

import { messaging } from "./firebase.js";
import { getToken, onMessage } from "firebase/messaging";

let currentDeviceToken = null;
let isNotificationSupported = false;
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

/**
 * Inicializar soporte de notificaciones
 */
export async function initNotifications() {
  try {
    if (!("serviceWorker" in navigator)) {
      console.warn("Service Workers no soportados en este navegador");
      return false;
    }

    // Registrar Service Worker
    try {
      await navigator.serviceWorker.register("/firebase-messaging-sw.js");
      console.log("✅ Service Worker registrado exitosamente");
    } catch (swError) {
      console.error("⚠️ Error registrando Service Worker:", swError);
      console.log("Continuando sin Service Worker... Las notificaciones en foreground aún funcionarán");
      // No retornamos aquí, dejamos que continúe
    }

    if (!messaging) {
      console.warn("Firebase Messaging no está disponible");
      return false;
    }

    isNotificationSupported = true;

    // Solicitar permiso si es necesario
    const permission = Notification.permission;
    if (permission === "default") {
      // No solicitamos automáticamente, esperamos que el usuario haga click
      console.log("Esperando que el usuario habilite notificaciones...");
    } else if (permission === "granted") {
      await obtainDeviceToken();
    }

    // Escuchar notificaciones en foreground
    try {
      onMessage(messaging, (payload) => {
        console.log("🔔 Notificación recibida en foreground:", payload);
        showNotificationUI(payload.notification?.title, payload.notification?.body);
      });
    } catch (msgError) {
      console.error("Error configurando onMessage:", msgError);
    }

    return true;
  } catch (error) {
    console.error("Error inicializando notificaciones:", error);
    return false;
  }
}

/**
 * Solicitar permiso para enviar notificaciones
 * IMPORTANTE: Solo funciona desde un evento de usuario (click)
 */
async function requestNotificationPermission() {
  try {
    const permission = await Notification.requestPermission();
    if (permission === "granted") {
      console.log("Permiso de notificaciones concedido");
      await obtainDeviceToken();
      updatePermissionStatus();
      return true;
    } else {
      console.log("Permiso de notificaciones denegado");
      updatePermissionStatus();
      return false;
    }
  } catch (error) {
    console.error("Error solicitando permiso:", error);
    return false;
  }
}

/**
 * Manejar click en botón "Habilitar Notificaciones"
 * Este handler se ejecuta desde un evento de usuario
 */
async function handleEnableNotifications() {
  showNotificationResult("🔄 Solicitando permisos...", "info");
  const success = await requestNotificationPermission();
  if (success) {
    showNotificationResult("✅ Notificaciones habilitadas y permisos concedidos", "success");
  } else {
    showNotificationResult("❌ Permisos denegados. Habilita en la configuración del navegador", "error");
  }
}

/**
 * Actualizar estado de permisos en la UI
 */
function updatePermissionStatus() {
  const status = document.getElementById("permissionStatus");
  const enableBtn = document.getElementById("enableNotificationsBtn");
  
  if (!status || !enableBtn) return;

  const permission = Notification.permission;
  
  if (permission === "granted") {
    status.innerHTML = `<span style="color: #155724;">✅ Permisos <strong>CONCEDIDOS</strong> - Notificaciones habilitadas</span>`;
    enableBtn.style.display = "none";
    updateTokenDisplay(currentDeviceToken || "Obteniendo token...");
  } else if (permission === "denied") {
    status.innerHTML = `<span style="color: #721c24;">❌ Permisos <strong>DENEGADOS</strong> - Necesitas permitir notificaciones en la configuración del navegador</span>`;
    enableBtn.style.display = "none";
  } else {
    // permission === "default"
    status.innerHTML = `<span style="color: #856404;">⚠️ Permisos <strong>NO CONFIGURADOS</strong> - Haz click en "Habilitar Notificaciones"</span>`;
    enableBtn.style.display = "block";
  }
}

/**
 * Obtener device token para enviar notificaciones
 */
async function obtainDeviceToken() {
  try {
    if (!messaging) {
      console.warn("Firebase Messaging no está disponible");
      showNotificationResult("❌ Firebase Messaging no disponible en tu navegador", "error");
      return null;
    }

    const vapidKey = import.meta.env.VITE_FIREBASE_VAPID_KEY;
    
    if (!vapidKey) {
      console.error("❌ VAPID Key no configurada. Agrega VITE_FIREBASE_VAPID_KEY a .env.local");
      showNotificationResult(
        "❌ Error: VAPID Key no configurada. Contacta al administrador.\n" +
        "Falta: VITE_FIREBASE_VAPID_KEY en .env.local",
        "error"
      );
      return null;
    }

    console.log("📱 Obteniendo Device Token...");
    const token = await getToken(messaging, {
      vapidKey: vapidKey
    });

    if (token) {
      currentDeviceToken = token;
      console.log("✅ Device Token obtenido exitosamente:", token);
      updateTokenDisplay(token);
      showNotificationResult("✅ Device Token obtenido correctamente", "success");
      return token;
    } else {
      console.warn("❌ No se pudo obtener el device token (vacío)");
      showNotificationResult("❌ No se pudo obtener el device token", "error");
      return null;
    }
  } catch (error) {
    console.error("❌ Error obteniendo device token:", error);
    showNotificationResult(
      `❌ Error obteniendo token: ${error.message}\n\n` +
      "Posibles causas:\n" +
      "1. VAPID Key inválida o vacía\n" +
      "2. Service Worker no registrado\n" +
      "3. Navegador no soporta notificaciones",
      "error"
    );
    return null;
  }
}

/**
 * Renderizar panel de notificaciones
 */
export function renderNotificationPanel() {
  const panelHTML = `
    <div class="card notification-panel">
      <div class="card-header">
        <h2>🔔 Notificaciones Firebase</h2>
        <p>Prueba Firebase Cloud Messaging (FCM)</p>
      </div>

      <div class="notification-section">
        <h3>� Permisos de Notificación</h3>
        <div id="permissionStatus" style="margin-bottom: 12px; padding: 8px; background: #fff3cd; border-radius: 6px; color: #856404;">
          Estado: <strong>Verificando...</strong>
        </div>
        <div class="btn-group">
          <button id="enableNotificationsBtn" class="btn btn-primary" style="display: none;">✅ Habilitar Notificaciones</button>
          <button id="checkPermissionBtn" class="btn btn-secondary">🔍 Verificar Permisos</button>
        </div>
      </div>

      <div class="notification-section">
        <h3>�📱 Tu Device Token</h3>
        <div id="deviceTokenContainer" style="display: none;">
          <div id="deviceTokenDisplay" class="token-display"></div>
          <button id="copyTokenBtn" class="btn btn-secondary">📋 Copiar</button>
          <button id="refreshTokenBtn" class="btn btn-secondary">🔄 Refrescar</button>
        </div>
        <div id="noTokenMessage" style="color: #999; font-style: italic;">
          <p>⚠️ Habilita notificaciones para obtener tu device token</p>
        </div>
      </div>

      <div class="notification-section">
        <h3>✉️ Enviar Notificación a Dispositivo</h3>
        <form id="sendNotificationForm">
          <div class="form-group">
            <label>Título:</label>
            <input type="text" id="notifTitle" placeholder="ej: Hola!" value="Hola desde Firebase" required>
          </div>
          <div class="form-group">
            <label>Mensaje:</label>
            <input type="text" id="notifBody" placeholder="ej: Este es un mensaje de prueba" value="Esta es una notificación de prueba" required>
          </div>
          <button type="submit" class="btn btn-primary" id="sendNotifBtn">Enviar Notificación</button>
        </form>
      </div>

      <div class="notification-section">
        <h3>👥 Temas (Topics)</h3>
        <div class="form-group">
          <label>Nombre del tema:</label>
          <input type="text" id="topicName" placeholder="ej: news, updates, etc." value="announcements">
        </div>
        <div class="btn-group">
          <button id="subscribeTopicBtn" class="btn btn-primary">📌 Suscribirse</button>
          <button id="unsubscribeTopicBtn" class="btn btn-danger">❌ Desuscribirse</button>
        </div>
      </div>

      <div class="notification-section">
        <h3>📢 Enviar a Tema</h3>
        <div class="form-group">
          <label>Tema:</label>
          <input type="text" id="sendToTopicName" placeholder="ej: announcements" value="announcements">
        </div>
        <div class="form-group">
          <label>Título:</label>
          <input type="text" id="topicNotifTitle" placeholder="ej: Anuncio importante" value="📢 Anuncio">
        </div>
        <div class="form-group">
          <label>Mensaje:</label>
          <input type="text" id="topicNotifBody" placeholder="ej: Mensaje para todos" value="Mensaje enviado a todos los suscriptores">
        </div>
        <button id="sendToTopicBtn" class="btn btn-primary">Enviar a Tema</button>
      </div>

      <div id="notificationResult" class="result-box" style="display: none;"></div>
    </div>
  `;

  return panelHTML;
}

/**
 * Adjuntar event listeners al panel
 */
export function attachNotificationListeners() {
  // Botón de habilitar notificaciones
  const enableBtn = document.getElementById("enableNotificationsBtn");
  if (enableBtn) {
    enableBtn.addEventListener("click", async () => {
      await handleEnableNotifications();
    });
  }

  // Botón de verificar permisos
  const checkBtn = document.getElementById("checkPermissionBtn");
  if (checkBtn) {
    checkBtn.addEventListener("click", () => {
      updatePermissionStatus();
    });
  }

  // Botón de copiar token
  const copyBtn = document.getElementById("copyTokenBtn");
  if (copyBtn) {
    copyBtn.addEventListener("click", () => {
      if (currentDeviceToken) {
        navigator.clipboard.writeText(currentDeviceToken);
        showNotificationResult("✅ Token copiado al portapapeles", "success");
      }
    });
  }

  // Botón de refrescar token
  const refreshBtn = document.getElementById("refreshTokenBtn");
  if (refreshBtn) {
    refreshBtn.addEventListener("click", async () => {
      await obtainDeviceToken();
      showNotificationResult("🔄 Token refrescado", "success");
    });
  }

  // Actualizar estado de permisos al cargar
  updatePermissionStatus();

  // Formulario de enviar notificación
  const form = document.getElementById("sendNotificationForm");
  if (form) {
    form.addEventListener("submit", async (e) => {
      e.preventDefault();
      await handleSendNotification();
    });
  }

  // Suscribirse a tema
  const subBtn = document.getElementById("subscribeTopicBtn");
  if (subBtn) {
    subBtn.addEventListener("click", async () => {
      await handleSubscribeTopic();
    });
  }

  // Desuscribirse de tema
  const unsubBtn = document.getElementById("unsubscribeTopicBtn");
  if (unsubBtn) {
    unsubBtn.addEventListener("click", async () => {
      await handleUnsubscribeTopic();
    });
  }

  // Enviar a tema
  const sendToTopicBtn = document.getElementById("sendToTopicBtn");
  if (sendToTopicBtn) {
    sendToTopicBtn.addEventListener("click", async () => {
      await handleSendToTopic();
    });
  }
}

/**
 * Manejar envío de notificación a dispositivo
 */
async function handleSendNotification() {
  if (!currentDeviceToken) {
    showNotificationResult("❌ Error: No tienes un device token. Habilita notificaciones primero.", "error");
    return;
  }

  const title = document.getElementById("notifTitle").value;
  const body = document.getElementById("notifBody").value;

  try {
    showNotificationResult("📤 Enviando notificación...", "info");

    const response = await fetch(`${API_BASE_URL}/api/notifications/send-to-device`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        deviceToken: currentDeviceToken,
        title,
        body,
        data: { timestamp: new Date().toISOString() }
      })
    });

    const result = await response.json();

    if (result.success) {
      showNotificationResult(`✅ Notificación enviada! ID: ${result.messageId}`, "success");
    } else {
      showNotificationResult(`❌ Error: ${result.error}`, "error");
    }
  } catch (error) {
    console.error("Error enviando notificación:", error);
    const message = error?.message?.includes("NetworkError") || error?.message?.includes("Failed to fetch")
      ? `No se pudo conectar con el backend en ${API_BASE_URL}. Verificá que Spring Boot esté corriendo en :8080 y CORS habilitado.`
      : error.message;
    showNotificationResult(`❌ Error: ${message}`, "error");
  }
}

/**
 * Manejar suscripción a tema
 */
async function handleSubscribeTopic() {
  if (!currentDeviceToken) {
    showNotificationResult("❌ Error: No tienes un device token", "error");
    return;
  }

  const topic = document.getElementById("topicName").value;
  if (!topic) {
    showNotificationResult("❌ Error: Ingresa un nombre de tema", "error");
    return;
  }

  try {
    showNotificationResult("📌 Suscribiendo...", "info");

    const response = await fetch(`${API_BASE_URL}/api/notifications/subscribe`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        deviceToken: currentDeviceToken,
        topic
      })
    });

    const result = await response.json();

    if (result.success) {
      showNotificationResult(`✅ Suscrito al tema "${topic}"! (Éxito: ${result.successCount})`, "success");
    } else {
      showNotificationResult(`❌ Error: ${result.error}`, "error");
    }
  } catch (error) {
    console.error("Error suscribiendo:", error);
    const message = error?.message?.includes("NetworkError") || error?.message?.includes("Failed to fetch")
      ? `No se pudo conectar con el backend en ${API_BASE_URL}. Verificá que Spring Boot esté corriendo en :8080 y CORS habilitado.`
      : error.message;
    showNotificationResult(`❌ Error: ${message}`, "error");
  }
}

/**
 * Manejar desuscripción de tema
 */
async function handleUnsubscribeTopic() {
  if (!currentDeviceToken) {
    showNotificationResult("❌ Error: No tienes un device token", "error");
    return;
  }

  const topic = document.getElementById("topicName").value;
  if (!topic) {
    showNotificationResult("❌ Error: Ingresa un nombre de tema", "error");
    return;
  }

  try {
    showNotificationResult("❌ Desuscribiendo...", "info");

    const response = await fetch(`${API_BASE_URL}/api/notifications/unsubscribe`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        deviceToken: currentDeviceToken,
        topic
      })
    });

    const result = await response.json();

    if (result.success) {
      showNotificationResult(`✅ Desuscrito del tema "${topic}"! (Éxito: ${result.successCount})`, "success");
    } else {
      showNotificationResult(`❌ Error: ${result.error}`, "error");
    }
  } catch (error) {
    console.error("Error desuscribiendo:", error);
    const message = error?.message?.includes("NetworkError") || error?.message?.includes("Failed to fetch")
      ? `No se pudo conectar con el backend en ${API_BASE_URL}. Verificá que Spring Boot esté corriendo en :8080 y CORS habilitado.`
      : error.message;
    showNotificationResult(`❌ Error: ${message}`, "error");
  }
}

/**
 * Manejar envío de notificación a tema
 */
async function handleSendToTopic() {
  const topic = document.getElementById("sendToTopicName").value;
  const title = document.getElementById("topicNotifTitle").value;
  const body = document.getElementById("topicNotifBody").value;

  if (!topic || !title || !body) {
    showNotificationResult("❌ Error: Completa todos los campos", "error");
    return;
  }

  try {
    showNotificationResult("📢 Enviando a tema...", "info");

    const response = await fetch(`${API_BASE_URL}/api/notifications/send-to-topic`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        topic,
        title,
        body,
        data: { timestamp: new Date().toISOString() }
      })
    });

    const result = await response.json();

    if (result.success) {
      showNotificationResult(`✅ Enviado al tema "${topic}"! ID: ${result.messageId}`, "success");
    } else {
      showNotificationResult(`❌ Error: ${result.error}`, "error");
    }
  } catch (error) {
    console.error("Error enviando a tema:", error);
    const message = error?.message?.includes("NetworkError") || error?.message?.includes("Failed to fetch")
      ? `No se pudo conectar con el backend en ${API_BASE_URL}. Verificá que Spring Boot esté corriendo en :8080 y CORS habilitado.`
      : error.message;
    showNotificationResult(`❌ Error: ${message}`, "error");
  }
}

/**
 * Actualizar display del token
 */
function updateTokenDisplay(token) {
  const container = document.getElementById("deviceTokenContainer");
  const noMessage = document.getElementById("noTokenMessage");
  const display = document.getElementById("deviceTokenDisplay");

  if (container && noMessage && display) {
    container.style.display = "block";
    noMessage.style.display = "none";
    display.textContent = token;
  }
}

/**
 * Mostrar resultado de operación
 */
function showNotificationResult(message, type = "info") {
  const resultBox = document.getElementById("notificationResult");
  if (resultBox) {
    resultBox.innerHTML = message;
    resultBox.className = `result-box result-${type}`;
    resultBox.style.display = "block";
  }
}

/**
 * Mostrar notificación en UI (para notificaciones en foreground)
 */
function showNotificationUI(title, body) {
  const message = `${title}: ${body}`;
  showNotificationResult(`🔔 ${message}`, "info");
  
  // También mostrar browser notification
  if (Notification.permission === "granted") {
    new Notification(title || "Notificación", {
      body: body || "Tienes un nuevo mensaje",
      icon: "/firebase-logo.png"
    });
  }
}

export { currentDeviceToken, isNotificationSupported };
