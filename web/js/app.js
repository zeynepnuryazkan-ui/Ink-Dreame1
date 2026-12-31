import {
  DISTRICT_VENUES,
  TURKISH_PUBLISHERS,
  LITERARY_BACKGROUNDS,
  PUBLISHING_STAGE_LABELS,
  GENRES,
  COVER_COLORS,
  OUTFIT_COLORS,
  SKIN_TONES,
  LITERARY_PROMPTS,
  QUICK_CHAT_PHRASES,
  findNearestVenue,
  analyzeManuscriptText,
  formatPlatformBadge,
  escapeHtml
} from "./world-data.js";
import {
  subscribeAuthState,
  handleRedirectSignIn,
  signInWithGoogle,
  signOutUser,
  fetchUserProfile,
  saveUserProfile,
  observeMyManuscripts,
  saveManuscript,
  observeOnlinePresence,
  upsertMyPresence,
  setPresenceOffline,
  observeModaSquareChat,
  sendModaSquareChat,
  observeShowcaseBooks,
  publishShowcaseBook
} from "./firebase-sync.js";
import { ModaMapRenderer } from "./map-renderer.js";
import {
  MEETING_STEPS,
  createPublisherMeeting,
  selectMeetingManuscript,
  applyMeetingChoice,
  finalizeMeetingDecision
} from "./publisher-engine.js";

const state = {
  user: null,
  profile: null,
  avatar: {
    outfitColor: OUTFIT_COLORS[0],
    skinTone: SKIN_TONES[1]
  },
  manuscripts: [],
  activeMsId: null,
  onlinePlayers: [],
  chatMessages: [],
  showcaseBooks: [],
  currentVenue: DISTRICT_VENUES[0],
  seatedTyping: false,
  promptIndex: 0,
  meeting: null,
  unsubs: [],
  mapRenderer: null,
  presenceTimer: null,
  typingTimer: null,
  lastPresenceSyncMs: 0,
  onbBackground: LITERARY_BACKGROUNDS[0].id,
  onbOutfit: OUTFIT_COLORS[0],
  onbSkin: SKIN_TONES[1]
};

const $ = (id) => document.getElementById(id);

function showToast(text) {
  const el = $("toast");
  el.textContent = text;
  el.classList.remove("hidden");
  clearTimeout(showToast._timer);
  showToast._timer = setTimeout(() => el.classList.add("hidden"), 3000);
}

function showScreen(screenId) {
  ["loading-screen", "auth-screen", "onboarding-screen", "main-shell"].forEach((id) => {
    $(id).classList.toggle("hidden", id !== screenId);
  });
}

function clearSubscriptions() {
  state.unsubs.forEach((fn) => {
    try { fn?.(); } catch { /* noop */ }
  });
  state.unsubs = [];
  if (state.presenceTimer) {
    clearInterval(state.presenceTimer);
    state.presenceTimer = null;
  }
}

function registerServiceWorker() {
  if ("serviceWorker" in navigator) {
    navigator.serviceWorker.register("./sw.js").catch((err) => {
      console.warn("SW registration skipped:", err);
    });
  }
}

function setupIosInstallTip() {
  const isIOS = /iPad|iPhone|iPod/.test(navigator.userAgent);
  const isStandalone = window.navigator.standalone === true ||
    window.matchMedia("(display-mode: standalone)").matches;
  const dismissed = localStorage.getItem("ink_dreams_ios_tip_dismissed") === "1";
  if (isIOS && !isStandalone && !dismissed) {
    $("ios-install-banner").classList.remove("hidden");
  }
  $("dismiss-ios-banner").addEventListener("click", () => {
    localStorage.setItem("ink_dreams_ios_tip_dismissed", "1");
    $("ios-install-banner").classList.add("hidden");
  });
}

// --- Onboarding UI ---
function initOnboardingSelectors() {
  const bgContainer = $("onb-backgrounds");
  bgContainer.innerHTML = LITERARY_BACKGROUNDS.map(
    (bg) => `
      <button type="button" class="bg-choice ${bg.id === state.onbBackground ? "selected" : ""}" data-bg="${bg.id}">
        <strong>${escapeHtml(bg.label)}</strong>
        <span>${bg.startMoney.toLocaleString("tr-TR")} ₺ · +${bg.qualityBonus} kalite</span>
      </button>`
  ).join("");
  bgContainer.querySelectorAll(".bg-choice").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.onbBackground = btn.dataset.bg;
      bgContainer.querySelectorAll(".bg-choice").forEach((b) =>
        b.classList.toggle("selected", b.dataset.bg === state.onbBackground)
      );
    });
  });

  renderSwatches("onb-outfits", OUTFIT_COLORS, state.onbOutfit, (hex) => {
    state.onbOutfit = hex;
  });
  renderSwatches("onb-skins", SKIN_TONES, state.onbSkin, (hex) => {
    state.onbSkin = hex;
  });
}

function renderSwatches(containerId, colors, selectedHex, onPick) {
  const el = $(containerId);
  el.innerHTML = colors
    .map(
      (hex) =>
        `<button type="button" class="swatch-btn ${hex === selectedHex ? "selected" : ""}" style="background:${hex}" data-hex="${hex}" aria-label="${hex}"></button>`
    )
    .join("");
  el.querySelectorAll(".swatch-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      const hex = btn.dataset.hex;
      el.querySelectorAll(".swatch-btn").forEach((b) =>
        b.classList.toggle("selected", b.dataset.hex === hex)
      );
      onPick(hex);
    });
  });
}

