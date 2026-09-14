# 🚀 Guía Rápida - Probar Notificaciones FCM

## 5 minutos para probar

### 1️⃣ Backend ya está compilado ✅
```bash
# Ya hicimos: mvn clean compile
# Mostró: BUILD SUCCESS (16 archivos compilados)
```

### 2️⃣ Asegúrate que backend esté corriendo
```bash
ps aux | grep spring:run
# Si no ves nada, inicia:
export FIREBASE_SERVICE_ACCOUNT_PATH="/path/to/json"
cd firebase-admin-spring-demo
mvn spring-boot:run
```

### 3️⃣ Asegúrate que frontend esté en http://localhost:5173
```bash
cd firebase-auth-demo
npm run dev
# Debe mostrar: ➜  Local:   http://localhost:5173/
```

### 4️⃣ Abre el navegador
```
http://localhost:5173
```

### 5️⃣ Registrate/Login
- Email: cualquiera (ej: `test@test.com`)
- Password: cualquier contraseña

### 6️⃣ Baja en la página
Verás la sección: **🔔 Notificaciones Firebase**

### 7️⃣ Habilita notificaciones
- El navegador pedirá permiso
- **Acepta**
- Verás tu **Device Token** (token largo)

### 8️⃣ Prueba envío
En la sección **"Enviar Notificación a Dispositivo"**:
1. Título: `Hola` 
2. Mensaje: `¡Funciona!`
3. Click en **"Enviar Notificación"**

### ✅ Éxito si ves:
- Respuesta en verde con `messageId`
- En foreground: aparece en el panel
- En background (pestañ cerrada): notificación del sistema

---

## 📋 Checklist

- [ ] Backend compiló sin errores
- [ ] Backend corre en `:8080`
- [ ] Frontend corre en `:5173`
- [ ] Puedo loguearme
- [ ] Veo panel de notificaciones
- [ ] Acepté permisos
- [ ] Veo mi Device Token
- [ ] Envié una notificación
- [ ] Recibí la notificación

---

## 🎬 Escenarios adicionales para probar

### Probar en Background
1. Abre la app
2. Loguéate
3. **Cierra la pestaña completamente**
4. En otra ventana, vuelve a abrirla y envía notificación
5. **Deberías ver notificación del sistema** en la bandeja

### Probar Temas
1. Abre DOS pestañas de la app
2. En pestaña 1:
   - Loguéate
   - Baja a "Temas"
   - Topic: `announcements`
   - Click **"Suscribirse"**
3. En pestaña 2:
   - Loguéate (diferente usuario si quieres)
   - Baja a "Enviar a Tema"
   - Topic: `announcements`
   - Click **"Enviar a Tema"**
4. **Pestaña 1 recibe la notificación** ✅

---

## 🔑 Variable de entorno importante

**Archivo:** `firebase-auth-demo/.env.local`

Debe tener:
```
VITE_FIREBASE_VAPID_KEY=...tu-clave-aqui...
```

Si falta, los Device Tokens no funcionarán.

**Cómo obtenerla:**
1. Firebase Console
2. Proyecto `tpfinal-demo`
3. Configuración → Cloud Messaging
4. Copia "Clave pública (VAPID)"

---

## 📞 Si algo no funciona

### Error: "Firebase Messaging no está disponible"
→ Recarga la página y vuelve a loguear

### Error: "No se obtiene Device Token"
→ El navegador denegó permisos. Ve a Chrome Settings → Privacy → Notifications y autoriza localhost

### Error 400 en backend
→ Completa todos los campos (title, body)

### No aparece notificación
→ Asegúrate que:
1. Backend está corriendo ✓
2. El token no está vacío ✓
3. La app tiene permisos ✓

---

## 📚 Documentación completa

Lee: `NOTIFICATIONS_FCM.md`

---

**¡Listo! Ahora prueba! 🎉**
