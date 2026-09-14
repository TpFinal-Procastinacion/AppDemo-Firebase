import { auth } from "./firebase";

/**
 * Panel de administración para gestionar usuarios
 */

const BACKEND_URL = "http://localhost:8080";

export async function renderAdminPanel() {
  const user = auth.currentUser;
  console.log("renderAdminPanel - usuario actual:", user?.email);
  
  if (!user) return "";

  try {
    const idTokenResult = await user.getIdTokenResult();
    const isAdmin = idTokenResult.claims.admin === true;
    console.log("renderAdminPanel - isAdmin:", isAdmin, "claims:", idTokenResult.claims);

    if (!isAdmin) {
      return `
        <section class="card warning">
          <h2>⚠️ Panel de Admin</h2>
          <p class="muted">No tienes permisos de administrador.</p>
          <p class="muted">Contactá con un administrador para solicitar acceso.</p>
        </section>
      `;
    }

    return `
      <section class="card admin-panel">
        <h2>⚙️ Panel de Administración</h2>
        <p class="muted">Gestionar usuarios y roles del sistema.</p>

        <div class="admin-section">
          <h3>Asignar Rol Admin</h3>
          <p class="muted">Ingresá el UID de Firebase del usuario.</p>
          <div class="form-group">
            <input type="text" id="adminUserUid" placeholder="UID del usuario (ej: abc123...)" />
            <div class="row">
              <button id="setAdminBtn" class="btn-primary">✓ Hacer Admin</button>
              <button id="removeAdminBtn" class="btn-danger">✗ Quitar Admin</button>
            </div>
          </div>
          <div id="adminResult" class="result-box" style="display: none;">
            <pre id="adminResultContent"></pre>
          </div>
        </div>

        <div class="admin-section">
          <h3>Probar Acceso al Dashboard</h3>
          <p class="muted">Verifica tu acceso al panel administrativo del backend.</p>
          <div class="form-group">
            <button id="testDashboardBtn" class="btn-secondary">→ Acceder al Dashboard</button>
          </div>
          <div id="dashboardResult" class="result-box" style="display: none;">
            <pre id="dashboardResultContent"></pre>
          </div>
        </div>
      </section>
    `;
  } catch (error) {
    console.error("Error en renderAdminPanel:", error);
    return `
      <section class="card warning">
        <h2>⚠️ Panel de Admin</h2>
        <p class="muted">Error al verificar permisos: ${error.message}</p>
      </section>
    `;
  }
}

export function attachAdminListeners() {
  console.log("attachAdminListeners llamado");
  const setAdminBtn = document.getElementById("setAdminBtn");
  const removeAdminBtn = document.getElementById("removeAdminBtn");
  const testDashboardBtn = document.getElementById("testDashboardBtn");

  console.log("Botones encontrados:", { setAdminBtn, removeAdminBtn, testDashboardBtn });

  if (setAdminBtn) {
    setAdminBtn.addEventListener("click", async () => {
      console.log("Click en setAdminBtn");
      await handleSetAdmin();
    });
  }

  if (removeAdminBtn) {
    removeAdminBtn.addEventListener("click", async () => {
      console.log("Click en removeAdminBtn");
      await handleRemoveAdmin();
    });
  }

  if (testDashboardBtn) {
    testDashboardBtn.addEventListener("click", async () => {
      console.log("Click en testDashboardBtn");
      await handleTestDashboard();
    });
  }
}

async function handleSetAdmin() {
  const uid = document.getElementById("adminUserUid")?.value.trim();
  if (!uid) {
    showAdminResult("Error", "Ingresá un UID válido");
    return;
  }

  try {
    const user = auth.currentUser;
    if (!user) {
      showAdminResult("Error", "No hay usuario logueado");
      return;
    }

    const token = await user.getIdToken();

    const response = await fetch(`${BACKEND_URL}/api/admin/set-admin`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify({ uid }),
    });

    const data = await response.json();

    if (response.ok) {
      showAdminResult(
        "✓ Éxito",
        JSON.stringify(data, null, 2)
      );
      document.getElementById("adminUserUid").value = "";
    } else {
      showAdminResult(
        `✗ Error ${response.status}`,
        JSON.stringify(data, null, 2)
      );
    }
  } catch (error) {
    showAdminResult("✗ Error", error.message);
  }
}

async function handleRemoveAdmin() {
  const uid = document.getElementById("adminUserUid")?.value.trim();
  if (!uid) {
    showAdminResult("Error", "Ingresá un UID válido");
    return;
  }

  try {
    const user = auth.currentUser;
    if (!user) {
      showAdminResult("Error", "No hay usuario logueado");
      return;
    }

    const token = await user.getIdToken();

    const response = await fetch(`${BACKEND_URL}/api/admin/remove-admin`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify({ uid }),
    });

    const data = await response.json();

    if (response.ok) {
      showAdminResult(
        "✓ Éxito",
        JSON.stringify(data, null, 2)
      );
      document.getElementById("adminUserUid").value = "";
    } else {
      showAdminResult(
        `✗ Error ${response.status}`,
        JSON.stringify(data, null, 2)
      );
    }
  } catch (error) {
    showAdminResult("✗ Error", error.message);
  }
}

async function handleTestDashboard() {
  try {
    const user = auth.currentUser;
    if (!user) {
      showDashboardResult("Error", "No hay usuario logueado");
      return;
    }

    const token = await user.getIdToken();

    const response = await fetch(`${BACKEND_URL}/api/admin/dashboard`, {
      method: "GET",
      headers: {
        Authorization: `Bearer ${token}`,
      },
    });

    const data = await response.json();

    if (response.ok) {
      showDashboardResult(
        "✓ Acceso permitido",
        JSON.stringify(data, null, 2)
      );
    } else {
      showDashboardResult(
        `✗ Error ${response.status}`,
        JSON.stringify(data, null, 2)
      );
    }
  } catch (error) {
    showDashboardResult("✗ Error", error.message);
  }
}

function showAdminResult(title, content) {
  const resultBox = document.getElementById("adminResult");
  const resultContent = document.getElementById("adminResultContent");

  if (resultBox) {
    resultContent.textContent = `${title}\n\n${content}`;
    resultBox.style.display = "block";
  }
}

function showDashboardResult(title, content) {
  const resultBox = document.getElementById("dashboardResult");
  const resultContent = document.getElementById("dashboardResultContent");

  if (resultBox) {
    resultContent.textContent = `${title}\n\n${content}`;
    resultBox.style.display = "block";
  }
}