// --- Main Shell Startup ---
async function enterMainShell(profile) {
  state.profile = profile;
  const savedOutfit = localStorage.getItem(`ink_outfit_${profile.userId}`);
  const savedSkin = localStorage.getItem(`ink_skin_${profile.userId}`);
  state.avatar.outfitColor = savedOutfit || state.onbOutfit || OUTFIT_COLORS[0];
  state.avatar.skinTone = savedSkin || state.onbSkin || SKIN_TONES[1];

  const nearest = findNearestVenue(profile.posX, profile.posZ);
  state.currentVenue = nearest.venue;

  showScreen("main-shell");
  renderHud();
  renderProfileTab();
  renderPublishersList();
  initWritingDeskUI();
  initMap();
  startRealtimeSync();
  await syncMyPresenceNow(true);
}

function renderHud() {
  const p = state.profile;
  if (!p) return;
  $("hud-penname").textContent = p.penName || "Yazar";
  $("hud-avatar-dot").style.background = state.avatar.outfitColor;
  $("hud-venue").textContent = `${state.currentVenue.title} · ${state.currentVenue.districtLabel}`;
  $("hud-money").textContent = `${p.money.toLocaleString("tr-TR")} ₺`;
  $("hud-rep").textContent = String(p.reputation);

  const onlineList = state.onlinePlayers;
  const apkCount = onlineList.filter((x) => x.platform === "ANDROID").length;
  const webCount = onlineList.filter((x) => x.platform === "WEB" || x.platform === "IOS").length;
  $("hud-online-count").textContent = String(Math.max(1, onlineList.length));
  $("count-apk").textContent = String(apkCount);
  $("count-web").textContent = String(webCount);
  $("chat-online-pill").textContent = `${Math.max(1, onlineList.length)} Çevrimiçi`;
}

function initMap() {
  if (state.mapRenderer) state.mapRenderer.destroy();
  const canvas = $("moda-map-canvas");
  state.mapRenderer = new ModaMapRenderer(canvas, {
    onSelectVenue: (venue) => showVenueContextCard(venue),
    onSelectPlayer: (player) => showPlayerContextCard(player),
    onPositionStep: (x, z, facing, moving) => {
      state.profile.posX = x;
      state.profile.posZ = z;
      state.profile.facing = facing;
      const nearest = findNearestVenue(x, z);
      if (nearest.venue.id !== state.currentVenue.id) {
        state.currentVenue = nearest.venue;
        renderHud();
        updateDeskVenueBonus();
      }
      if (!moving || Date.now() - state.lastPresenceSyncMs > 1800) {
        syncMyPresenceNow(true);
      }
    }
  });
  state.mapRenderer.setLocalPlayer({
    userId: state.profile.userId,
    penName: state.profile.penName,
    posX: state.profile.posX,
    posZ: state.profile.posZ,
    targetX: state.profile.posX,
    targetZ: state.profile.posZ,
    facing: state.profile.facing,
    skinTone: state.avatar.skinTone,
    outfitColor: state.avatar.outfitColor,
    spouseName: state.profile.spouseName,
    platform: "WEB"
  });
  state.mapRenderer.recenter();
}

function showVenueContextCard(venue) {
  const card = $("map-context-card");
  const isPub = venue.isPublisher;
  card.innerHTML = `
    <div class="ctx-head">
      <div>
        <strong class="serif-title" style="font-size:18px;color:#1B2A38">${escapeHtml(venue.title)}</strong>
        <p class="muted-text">${escapeHtml(venue.subtitle)} · ${escapeHtml(venue.districtLabel)}</p>
      </div>
      <button type="button" class="icon-btn" id="ctx-close">×</button>
    </div>
    <div class="ctx-actions">
      <button type="button" class="btn-outline" id="ctx-go">Buraya Git</button>
      ${isPub ? `<button type="button" class="btn-primary flex-1" id="ctx-meet">5 Aşamalı Görüşme</button>` : ""}
      ${venue.hasDesk ? `<button type="button" class="btn-primary flex-1" id="ctx-desk">Yazı Masası (+%${venue.qualityBonus})</button>` : ""}
    </div>
  `;
  card.classList.remove("hidden");
  $("ctx-close").addEventListener("click", () => card.classList.add("hidden"));
  $("ctx-go").addEventListener("click", () => {
    state.mapRenderer.walkTo(venue.x, venue.z + venue.d * 0.5 + 1.2, true);
    state.currentVenue = venue;
    renderHud();
    updateDeskVenueBonus();
    syncMyPresenceNow(true);
    saveUserProfile(state.profile).catch(() => {});
    showToast(`${venue.title} önüne ulaştın.`);
  });
  $("ctx-meet")?.addEventListener("click", () => {
    const house = TURKISH_PUBLISHERS.find((h) => h.name === venue.publisherHouseName);
    if (house) openPublisherMeeting(venue, house);
  });
  $("ctx-desk")?.addEventListener("click", () => {
    state.currentVenue = venue;
    updateDeskVenueBonus();
    switchTab("desk");
  });
}

