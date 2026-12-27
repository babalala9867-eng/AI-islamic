const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_islam_123";
const BOB_UID = "bob_islam_456";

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function sampleSettings(uid, now) {
  return {
    userId: uid,
    languageCode: "en",
    themeMode: "SYSTEM",
    accentPalette: "EMERALD",
    fontScale: 1.0,
    madhhab: "GENERAL",
    responseStyle: "BALANCED",
    includeArabicSources: true,
    streamingEnabled: true,
    autoSpeakReplies: false,
    speechRate: 1.0,
    selectedShamelaBooks: ["sahih_bukhari", "sahih_muslim", "tafsir_ibn_kathir"],
    createdAt: now,
    updatedAt: now,
  };
}

function sampleConversation(uid, now) {
  return {
    userId: uid,
    title: "Ruling on Zakat al-Fitr",
    category: "Fiqh",
    messageCount: 1,
    lastMessagePreview: "What is the ruling on Zakat al-Fitr?",
    pinnedFlag: false,
    createdAt: now,
    updatedAt: now,
  };
}

function sampleMessage(uid, convId, now, role = "USER") {
  return {
    userId: uid,
    conversationId: convId,
    role,
    text: "What is the ruling on Zakat al-Fitr in Hanafi fiqh?",
    attachedImageFlag: false,
    sources: ["Sahih al-Bukhari", "Al-Hidayah"],
    bookmarkedFlag: false,
    modelUsed: "gemini-4-hydrogen",
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated users cannot read or write any AI Islam collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("conversations").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("preferences").doc("settings").set(sampleSettings(ALICE_UID, now))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("conversations").doc("conv_1").set(sampleConversation(ALICE_UID, now))
  );
});

test("Owner can create, read, and partially update settings", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("preferences").doc("settings");

  await assertSucceeds(ref.set(sampleSettings(ALICE_UID, created)));
  await assertSucceeds(ref.get());
  await assertSucceeds(
    ref.update({
      languageCode: "ps",
      accentPalette: "WARM_GOLD",
      updatedAt: updated,
    })
  );
  // Reject invalid accent palette
  await assertFails(ref.update({ accentPalette: "NEON_PINK", updatedAt: updated }));
  // Reject immutable createdAt mutation
  await assertFails(ref.update({ createdAt: updated, updatedAt: updated }));
  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("preferences").doc("settings2").set({
      ...sampleSettings(ALICE_UID, created),
      isAdmin: true,
    })
  );
  // Reject future timestamp
  await assertFails(ref.update({ updatedAt: new Date(Date.now() + 60000) }));
});

test("Owner can CRUD conversations and messages with valid payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);
  const convRef = aliceDb.collection("users").doc(ALICE_UID).collection("conversations").doc("conv_1");
  const msgRef = convRef.collection("messages").doc("msg_1");

  await assertSucceeds(convRef.set(sampleConversation(ALICE_UID, created)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("conversations").get());
  await assertSucceeds(convRef.update({ title: "Updated Fiqh Question", pinnedFlag: true, messageCount: 2, updatedAt: updated }));

  // Reject @DocumentId "id" key in payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("conversations").doc("conv_bad").set({
      id: "conv_bad",
      ...sampleConversation(ALICE_UID, created),
    })
  );

  // Create & update message
  await assertSucceeds(msgRef.set(sampleMessage(ALICE_UID, "conv_1", created, "ASSISTANT")));
  await assertSucceeds(convRef.collection("messages").get());
  await assertSucceeds(msgRef.update({ bookmarkedFlag: true, updatedAt: updated }));
  // Reject role tampering
  await assertFails(msgRef.update({ role: "USER", updatedAt: updated }));
  // Reject cross-conversation spoofing
  await assertFails(msgRef.update({ conversationId: "other_conv", updatedAt: updated }));
  // Delete message & conversation
  await assertSucceeds(msgRef.delete());
  await assertSucceeds(convRef.delete());
});

test("Cross-user access is strictly denied across all paths", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).collection("preferences").doc("settings").set(sampleSettings(BOB_UID, created));
    await db.collection("users").doc(BOB_UID).collection("conversations").doc("bob_conv").set(sampleConversation(BOB_UID, created));
    await db.collection("users").doc(BOB_UID).collection("conversations").doc("bob_conv").collection("messages").doc("m1").set(sampleMessage(BOB_UID, "bob_conv", created));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("preferences").doc("settings").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("conversations").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("conversations").doc("bob_conv").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("conversations").doc("bob_conv").collection("messages").doc("m1").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("conversations").doc("bob_conv").delete());
});

test("Oversized fields and malformed document IDs are denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("conversations").doc("conv_1").set({
      ...sampleConversation(ALICE_UID, created),
      title: "a".repeat(121),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("conversations").doc("bad id with spaces").set(sampleConversation(ALICE_UID, created))
  );
});
