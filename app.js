const CACHE_BUST = `v4-${Date.now()}`;
const TARGET_PLATE_DIAMETER_M = 0.24;

const DESSERTS = [
  {
    id: "tarta_queso",
    name: "Tarta de Queso Cremosa",
    description: "Cremosa al horno con compota de frutos rojos",
    allergens: "Alérgenos: lácteos, gluten, huevo",
    price: "8,50 €",
    image: `./web-assets/images/dessert_tarta_queso.jpg?${CACHE_BUST}`,
    model: `./web-assets/models/tarta_queso.glb?${CACHE_BUST}`
  },
  {
    id: "coulant_chocolate",
    name: "Coulant de Chocolate",
    description: "Corazón fundido de cacao con helado de vainilla",
    allergens: "Alérgenos: gluten, lácteos, huevo",
    price: "9,00 €",
    image: `./web-assets/images/dessert_coulant.jpg?${CACHE_BUST}`,
    model: `./web-assets/models/coulant_chocolate.glb?${CACHE_BUST}`
  },
  {
    id: "tiramisu",
    name: "Tiramisú Clásico",
    description: "Mascarpone artesanal, café y cacao puro",
    allergens: "Alérgenos: lácteos, gluten, huevo",
    price: "8,00 €",
    image: `./web-assets/images/dessert_tiramisu.jpg?${CACHE_BUST}`,
    model: `./web-assets/models/tiramisu.glb?${CACHE_BUST}`
  },
  {
    id: "creme_brulee",
    name: "Crème Brûlée",
    description: "Crema de vainilla bourbon con azúcar caramelizado",
    allergens: "Alérgenos: lácteos, huevo",
    price: "8,50 €",
    image: `./web-assets/images/dessert_creme_brulee.jpg?${CACHE_BUST}`,
    model: `./web-assets/models/creme_brulee.glb?${CACHE_BUST}`
  },
  {
    id: "brownie",
    name: "Brownie con Helado",
    description: "Bizcocho tibio de chocolate, avellanas y vainilla",
    allergens: "Alérgenos: gluten, lácteos, frutos secos",
    price: "8,50 €",
    image: `./web-assets/images/dessert_brownie.jpg?${CACHE_BUST}`,
    model: `./web-assets/models/brownie.glb?${CACHE_BUST}`
  },
  {
    id: "churros",
    name: "Churros con Chocolate",
    description: "Crujientes artesanos con taza de chocolate negro",
    allergens: "Alérgenos: gluten, lácteos",
    price: "7,50 €",
    image: `./web-assets/images/dessert_churros.jpg?${CACHE_BUST}`,
    model: `./web-assets/models/churros.glb?${CACHE_BUST}`
  }
];

const ONBOARDING_KEY = "carta_postres_ar_onboarding_seen";

const dessertGrid = document.getElementById("dessertGrid");
const onboardingOverlay = document.getElementById("onboardingOverlay");
const openOnboardingBtn = document.getElementById("openOnboardingBtn");
const closeOnboardingBtn = document.getElementById("closeOnboardingBtn");

const arModal = document.getElementById("arModal");
const closeArBtn = document.getElementById("closeArBtn");
const modelViewer = document.getElementById("dessertModelViewer");
const scaleLockBtn = document.getElementById("scaleLockBtn");
const scaleLockText = document.getElementById("scaleLockText");
const lockIcon = document.getElementById("lockIcon");
const toggleRotateBtn = document.getElementById("toggleRotateBtn");
const rotateIcon = document.getElementById("rotateIcon");
const floatingLabel = document.getElementById("floatingLabel");
const modalDessertName = document.getElementById("modalDessertName");
const modalDessertPrice = document.getElementById("modalDessertPrice");
const modalDessertDesc = document.getElementById("modalDessertDesc");
const modalDessertAllergens = document.getElementById("modalDessertAllergens");
const arStatusMsg = document.getElementById("arStatusMsg");
const launchArBtn = document.getElementById("launchArBtn");

