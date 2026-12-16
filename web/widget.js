const API_BASE = window.DISCO_API_BASE || "";
const ASSET_BASE = window.location.protocol === "file:"
  ? "file:///android_asset/assets"
  : "/assets";
const MONTAGE_ANIM_URL = `${ASSET_BASE}/montage/roll_montage.webp`;
let isRolling = false;
let rollSeq = 0;

async function rollCheck() {
  if (window.Android && typeof window.Android.roll === "function") {
    return JSON.parse(window.Android.roll());
  }
  const response = await fetch(`${API_BASE}/api/roll`);
  if (!response.ok) throw new Error(`roll failed (${response.status})`);
  return response.json();
}

function cleanQuoteText(text) {
  return String(text || "").replace(/\*([^*]+)\*/g, "$1").trim();
}

function renderRoll(data) {
  const widget = document.querySelector("#widget");
  const header = document.querySelector("#header");
  const cleanQuote = cleanQuoteText(data.quote);
  header.textContent = data.header;
  header.classList.toggle("critical", Boolean(data.is_critical));
  if (data.accent_color) {
    widget.style.setProperty("--accent", data.accent_color);
    widget.style.borderColor = data.accent_color;
  }
  const quote = document.querySelector("#quote");
  quote.textContent = `“${cleanQuote}”`;
  const length = cleanQuote.length;
  const size = length > 200 ? ".74rem" : length > 140 ? ".80rem" : ".88rem";
  quote.style.setProperty("--quote-size", size);
  const isLongQuote = length > 140;
  const contentHeight = length > 200 ? 196 : isLongQuote ? 168 : 144;
  widget.style.setProperty("--content-height", `${contentHeight}px`);
  widget.style.setProperty("--gradient-start", isLongQuote ? "18%" : "32%");
  widget.style.setProperty("--gradient-mid", isLongQuote ? "54%" : "68%");
  document.querySelector("#portrait").style.backgroundImage =
    `linear-gradient(#0b0c1018, #0b0c10e6), url("${ASSET_BASE}/skills/${data.asset_path}")`;
  document.querySelector("#dice").innerHTML = [data.die1_asset, data.die2_asset]
    .map(asset => `<img alt="die" src="${ASSET_BASE}/${asset}">`).join("");
  document.dispatchEvent(new CustomEvent("disco:roll", { detail: { ...data, quote: cleanQuote } }));
}

function startPremadeMontage() {
  const overlay = document.querySelector("#montage-overlay");
  if (!overlay) return;
  rollSeq += 1;
  overlay.src = `${MONTAGE_ANIM_URL}?r=${rollSeq}`;
}

async function handleWidgetTap() {
  if (isRolling) return;
  isRolling = true;
  const widget = document.querySelector("#widget");
  const photoToggle = document.querySelector("#photo-toggle");
  const diceStage = document.querySelector("#dice-stage");
  const diceStagePair = document.querySelector("#dice-stage-pair");
  const diceStageTotal = document.querySelector("#dice-stage-total");
  widget.classList.remove("photo-only");
  widget.setAttribute("aria-label", "Roll Disco Check");
  if (photoToggle) {
    photoToggle.setAttribute("aria-label", "View photo");
    photoToggle.setAttribute("title", "View photo");
  }
  widget.setAttribute("aria-busy", "true");
  try {
    if (diceStage) {
      diceStage.className = "dice-stage holding";
      diceStagePair.replaceChildren();
      diceStageTotal.textContent = "";
    }
    widget.classList.add("montage");
    startPremadeMontage();
    const [result] = await Promise.all([rollCheck(), wait(790)]);
    renderRoll(result);
    if (diceStage) {
      widget.classList.add("revealing-dice");
      diceStagePair.innerHTML = [result.die1_asset, result.die2_asset]
        .map(asset => `<img alt="die" src="${ASSET_BASE}/${asset}">`).join("");
      diceStageTotal.textContent = `ROLLED ${result.total || (result.die1 + result.die2)}`;
      widget.classList.remove("montage");
      requestAnimationFrame(() => diceStage.classList.add("show-dice"));
      await wait(440);
      widget.classList.remove("revealing-dice");
      diceStage.classList.remove("holding");
      diceStage.classList.add("fade-out");
      await wait(440);
    } else {
      widget.classList.remove("montage");
    }
  } catch (error) {
    console.error(error);
    widget.classList.remove("montage", "revealing-dice");
  } finally {
    if (diceStage) diceStage.className = "dice-stage";
    widget.removeAttribute("aria-busy");
    isRolling = false;
  }
}

function wait(milliseconds) {
  return new Promise(resolve => setTimeout(resolve, milliseconds));
}

document.querySelector("#widget").addEventListener("click", handleWidgetTap);
document.querySelector("#widget").addEventListener("keydown", event => {
  if (event.key === "Enter" || event.key === " ") {
    event.preventDefault();
    handleWidgetTap();
  }
});

document.querySelector("#photo-toggle")?.addEventListener("click", event => {
  event.stopPropagation();
  const widget = document.querySelector("#widget");
  const photoOnly = widget.classList.toggle("photo-only");
  const label = photoOnly ? "Return to Disco Check" : "View photo";
  event.currentTarget.setAttribute("aria-label", label);
  event.currentTarget.setAttribute("title", label);
  widget.setAttribute("aria-label", label);
});
