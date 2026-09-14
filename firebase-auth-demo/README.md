# Firebase Auth Demo (Email/Password)

## 1) Setup

```bash
npm install
cp .env.example .env.local
# completar valores Firebase en .env.local
npm run dev
```

## 2) Firebase Console

1. Crear proyecto.
2. Authentication → Sign-in method → habilitar Email/Password.
3. Project settings → Your apps → Web app → copiar config.

## 3) Qué probar

- **Registrar**: crea usuario en Firebase Auth.
- **Login**: inicia sesión.
- **ID Token actual**: token JWT que enviarías a tu backend Spring (`Authorization: Bearer <token>`).
- **Forzar refresh ID token**: ejecuta `getIdToken(true)` para renovar token.
- **onIdTokenChanged**: se dispara cuando Firebase renueva automáticamente el token.
```
