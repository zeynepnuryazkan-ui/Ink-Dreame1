import { initializeApp } from "https://www.gstatic.com/firebasejs/11.0.2/firebase-app.js";
import {
  getAuth,
  GoogleAuthProvider,
  onAuthStateChanged,
  signInWithPopup,
  signInWithRedirect,
  getRedirectResult,
  signOut
} from "https://www.gstatic.com/firebasejs/11.0.2/firebase-auth.js";
import {
  getFirestore,
  collection,
  doc,
  getDoc,
  setDoc,
  updateDoc,
  onSnapshot,
  query,
  where,
  serverTimestamp
} from "https://www.gstatic.com/firebasejs/11.0.2/firebase-firestore.js";
import {
  FIREBASE_CONFIG,
  FIRESTORE_DATABASE_ID,
  PLATFORM_WEB,
  CHAT_CHANNEL_ID
} from "./config.js";

const app = initializeApp(FIREBASE_CONFIG);
export const auth = getAuth(app);
// Named database matching Android R.string.firestore_database_id
export const db = getFirestore(app, FIRESTORE_DATABASE_ID);

const googleProvider = new GoogleAuthProvider();
googleProvider.setCustomParameters({ prompt: "select_account" });

function sanitizeDocId(raw) {
  const cleaned = String(raw || "")
    .replace(/[^a-zA-Z0-9_\-]/g, "_")
    .slice(0, 120);
  return cleaned || `doc_${Date.now()}`;
}

function clampInt(val, min, max) {
  const n = Math.round(Number(val) || 0);
  return Math.max(min, Math.min(max, n));
}

function clampNum(val, min, max) {
  const n = Number(val);
  if (!Number.isFinite(n)) return 0;
  return Math.max(min, Math.min(max, n));
}

function tsToMs(ts) {
  if (!ts) return Date.now();
  if (typeof ts.toMillis === "function") return ts.toMillis();
  if (typeof ts.seconds === "number") return ts.seconds * 1000;
  return Date.now();
}

export function isStandaloneIOS() {
  return (
    window.navigator.standalone === true &&
    /iPad|iPhone|iPod/.test(navigator.userAgent)
  );
}

export async function handleRedirectSignIn() {
  try {
    await getRedirectResult(auth);
  } catch (err) {
    console.warn("Redirect sign-in error:", err);
    throw err;
  }
}

export async function signInWithGoogle() {
  // iOS Safari standalone PWA frequently blocks popups; try popup first, fallback to redirect
  try {
    if (isStandaloneIOS()) {
      await signInWithRedirect(auth, googleProvider);
      return null;
    }
    const result = await signInWithPopup(auth, googleProvider);
    return result.user;
  } catch (err) {
    const code = err?.code || "";
    if (
      code === "auth/popup-blocked" ||
      code === "auth/operation-not-supported-in-this-environment"
    ) {
      await signInWithRedirect(auth, googleProvider);
      return null;
    }
    throw err;
  }
}

export async function signOutUser(uid) {
  if (uid) {
    try {
      await setPresenceOffline(uid);
    } catch {
      // ignore offline cleanup failure during sign-out
    }
  }
  await signOut(auth);
}

export function subscribeAuthState(callback) {
  return onAuthStateChanged(auth, callback);
}

function requireUid() {
  const uid = auth.currentUser?.uid;
  if (!uid) throw new Error("Google hesabı ile giriş yapmanız gerekiyor.");
  return uid;
}

// --- /users/{uid} ---
export async function fetchUserProfile(uid) {
  const ref = doc(db, "users", sanitizeDocId(uid));
  const snap = await getDoc(ref);
  if (!snap.exists()) return null;
  const d = snap.data();
  return {
    userId: d.userId || uid,
    fullName: d.fullName || "",
    penName: d.penName || "",
    money: clampInt(d.money, 0, 100000000),
    reputation: clampInt(d.reputation, 0, 1000000),
    readers: clampInt(d.readers, 0, 100000000),
    background: d.background || "ROMANCI",
    spouseName: d.spouseName || "",
    homeTier: clampInt(d.homeTier || 1, 1, 3),
    posX: clampNum(d.posX, -200, 200),
    posZ: clampNum(d.posZ, -200, 200),
    facing: clampNum(d.facing, -200, 200),
    platform: d.platform || PLATFORM_WEB,
    createdAtMs: tsToMs(d.createdAt),
    updatedAtMs: tsToMs(d.updatedAt)
  };
}

