import "./styles.css";
import {
  createUserWithEmailAndPassword,
  signInWithEmailAndPassword,
  signOut,
  onAuthStateChanged,
  onIdTokenChanged
} from "firebase/auth";
import { auth } from "./firebase";
import { renderAdminPanel, attachAdminListeners } from "./adminPanel";
import { renderNotificationPanel, attachNotificationListeners, initNotifications } from "./notificationPanel";

const app = document.querySelector("#app");

app.innerHTML = `
  <main class="container">
    <h1>Firebase Auth Demo</h1>
    <p class="muted">Email/Password + inspección de ID token + Panel Admin + Notificaciones FCM</p>

    <section class="card">
      <h2>Credenciales</h2>
      <input id="email" type="email" placeholder="email" />
      <input id="password" type="password" placeholder="password" />
      <div class="row">
        <button id="registerBtn">Registrar</button>
        <button id="loginBtn">Login</button>
        <button id="logoutBtn">Logout</button>
      </div>
    </section>

    <section class="card">
      <h2>Sesión</h2>
      <pre id="sessionInfo">Sin sesión</pre>
      <div class="row">
        <button id="refreshTokenBtn">Forzar refresh ID token</button>
      </div>
    </section>

    <section class="card">
      <h2>ID Token actual</h2>
      <textarea id="tokenBox" rows="8" readonly></textarea>
    </section>

    <div id="adminPanelContainer"></div>
    
    <div id="notificationPanelContainer"></div>

    <p id="status" class="status"></p>
  </main>
`;

const $ = (id) => document.getElementById(id);
const statusEl = $("status");
const sessionInfoEl = $("sessionInfo");
const tokenBoxEl = $("tokenBox");

function setStatus(message, isError = false) {
  statusEl.textContent = message;
  statusEl.style.color = isError ? "#b00020" : "#0a7a38";
}

function parseJwt(token) {
  try {
    const [, payload] = token.split(".");
    return JSON.parse(atob(payload.replace(/-/g, "+").replace(/_/g, "/")));
  } catch {
    return null;
  }
}

async function updateTokenUI(user, forceRefresh = false) {
  if (!user) {
    tokenBoxEl.value = "";
    sessionInfoEl.textContent = "Sin sesión";
    document.getElementById("adminPanelContainer").innerHTML = "";
    document.getElementById("notificationPanelContainer").innerHTML = "";
    return;
  }

  const token = await user.getIdToken(forceRefresh);
  tokenBoxEl.value = token;

  const claims = parseJwt(token);
  const exp = claims?.exp ? new Date(claims.exp * 1000).toISOString() : "n/a";

  sessionInfoEl.textContent = JSON.stringify(
    {
      uid: user.uid,
      email: user.email,
      tokenExpiresAt: exp,
      isAdmin: claims?.admin === true
    },
    null,
    2
  );

  // Actualizar panel admin
  const adminPanelHTML = await renderAdminPanel();
  document.getElementById("adminPanelContainer").innerHTML = adminPanelHTML;
  attachAdminListeners();

  // Actualizar panel de notificaciones
  const notificationPanelHTML = renderNotificationPanel();
  document.getElementById("notificationPanelContainer").innerHTML = notificationPanelHTML;
  attachNotificationListeners();
  
  // Inicializar notificaciones
  await initNotifications();
}

$("registerBtn").addEventListener("click", async () => {
  try {
    const email = $("email").value.trim();
    const password = $("password").value;
    await createUserWithEmailAndPassword(auth, email, password);
    setStatus("Usuario registrado.");
  } catch (e) {
    setStatus(e.message, true);
  }
});

$("loginBtn").addEventListener("click", async () => {
  try {
    const email = $("email").value.trim();
    const password = $("password").value;
    await signInWithEmailAndPassword(auth, email, password);
    setStatus("Login correcto.");
  } catch (e) {
    setStatus(e.message, true);
  }
});

$("logoutBtn").addEventListener("click", async () => {
  try {
    await signOut(auth);
    setStatus("Logout correcto.");
  } catch (e) {
    setStatus(e.message, true);
  }
});

$("refreshTokenBtn").addEventListener("click", async () => {
  try {
    if (!auth.currentUser) {
      setStatus("No hay usuario logueado.", true);
      return;
    }
    await updateTokenUI(auth.currentUser, true);
    setStatus("ID token refrescado (forzado).");
  } catch (e) {
    setStatus(e.message, true);
  }
});

onAuthStateChanged(auth, async (user) => {
  await updateTokenUI(user);
});

onIdTokenChanged(auth, async (user) => {
  await updateTokenUI(user);
});
