# Firebase Admin + Spring Boot Demo

Demo mínima para validar un **ID token de Firebase** desde una API Java/Spring Boot.

## Qué resuelve

- Recibe `idToken` desde frontend
- Lo valida con Firebase Admin SDK
- Devuelve `uid`, `email`, expiración y claims

## Requisitos

- Java 21+
- Maven 3.9+ (o Maven local descargado)
- Proyecto Firebase con Authentication habilitado
- `serviceAccountKey.json` descargado desde Firebase Console

## Configuración rápida

1. Guardar el JSON de service account en esta carpeta como `serviceAccountKey.json`.
2. Exportar variable de entorno:

```bash
export FIREBASE_SERVICE_ACCOUNT_PATH="/ruta/absoluta/a/serviceAccountKey.json"
```

> Si no seteás esa variable, intentará usar Application Default Credentials.

## Ejecutar

```bash
mvn spring-boot:run
```

Si no tenés `mvn` global y no podés usar `sudo`, podés usar Maven local:

```bash
mkdir -p ../.local-tools
cd ../.local-tools
curl -fsSLO https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.tar.gz
tar -xzf apache-maven-3.9.9-bin.tar.gz
cd ../firebase-admin-spring-demo
../.local-tools/apache-maven-3.9.9/bin/mvn spring-boot:run
```

## Endpoints

### Health

- `GET /api/auth/health`

Respuesta:

```json
{ "status": "ok" }
```

### Verificar token

- `POST /api/auth/verify`
- Body JSON (opción 1):

```json
{ "idToken": "eyJhbGciOiJSUzI1NiIs..." }
```

- Header (opción 2):

`Authorization: Bearer <idToken>`

Respuesta éxito (200):

```json
{
  "valid": true,
  "uid": "abc123",
  "email": "user@test.com",
  "expiresAtSeconds": 2000000000,
  "claims": {
    "email_verified": true
  }
}
```

Respuesta error token inválido (401):

```json
{
  "valid": "false",
  "error": "..."
}
```

## Prueba desde tu frontend demo

En `firebase-auth-demo`, tomá el token con:

```js
const token = await auth.currentUser.getIdToken();
```

Y enviá:

```js
await fetch("http://localhost:8080/api/auth/verify", {
  method: "POST",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify({ idToken: token })
});
```

O vía header Bearer:

```js
await fetch("http://localhost:8080/api/auth/verify", {
  method: "POST",
  headers: {
    Authorization: `Bearer ${token}`
  }
});
```

## Nota para el equipo B (API)

Copiar este patrón al backend real:

1. Inicializar Firebase Admin al startup.
2. Validar `Bearer token` en filtro/interceptor (o endpoint dedicado).
3. Leer `uid`/`email` del token validado.
4. Retornar `401` si la verificación falla.