export async function saveUserProfile(profile) {
  const uid = requireUid();
  const ref = doc(db, "users", uid);
  const snap = await getDoc(ref);

  const mutableFields = {
    fullName: String(profile.fullName || "Yazar").trim().slice(0, 60) || "Yazar",
    penName: String(profile.penName || "Yazar").trim().slice(0, 60) || "Yazar",
    money: clampInt(profile.money, 0, 100000000),
    reputation: clampInt(profile.reputation, 0, 1000000),
    readers: clampInt(profile.readers, 0, 100000000),
    background: String(profile.background || "ROMANCI").slice(0, 40),
    spouseName: String(profile.spouseName || "").slice(0, 60),
    homeTier: clampInt(profile.homeTier || 1, 1, 3),
    posX: clampNum(profile.posX, -200, 200),
    posZ: clampNum(profile.posZ, -200, 200),
    facing: clampNum(profile.facing, -200, 200),
    platform: PLATFORM_WEB,
    updatedAt: serverTimestamp()
  };

  if (snap.exists()) {
    await updateDoc(ref, mutableFields);
  } else {
    await setDoc(ref, {
      userId: uid,
      ...mutableFields,
      createdAt: serverTimestamp()
    });
  }
}

// --- /users/{uid}/manuscripts/{msId} ---
export function observeMyManuscripts(uid, onData, onError) {
  const colRef = collection(db, "users", uid, "manuscripts");
  return onSnapshot(
    colRef,
    (snapshot) => {
      const items = snapshot.docs.map((docSnap) => {
        const d = docSnap.data({ serverTimestamps: "estimate" });
        return {
          id: docSnap.id,
          userId: d.userId || uid,
          title: d.title || "Adsız Taslak",
          authorName: d.authorName || "",
          genre: d.genre || "Roman",
          synopsis: d.synopsis || "",
          chapterText: d.chapterText || "",
          wordCount: clampInt(d.wordCount, 0, 500000),
          quality: clampInt(d.quality, 0, 100),
          publisherMode: d.publisherMode || "TRADITIONAL",
          publisherName: d.publisherName || "",
          royaltyRate: clampInt(d.royaltyRate, 0, 100),
          advanceAmount: clampInt(d.advanceAmount, 0, 100000000),
          printRun: clampInt(d.printRun, 0, 500000),
          unitPrice: clampInt(d.unitPrice || 210, 0, 10000),
          isbn: d.isbn || "",
          stage: d.stage || "DRAFT",
          stageProgress: clampInt(d.stageProgress, 0, 100),
          copiesSold: clampInt(d.copiesSold, 0, 100000000),
          totalRevenue: clampInt(d.totalRevenue, 0, 100000000),
          contractYears: clampInt(d.contractYears || 3, 1, 10),
          edition: clampInt(d.edition || 1, 1, 1000),
          coverHex: String(d.coverHex || "#A84A35").slice(0, 12),
          createdAtMs: tsToMs(d.createdAt),
          updatedAtMs: tsToMs(d.updatedAt)
        };
      });
      items.sort((a, b) => b.updatedAtMs - a.updatedAtMs);
      onData(items);
    },
    (err) => {
      console.error("Manuscripts listener error:", err);
      onError?.(err);
    }
  );
}

export async function saveManuscript(ms) {
  const uid = requireUid();
  const msId = sanitizeDocId(ms.id || `ms_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`);
  const ref = doc(db, "users", uid, "manuscripts", msId);
  const snap = await getDoc(ref);

  const mutableFields = {
    title: String(ms.title || "Adsız Taslak").trim().slice(0, 120) || "Adsız Taslak",
    authorName: String(ms.authorName || "").trim().slice(0, 60),
    genre: String(ms.genre || "Roman").slice(0, 40),
    synopsis: String(ms.synopsis || "").slice(0, 600),
    chapterText: String(ms.chapterText || "").slice(0, 25000),
    wordCount: clampInt(ms.wordCount, 0, 500000),
    quality: clampInt(ms.quality, 0, 100),
    publisherMode: String(ms.publisherMode || "TRADITIONAL").slice(0, 40),
    publisherName: String(ms.publisherName || "").slice(0, 80),
    royaltyRate: clampInt(ms.royaltyRate, 0, 100),
    advanceAmount: clampInt(ms.advanceAmount, 0, 100000000),
    printRun: clampInt(ms.printRun, 0, 500000),
    unitPrice: clampInt(ms.unitPrice || 210, 0, 10000),
    isbn: String(ms.isbn || "").slice(0, 40),
    stage: String(ms.stage || "DRAFT").slice(0, 40) || "DRAFT",
    stageProgress: clampInt(ms.stageProgress, 0, 100),
    copiesSold: clampInt(ms.copiesSold, 0, 100000000),
    totalRevenue: clampInt(ms.totalRevenue, 0, 100000000),
    contractYears: clampInt(ms.contractYears || 3, 1, 10),
    edition: clampInt(ms.edition || 1, 1, 1000),
    coverHex: String(ms.coverHex || "#A84A35").slice(0, 12),
    updatedAt: serverTimestamp()
  };

  if (snap.exists()) {
    await updateDoc(ref, mutableFields);
  } else {
    await setDoc(ref, {
      userId: uid,
      ...mutableFields,
      createdAt: serverTimestamp()
    });
  }
  return msId;
}