let isScaleLocked = true;
let isAutoRotating = true;
let pointerDownPos = null;

function hapticTap(ms = 24) {
  if (typeof navigator !== "undefined" && typeof navigator.vibrate === "function") {
    navigator.vibrate(ms);
  }
}

function renderMenu() {
  dessertGrid.innerHTML = "";
  DESSERTS.forEach((dessert, idx) => {
    const card = document.createElement("article");
    card.className = "dessert-card";
    card.style.animationDelay = `${idx * 65}ms`;
    card.innerHTML = `
      <div class="dessert-photo-frame">
        <img class="dessert-photo" src="${dessert.image}" alt="${dessert.name}" loading="lazy" />
      </div>
      <h2 class="dessert-name">${dessert.name}</h2>
      <p class="dessert-desc">${dessert.description}</p>
      <div class="dessert-meta">
        <span class="dessert-allergens">${dessert.allergens}</span>
        <span class="dessert-price">${dessert.price}</span>
      </div>
      <div class="gold-divider"></div>
      <button type="button" class="gold-btn full-width" data-dessert-id="${dessert.id}">
        <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M12 2L3 7v10l9 5 9-5V7l-9-5z"/>
          <path d="M3 7l9 5 9-5"/>
          <path d="M12 12v10"/>
        </svg>
        <span>Ver en tu mesa</span>
      </button>
    `;

    card.querySelector("button").addEventListener("click", () => {
      hapticTap(20);
      openArModal(dessert);
    });
    dessertGrid.appendChild(card);
  });
}

function openArModal(dessert) {
  modalDessertName.textContent = dessert.name;
  modalDessertPrice.textContent = dessert.price;
  modalDessertDesc.textContent = dessert.description;
  modalDessertAllergens.textContent = dessert.allergens;

  // Reiniciar estado de escala real 1:1 (bloqueada por defecto) y giro automático
  isScaleLocked = true;
  isAutoRotating = true;
  updateScaleLockUI();
  updateRotateUI();

  floatingLabel.classList.remove("collapsed");
  arStatusMsg.classList.add("hidden");
  arStatusMsg.textContent = "";

  modelViewer.scale = "1 1 1";
  modelViewer.setAttribute("poster", dessert.image);
  modelViewer.setAttribute("src", dessert.model);
  modelViewer.setAttribute("alt", `${dessert.name} en plato de 24 cm a escala real`);
  modelViewer.setAttribute("ar-scale", "fixed");
  modelViewer.setAttribute("auto-rotate", "");

  arModal.classList.remove("hidden");
  document.body.style.overflow = "hidden";
}

// Auto-calibrar cualquier modelo .glb (Meshy, Tripo3D, Polycam) a diámetro exacto de 24 cm (0.24 m)
modelViewer.addEventListener("load", () => {
  try {
    modelViewer.scale = "1 1 1";
    const dims = modelViewer.getDimensions();
    const maxHorizontal = Math.max(dims.x, dims.z);
    if (maxHorizontal > 0.001) {
      const factor = TARGET_PLATE_DIAMETER_M / maxHorizontal;
      if (Math.abs(factor - 1.0) > 0.04) {
        modelViewer.scale = `${factor.toFixed(4)} ${factor.toFixed(4)} ${factor.toFixed(4)}`;
      }
    }
    if (typeof modelViewer.updateFraming === "function") {
      modelViewer.updateFraming();
    }
  } catch (_err) {
    // Continuar con escala original si el navegador no soporta getDimensions
  }
});

function closeArModal() {
  arModal.classList.add("hidden");
  document.body.style.overflow = "";
}