function showPlayerContextCard(player) {
  const card = $("map-context-card");
  const badge = formatPlatformBadge(player.platform);
  card.innerHTML = `
    <div class="ctx-head">
      <div>
        <div style="display:flex;align-items:center;gap:6px;">
          <strong class="serif-title" style="font-size:18px;color:#1B2A38">${escapeHtml(player.penName)}${player.spouseName ? " ♥" : ""}</strong>
          <span class="platform-chip ${badge.cls}">${badge.label}</span>
        </div>
        <p class="muted-text">${escapeHtml(player.venueName)}${player.seatedTyping ? " · Şu an yazı yazıyor" : ""}</p>
      </div>
      <button type="button" class="icon-btn" id="ctx-close">×</button>
    </div>
    <div class="ctx-actions">
      <button type="button" class="btn-outline" id="ctx-walk">Yanına Yürü</button>
      <button type="button" class="btn-primary flex-1" id="ctx-wave">Meydanda Selam Ver</button>
    </div>
  `;
  card.classList.remove("hidden");
  $("ctx-close").addEventListener("click", () => card.classList.add("hidden"));
  $("ctx-walk").addEventListener("click", () => {
    state.mapRenderer.walkTo(player.posX + 1.5, player.posZ + 1.5);
    showToast(`${player.penName} yanına yürünülüyor.`);
  });
  $("ctx-wave").addEventListener("click", async () => {
    try {
      await sendModaSquareChat(state.profile.penName, `${player.penName}, Kadıköy–Moda'dan selamlar! 👋`, "CHAT");
      switchTab("chat");
    } catch (e) {
      showToast("Mesaj gönderilemedi: " + e.message);
    }
  });
}

// --- Real-Time Firestore Listeners ---
function startRealtimeSync() {
  clearSubscriptions();
  const uid = state.profile.userId;

  // 1. /presence/{uid} with where("onlineActive", "==", true)
  state.unsubs.push(
    observeOnlinePresence(
      (players) => {
        state.onlinePlayers = players;
        state.mapRenderer?.setRemotePlayers(players);
        renderHud();
      },
      (err) => showToast("Presence bağlantı hatası: " + err.message)
    )
  );

  // 2. /chat_messages/{msgId} with where("channelId", "==", "moda_square")
  state.unsubs.push(
    observeModaSquareChat(
      (msgs) => {
        state.chatMessages = msgs;
        renderChatMessages();
      },
      (err) => showToast("Sohbet bağlantı hatası: " + err.message)
    )
  );

  // 3. /showcase_books/{bookId} with where("listedActive", "==", true)
  state.unsubs.push(
    observeShowcaseBooks(
      (books) => {
        state.showcaseBooks = books;
        renderShowcaseBooks();
      },
      (err) => showToast("Vitrin bağlantı hatası: " + err.message)
    )
  );

  // 4. /users/{uid}/manuscripts/{msId}
  state.unsubs.push(
    observeMyManuscripts(
      uid,
      (items) => {
        state.manuscripts = items;
        if (!state.activeMsId && items.length > 0) {
          state.activeMsId = items[0].id;
          loadManuscriptIntoEditor(items[0]);
        }
        renderDraftChips();
        renderMyBooks();
      },
      (err) => showToast("Taslak okuma hatası: " + err.message)
    )
  );

  // Heartbeat every 25s
  state.presenceTimer = setInterval(() => syncMyPresenceNow(true), 25000);
}

async function syncMyPresenceNow(onlineActive = true) {
  if (!state.profile) return;
  state.lastPresenceSyncMs = Date.now();
  try {
    await upsertMyPresence({
      penName: state.profile.penName,
      onlineActive,
      posX: state.profile.posX,
      posZ: state.profile.posZ,
      facing: state.profile.facing,
      venueName: state.currentVenue?.title || "Moda",
      seatedTyping: state.seatedTyping,
      skinTone: state.avatar.skinTone,
      hairStyle: "WAVY",
      hairColor: "#2C1E1A",
      outfitStyle: "TRENCH",
      outfitColor: state.avatar.outfitColor,
      glassesOn: false,
      spouseName: state.profile.spouseName || ""
    });
  } catch (err) {
    console.warn("Presence sync error:", err);
  }
}

// --- Chat Rendering ---
function renderChatMessages() {
  const list = $("chat-list");
  if (state.chatMessages.length === 0) {
    list.innerHTML = `<div class="item-card"><p class="muted-text">Moda Meydanı henüz sessiz. İlk selamı sen gönder!</p></div>`;
    return;
  }
  list.innerHTML = state.chatMessages
    .map((m) => {
      const isMe = m.senderId === state.profile.userId;
      const isEvent = m.messageKind === "EVENT";
      const badge = formatPlatformBadge(m.senderPlatform);
      return `
        <div class="chat-bubble ${isEvent ? "event" : isMe ? "me" : ""}">
          <div class="chat-meta">
            <strong>${escapeHtml(m.senderName)}</strong>
            <span class="platform-chip ${badge.cls} mini">${badge.label}</span>
          </div>
          <div class="chat-text">${escapeHtml(m.text)}</div>
        </div>
      `;
    })
    .join("");
  list.scrollTop = list.scrollHeight;
}

// --- Writing Desk ---
function initWritingDeskUI() {
  const genreSelect = $("desk-genre-select");
  genreSelect.innerHTML = GENRES.map((g) => `<option value="${escapeHtml(g)}">${escapeHtml(g)}</option>`).join("");

  renderSwatches("desk-cover-swatches", COVER_COLORS, COVER_COLORS[0], (hex) => {
    state.selectedCoverHex = hex;
  });
  state.selectedCoverHex = COVER_COLORS[0];

  updateDeskVenueBonus();
  updateEditorMetrics();
}

