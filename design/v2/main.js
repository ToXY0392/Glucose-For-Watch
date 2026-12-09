const phone = document.querySelector("#phone");
const scrim = document.querySelector("#scrim");
const drawer = document.querySelector("#drawer");
const drawerBody = document.querySelector("#drawer-body");
const reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)");
const lucideApi = window.lucide;

function createIconsSafely() {
  if (typeof lucideApi?.createIcons === "function") {
    try {
      lucideApi.createIcons();
    } catch (error) {
      console.warn("Impossible d'initialiser les icônes Lucide.", error);
    }
  }
}

const stateCopy = {
  ok: {
    status: "Tout fonctionne · il y a 2 min",
    sensor: "",
    phone: "",
    watch: "",
    classes: []
  },
  sensor: {
    status: "Rapprochez le capteur",
    sensor: "Hors de portée",
    phone: "",
    watch: "",
    classes: ["sensor-lost"]
  },
  watch: {
    status: "Rapprochez la montre",
    sensor: "",
    phone: "",
    watch: "Hors ligne",
    classes: ["watch-offline"]
  },
  bluetooth: {
    status: "Activez le Bluetooth",
    sensor: "",
    phone: "Bluetooth coupé",
    watch: "",
    classes: ["bluetooth-off"]
  }
};

function setState(stateName) {
  const state = stateCopy[stateName];
  phone.classList.remove("sensor-lost", "watch-offline", "bluetooth-off");
  state.classes.forEach((name) => phone.classList.add(name));
  document.querySelector("#status-line").textContent = state.status;
  document.querySelector("#sensor-detail").textContent = state.sensor;
  document.querySelector("#phone-detail").textContent = state.phone;
  document.querySelector("#watch-detail").textContent = state.watch;

  document.querySelectorAll(".demo-pill").forEach((button) => {
    button.classList.toggle("is-active", button.dataset.state === stateName);
  });
}

document.querySelectorAll(".demo-pill").forEach((button) => {
  button.addEventListener("click", () => setState(button.dataset.state));
});

let detailTimer = null;
document.querySelectorAll(".node").forEach((node) => {
  node.addEventListener("click", () => {
    if (node.dataset.node === "phone") {
      openDrawer("settings");
      return;
    }

    const detail = node.querySelector(".node-detail");
    if (!detail.textContent) {
      detail.textContent = node.dataset.node === "sensor" ? "OK · 2 min" : "80 %";
    }
    document.querySelectorAll(".node-detail").forEach((item) => item.classList.remove("is-visible"));
    detail.classList.add("is-visible");
    window.clearTimeout(detailTimer);
    detailTimer = window.setTimeout(() => detail.classList.remove("is-visible"), 2200);
  });
});

const drawerTemplates = {
  unit: `
    <section>
      <div class="setting-row">
        <div><strong>Unité de glycémie</strong><small id="unit-summary">mg/dL</small></div>
        <div class="segmented" role="group" aria-label="Unité">
          <button type="button" data-unit="mg/dL" class="is-active">mg/dL</button>
          <button type="button" data-unit="mmol/L">mmol/L</button>
        </div>
      </div>
    </section>`,
  appearance: `
    <section>
      <div class="setting-row"><div><strong>Apparence</strong><small>Sombre profond</small></div></div>
    </section>`,
  language: `
    <section>
      <div class="setting-row">
        <div><strong>Langue</strong><small>Français</small></div>
        <div class="segmented" role="group" aria-label="Langue">
          <button type="button" class="is-active">FR</button>
          <button type="button">EN</button>
        </div>
      </div>
    </section>`,
  background: `
    <section>
      <div class="setting-row"><div><strong>Envoi en arrière-plan</strong><small>Synchronisation active</small></div></div>
    </section>`,
  dexcom: `
    <section>
      <div class="setting-row"><div><strong>Dexcom Share</strong><small>Compte prêt</small></div></div>
    </section>`,
  documents: `
    <section>
      <div class="document-row"><div><strong>Documents</strong><small>Aucune pièce à afficher</small></div></div>
    </section>`,
  settings: `
    <section>
      <div class="setting-row">
        <div><strong>Unité de glycémie</strong><small id="unit-summary">mg/dL</small></div>
        <div class="segmented" role="group" aria-label="Unité">
          <button type="button" data-unit="mg/dL" class="is-active">mg/dL</button>
          <button type="button" data-unit="mmol/L">mmol/L</button>
        </div>
      </div>
      <div class="setting-row">
        <div><strong>Langue</strong><small>Français</small></div>
        <div class="segmented" role="group" aria-label="Langue">
          <button type="button" class="is-active">FR</button>
          <button type="button">EN</button>
        </div>
      </div>
      <div class="setting-row">
        <div><strong>Arrière-plan</strong><small>Synchronisation active</small></div>
      </div>
      <div class="setting-row">
        <div><strong>Dexcom Share</strong><small>Secours prêt</small></div>
      </div>
    </section>`
};

function openDrawer(type) {
  const titles = {
    unit: "Unité",
    appearance: "Apparence",
    language: "Langue",
    background: "Arrière-plan",
    dexcom: "Dexcom Share",
    documents: "Documents",
    settings: "Réglages"
  };
  document.querySelector("#drawer-title").textContent = titles[type] || "Réglages";
  drawerBody.innerHTML = drawerTemplates[type] || drawerTemplates.settings;
  createIconsSafely();
  scrim.classList.add("is-open");
  drawer.classList.add("is-open");
  scrim.setAttribute("aria-hidden", "false");
  drawer.setAttribute("aria-hidden", "false");

  drawerBody.querySelectorAll("[data-unit]").forEach((button) => {
    button.addEventListener("click", () => {
      drawerBody.querySelectorAll("[data-unit]").forEach((item) => item.classList.remove("is-active"));
      button.classList.add("is-active");
      const unit = button.dataset.unit;
      document.querySelector("#glucose-unit").textContent = unit;
      document.querySelector("#glucose-value").textContent = unit === "mmol/L" ? "6.6" : "118";
      document.querySelector("#unit-summary").textContent = unit;
    });
  });
}

function closeDrawer() {
  scrim.classList.remove("is-open");
  drawer.classList.remove("is-open");
  scrim.setAttribute("aria-hidden", "true");
  drawer.setAttribute("aria-hidden", "true");
  document.querySelectorAll(".library-pill").forEach((item) => item.classList.remove("is-active"));
}

document.querySelector("#drawer-close").addEventListener("click", closeDrawer);
scrim.addEventListener("click", closeDrawer);
document.querySelector("#settings-button").addEventListener("click", () => openDrawer("settings"));

document.querySelectorAll(".library-pill").forEach((button) => {
  button.addEventListener("click", () => {
    document.querySelectorAll(".library-pill").forEach((item) => item.classList.remove("is-active"));
    button.classList.add("is-active");
    openDrawer(button.dataset.setting);
  });
});

document.querySelector("#sync-button").addEventListener("click", () => {
  const button = document.querySelector("#sync-button");
  const label = button.querySelector(".sync-label");
  button.classList.add("is-syncing");
  phone.classList.add("is-reading");
  label.textContent = "Sync";
  window.setTimeout(() => {
    button.classList.remove("is-syncing");
    phone.classList.remove("is-reading");
    label.textContent = "OK";
    window.setTimeout(() => { label.textContent = "Sync"; }, reduceMotion.matches ? 500 : 1200);
  }, reduceMotion.matches ? 50 : 700);
});

createIconsSafely();
