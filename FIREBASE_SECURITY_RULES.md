# 🔒 Reglas de Seguridad de Firebase

## Resumen

Este documento explica las reglas de seguridad configuradas para el proyecto,
tanto para **Firestore** como para **Cloud Storage**. Aunque la demo actual
usa principalmente **Firebase Auth + Custom Claims + Cloud Messaging** (sin
persistencia activa en Firestore/Storage), dejamos estas reglas documentadas
como base sólida para cuando se agregue almacenamiento de datos.

---

## 📂 Archivos

| Archivo | Propósito |
|---------|-----------|
| `firestore.rules` | Reglas de acceso a la base de datos Firestore |
| `storage.rules` | Reglas de acceso a Cloud Storage (archivos/imágenes) |
| `firebase.json` | Configuración de Firebase CLI que referencia ambos archivos |
| `firestore.indexes.json` | Índices compuestos de Firestore (vacío por ahora) |

---

## 🔑 Concepto clave: Custom Claims

Todas las reglas usan el mismo mecanismo de autorización que ya implementamos
en el backend (`AdminRoleService` + `AdminAuthInterceptor`):

```javascript
function isAdmin() {
  return request.auth != null && request.auth.token.admin == true;
}
```

Esto significa que **el mismo claim `admin: true`** que se asigna vía:

```java
FirebaseAuth.getInstance().setCustomUserClaims(uid, Map.of("admin", true));
```

...también es reconocido automáticamente por las reglas de Firestore/Storage,
sin necesidad de duplicar lógica de roles en múltiples lugares. Es el mismo
JWT (ID Token) el que viaja tanto al backend como a los SDKs de cliente.

---

## 🗄️ Firestore - Colecciones documentadas

### `/users/{userId}`
Perfil de usuario. Cada usuario **lee/escribe solo su propio documento**;
los admins pueden leer cualquier perfil.

### `/deviceTokens/{tokenId}`
Tokens de FCM por usuario (para poder enviar notificaciones sin depender
de que el frontend reenvíe el token en cada sesión). Solo el dueño puede
leer/escribir su propio token; los admins pueden leer todos.

### `/notificationsHistory/{notificationId}`
Historial de notificaciones enviadas. Los usuarios ven solo las que
recibieron ellos; los admins ven todo. **La escritura está bloqueada desde
el cliente** (`allow write: if false`) porque debe hacerse desde el backend
usando el Admin SDK, que **bypassea** las reglas de seguridad (usa
credenciales de servicio, no el SDK de cliente).

### Regla por defecto (deny-by-default)
```javascript
match /{document=**} {
  allow read, write: if false;
}
```
Cualquier colección no listada explícitamente queda **bloqueada por
completo**, siguiendo el principio de seguridad "todo denegado salvo lo
explícitamente permitido".

---

## 🖼️ Storage - Rutas documentadas

### `/profile-photos/{userId}/{fileName}`
- Lectura: cualquier usuario autenticado (fotos visibles dentro de la app).
- Escritura: solo el dueño, y solo si es imagen y pesa menos de 5 MB.
- Borrado: dueño o admin.

### `/notification-assets/{fileName}`
- Lectura: pública (necesaria para que FCM muestre íconos en las
  notificaciones push).
- Escritura/Borrado: solo administradores.

### Regla por defecto (deny-by-default)
```javascript
match /{allPaths=**} {
  allow read, write: if false;
}
```

---

## 🚀 Cómo desplegar estas reglas (cuando se necesite)

Requiere tener [Firebase CLI](https://firebase.google.com/docs/cli) instalado
y estar autenticado (`firebase login`):

```bash
# Desde la raíz del repo, donde está firebase.json
firebase deploy --only firestore:rules
firebase deploy --only storage
```

Para probarlas localmente antes de desplegar, se puede usar el emulador:

```bash
firebase emulators:start --only firestore,storage
```

---

## ⚠️ Notas importantes

1. **El Admin SDK (backend) siempre bypassea estas reglas.** Están pensadas
   para controlar el acceso desde el **SDK de cliente** (frontend con
   `firebase/firestore`, `firebase/storage`), no desde Spring Boot.
2. Estas reglas son un **punto de partida documentado**. Si se agregan
   nuevas colecciones/rutas, hay que sumar sus reglas explícitas siguiendo
   el mismo patrón (`isSignedIn()`, `isAdmin()`, `isOwner()`).
3. Actualmente el proyecto **no tiene Firestore/Storage habilitados en uso
   real** (solo Auth + Messaging), por lo que estas reglas son preventivas /
   de referencia para la próxima etapa del proyecto.

---

**Estado:** 📄 Documentado como base de seguridad para futuras extensiones.