function updateScaleLockUI() {
  scaleLockBtn.setAttribute("aria-pressed", String(isScaleLocked));
  if (isScaleLocked) {
    scaleLockText.textContent = "Tamaño real · 24 cm";
    lockIcon.innerHTML = `
      <rect x="5" y="11" width="14" height="10" rx="2"/>
      <path d="M8 11V7a4 4 0 0 1 8 0v4"/>
    `;
    modelViewer.setAttribute("ar-scale", "fixed");
  } else {
    scaleLockText.textContent = "Escala libre (pellizcar)";
    lockIcon.innerHTML = `
      <rect x="5" y="11" width="14" height="10" rx="2"/>
      <path d="M8 11V7a4 4 0 0 1 7.6-1.6"/>
    `;
    modelViewer.setAttribute("ar-scale", "auto");
  }
}

function updateRotateUI() {
  if (isAutoRotating) {
    modelViewer.setAttribute("auto-rotate", "");
    rotateIcon.innerHTML = `
      <rect x="6" y="5" width="4" height="14" rx="1"/>
      <rect x="14" y="5" width="4" height="14" rx="1"/>
    `;
  } else {
    modelViewer.removeAttribute("auto-rotate");
    rotateIcon.innerHTML = `<polygon points="7,5 19,12 7,19"/>`;
  }
}

function showStatusMessage(msg) {
  arStatusMsg.textContent = msg;
  arStatusMsg.classList.remove("hidden");
}

scaleLockBtn.addEventListener("click", () => {
  hapticTap(16);
  isScaleLocked = !isScaleLocked;
  updateScaleLockUI();
  showStatusMessage(
    isScaleLocked
      ? "Escala bloqueada a tamaño real 1:1 (plato Ø 24 cm)."
      : "Escala desbloqueada: puedes pellizcar en AR para ajustar el tamaño."
  );
});

toggleRotateBtn.addEventListener("click", () => {
  hapticTap(14);
  isAutoRotating = !isAutoRotating;
  updateRotateUI();
});

// Toque simple sobre el postre 3D para mostrar/ocultar la etiqueta flotante
modelViewer.addEventListener("pointerdown", (e) => {
  pointerDownPos = { x: e.clientX, y: e.clientY };
});

modelViewer.addEventListener("pointerup", (e) => {
  if (!pointerDownPos) return;
  const dist = Math.hypot(e.clientX - pointerDownPos.x, e.clientY - pointerDownPos.y);
  pointerDownPos = null;
  if (dist < 8) {
    floatingLabel.classList.toggle("collapsed");
  }
});

// Lanzar AR en Android (ARCore / Scene Viewer) o iPhone (AR Quick Look)
launchArBtn.addEventListener("click", async () => {
  hapticTap(32);
  if (modelViewer.canActivateAR) {
    try {
      await modelViewer.activateAR();
    } catch (_err) {
      showStatusMessage("No se pudo abrir la cámara AR. Puedes explorar el postre en 360° aquí mismo.");
    }
  } else {
    showStatusMessage(
      "Abre esta carta desde tu móvil Android (Chrome) o iPhone (Safari) para proyectar el plato sobre tu mesa a tamaño real."
    );
  }
});

modelViewer.addEventListener("ar-status", (event) => {
  if (event.detail.status === "object-placed") {
    hapticTap(36);
  } else if (event.detail.status === "failed") {
    showStatusMessage("AR no disponible en este navegador. Mostrando visor 3D giratorio.");
  }
});

closeArBtn.addEventListener("click", closeArModal);

openOnboardingBtn.addEventListener("click", () => {
  onboardingOverlay.classList.remove("hidden");
});

closeOnboardingBtn.addEventListener("click", () => {
  hapticTap(18);
  localStorage.setItem(ONBOARDING_KEY, "1");
  onboardingOverlay.classList.add("hidden");
});

// Registro de Service Worker para experiencia tipo App (PWA)
if ("serviceWorker" in navigator) {
  window.addEventListener("load", () => {
    navigator.serviceWorker.register("./sw.js").catch(() => {});
  });
}

// Inicialización
renderMenu();
if (!localStorage.getItem(ONBOARDING_KEY)) {
  onboardingOverlay.classList.remove("hidden");
}