function updateDeskVenueBonus() {
  const bonus = state.currentVenue?.qualityBonus || 10;
  $("desk-venue-bonus").textContent = `${state.currentVenue?.title || "Evim"} · +%${bonus} İlham Bonusu`;
  updateEditorMetrics();
}

function getBackgroundBonus() {
  const bg = LITERARY_BACKGROUNDS.find((b) => b.id === state.profile?.background);
  return bg ? bg.qualityBonus : 8;
}

function updateEditorMetrics() {
  const text = $("desk-text-input").value;
  const venueBonus = state.currentVenue?.qualityBonus || 10;
  const report = analyzeManuscriptText(text, venueBonus, getBackgroundBonus());

  $("metric-words").textContent = String(report.wordCount);
  $("metric-diversity").textContent = `%${report.lexicalDiversityPct}`;
  $("metric-dialogues").textContent = String(report.dialogueCount);
  $("metric-quality").textContent = `Kalite ${report.totalQuality}`;

  const goal = 250;
  const pct = Math.min(100, Math.round((report.wordCount / goal) * 100));
  $("goal-bar-fill").style.width = `${pct}%`;
  $("goal-bar-label").textContent = `${report.wordCount} / ${goal} kelime`;
  return report;
}

function loadManuscriptIntoEditor(ms) {
  state.activeMsId = ms.id;
  $("desk-title-input").value = ms.title || "";
  $("desk-genre-select").value = GENRES.includes(ms.genre) ? ms.genre : GENRES[0];
  $("desk-text-input").value = ms.chapterText || "";
  state.selectedCoverHex = ms.coverHex || COVER_COLORS[0];
  renderSwatches("desk-cover-swatches", COVER_COLORS, state.selectedCoverHex, (hex) => {
    state.selectedCoverHex = hex;
  });
  updateEditorMetrics();
}

function renderDraftChips() {
  const container = $("desk-draft-chips");
  if (state.manuscripts.length === 0) {
    container.innerHTML = `<span class="muted-text" style="padding:8px 0">Henüz kayıtlı dosya yok — aşağıdan yazıp kaydet.</span>`;
    return;
  }
  container.innerHTML = state.manuscripts
    .map(
      (ms) => `
        <button type="button" class="draft-chip ${ms.id === state.activeMsId ? "active" : ""}" data-id="${escapeHtml(ms.id)}">
          ${escapeHtml(ms.title)} (K:${ms.quality})
        </button>`
    )
    .join("");
  container.querySelectorAll(".draft-chip").forEach((btn) => {
    btn.addEventListener("click", () => {
      const ms = state.manuscripts.find((m) => m.id === btn.dataset.id);
      if (ms) {
        loadManuscriptIntoEditor(ms);
        renderDraftChips();
      }
    });
  });
}

async function handleSaveManuscript() {
  const title = $("desk-title-input").value.trim() || "Moda'da Bir Akşam";
  const genre = $("desk-genre-select").value || "Roman";
  const chapterText = $("desk-text-input").value;
  const report = updateEditorMetrics();
  const existing = state.manuscripts.find((m) => m.id === state.activeMsId);

  try {
    const msId = await saveManuscript({
      ...(existing || {}),
      id: existing?.id || `ms_${Date.now()}`,
      title,
      authorName: state.profile.penName,
      genre,
      synopsis: existing?.synopsis || chapterText.slice(0, 180),
      chapterText,
      wordCount: report.wordCount,
      quality: report.totalQuality,
      stage: existing?.stage || "DRAFT",
      publisherName: existing?.publisherName || "",
      copiesSold: existing?.copiesSold || 0,
      totalRevenue: existing?.totalRevenue || 0,
      coverHex: state.selectedCoverHex || COVER_COLORS[0]
    });
    state.activeMsId = msId;
    state.profile.reputation += 1;
    await saveUserProfile(state.profile);
    renderHud();
    showToast(`“${title}” kaydedildi (Kalite: ${report.totalQuality}).`);
  } catch (err) {
    showToast("Kayıt hatası: " + err.message);
  }
}

// --- Publishers, Showcase & My Books ---
function renderPublishersList() {
  $("publishers-list").innerHTML = TURKISH_PUBLISHERS.map(
    (h) => `
      <div class="item-card" style="border-left:4px solid ${h.accentHex}">
        <div class="ctx-head">
          <div>
            <strong class="serif-title" style="font-size:17px;color:#1B2A38">${escapeHtml(h.name)}</strong>
            <p class="item-meta-line">${escapeHtml(h.specialty)} · ${escapeHtml(h.districtLabel)}</p>
          </div>
          <span class="tag-pill">Min Kalite ${h.minQuality}</span>
        </div>
        <div class="item-tags">
          <span class="tag-pill">Editör: ${escapeHtml(h.editorName)}</span>
          <span class="tag-pill">Telif %${h.royaltyRate}</span>
          <span class="tag-pill">Avans ${h.advanceBase.toLocaleString("tr-TR")} ₺</span>
        </div>
        <button type="button" class="btn-navy" data-pub="${escapeHtml(h.name)}">
          5 Aşamalı Görüşme Başlat
        </button>
      </div>`
  ).join("");

  $("publishers-list").querySelectorAll("[data-pub]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const house = TURKISH_PUBLISHERS.find((h) => h.name === btn.dataset.pub);
      const venue = DISTRICT_VENUES.find((v) => v.publisherHouseName === btn.dataset.pub) || DISTRICT_VENUES[0];
      if (house) openPublisherMeeting(venue, house);
    });
  });
}

