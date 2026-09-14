# ⚡ Quick Start Guide

## 🚀 Iniciar en 2 minutos

### Requisitos previos
- Java 21+ instalado
- Node.js + npm
- Firebase project configurado
- Service account JSON en `~/Descargas/`

---

## Backend

```bash
# 1. Navegar a la carpeta
cd Backend-Firebase-TpFinal/firebase-admin-spring-demo

# 2. Configurar credenciales
export FIREBASE_SERVICE_ACCOUNT_PATH="/home/Alumno26.CANTALE.Santino@ipm.edu.ar/Descargas/tpfinal-demo-firebase-adminsdk-fbsvc-e9c64ce223.json"

# 3. Compilar y ejecutar
mvn spring-boot:run

# ✅ Backend listo en: http://localhost:8080
```

---

## Frontend

```bash
# 1. Navegar a la carpeta
cd Backend-Firebase-TpFinal/firebase-auth-demo

# 2. Instalar dependencias (si es primera vez)
npm install

# 3. Ejecutar
npm run dev

# ✅ Frontend listo en: http://localhost:5173
```

---

## Testing

### Opción 1: Tester HTML (sin código)
1. Abre `http://localhost:8080`
2. Pega un ID token de Firebase
3. Presiona botones para testear

### Opción 2: Frontend con panel admin
1. Abre `http://localhost:5173`
2. Registrate/Login
3. Si eres admin: verás panel azul
4. Gestiona usuarios desde ahí

### Opción 3: CLI con cURL
```bash
# Obtén un token de Firebase primero
TOKEN="tu-id-token-aqui"

# Valida el token
curl -X POST http://localhost:8080/api/auth/verify \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json"

# Asigna rol admin
curl -X POST http://localhost:8080/api/admin/set-admin \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"uid":"user-uid-here"}'

# Accede al dashboard
curl -X GET http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer $TOKEN"
```

---

## 📖 Documentación

- **PROJECT_STATUS.md** → Estado general
- **ADMIN_ROLES.md** → Detalles técnicos
- **TESTING_ADMIN_ROLES.md** → Guía de pruebas paso a paso
- **ADMIN_PANEL_FRONTEND.md** → Manual del panel admin

---

## 🔧 VS Code Debug

Usar `.vscode/launch.json`:

```json
{
  "name": "Demo Full Stack",
  "type": "null",
  "request": "launch",
  "preLaunchTask": "Demo Full Stack"
}
```

---

## ❓ Problemas comunes

| Problema | Solución |
|----------|----------|
| `Port 8080 already in use` | `pkill -f spring-boot:run` |
| `Firebase not initialized` | Verificar `FIREBASE_SERVICE_ACCOUNT_PATH` |
| Panel admin no aparece | Reauthenticarse después de asignar rol |
| Error 403 aunque soy admin | Token anterior a cambio de rol, refrescar |

---

## 🎯 Checklist de testing

- [ ] Health check: `GET http://localhost:8080/api/auth/health` → 200
- [ ] Verificar token: `POST /api/auth/verify` con token válido → 200
- [ ] Token inválido: `POST /api/auth/verify` con token falso → 401
- [ ] Asignar admin: `POST /api/admin/set-admin` → 200
- [ ] Dashboard sin permisos: → 403
- [ ] Dashboard con admin: después de reauthenticarse → 200
- [ ] Frontend carga: `http://localhost:5173` → sin errores
- [ ] Panel admin visible: solo para usuarios admin

---

## 📞 URLs importantes

| Componente | URL |
|-----------|-----|
| Backend | `http://localhost:8080` |
| Frontend | `http://localhost:5173` |
| Tester HTML | `http://localhost:8080` (raíz) |
| Dashboard admin | `GET http://localhost:8080/api/admin/dashboard` |
| Asignar admin | `POST http://localhost:8080/api/admin/set-admin` |

---

## ✅ Listo!

Todo está configurado y funcionando. Empezá a testear y que disfrutes! 🎉

