# 🔐 Sistema de Roles Admin con Firebase Custom Claims

Este demo implementa un sistema de **roles de administrador** usando Firebase Custom Claims.

## 📋 Flujo de Autenticación y Autorización

```
┌─────────────────────────────────────────────────────────────┐
│ 1. Usuario se autentica en Firebase (register/login)        │
│    → Recibe ID Token                                         │
└──────────────────┬──────────────────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────────────────┐
│ 2. Backend valida el token con Admin SDK                    │
│    POST /api/auth/verify                                    │
│    → Retorna uid, email, claims, expiresAt                 │
└──────────────────┬──────────────────────────────────────────┘
                   │
    ┌──────────────┴──────────────┐
    │                             │
┌───▼────────────────────┐  ┌─────▼──────────────────┐
│ Usuario regular        │  │ Usuario Admin          │
│ claims.admin = false   │  │ claims.admin = true    │
│                        │  │                        │
│ Solo accede a:         │  │ Accede a:              │
│ - /api/auth/*          │  │ - /api/auth/*          │
│                        │  │ - /api/admin/dashboard │
│                        │  │ - /api/admin/...       │
└────────────────────────┘  └────────────────────────┘
```

## 🛠️ Endpoints disponibles

### Autenticación (public)
- **GET** `/api/auth/health` → Verifica que el backend está vivo
- **POST** `/api/auth/verify` → Valida un ID token de Firebase
  - Body: `{"idToken": "<token>"}`
  - O Header: `Authorization: Bearer <token>`
  - Response: `{valid, uid, email, expiresAtSeconds, claims}`

### Admin - Gestión de Roles
- **POST** `/api/admin/set-admin` → Asigna rol admin a un usuario
  - Body: `{"uid": "<firebase-uid>"}`
  - Retorna: `{success: true, message: "...", uid: "..."}`
  
- **POST** `/api/admin/remove-admin` → Remueve rol admin de un usuario
  - Body: `{"uid": "<firebase-uid>"}`
  - Retorna: `{success: true, message: "...", uid: "..."}`

### Admin - Panel Protegido
- **GET** `/api/admin/dashboard` → Panel de administración (solo admin)
  - Header: `Authorization: Bearer <token>` (debe tener claim admin: true)
  - Response: `{message: "...", features: [...]}`
  - ❌ **403 Forbidden** si no es admin
  - ❌ **401 Unauthorized** si token inválido

## 🚀 Cómo usar el demo

### 1. Iniciar el backend

```bash
cd firebase-admin-spring-demo
export FIREBASE_SERVICE_ACCOUNT_PATH="/path/to/service-account.json"
mvn spring-boot:run
```

El backend estará en `http://localhost:8080`

### 2. Ir al tester HTML

Abre en tu navegador: `http://localhost:8080/`

Encontrarás dos secciones:

#### Sección 1: Validar tokens
- Pega tu ID token en el textarea
- Prueba los endpoints `/api/auth/verify` (body y Bearer)

#### Sección 2: Panel Admin
- **Asignar rol admin**: Ingresa el UID del usuario y presiona "✓ Hacer Admin"
- **Remover rol admin**: Ingresa el UID y presiona "✗ Quitar Admin"
- **Probar acceso**: Pega un token de un usuario admin y accede al dashboard

### 3. Flujo completo

1. **Registra 2 usuarios en Firebase** (ej: usuario1@test.com, admin@test.com)
2. **Obtén sus IDs** desde Firebase Console → Authentication
3. **Haz que el segundo sea admin**:
   - Copia el UID del segundo usuario
   - En el tester, ingresa el UID en "Asignar/Remover Rol Admin"
   - Presiona "✓ Hacer Admin"
4. **Prueba acceso restringido**:
   - Inicia sesión con el usuario normal en tu app Firebase
   - Copia su token y pégalo en "Probar Acceso a Panel Admin"
   - Presiona "→ Acceder al Dashboard" → **403 Forbidden** ❌
5. **Ahora con admin**:
   - Inicia sesión con el usuario admin
   - Copia su token (tendrá que reautenticarse para obtener el nuevo token con el claim admin)
   - Pégalo y presiona "→ Acceder al Dashboard" → **200 OK** ✓

## 📝 Implementación en tu app

### Frontend (Vite)

```javascript
// Después de obtener el token de Firebase Auth
const idToken = await user.getIdTokenResult();
const isAdmin = idToken.claims.admin === true;

if (isAdmin) {
  // Mostrar panel admin
  showAdminPanel();
} else {
  // Ocultar panel admin
  hideAdminPanel();
}
```

### Backend (Spring Boot)

Para proteger endpoints admin, usá el interceptor:

```java
// El interceptor AdminAuthInterceptor valida automáticamente
// Endpoints en /api/admin/dashboard están protegidos

// El token se extrae del header Authorization: Bearer <token>
// Y se verifica que tenga claim admin: true
```

## ⚠️ Notas importantes

- **Seguridad**: En producción, los endpoints `/api/admin/set-admin` y `/api/admin/remove-admin` deben estar protegidos con otra capa de autenticación (ej: solo superadmin puede asignar roles)
- **Token refresh**: Después de asignar un custom claim a un usuario, debe reautenticarse para obtener un nuevo token con el claim
- **Custom claims**: Firebase permite agregar cualquier dato al token (no solo `admin`)

## 🧪 Tests

```bash
mvn test
```

Se ejecutan 12 tests:
- 5 tests de autenticación básica
- 6 tests de admin (validación de inputs, protección de endpoints)
- 1 test de startup

## 📚 Recursos

- [Firebase Admin SDK - Custom Claims](https://firebase.google.com/docs/auth/admin/custom-claims)
- [Spring Boot - Interceptors](https://spring.io/guides/gs/servlet-filtering/)