function renderShowcaseBooks() {
  const el = $("showcase-list");
  if (state.showcaseBooks.length === 0) {
    el.innerHTML = `<div class="item-card"><p class="muted-text">Vitrinde henüz kitap yok. İlk yayımlayan sen ol!</p></div>`;
    return;
  }
  el.innerHTML = state.showcaseBooks
    .map((b) => {
      const badge = formatPlatformBadge(b.authorPlatform);
      return `
        <div class="item-card">
          <div class="book-row">
            <div class="book-spine" style="background:${escapeHtml(b.coverHex)}"></div>
            <div style="flex:1;min-width:0">
              <div style="display:flex;align-items:center;gap:6px;flex-wrap:wrap">
                <strong class="serif-title" style="font-size:16px;color:#1B2A38">${escapeHtml(b.title)}</strong>
                <span class="platform-chip ${badge.cls} mini">${badge.label}</span>
              </div>
              <p class="item-meta-line">${escapeHtml(b.authorName)} · ${escapeHtml(b.publisherName || "Bağımsız")}</p>
              <div class="item-tags" style="margin-top:6px">
                <span class="tag-pill">${escapeHtml(b.genre)}</span>
                <span class="tag-pill">Kalite ${b.quality}</span>
                <span class="tag-pill">${b.copiesSold} satış</span>
                <span class="tag-pill">${b.unitPrice} ₺</span>
              </div>
            </div>
          </div>
        </div>`;
    })
    .join("");
}

function renderMyBooks() {
  const el = $("mybooks-list");
  if (state.manuscripts.length === 0) {
    el.innerHTML = `<div class="item-card"><p class="muted-text">Henüz dosyan yok. Yazı Masası'ndan yeni bir eser oluştur.</p></div>`;
    return;
  }
  el.innerHTML = state.manuscripts
    .map((ms) => {
      const stageLabel = PUBLISHING_STAGE_LABELS[ms.stage] || ms.stage;
      return `
        <div class="item-card">
          <div class="book-row">
            <div class="book-spine" style="background:${escapeHtml(ms.coverHex)}"></div>
            <div style="flex:1;min-width:0">
              <strong class="serif-title" style="font-size:16px;color:#1B2A38">${escapeHtml(ms.title)}</strong>
              <p class="item-meta-line">${escapeHtml(stageLabel)} · ${ms.wordCount} kelime · Kalite ${ms.quality}</p>
              ${ms.publisherName ? `<p class="item-meta-line">Yayınevi: ${escapeHtml(ms.publisherName)} · ${ms.copiesSold} satış · ${ms.totalRevenue} ₺</p>` : ""}
            </div>
          </div>
          <div class="ctx-actions">
            <button type="button" class="btn-outline" data-edit-ms="${escapeHtml(ms.id)}">Masada Aç</button>
            <button type="button" class="btn-primary flex-1" data-pub-ms="${escapeHtml(ms.id)}">
              ${ms.stage === "PUBLISHED" ? "Vitrini Güncelle" : "Vitrine Yayımla (WEB)"}
            </button>
          </div>
        </div>`;
    })
    .join("");

  el.querySelectorAll("[data-edit-ms]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const ms = state.manuscripts.find((m) => m.id === btn.dataset.editMs);
      if (ms) {
        loadManuscriptIntoEditor(ms);
        switchTab("desk");
      }
    });
  });

  el.querySelectorAll("[data-pub-ms]").forEach((btn) => {
    btn.addEventListener("click", async () => {
      const ms = state.manuscripts.find((m) => m.id === btn.dataset.pubMs);
      if (!ms) return;
      try {
        const updatedMs = {
          ...ms,
          stage: "PUBLISHED",
          publisherName: ms.publisherName || "Bağımsız Web Basım",
          isbn: ms.isbn || `978-625-${Math.floor(100000 + Math.random() * 899999)}`,
          copiesSold: ms.copiesSold || Math.max(40, ms.quality * 3),
          totalRevenue: ms.totalRevenue || Math.max(1200, ms.quality * 45)
        };
        await saveManuscript(updatedMs);
        await publishShowcaseBook(updatedMs, state.profile.penName);
        await sendModaSquareChat(
          state.profile.penName,
          `Yeni kitabım “${updatedMs.title}” vitrine çıktı! (Web)`,
          "EVENT"
        );
        showToast(`“${updatedMs.title}” vitrine yayımlandı!`);
      } catch (err) {
        showToast("Yayımlama hatası: " + err.message);
      }
    });
  });
}

// --- 5-Step Publisher Meeting Modal ---
function openPublisherMeeting(venue, house) {
  state.meeting = createPublisherMeeting(venue, house, state.manuscripts, state.activeMsId);
  $("meeting-modal").classList.remove("hidden");
  renderPublisherMeeting();
}

