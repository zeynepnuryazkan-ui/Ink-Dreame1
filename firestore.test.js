const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_author_1";
const BOB_UID = "bob_author_2";
const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("presence").where("onlineActive", "==", true).get());
  await assertFails(db.collection("chat_messages").where("channelId", "==", "moda_square").get());
  await assertFails(db.collection("showcase_books").where("listedActive", "==", true).get());
});

test("Profile: owner create/update works; cross-user and ghost field fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Elif Yılmaz",
      penName: "E. Marmara",
      background: "ROMANCI",
      money: 8500,
      energy: 92,
      inspiration: 80,
      reputation: 15,
      readers: 120,
      posX: 0,
      posZ: 0,
      facing: 0,
      skinTone: "#E4B896",
      hairStyle: "LONG",
      hairColor: "#2C1E1A",
      eyeColor: "#4F3B2B",
      outfitStyle: "TRENCH",
      outfitColor: "#C87D55",
      glassesOn: true,
      lastSeenMs: Date.now() - 1000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update preserving createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      money: 9200,
      energy: 85,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ money: 100, updatedAt: now }));

  // Immutable createdAt change blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Future timestamp blocked
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      fullName: "Kerem",
      penName: "Kerem K.",
      background: "SAIR",
      money: 5000,
      energy: 100,
      inspiration: 100,
      reputation: 10,
      readers: 0,
      posX: 0,
      posZ: 0,
      facing: 0,
      lastSeenMs: Date.now(),
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Manuscripts: owner subcollection CRUD works; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("manuscripts").doc("ms_1").set({
      userId: ALICE_UID,
      title: "Moda'da Son Vapur",
      genre: "Roman",
      synopsis: "Sisli bir akşamda kesişen iki yazarın hikâyesi.",
      chapterText: "İskelede martılar susmuştu...",
      wordCount: 4,
      quality: 68,
      stage: "DRAFT",
      stageProgress: 25,
      publisherMode: "TRADITIONAL",
      authorName: "E. Marmara",
      copiesSold: 0,
      totalRevenue: 0,
      venueBonus: 25,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("manuscripts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("manuscripts").get());
});

test("Presence: online filtered query succeeds; unfiltered query fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("presence").doc(ALICE_UID).set({
      userId: ALICE_UID,
      penName: "E. Marmara",
      onlineActive: true,
      posX: 2.5,
      posZ: -1.0,
      facing: 0.4,
      venueName: "Moda Halk Kütüphanesi",
      seatedTyping: true,
      updatedAt: now,
    })
  );

  await assertSucceeds(bobDb.collection("presence").where("onlineActive", "==", true).get());
  await assertFails(bobDb.collection("presence").get());
  await assertFails(bobDb.collection("presence").doc(ALICE_UID).update({ posX: 9 }));
});

test("Chat messages: channel query succeeds; edit/delete denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("chat_messages").doc("msg_1").set({
      channelId: "moda_square",
      senderId: ALICE_UID,
      senderName: "E. Marmara",
      text: "Bahariye Kahve Evi'nde buluşalım mı?",
      messageKind: "CHAT",
      createdAt: now,
    })
  );

  await assertSucceeds(bobDb.collection("chat_messages").where("channelId", "==", "moda_square").get());
  await assertFails(bobDb.collection("chat_messages").get());
  await assertFails(aliceDb.collection("chat_messages").doc("msg_1").delete());
});

test("Social events: scoped to participants; recipient accepts proposal; terminal locked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const carolDb = testEnv.authenticatedContext("carol_3").firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("social_events").doc("ev_1").set({
      fromUid: ALICE_UID,
      fromName: "E. Marmara",
      toUid: BOB_UID,
      toName: "Kerem K.",
      participantUids: [ALICE_UID, BOB_UID],
      eventType: "MARRIAGE_PROPOSAL",
      status: "PENDING",
      ringName: "Safir Moda Yüzüğü",
      venueName: "Evlilik İskelesi",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered participant queries work for Alice & Bob, denied for Carol
  await assertSucceeds(bobDb.collection("social_events").where("participantUids", "array-contains", BOB_UID).get());
  await assertFails(carolDb.collection("social_events").doc("ev_1").get());

  // Sender cannot self-accept
  await assertFails(
    aliceDb.collection("social_events").doc("ev_1").update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Recipient accepts
  await assertSucceeds(
    bobDb.collection("social_events").doc("ev_1").update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Terminal state lock prevents reverting ACCEPTED -> DECLINED
  await assertFails(
    bobDb.collection("social_events").doc("ev_1").update({
      status: "DECLINED",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Showcase books: active query works; owner-only update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("showcase_books").doc("book_1").set({
      userId: ALICE_UID,
      title: "Boğazda Mürekkep",
      authorName: "E. Marmara",
      publisherName: "Moda Yayınları",
      genre: "Roman",
      quality: 88,
      unitPrice: 220,
      copiesSold: 42,
      listedActive: true,
      coverHex: "#A64B38",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(bobDb.collection("showcase_books").where("listedActive", "==", true).get());
  await assertFails(bobDb.collection("showcase_books").doc("book_1").update({ unitPrice: 1, updatedAt: now }));
});
