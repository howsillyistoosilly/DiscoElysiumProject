(function () {
  const CUSTOM_QUOTES_KEY = "disco-custom-quotes-v1";
  const LAST_CARD_KEY = "disco-last-card-v1";
  const ASSET_BASE = window.location.protocol === "file:"
    ? "file:///android_asset/assets"
    : "/assets";
  const MONTAGE_ANIM_URL = `${ASSET_BASE}/montage/roll_montage.webp`;

  const SKILL_CATALOG = [
    // PSYCHE
    { name: "EMPATHY", group: "PSYCHE", assetPath: "Psyche/Empathy.jpg", accent: "#A995E2", defaultQuote: "This is a very, very sad man who has just seen something that’s made him forget his sadness." },
    { name: "VOLITION", group: "PSYCHE", assetPath: "Psyche/Volition.jpg", accent: "#A995E2", defaultQuote: "No. This is somewhere to be. This is all you have, but it’s still something. Streets and sodium lights. The sky, the world. You’re still alive." },
    { name: "INLAND EMPIRE", group: "PSYCHE", assetPath: "Psyche/Inland_Empire.jpg", accent: "#A995E2", defaultQuote: "This is a man with a lot of past, but little present. And almost no future." },
    { name: "AUTHORITY", group: "PSYCHE", assetPath: "Psyche/Authority.jpg", accent: "#A995E2", defaultQuote: "And you? Is it an honour to work with you? Don’t ask him, ask yourself." },
    { name: "SUGGESTION", group: "PSYCHE", assetPath: "Psyche/Suggestion.jpg", accent: "#A995E2", defaultQuote: "This was not about failure or success. This was always going to be horror. I should not have suggested it, and you should not have listened to me." },
    { name: "ESPRIT DE CORPS", group: "PSYCHE", assetPath: "Psyche/Espirit_De_Corps.jpg", accent: "#A995E2", defaultQuote: "If an assault were launched on this building right now, if the windows came crashing down and the whole world descended upon you, this man would hurl himself in death’s way to save you." },
    // INTELLECT
    { name: "LOGIC", group: "INTELLECT", assetPath: "Intellect/Logic.jpg", accent: "#6EC4D4", defaultQuote: "Do it for the picture puzzle. Put it all together. Solve the world. One conversation at a time." },
    { name: "ENCYCLOPEDIA", group: "INTELLECT", assetPath: "Intellect/Encyclopedia.jpg", accent: "#6EC4D4", defaultQuote: "Your mangled brain would like you to know that there is a boxer called Contact Mike." },
    { name: "RHETORIC", group: "INTELLECT", assetPath: "Intellect/Rhetoric.jpg", accent: "#6EC4D4", defaultQuote: "Not at all. Complaining about other communists is one of the most important parts of being a communist." },
    { name: "DRAMA", group: "INTELLECT", assetPath: "Intellect/Drama.jpg", accent: "#6EC4D4", defaultQuote: "She thinks you are an idiot, sire." },
    { name: "CONCEPTUALIZATION", group: "INTELLECT", assetPath: "Intellect/Conceptualization.jpg", accent: "#6EC4D4", defaultQuote: "It’s death, but for the Universe? Oh, we’re contemplating the living shit out of this." },
    { name: "VISUAL CALCULUS", group: "INTELLECT", assetPath: "Intellect/Visual_Calculus.jpg", accent: "#6EC4D4", defaultQuote: "The man does not know the bullet has entered his brain. He never will. Death comes faster than the realization." },
    // PHYSIQUE
    { name: "ENDURANCE", group: "PHYSIQUE", assetPath: "Physique/Endurance.jpg", accent: "#D96A7C", defaultQuote: "Organisation hasn’t exactly been your strong suit, historically speaking..." },
    { name: "PAIN THRESHOLD", group: "PHYSIQUE", assetPath: "Physique/Pain_Threshold.jpg", accent: "#D96A7C", defaultQuote: "There’s tenderness in the carabineer’s look. Tenderness that’s curdled into pain or something darker. Even worse, a love aborted and smothered, stamped beneath his brilliant boot heel." },
    { name: "PHYSICAL INSTRUMENT", group: "PHYSIQUE", assetPath: "Physique/Physical_Instrument.jpg", accent: "#D96A7C", defaultQuote: "Cold and heavy, like truth. You feel like you’re reunited with truth once more." },
    { name: "ELECTROCHEMISTRY", group: "PHYSIQUE", assetPath: "Physique/Electrochemistry.jpg", accent: "#D96A7C", defaultQuote: "The funk soul brother at the back of his head has gone dark. Forever." },
    { name: "SHIVERS", group: "PHYSIQUE", assetPath: "Physique/Shivers.jpg", accent: "#D96A7C", defaultQuote: "I am a fragment of the world spirit, the genius loci of Revachol. My heart is the wind corridor. The bottom of my air is red. I have a hundred thousand luminous arms." },
    { name: "HALF LIGHT", group: "PHYSIQUE", assetPath: "Physique/Half_Light.jpg", accent: "#D96A7C", defaultQuote: "Never forget: The whole world’s a wooden house and you’re a goddamn flamethrower." },
    // MOTORICS
    { name: "HAND/EYE COORDINATION", group: "MOTORICS", assetPath: "Motorics/Hand_Eye_Coordination.jpg", accent: "#D6B25E", defaultQuote: "You have it in the nerve endings in your hand. You just need to dig into your muscle memory." },
    { name: "PERCEPTION", group: "MOTORICS", assetPath: "Motorics/Perception.jpg", accent: "#D6B25E", defaultQuote: "There is a radio in the distance. A radio of the world. Playing sounds: Good morning, Elysium. Soon you will return to the world." },
    { name: "REACTION SPEED", group: "MOTORICS", assetPath: "Motorics/Reaction_Speed.jpg", accent: "#D6B25E", defaultQuote: "It’s not easy. He has 0.6 seconds to do so. He won’t make it. You’re on your own." },
    { name: "SAVOIR FAIRE", group: "MOTORICS", assetPath: "Motorics/Savoir_Faire.jpg", accent: "#D6B25E", defaultQuote: "Let not failure ensnare you any further, beautiful pixie girl! Be an acrobat! A prancing faerie queen!" },
    { name: "INTERFACING", group: "MOTORICS", assetPath: "Motorics/Interfacing.jpg", accent: "#D6B25E", defaultQuote: "Your fingers waste no time closing around the handle. Clutch disengaged. Release the handle, clutch drops, right foot yearns for the familiar touch of the accelerator pedal. You have synced with the machine’s mechanical circulation." },
    { name: "COMPOSURE", group: "MOTORICS", assetPath: "Motorics/Composure.jpg", accent: "#D6B25E", defaultQuote: "He’s incapable of blushing, but if he weren’t, he’d blush." }
  ];

  const backdropEl = document.getElementById("backdrop");
  const diceStageEl = document.getElementById("dice-stage");
  const diceStagePairEl = document.getElementById("dice-stage-pair");
  const diceStageTotalEl = document.getElementById("dice-stage-total");
  const montageScreenEl = document.getElementById("montage-screen");
  const topGroupEl = document.getElementById("top-group");
  const skillNameEl = document.getElementById("skill-name");
  const skillSubEl = document.getElementById("skill-sub");
  const dicePairEl = document.getElementById("dice-pair");
  const diceTotalEl = document.getElementById("dice-total");
  const quoteBodyEl = document.getElementById("quote-body");
  const ledgerStatusEl = document.getElementById("ledger-status");
  const customCountEl = document.getElementById("custom-count-label");
  const diceTriggerEl = document.getElementById("dice-trigger");

  const fabAddEl = document.getElementById("fab-add");
  const addModalEl = document.getElementById("add-modal");
  const closeModalEl = document.getElementById("close-modal");
  const coverPreviewEl = document.getElementById("cover-preview");
  const coverGroupEl = document.getElementById("cover-group");
  const coverSkillEl = document.getElementById("cover-skill");
  const coverStripEl = document.getElementById("cover-strip");
  const addFormEl = document.getElementById("add-form");
  const quoteInputEl = document.getElementById("quote-input");
  const formErrorEl = document.getElementById("form-error");
  const savedSectionEl = document.getElementById("saved-section");
  const savedListEl = document.getElementById("saved-list");

  let selectedSkill = SKILL_CATALOG[0];
  let activeCard = null;
  let isRolling = false;
  let rollSeq = 0;

  function normalizeAssetPath(path) {
    return String(path || "")
      .replace(/^\/?assets\/skills\//, "")
      .replace(/^skills\//, "")
      .trim();
  }

  function cleanQuote(raw) {
    return String(raw || "")
      .replace(/\*([^*]+)\*/g, "$1")
      .replace(/^[\u201C"]+|[\u201D"]+$/g, "")
      .trim();
  }

  function skillForAsset(assetPath, header) {
    const cleanPath = normalizeAssetPath(assetPath);
    const byPath = SKILL_CATALOG.find(s => s.assetPath === cleanPath);
    if (byPath) return byPath;
    const upper = String(header || "").toUpperCase();
    return SKILL_CATALOG.find(s => s.name === upper) || SKILL_CATALOG[1];
  }

  function accentForCard(card, skill) {
    if (card.is_critical) {
      return Number(card.die1) === 1 ? "#E85A5A" : "#B9A4F5";
    }
    return (skill && skill.accent) || card.accent_color || "#A995E2";
  }

  function readCustomQuotes() {
    try {
      if (window.Android && typeof window.Android.getCustomQuotes === "function") {
        const parsed = JSON.parse(window.Android.getCustomQuotes() || "[]");
        if (Array.isArray(parsed)) return parsed;
      }
    } catch (_) {}
    try {
      const parsed = JSON.parse(localStorage.getItem(CUSTOM_QUOTES_KEY) || "[]");
      return Array.isArray(parsed) ? parsed : [];
    } catch (_) {
      return [];
    }
  }

  function writeCustomQuotes(list) {
    const json = JSON.stringify(list);
    try { localStorage.setItem(CUSTOM_QUOTES_KEY, json); } catch (_) {}
    try {
      if (window.Android && typeof window.Android.saveCustomQuotes === "function") {
        window.Android.saveCustomQuotes(json);
      }
    } catch (_) {}
  }

  function updateCustomCountLabel() {
    const count = readCustomQuotes().length;
    customCountEl.textContent = count ? `${count} custom ${count === 1 ? "quote" : "quotes"}` : "";
  }

  function renderCard(card) {
    activeCard = card;
    const assetPath = normalizeAssetPath(card.asset_path) || "Psyche/Volition.jpg";
    const skill = skillForAsset(assetPath, card.header);
    const accent = accentForCard(card, skill);
    const header = String(card.header || skill.name).toUpperCase();
    const quote = cleanQuote(card.quote) || skill.defaultQuote;

    document.documentElement.style.setProperty("--skill-accent", accent);
    backdropEl.style.backgroundImage = `url("${ASSET_BASE}/skills/${assetPath}")`;

    topGroupEl.textContent = card.is_custom
      ? `${skill.group} · FAVOURITE QUOTE`
      : `${skill.group} · THOUGHT CABINET`;
    skillNameEl.textContent = header;

    if (card.is_custom) {
      skillSubEl.textContent = "Saved to your ledger";
      ledgerStatusEl.textContent = "Added by you · Tap dice to roll";
    } else if (card.is_critical) {
      skillSubEl.textContent = Number(card.die1) === 1 ? "Snake-eyes" : "Boxcars";
      ledgerStatusEl.textContent = "Critical skill check";
    } else {
      skillSubEl.textContent = "Active inner voice";
      ledgerStatusEl.textContent = "Tap dice to roll";
    }

    quoteBodyEl.textContent = `\u201C${quote}\u201D`;

    const d1 = Number(card.die1) || 0;
    const d2 = Number(card.die2) || 0;
    if (d1 >= 1 && d1 <= 6 && d2 >= 1 && d2 <= 6) {
      dicePairEl.innerHTML = [d1, d2]
        .map(d => `<img alt="die ${d}" src="${ASSET_BASE}/dice/die${d}.png">`)
        .join("");
      diceTotalEl.textContent = `${d1 + d2}`;
    } else {
      dicePairEl.innerHTML = `<img alt="die" src="${ASSET_BASE}/dice/die6.png"><img alt="die" src="${ASSET_BASE}/dice/die5.png">`;
      diceTotalEl.textContent = "2d6";
    }

    try { localStorage.setItem(LAST_CARD_KEY, JSON.stringify({ ...card, asset_path: assetPath, quote })); } catch (_) {}
    updateCustomCountLabel();
  }

  function loadInitialCard() {
    // 1. Check Android SharedPreferences (reflects widget roll e.g. Empathy!)
    try {
      if (window.Android && typeof window.Android.getLastRoll === "function") {
        const raw = window.Android.getLastRoll();
        if (raw) {
          const last = JSON.parse(raw);
          if (last && last.header && last.asset_path) {
            renderCard(last);
            return;
          }
        }
      }
    } catch (_) {}

    // 2. Fallback to last browser session card
    try {
      const saved = JSON.parse(localStorage.getItem(LAST_CARD_KEY) || "null");
      if (saved && saved.header && saved.asset_path) {
        renderCard(saved);
        return;
      }
    } catch (_) {}

    // 3. Default Volition card
    renderCard({
      header: "VOLITION",
      quote: SKILL_CATALOG[1].defaultQuote,
      asset_path: "Psyche/Volition.jpg",
      accent_color: "#A995E2",
      die1: 4,
      die2: 5,
      total: 9
    });
  }

  // Called by MainActivity.onResume() when returning from widget roll
  window.syncLastRoll = function () {
    try {
      if (window.Android && typeof window.Android.getLastRoll === "function") {
        const raw = window.Android.getLastRoll();
        if (raw) {
          const last = JSON.parse(raw);
          if (last && last.header && last.asset_path) {
            renderCard(last);
          }
        }
      }
    } catch (_) {}
  };

  async function rollFromApp() {
    if (isRolling) return;
    isRolling = true;
    rollSeq += 1;
    diceStageEl.className = "dice-stage holding";
    diceStagePairEl.replaceChildren();
    diceStageTotalEl.textContent = "";
    montageScreenEl.src = `${MONTAGE_ANIM_URL}?r=${rollSeq}`;
    montageScreenEl.classList.add("active");

    try {
      const fetchRoll = async () => {
        if (window.Android && typeof window.Android.roll === "function") {
          return JSON.parse(window.Android.roll());
        }
        const custom = readCustomQuotes();
        const res = await fetch("/api/roll");
        if (!res.ok) throw new Error("Roll failed");
        const data = await res.json();
        // Mix in custom quotes on non-critical browser rolls
        if (!data.is_critical && custom.length && Math.random() < (custom.length / (24 + custom.length))) {
          const pick = custom[Math.floor(Math.random() * custom.length)];
          return {
            ...data,
            header: pick.skill,
            quote: pick.quote,
            asset_path: pick.asset_path,
            accent_color: pick.accent_color,
            is_custom: true
          };
        }
        return data;
      };

      const [result] = await Promise.all([
        fetchRoll(),
        new Promise(resolve => setTimeout(resolve, 790))
      ]);

      // Render actual card underneath the darkened stage
      renderCard(result);

      // Populate and show dice first on the darkened background
      const d1 = Number(result.die1) || 1;
      const d2 = Number(result.die2) || 1;
      diceStagePairEl.innerHTML = [d1, d2]
        .map(d => `<img alt="die ${d}" src="${ASSET_BASE}/dice/die${d}.png">`)
        .join("");
      diceStageTotalEl.textContent = `ROLLED ${d1 + d2}`;

      montageScreenEl.classList.remove("active");
      requestAnimationFrame(() => diceStageEl.classList.add("show-dice"));
      await new Promise(resolve => setTimeout(resolve, 440));

      // Fade out darkened dice stage into the actual rolled image
      diceStageEl.classList.remove("holding");
      diceStageEl.classList.add("fade-out");
      await new Promise(resolve => setTimeout(resolve, 460));
    } catch (err) {
      console.error(err);
      montageScreenEl.classList.remove("active");
    } finally {
      diceStageEl.className = "dice-stage";
      isRolling = false;
    }
  }

  // ── Add Quote Menu ────────────────────────────────────────────────────────
  function updateCoverPreview(skill) {
    selectedSkill = skill;
    coverPreviewEl.style.backgroundImage = `url("${ASSET_BASE}/skills/${skill.assetPath}")`;
    coverPreviewEl.style.setProperty("--preview-accent", skill.accent);
    coverGroupEl.textContent = skill.group;
    coverSkillEl.textContent = skill.name;

    coverStripEl.querySelectorAll(".cover-thumb").forEach(btn => {
      const match = btn.dataset.asset === skill.assetPath;
      btn.classList.toggle("selected", match);
      btn.setAttribute("aria-selected", match ? "true" : "false");
    });
  }

  function buildCoverStrip() {
    coverStripEl.replaceChildren();
    for (const skill of SKILL_CATALOG) {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "cover-thumb";
      btn.dataset.asset = skill.assetPath;
      btn.setAttribute("role", "option");
      btn.setAttribute("aria-label", `${skill.name} (${skill.group})`);

      const img = document.createElement("img");
      img.src = `${ASSET_BASE}/skills/${skill.assetPath}`;
      img.alt = skill.name;
      img.loading = "lazy";

      const lbl = document.createElement("span");
      lbl.textContent = skill.name;

      btn.append(img, lbl);
      btn.addEventListener("click", () => updateCoverPreview(skill));
      coverStripEl.append(btn);
    }
  }

  function renderSavedQuotes() {
    const list = readCustomQuotes();
    savedListEl.replaceChildren();
    savedSectionEl.hidden = list.length === 0;
    if (!list.length) return;

    list.forEach((item, index) => {
      const row = document.createElement("div");
      row.className = "saved-item";

      const img = document.createElement("img");
      img.src = `${ASSET_BASE}/skills/${normalizeAssetPath(item.asset_path)}`;
      img.alt = item.skill;

      const pickBtn = document.createElement("button");
      pickBtn.type = "button";
      pickBtn.className = "saved-item-btn";
      const sTitle = document.createElement("div");
      sTitle.className = "saved-item-skill";
      sTitle.textContent = item.skill;
      const sQuote = document.createElement("div");
      sQuote.className = "saved-item-quote";
      sQuote.textContent = `\u201C${item.quote}\u201D`;
      pickBtn.append(sTitle, sQuote);
      pickBtn.addEventListener("click", () => {
        renderCard({
          header: item.skill,
          quote: item.quote,
          asset_path: item.asset_path,
          accent_color: item.accent_color,
          is_custom: true
        });
        closeAddMenu();
      });

      const delBtn = document.createElement("button");
      delBtn.type = "button";
      delBtn.className = "saved-del";
      delBtn.setAttribute("aria-label", `Remove ${item.skill} quote`);
      delBtn.textContent = "\u00D7";
      delBtn.addEventListener("click", () => {
        const next = readCustomQuotes().filter((_, i) => i !== index);
        writeCustomQuotes(next);
        renderSavedQuotes();
        updateCustomCountLabel();
      });

      row.append(img, pickBtn, delBtn);
      savedListEl.append(row);
    });
  }

  function openAddMenu() {
    // Default cover selection to the currently displayed skill
    const currentSkill = activeCard
      ? skillForAsset(activeCard.asset_path, activeCard.header)
      : SKILL_CATALOG[0];
    updateCoverPreview(currentSkill);
    renderSavedQuotes();
    formErrorEl.textContent = "";
    addModalEl.classList.add("open");
    addModalEl.setAttribute("aria-hidden", "false");
    const activeThumb = coverStripEl.querySelector(".cover-thumb.selected");
    if (activeThumb) activeThumb.scrollIntoView({ inline: "center", block: "nearest" });
    setTimeout(() => quoteInputEl.focus(), 60);
  }

  function closeAddMenu() {
    addModalEl.classList.remove("open");
    addModalEl.setAttribute("aria-hidden", "true");
    fabAddEl.focus();
  }

  addFormEl.addEventListener("submit", event => {
    event.preventDefault();
    const cleaned = cleanQuote(quoteInputEl.value);
    if (!cleaned) {
      formErrorEl.textContent = "Write a quote before adding it to your ledger.";
      quoteInputEl.focus();
      return;
    }

    const entry = {
      id: Date.now(),
      skill: selectedSkill.name,
      group: selectedSkill.group,
      asset_path: selectedSkill.assetPath,
      accent_color: selectedSkill.accent,
      quote: cleaned
    };

    const next = [entry, ...readCustomQuotes()].slice(0, 50);
    writeCustomQuotes(next);
    quoteInputEl.value = "";
    formErrorEl.textContent = "";

    renderCard({
      header: entry.skill,
      quote: entry.quote,
      asset_path: entry.asset_path,
      accent_color: entry.accent_color,
      is_custom: true
    });
    closeAddMenu();
  });

  fabAddEl.addEventListener("click", openAddMenu);
  closeModalEl.addEventListener("click", closeAddMenu);
  addModalEl.addEventListener("click", event => {
    if (event.target === addModalEl) closeAddMenu();
  });
  document.addEventListener("keydown", event => {
    if (event.key === "Escape" && addModalEl.classList.contains("open")) {
      closeAddMenu();
    }
  });
  diceTriggerEl.addEventListener("click", rollFromApp);

  buildCoverStrip();
  loadInitialCard();
})();