function renderPublisherMeeting() {
  const m = state.meeting;
  if (!m) return;

  $("mtg-house-name").textContent = m.house.name;
  $("mtg-house-sub").textContent = `${m.house.editorName} (${m.house.personality}) · ${m.house.districtLabel}`;

  const currentIdx = MEETING_STEPS.findIndex((s) => s.key === m.step);
  $("mtg-steps-strip").innerHTML = MEETING_STEPS.map((st, idx) => {
    const cls = m.decision !== "NEGOTIATING" || idx < currentIdx
      ? "done"
      : idx === currentIdx
      ? "current"
      : "";
    return `<span class="step-pill ${cls}">${st.order}. ${st.label}</span>`;
  }).join("");

  $("mtg-terms-strip").innerHTML = `
    <span class="term-pill">Güven %${m.trustScore}</span>
    <span class="term-pill">İkna %${m.persuasionScore}</span>
    <span class="term-pill">Telif %${m.offeredRoyalty}</span>
    <span class="term-pill">Avans ${m.offeredAdvance.toLocaleString("tr-TR")} ₺</span>
    <span class="term-pill">${m.offeredPrintRun} ad.</span>
    <span class="term-pill">${m.offeredContractYears} yıl</span>
    ${m.promoSupportGranted ? `<span class="term-pill" style="background:#DCE7E1;color:#4F6F61">Tanıtım ✓</span>` : ""}
  `;

  // Manuscript picker on Step 1
  const picker = $("mtg-ms-picker");
  if (m.step === "GREETING" && state.manuscripts.length > 0 && m.decision === "NEGOTIATING") {
    picker.classList.remove("hidden");
    picker.innerHTML = state.manuscripts
      .map(
        (ms) => `
          <button type="button" class="draft-chip ${ms.id === m.selectedManuscriptId ? "active" : ""}" data-mtg-ms="${escapeHtml(ms.id)}">
            ${escapeHtml(ms.title)} (K:${ms.quality})
          </button>`
      )
      .join("");
    picker.querySelectorAll("[data-mtg-ms]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const ms = state.manuscripts.find((x) => x.id === btn.dataset.mtgMs);
        if (ms) {
          state.meeting = selectMeetingManuscript(state.meeting, ms);
          renderPublisherMeeting();
        }
      });
    });
  } else {
    picker.classList.add("hidden");
  }

  // Transcript
  const transcriptEl = $("mtg-transcript");
  transcriptEl.innerHTML = m.transcript
    .map(
      (line) => `
        <div class="dlg-bubble ${line.isEditor ? "editor" : "writer"}">
          <div class="dlg-speaker">
            <span>${escapeHtml(line.speaker)}</span>
            ${line.toneTag ? `<span>${escapeHtml(line.toneTag)}</span>` : ""}
          </div>
          <div>${escapeHtml(line.text)}</div>
        </div>`
    )
    .join("");
  transcriptEl.scrollTop = transcriptEl.scrollHeight;

  // Contract years selector on Step 4
  const yearsEl = $("mtg-contract-years");
  if (m.step === "NEGOTIATION" && m.decision === "NEGOTIATING") {
    yearsEl.classList.remove("hidden");
    yearsEl.innerHTML = `<span>Süre (${m.roundsLeft} hak):</span>` + [2, 3, 5]
      .map(
        (y) =>
          `<button type="button" class="draft-chip ${m.offeredContractYears === y ? "active" : ""}" data-yrs="${y}">${y} Yıl</button>`
      )
      .join("");
    yearsEl.querySelectorAll("[data-yrs]").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.meeting.offeredContractYears = Number(btn.dataset.yrs);
        renderPublisherMeeting();
      });
    });
  } else {
    yearsEl.classList.add("hidden");
  }

  // Choices
  const choicesEl = $("mtg-choices");
  if (m.decision === "NEGOTIATING" && m.currentChoices.length > 0) {
    choicesEl.innerHTML = m.currentChoices
      .map(
        (c) => `
          <button type="button" class="choice-card" data-choice="${escapeHtml(c.id)}">
            <strong>${escapeHtml(c.label)}</strong>
            <span>${escapeHtml(c.subtitle)}</span>
          </button>`
      )
      .join("");
    choicesEl.querySelectorAll("[data-choice]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const choice = m.currentChoices.find((c) => c.id === btn.dataset.choice);
        if (choice) {
          state.meeting = applyMeetingChoice(state.meeting, choice, state.profile.penName);
          renderPublisherMeeting();
        }
      });
    });
  } else {
    choicesEl.innerHTML = "";
  }

  // Finalize button
  const finBtn = $("mtg-finalize-btn");
  if (m.step === "DECISION" || m.step === "NEGOTIATION" || m.decision !== "NEGOTIATING") {
    finBtn.classList.remove("hidden");
    if (m.decision === "NEGOTIATING") {
      finBtn.textContent = "Kararı Gör & Sözleşmeyi Değerlendir";
    } else if (m.decision === "ACCEPTED") {
      finBtn.textContent = "Sözleşmeyi İmzala & Vitrine Yayımla";
    } else {
      finBtn.textContent = "Görüşmeyi Tamamla";
    }
  } else {
    finBtn.classList.add("hidden");
  }
}

async function handleFinalizeMeeting() {
  const m = state.meeting;
  if (!m) return;
  const ms = state.manuscripts.find((x) => x.id === m.selectedManuscriptId) || null;

  if (m.decision === "NEGOTIATING") {
    state.meeting = finalizeMeetingDecision(m, ms);
    renderPublisherMeeting();
    return;
  }

  if (m.decision === "ACCEPTED" && ms) {
    try {
      const updatedMs = {
        ...ms,
        stage: "PUBLISHED",
        publisherName: m.house.name,
        royaltyRate: m.offeredRoyalty,
        advanceAmount: m.offeredAdvance,
        printRun: m.offeredPrintRun,
        contractYears: m.offeredContractYears,
        isbn: ms.isbn || `978-625-${Math.floor(100000 + Math.random() * 899999)}`,
        copiesSold: ms.copiesSold + Math.round(m.offeredPrintRun * 0.25),
        totalRevenue: ms.totalRevenue + m.offeredAdvance
      };
      await saveManuscript(updatedMs);
      await publishShowcaseBook(updatedMs, state.profile.penName);

      state.profile.money += m.offeredAdvance;
      state.profile.reputation += 14;
      state.profile.readers += Math.round(m.offeredPrintRun * 0.4);
      await saveUserProfile(state.profile);

      await sendModaSquareChat(
        state.profile.penName,
        `${m.house.name} ile “${updatedMs.title}” için sözleşme imzaladım! 📚`,
        "EVENT"
      );

      renderHud();
      renderProfileTab();
      showToast(`Tebrikler! +${m.offeredAdvance.toLocaleString("tr-TR")} ₺ avans kazandın!`);
    } catch (err) {
      showToast("Sözleşme kaydedilemedi: " + err.message);
    }
  } else if (m.decision === "REVISION") {
    showToast("Revizyon notu alındı. Yazı Masası'nda metni geliştir!");
  }

  $("meeting-modal").classList.add("hidden");
  state.meeting = null;
}

