/**
 * Firebase Messaging Service Worker
 * Maneja notificaciones push cuando la app está en background
 */

// Importar Firebase
importScripts("https://www.gstatic.com/firebasejs/10.13.2/firebase-app-compat.js");
importScripts("https://www.gstatic.com/firebasejs/10.13.2/firebase-messaging-compat.js");

console.log("[SW] Service Worker iniciando...");

// Inicializar Firebase con try-catch
try {
  // Solo inicializar si no está ya inicializado
  if (!firebase.apps || firebase.apps.length === 0) {
    console.log("[SW] Inicializando Firebase...");
    firebase.initializeApp({
      apiKey: "AIzaSyC2aTRFSnun7RIPxUflj_lKzWKVxHLlxwI",
      authDomain: "tpfinal-demo.firebaseapp.com",
      projectId: "tpfinal-demo",
      storageBucket: "tpfinal-demo.firebasestorage.app",
      messagingSenderId: "680671092083",
      appId: "1:680671092083:web:d6b499178b56189ff5f906"
    });
    console.log("[SW] Firebase inicializado exitosamente");
  }

  // Obtener la instancia de messaging
  const messaging = firebase.messaging();
  console.log("[SW] Firebase Messaging obtenido");

  // Configurar handler para mensajes en background
  messaging.onBackgroundMessage((payload) => {
    console.log("[SW] Mensaje en background recibido:", payload);

    const notificationTitle = payload.notification?.title || "Notificación";
    const notificationOptions = {
      body: payload.notification?.body || "Tienes un nuevo mensaje",
      icon: "/firebase-logo.png",
      badge: "/firebase-logo.png",
      data: payload.data || {}
    };

    console.log("[SW] Mostrando notificación:", notificationTitle);
    self.registration.showNotification(notificationTitle, notificationOptions);
  });

  console.log("[SW] onBackgroundMessage configurado");
} catch (error) {
  console.error("[SW] Error fatal en Service Worker:", error);
  console.error("[SW] Stack:", error.stack);
}

// Event listener para clicks en notificaciones
self.addEventListener("notificationclick", (event) => {
  console.log("[SW] Notificación clickeada");
  event.notification.close();

  event.waitUntil(
    clients.matchAll({ type: "window" }).then((clientList) => {
      // Enfoca la ventana si existe
      for (const client of clientList) {
        if (client.url === "/" && "focus" in client) {
          return client.focus();
        }
      }
      // Si no existe, abre una nueva
      if (clients.openWindow) {
        return clients.openWindow("/");
      }
    })
  );
});

console.log("[SW] Service Worker cargado completamente");
