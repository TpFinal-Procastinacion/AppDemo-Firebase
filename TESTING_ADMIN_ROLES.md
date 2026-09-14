# 🧪 Guía de Testing - Sistema de Roles Admin

## Estado Actual
✅ Backend está en vivo en `http://localhost:8080`
✅ Todos los endpoints funcionan
✅ Tests pasando (12/12)

## Pasos para probar el sistema

### 1️⃣ Obtener tokens de prueba
Necesitas 2 usuarios en Firebase:
- **Usuario Normal**: email: `usuario1@ejemplo.com`
- **Usuario Admin**: email: `admin@ejemplo.com`

En tu app de React/Vite (`http://localhost:5173`):
1. Registra el primer usuario (usuario normal)
2. Registra el segundo usuario (futuro admin)
3. Después de registrar cada uno, abre la consola (F12) y ejecuta:
   ```javascript
   const user = firebase.auth().currentUser;
   console.log("UID:", user.uid);
   const token = await user.getIdTokenResult();
   console.log("TOKEN:", token.token);
   console.log("Claims:", token.claims);
   ```
4. **Copia ambos UIDs y tokens** - los necesitarás abajo

---

### 2️⃣ Acceder al Tester en el navegador
Abre: `http://localhost:8080`

Verás una página con 2 secciones:

**Sección 1: Validar Tokens**
- Pega el token del usuario normal en el textarea
- Haz click en "Verify por Bearer Header"
- Deberías ver: `{valid: true, uid: "...", email: "...", claims: {admin: false}}`

**Sección 2: Panel de Administración**

---

### 3️⃣ Asignar rol ADMIN
1. En la sección "Asignar/Remover Rol Admin":
   - Pega el **UID del usuario ADMIN** (no el token, solo el UID)
   - Click en "✓ Hacer Admin"
   - Verás: `{success: true, message: "Usuario admin@ejemplo.com ahora es admin", uid: "..."}`

✅ ¡El usuario ahora es ADMIN en Firebase!

---

### 4️⃣ Testear acceso RESTRINGIDO (usuario normal)
1. En la sección "Probar Acceso a Panel Admin":
   - Pega el **token del usuario NORMAL**
   - Click en "→ Acceder al Dashboard"
   - Deberías ver **ERROR 403**: `{error: "Se requieren permisos de admin. Contactá al administrador."}`

✅ ¡El sistema rechazó al usuario sin permisos!

---

### 5️⃣ IMPORTANTE: Reautenticar al usuario ADMIN
Después de asignar el custom claim `admin: true`, el token anterior ya no es válido.
El usuario debe **reautenticarse** para obtener el nuevo token con el claim.

En tu app de React/Vite:
1. Logout del usuario admin: `firebase.auth().signOut()`
2. Login nuevamente con email/password del admin
3. Obtén el nuevo token (F12 console):
   ```javascript
   const token = await firebase.auth().currentUser.getIdTokenResult();
   console.log("TOKEN:", token.token);
   console.log("Claims:", token.claims); // Debe mostrar: {admin: true}
   ```

---

### 6️⃣ Testear acceso PERMITIDO (usuario admin)
1. En la sección "Probar Acceso a Panel Admin":
   - Pega el **nuevo token del usuario ADMIN** (después de reautenticarse)
   - Click en "→ Acceder al Dashboard"
   - Deberías ver **SUCCESS 200**:
   ```json
   {
     "message": "✓ Bienvenido al panel de administrador",
     "features": [
       "Gestionar usuarios",
       "Ver logs del sistema",
       "Configuración de seguridad",
       "Asignar/revocar roles"
     ],
     "timestamp": 1694174521234
   }
   ```

✅ ¡El sistema permitió el acceso al admin!

---

## Flujo completo de prueba

```
┌─────────────────────────────────────────────────────────────┐
│ PASO 1: Crear usuarios en Firebase                          │
│ usuario1@test.com (normal) → UID: abc123...                 │
│ admin@test.com (admin)     → UID: def456...                 │
└─────────────────────────────────────────────────────────────┘
                         ↓
┌─────────────────────────────────────────────────────────────┐
│ PASO 2: Asignar rol admin al segundo usuario                │
│ POST /api/admin/set-admin {"uid": "def456..."}              │
│ Response: {success: true}                                   │
└─────────────────────────────────────────────────────────────┘
                         ↓
┌─────────────────────────────────────────────────────────────┐
│ PASO 3: Usuario normal intenta acceder a dashboard          │
│ GET /api/admin/dashboard                                    │
│ Authorization: Bearer <token-usuario-normal>                │
│ Response: 403 Forbidden ❌                                  │
└─────────────────────────────────────────────────────────────┘
                         ↓
┌─────────────────────────────────────────────────────────────┐
│ PASO 4: Usuario admin SE REAUTENTICA                        │
│ Logout y login nuevamente en la app Firebase                │
│ Obtén nuevo token con claim admin: true                     │
└─────────────────────────────────────────────────────────────┘
                         ↓
┌─────────────────────────────────────────────────────────────┐
│ PASO 5: Usuario admin accede a dashboard                    │
│ GET /api/admin/dashboard                                    │
│ Authorization: Bearer <token-admin>                         │
│ Response: 200 OK ✓                                          │
│ {message: "✓ Bienvenido al panel de administrador", ...}   │
└─────────────────────────────────────────────────────────────┘
```

---

## Endpoints disponibles

| Endpoint | Método | Parámetros | Protegido | Descripción |
|----------|--------|-----------|----------|------------|
| `/api/auth/health` | GET | — | ❌ | Verifica que el backend está vivo |
| `/api/auth/verify` | POST | `{idToken}` o `Authorization: Bearer <token>` | ❌ | Valida y decodifica un ID token |
| `/api/admin/set-admin` | POST | `{uid}` | ❌ | Asigna rol admin a un usuario |
| `/api/admin/remove-admin` | POST | `{uid}` | ❌ | Quita rol admin a un usuario |
| `/api/admin/dashboard` | GET | `Authorization: Bearer <token>` | ✅ | Panel admin (solo si `admin: true`) |

---

## Troubleshooting

### ❌ Problema: "Button no hace nada"
**Solución**: 
- Abre la consola (F12) → Pestaña "Console"
- Prueba hacer click de nuevo
- Mira si hay errores de JavaScript
- Verifica que pegaste el UID correctamente (sin espacios)

### ❌ Problema: "Error 404 en dashboard"
**Solución**:
- Asegúrate de que compilaste el backend con los cambios nuevos
- Mata y reinicia el backend
- Refresca la página en el navegador

### ❌ Problema: "Error 403 después de asignar admin"
**Solución**:
- El usuario **DEBE reautenticarse** después de asignar el custom claim
- Logout y login nuevamente
- Obtén un nuevo token con el claim `admin: true`

### ❌ Problema: "Error 500 en set-admin"
**Solución**:
- Revisa que el UID sea válido (cópialo exactamente desde Firebase Console)
- Verifica que FIREBASE_SERVICE_ACCOUNT_PATH está configurado
- Revisa los logs del backend

---

## Estado de la implementación

- ✅ Backend Spring Boot levantado
- ✅ Endpoints `/api/admin/set-admin` y `/api/admin/remove-admin` funcionando
- ✅ Endpoint `/api/admin/dashboard` protegido por interceptor
- ✅ Custom claims se asignan correctamente a usuarios Firebase
- ✅ Tester HTML con interfaz intuitiva
- ✅ Tests unitarios (12/12 pasando)

¡Sistema listo para usar! 🚀