// --- Profile Tab ---
function renderProfileTab() {
  const p = state.profile;
  if (!p) return;
  const bg = LITERARY_BACKGROUNDS.find((b) => b.id === p.background);
  $("profile-avatar-circle").style.background = state.avatar.outfitColor;
  $("profile-penname").textContent = p.penName;
  $("profile-meta").textContent = `${bg?.label || p.background} · Platform: WEB`;
  $("prof-money").textContent = `${p.money.toLocaleString("tr-TR")} ₺`;
  $("prof-rep").textContent = String(p.reputation);
  $("prof-readers").textContent = String(p.readers);
  $("prof-tier").textContent = String(p.homeTier);
  $("prof-edit-fullname").value = p.fullName;
  $("prof-edit-penname").value = p.penName;

  if (p.spouseName) {
    $("prof-spouse").textContent = `Eşin: ${p.spouseName} ♥`;
    $("prof-spouse").classList.remove("hidden");
  } else {
    $("prof-spouse").classList.add("hidden");
  }

  renderSwatches("prof-edit-outfits", OUTFIT_COLORS, state.avatar.outfitColor, (hex) => {
    state.avatar.outfitColor = hex;
  });
}

// --- Navigation Helpers ---
function switchTab(tabName) {
  document.querySelectorAll(".tab-panel").forEach((el) =>
    el.classList.toggle("active", el.id === `tab-${tabName}`)
  );
  document.querySelectorAll(".nav-item").forEach((btn) =>
    btn.classList.toggle("active", btn.dataset.tab === tabName)
  );
  if (tabName === "map") {
    state.mapRenderer?.resize();
  }
  if (tabName === "profile") {
    renderProfileTab();
  }
}