// --- /presence/{uid} ---
export function observeOnlinePresence(onData, onError) {
  const q = query(collection(db, "presence"), where("onlineActive", "==", true));
  return onSnapshot(
    q,
    (snapshot) => {
      const players = snapshot.docs.map((docSnap) => {
        const d = docSnap.data({ serverTimestamps: "estimate" });
        return {
          id: docSnap.id,
          userId: d.userId || docSnap.id,
          penName: d.penName || "Yazar",
          onlineActive: Boolean(d.onlineActive),
          posX: clampNum(d.posX, -200, 200),
          posZ: clampNum(d.posZ, -200, 200),
          facing: clampNum(d.facing, -200, 200),
          venueName: d.venueName || "Kadıköy–Moda",
          seatedTyping: Boolean(d.seatedTyping),
          skinTone: d.skinTone || "#E8BFA0",
          hairStyle: d.hairStyle || "WAVY",
          hairColor: d.hairColor || "#2C1E1A",
          outfitStyle: d.outfitStyle || "TRENCH",
          outfitColor: d.outfitColor || "#2F6E7E",
          glassesOn: Boolean(d.glassesOn),
          spouseName: d.spouseName || "",
          platform: d.platform || "ANDROID",
          updatedAtMs: tsToMs(d.updatedAt)
        };
      });
      onData(players);
    },
    (err) => {
      console.error("Presence listener error:", err);
      onError?.(err);
    }
  );
}

export async function upsertMyPresence(p) {
  const uid = requireUid();
  const ref = doc(db, "presence", uid);
  const snap = await getDoc(ref);

  const mutableFields = {
    penName: String(p.penName || "Yazar").trim().slice(0, 60) || "Yazar",
    onlineActive: Boolean(p.onlineActive ?? true),
    posX: clampNum(p.posX, -200, 200),
    posZ: clampNum(p.posZ, -200, 200),
    facing: clampNum(p.facing, -200, 200),
    venueName: String(p.venueName || "Kadıköy–Moda").slice(0, 60),
    seatedTyping: Boolean(p.seatedTyping),
    skinTone: String(p.skinTone || "#E8BFA0").slice(0, 12),
    hairStyle: String(p.hairStyle || "WAVY").slice(0, 30),
    hairColor: String(p.hairColor || "#2C1E1A").slice(0, 12),
    outfitStyle: String(p.outfitStyle || "TRENCH").slice(0, 30),
    outfitColor: String(p.outfitColor || "#2F6E7E").slice(0, 12),
    glassesOn: Boolean(p.glassesOn),
    spouseName: String(p.spouseName || "").slice(0, 60),
    platform: PLATFORM_WEB,
    updatedAt: serverTimestamp()
  };

  if (snap.exists()) {
    await updateDoc(ref, mutableFields);
  } else {
    await setDoc(ref, {
      userId: uid,
      ...mutableFields
    });
  }
}

export async function setPresenceOffline(uid) {
  const targetUid = uid || auth.currentUser?.uid;
  if (!targetUid) return;
  const ref = doc(db, "presence", targetUid);
  const snap = await getDoc(ref);
  if (snap.exists()) {
    await updateDoc(ref, {
      onlineActive: false,
      seatedTyping: false,
      platform: PLATFORM_WEB,
      updatedAt: serverTimestamp()
    });
  }
}

