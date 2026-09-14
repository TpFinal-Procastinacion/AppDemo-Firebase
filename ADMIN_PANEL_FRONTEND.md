# 🎛️ Panel Admin Integrado en Frontend

El sistema ahora incluye un **panel de administración integrado** directamente en la aplicación Vite.

## ✨ Características

### 1. **Detección automática de permisos admin**
- Al iniciar sesión, el sistema detecta automáticamente si eres admin
- Si tienes el custom claim `admin: true`, verás el panel admin
- Si no eres admin, verás un mensaje indicando que necesitas permisos

### 2. **Gestión de usuarios desde la UI**
- **Asignar rol admin**: Ingresa el UID de un usuario para promoverlo a admin
- **Quitar rol admin**: Remueve los permisos admin de un usuario
- Respuestas en tiempo real del backend

### 3. **Prueba de acceso al dashboard**
- Botón para verificar que tienes acceso al dashboard protegido
- Útil para validar que los cambios de roles funcionan correctamente

---

## 🚀 Cómo usar

### Paso 1: Navegar a la app
Abre en tu navegador: `http://localhost:5173`

### Paso 2: Registrarte/Iniciar sesión
1. Ingresa email y contraseña
2. Presiona "Registrar" (primera vez) o "Login"
3. Verás tu información de sesión

### Paso 3: Ver el panel admin (si eres admin)
Si el usuario tiene `admin: true`:
- Verás una sección azul con "Panel de Administración"
- Dos subsecciones:
  - **Asignar Rol Admin**: para promover usuarios
  - **Probar Acceso al Dashboard**: para verificar permisos

Si NO eres admin:
- Verás una sección amarilla diciendo "No tienes permisos de administrador"

### Paso 4: Gestionar usuarios
**Para asignar admin:**
1. Obtén el UID de otro usuario (pídele que copie desde su sesión)
2. En el panel admin, pega el UID en el campo de texto
3. Click en "✓ Hacer Admin"
4. Verás el resultado de la operación en JSON

**Para remover admin:**
1. Pega el UID del usuario admin
2. Click en "✗ Quitar Admin"
3. Verás confirmación de la operación

### Paso 5: Probar acceso
1. Click en "→ Acceder al Dashboard"
2. Si eres admin: verás "✓ Acceso permitido" con información del dashboard
3. Si no eres admin: verás "✗ Error 403" (acceso denegado)

---

## 🔄 Flujo de uso completo

```
┌─────────────────────────────────────────────┐
│ 1. Usuario normal inicia sesión             │
│    - No ve panel admin                      │
└─────────────────┬───────────────────────────┘
                  │
┌─────────────────▼───────────────────────────┐
│ 2. Admin accede a la app                    │
│    - Ve panel admin (sección azul)          │
│    - Obtiene UID del usuario normal         │
└─────────────────┬───────────────────────────┘
                  │
┌─────────────────▼───────────────────────────┐
│ 3. Admin ingresa UID y hace click            │
│    "✓ Hacer Admin"                          │
│    - Backend asigna custom claim             │
│    - Respuesta: {success: true, ...}        │
└─────────────────┬───────────────────────────┘
                  │
┌─────────────────▼───────────────────────────┐
│ 4. Usuario (ahora admin) debe reautenticarse│
│    - Logout                                  │
│    - Login nuevamente                        │
│    - Obtiene nuevo token con admin: true    │
└─────────────────┬───────────────────────────┘
                  │
┌─────────────────▼───────────────────────────┐
│ 5. Panel admin aparece automáticamente      │
│    - Usuario ahora ve todas las funciones   │
│    - Puede gestionar otros usuarios         │
└─────────────────────────────────────────────┘
```

---

## 📋 Componentes

### `adminPanel.js`
Módulo que maneja:
- Renderización del panel admin
- Validación de permisos
- Llamadas HTTP al backend
- Manejo de respuestas

### Funciones principales:
- `renderAdminPanel()`: Genera el HTML del panel (si tienes permisos)
- `attachAdminListeners()`: Conecta los event listeners a los botones
- `handleSetAdmin()`: Asigna rol admin a un usuario
- `handleRemoveAdmin()`: Remueve rol admin
- `handleTestDashboard()`: Prueba acceso al dashboard

### Integración en `main.js`:
- Importa el módulo `adminPanel.js`
- Al cambiar de usuario o refrescar token, actualiza el panel automáticamente
- Renderiza el panel solo si hay usuario autenticado

---

## 🔐 Seguridad

✅ **El token se envía en el header Authorization**
```
Authorization: Bearer <id-token>
```

✅ **El backend valida que tengas admin: true antes de permitir cambios**

⚠️ **En producción:**
- Los endpoints de asignar/remover admin deben estar protegidos (solo admin superuser)
- Agregar auditoría de quién cambió qué y cuándo
- Implementar límites de rate limit

---

## 🐛 Troubleshooting

### Panel admin no aparece
- ✅ Verifica que hayas iniciado sesión correctamente
- ✅ Abre la consola (F12) y revisa los claims: `firebase.auth().currentUser.getIdTokenResult().then(r => console.log(r.claims))`
- ✅ Si eres admin, deberías ver `admin: true` en los claims
- ✅ Si no, contacta a otro admin para que te asigne el rol

### "Error de conexión con el backend"
- ✅ Verifica que el backend está corriendo en `http://localhost:8080`
- ✅ Revisa la consola para ver el error exacto
- ✅ Asegúrate que Firebase está inicializado correctamente

### "Error 403 aunque soy admin"
- ✅ El token es anterior al cambio de rol
- ✅ Haz logout y login nuevamente para obtener un nuevo token
- ✅ Presiona "Forzar refresh ID token" para refrescar el token actual

### "No veo el UID del usuario"
- ✅ El UID está en la sección "Sesión" bajo la propiedad `uid`
- ✅ O cópialo desde la consola: `firebase.auth().currentUser.uid`

---

## 📝 Ejemplo de uso

### Escenario: Promover usuario a admin

**Usuario 1 (será admin):**
- Email: `admin@test.com`
- UID: `abc123xyz456` (lo verá en su sesión)

**Usuario 2 (admin actual):**
- Email: `superadmin@test.com`
- Logueado en la app
- Ve el panel admin

**Pasos:**

1. Usuario 1 inicia sesión → copia su UID
2. Usuario 2 (en el panel admin):
   - Pega el UID: `abc123xyz456`
   - Click en "✓ Hacer Admin"
   - Ve respuesta: `{success: true, message: "Usuario admin@test.com ahora es admin"}`
3. Usuario 1:
   - Presiona "Logout"
   - Presiona "Login" nuevamente con mismo email/password
   - Panel admin aparece automáticamente ✓
4. Usuario 1 (ahora admin):
   - Puede gestionar otros usuarios
   - Prueba el dashboard: "→ Acceder al Dashboard" → ✓ 200 OK

---

## 🔗 URLs relevantes

| URL | Descripción |
|-----|------------|
| `http://localhost:5173` | Frontend con panel admin |
| `http://localhost:8080` | Backend (tester HTML) |
| `http://localhost:8080/api/admin/set-admin` | Endpoint asignar admin |
| `http://localhost:8080/api/admin/remove-admin` | Endpoint remover admin |
| `http://localhost:8080/api/admin/dashboard` | Dashboard protegido |

¡Panel admin integrado y listo para usar! 🚀
