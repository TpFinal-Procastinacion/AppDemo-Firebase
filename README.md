# AppDemo-Firebase

App para probar Firebase (Auth, FCM, roles) y, además, **centro de control de Firebase vía comandos de IA** (en desarrollo).

- `firebase-auth-demo/` → Frontend (Vite + Firebase JS SDK) en `http://localhost:5173`
- `firebase-admin-spring-demo/` → Backend (Spring Boot + Firebase Admin SDK) en `http://localhost:8080`

## Requisitos

- Java 21+
- Node.js 18+ y npm
- Maven 3.9+ (o el local en `.local-tools/apache-maven-3.9.9`)
- Proyecto Firebase con Authentication (Email/Password) y Cloud Messaging

## 1. Backend

1. En Firebase Console → Project settings → Service accounts → *Generate new private key*.
2. Guardá el JSON fuera del repo (nunca lo subas a git) y exportá:

```bash
export FIREBASE_SERVICE_ACCOUNT_PATH="/ruta/absoluta/serviceAccountKey.json"
```

3. Levantar:

```bash
cd firebase-admin-spring-demo
mvn spring-boot:run
# sin mvn global:
../.local-tools/apache-maven-3.9.9/bin/mvn spring-boot:run
```

Verificar: `curl localhost:8080/api/auth/health` → `{"status":"ok"}`

> Sin `FIREBASE_SERVICE_ACCOUNT_PATH` el servidor arranca, pero las operaciones de Firebase Admin (verificar tokens, roles, FCM) fallarán.

## 2. Frontend

```bash
cd firebase-auth-demo
cp .env.example .env.local   # si no existe; completar con la config web de Firebase
npm install
npm run dev
```

Variables en `.env.local`: la config web de Firebase y `VITE_FIREBASE_VAPID_KEY` (para notificaciones push). Opcional: `VITE_API_BASE_URL` (por defecto `http://localhost:8080`).

Abrir `http://localhost:5173`.

## 3. Primer admin

Los endpoints `/api/admin/**` y `/api/ai/**` exigen el claim `admin: true`. El **primer** admin hay que asignarlo manualmente una vez (por ejemplo con un script con el Admin SDK), porque `set-admin` ahora requiere ser admin. Después, cerrar sesión y volver a entrar (o "Forzar refresh ID token").

## 4. API de IA (MVP)

Requiere `Authorization: Bearer <idToken>` de un admin.

`POST /api/ai/command`

```json
{ "prompt": "promové uid=abc123xyz", "dryRun": true }
```

- `dryRun` es `true` por defecto (solo vista previa). Enviar `false` para ejecutar.
- Comandos permitidos (allowlist): `SET_ADMIN`, `REMOVE_ADMIN`, `SEND_TOPIC_NOTIFICATION`.
- Ejemplos de prompt:
  - `promové uid=abc123xyz`
  - `quitá admin uid=abc123xyz`
  - `enviá topic=news título="Hola" mensaje="Texto"`

`GET /api/ai/audit?limit=50` → últimas acciones auditadas (en memoria; se pierden al reiniciar).

```bash
TOKEN="<tu idToken>"
curl -X POST localhost:8080/api/ai/command \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"prompt":"promové uid=abc123xyz","dryRun":true}'
```

## Pendiente

- El parser actual es por reglas (regex); falta conectar un LLM (`IntentParser`).
- Falta UI de chat en el frontend.
- La auditoría aún no persiste en Firestore.
- Más docs: `QUICK_START.md`, `ADMIN_ROLES.md`, `NOTIFICATIONS_FCM.md`, `FIREBASE_SECURITY_RULES.md`.