// --- /chat_messages/{msgId} ---
export function observeModaSquareChat(onData, onError) {
  const q = query(
    collection(db, "chat_messages"),
    where("channelId", "==", CHAT_CHANNEL_ID)
  );
  return onSnapshot(
    q,
    (snapshot) => {
      const msgs = snapshot.docs.map((docSnap) => {
        const d = docSnap.data({ serverTimestamps: "estimate" });
        return {
          id: docSnap.id,
          channelId: d.channelId || CHAT_CHANNEL_ID,
          senderId: d.senderId || "",
          senderName: d.senderName || "Yazar",
          text: d.text || "",
          messageKind: d.messageKind || "CHAT",
          senderPlatform: d.senderPlatform || "ANDROID",
          createdAtMs: tsToMs(d.createdAt)
        };
      });
      msgs.sort((a, b) => a.createdAtMs - b.createdAtMs);
      onData(msgs.slice(-80));
    },
    (err) => {
      console.error("Chat listener error:", err);
      onError?.(err);
    }
  );
}

export async function sendModaSquareChat(senderName, text, messageKind = "CHAT") {
  const uid = requireUid();
  const cleanText = String(text || "").trim().slice(0, 280);
  if (!cleanText) throw new Error("Mesaj boş olamaz.");
  const msgId = sanitizeDocId(`msg_${Date.now()}_${Math.random().toString(36).slice(2, 10)}`);
  const ref = doc(db, "chat_messages", msgId);
  await setDoc(ref, {
    channelId: CHAT_CHANNEL_ID,
    senderId: uid,
    senderName: String(senderName || "Yazar").trim().slice(0, 60) || "Yazar",
    text: cleanText,
    messageKind: messageKind === "EVENT" ? "EVENT" : "CHAT",
    senderPlatform: PLATFORM_WEB,
    createdAt: serverTimestamp()
  });
  return msgId;
}

// --- /showcase_books/{bookId} ---
export function observeShowcaseBooks(onData, onError) {
  const q = query(
    collection(db, "showcase_books"),
    where("listedActive", "==", true)
  );
  return onSnapshot(
    q,
    (snapshot) => {
      const books = snapshot.docs.map((docSnap) => {
        const d = docSnap.data({ serverTimestamps: "estimate" });
        return {
          id: docSnap.id,
          userId: d.userId || "",
          title: d.title || "Yeni Kitap",
          authorName: d.authorName || "Yazar",
          publisherName: d.publisherName || "Bağımsız Basım",
          genre: d.genre || "Roman",
          synopsis: d.synopsis || "",
          isbn: d.isbn || "",
          quality: clampInt(d.quality, 0, 100),
          unitPrice: clampInt(d.unitPrice || 210, 0, 10000),
          copiesSold: clampInt(d.copiesSold, 0, 100000000),
          listedActive: Boolean(d.listedActive),
          coverHex: String(d.coverHex || "#A84A35").slice(0, 12),
          authorPlatform: d.authorPlatform || "ANDROID",
          createdAtMs: tsToMs(d.createdAt),
          updatedAtMs: tsToMs(d.updatedAt)
        };
      });
      books.sort((a, b) => b.copiesSold - a.copiesSold || b.updatedAtMs - a.updatedAtMs);
      onData(books);
    },
    (err) => {
      console.error("Showcase listener error:", err);
      onError?.(err);
    }
  );
}

export async function publishShowcaseBook(ms, authorName) {
  const uid = requireUid();
  const bookId = sanitizeDocId(`bk_${ms.id || Date.now()}`);
  const ref = doc(db, "showcase_books", bookId);
  const snap = await getDoc(ref);

  const mutableFields = {
    title: String(ms.title || "Yeni Kitap").trim().slice(0, 120) || "Yeni Kitap",
    authorName: String(authorName || ms.authorName || "Yazar").trim().slice(0, 60) || "Yazar",
    publisherName: String(ms.publisherName || "Bağımsız Basım").trim().slice(0, 80) || "Bağımsız Basım",
    genre: String(ms.genre || "Roman").slice(0, 40),
    synopsis: String(ms.synopsis || "").slice(0, 600),
    isbn: String(ms.isbn || "").slice(0, 40),
    quality: clampInt(ms.quality, 0, 100),
    unitPrice: clampInt(ms.unitPrice || 210, 0, 10000),
    copiesSold: clampInt(ms.copiesSold, 0, 100000000),
    listedActive: true,
    coverHex: String(ms.coverHex || "#A84A35").slice(0, 12),
    authorPlatform: PLATFORM_WEB,
    updatedAt: serverTimestamp()
  };

  if (snap.exists()) {
    await updateDoc(ref, mutableFields);
  } else {
    await setDoc(ref, {
      userId: uid,
      ...mutableFields,
      createdAt: serverTimestamp()
    });
  }
  return bookId;
}