// --- Event Wiring ---
function bindUIEvents() {
  $("google-signin-btn").addEventListener("click", async () => {
    $("auth-error").classList.add("hidden");
    try {
      await signInWithGoogle();
    } catch (err) {
      $("auth-error").textContent = "Giriş başarısız: " + (err.message || err);
      $("auth-error").classList.remove("hidden");
    }
  });

  $("onb-submit-btn").addEventListener("click", async () => {
    const fullName = $("onb-fullname").value.trim() || state.user?.displayName || "Yazar";
    const penName = $("onb-penname").value.trim() || fullName;
    const bg = LITERARY_BACKGROUNDS.find((b) => b.id === state.onbBackground) || LITERARY_BACKGROUNDS[0];

    const newProfile = {
      userId: state.user.uid,
      fullName,
      penName,
      money: bg.startMoney,
      reputation: bg.startReputation,
      readers: 25,
      background: bg.id,
      spouseName: "",
      homeTier: 1,
      posX: 0.0,
      posZ: 2.8,
      facing: 0.0,
      platform: "WEB"
    };
    try {
      await saveUserProfile(newProfile);
      localStorage.setItem(`ink_outfit_${state.user.uid}`, state.onbOutfit);
      localStorage.setItem(`ink_skin_${state.user.uid}`, state.onbSkin);
      await enterMainShell(newProfile);
      await sendModaSquareChat(penName, "Kadıköy–Moda'ya yeni katıldım! (Web)", "EVENT").catch(() => {});
    } catch (err) {
      showToast("Profil oluşturulamadı: " + err.message);
    }
  });

  // Bottom navigation
  document.querySelectorAll(".nav-item").forEach((btn) => {
    btn.addEventListener("click", () => switchTab(btn.dataset.tab));
  });

  // Subtabs inside Publish
  document.querySelectorAll(".subtab").forEach((btn) => {
    btn.addEventListener("click", () => {
      document.querySelectorAll(".subtab").forEach((b) => b.classList.toggle("active", b === btn));
      ["houses", "showcase", "mybooks"].forEach((key) => {
        $(`subtab-${key}`).classList.toggle("hidden", btn.dataset.subtab !== key);
      });
    });
  });

  // Map Controls
  $("map-zoom-in").addEventListener("click", () => state.mapRenderer?.setZoom(state.mapRenderer.zoom * 1.25));
  $("map-zoom-out").addEventListener("click", () => state.mapRenderer?.setZoom(state.mapRenderer.zoom * 0.8));
  $("map-recenter").addEventListener("click", () => state.mapRenderer?.recenter());

  // Chat
  $("quick-chat-phrases").innerHTML = QUICK_CHAT_PHRASES.map(
    (p) => `<button type="button" class="quick-chip">${escapeHtml(p)}</button>`
  ).join("");
  $("quick-chat-phrases").querySelectorAll(".quick-chip").forEach((btn) => {
    btn.addEventListener("click", async () => {
      try {
        await sendModaSquareChat(state.profile.penName, btn.textContent, "CHAT");
      } catch (err) {
        showToast("Mesaj gönderilemedi: " + err.message);
      }
    });
  });

  $("chat-form").addEventListener("submit", async (e) => {
    e.preventDefault();
    const input = $("chat-input");
    const text = input.value.trim();
    if (!text) return;
    input.value = "";
    try {
      await sendModaSquareChat(state.profile.penName, text, "CHAT");
    } catch (err) {
      showToast("Mesaj gönderilemedi: " + err.message);
    }
  });

  // Writing Desk
  $("desk-text-input").addEventListener("input", () => {
    updateEditorMetrics();
    if (!state.seatedTyping) {
      state.seatedTyping = true;
      state.mapRenderer?.setLocalPlayer({ seatedTyping: true });
      syncMyPresenceNow(true);
    }
    clearTimeout(state.typingTimer);
    state.typingTimer = setTimeout(() => {
      state.seatedTyping = false;
      state.mapRenderer?.setLocalPlayer({ seatedTyping: false });
      syncMyPresenceNow(true);
    }, 3500);
  });

  document.querySelectorAll(".typo-btn[data-insert]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const ta = $("desk-text-input");
      const val = btn.dataset.insert;
      const start = ta.selectionStart ?? ta.value.length;
      const end = ta.selectionEnd ?? ta.value.length;
      ta.value = ta.value.slice(0, start) + val + ta.value.slice(end);
      ta.focus();
      updateEditorMetrics();
    });
  });

  $("desk-prompt-toggle").addEventListener("click", () => {
    const box = $("desk-prompt-box");
    box.classList.toggle("hidden");
    $("desk-prompt-text").textContent = LITERARY_PROMPTS[state.promptIndex];
  });
  $("desk-prompt-next").addEventListener("click", () => {
    state.promptIndex = (state.promptIndex + 1) % LITERARY_PROMPTS.length;
    $("desk-prompt-text").textContent = LITERARY_PROMPTS[state.promptIndex];
  });
  $("desk-prompt-insert").addEventListener("click", () => {
    const ta = $("desk-text-input");
    ta.value = (ta.value ? ta.value + "\n\n" : "") + LITERARY_PROMPTS[state.promptIndex];
    updateEditorMetrics();
  });

  $("desk-new-draft-btn").addEventListener("click", () => {
    state.activeMsId = null;
    $("desk-title-input").value = "";
    $("desk-text-input").value = "";
    updateEditorMetrics();
    renderDraftChips();
    showToast("Yeni taslak açıldı.");
  });

  $("desk-save-btn").addEventListener("click", handleSaveManuscript);
  $("desk-publish-btn").addEventListener("click", async () => {
    await handleSaveManuscript();
    switchTab("publish");
  });

  // Publisher Meeting
  $("mtg-close-btn").addEventListener("click", () => {
    $("meeting-modal").classList.add("hidden");
    state.meeting = null;
  });
  $("mtg-finalize-btn").addEventListener("click", handleFinalizeMeeting);

  // Profile Save & Sign Out
  $("prof-save-btn").addEventListener("click", async () => {
    const fullName = $("prof-edit-fullname").value.trim() || state.profile.fullName;
    const penName = $("prof-edit-penname").value.trim() || state.profile.penName;
    state.profile.fullName = fullName;
    state.profile.penName = penName;
    try {
      await saveUserProfile(state.profile);
      localStorage.setItem(`ink_outfit_${state.profile.userId}`, state.avatar.outfitColor);
      state.mapRenderer?.setLocalPlayer({ penName, outfitColor: state.avatar.outfitColor });
      await syncMyPresenceNow(true);
      renderHud();
      renderProfileTab();
      showToast("Profilin güncellendi.");
    } catch (err) {
      showToast("Güncelleme hatası: " + err.message);
    }
  });

  $("signout-btn").addEventListener("click", async () => {
    const uid = state.profile?.userId;
    clearSubscriptions();
    state.mapRenderer?.destroy();
    state.mapRenderer = null;
    await signOutUser(uid);
  });

  // Mark presence offline when iPhone Safari closes/hides the PWA
  window.addEventListener("pagehide", () => {
    if (state.profile?.userId) setPresenceOffline(state.profile.userId).catch(() => {});
  });
}

// --- Bootstrap ---
async function bootstrap() {
  registerServiceWorker();
  setupIosInstallTip();
  bindUIEvents();
  initOnboardingSelectors();

  try {
    await handleRedirectSignIn();
  } catch (err) {
    console.warn("Redirect handling error:", err);
  }

  subscribeAuthState(async (user) => {
    state.user = user;
    if (!user) {
      clearSubscriptions();
      state.profile = null;
      showScreen("auth-screen");
      return;
    }

    showScreen("loading-screen");
    try {
      const profile = await fetchUserProfile(user.uid);
      if (!profile) {
        $("onb-fullname").value = user.displayName || "";
        $("onb-penname").value = (user.displayName || "Yazar").split(" ")[0];
        showScreen("onboarding-screen");
      } else {
        await enterMainShell(profile);
      }
    } catch (err) {
      console.error("Profile fetch error:", err);
      $("auth-error").textContent = "Veritabanına bağlanılamadı: " + err.message;
      $("auth-error").classList.remove("hidden");
      showScreen("auth-screen");
    }
  });
}

bootstrap();
