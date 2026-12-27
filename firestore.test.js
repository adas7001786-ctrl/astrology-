const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_108";
const BOB_UID = "bob_108";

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

function validProfile(uid) {
  const ts = new Date(Date.now() - 5000);
  return {
    userId: uid,
    displayName: "Aarav Sharma",
    email: "aarav@example.com",
    zodiacSign: "Leo",
    dailyHoroscopeEnabled: true,
    retrogradeAlertsEnabled: true,
    moonPhaseAlertsEnabled: true,
    transitAlertsEnabled: true,
    preferredHour: 7,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validChart(uid) {
  const ts = new Date(Date.now() - 5000);
  return {
    userId: uid,
    name: "Aarav Natal",
    birthYear: 1998,
    birthMonth: 8,
    birthDay: 15,
    birthHour: 10,
    birthMinute: 30,
    birthPlace: "New Delhi, India",
    latitude: 28.6139,
    longitude: 77.2090,
    timezoneOffsetHours: 5.5,
    gender: "Unspecified",
    ayanamsha: "Lahiri",
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users are denied all access", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("charts").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("chats").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("readings").get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
});

test("Owner can create, read, and partially update own profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      zodiacSign: "Virgo",
      preferredHour: 8,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user access to profiles and subcollections is blocked", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfile(BOB_UID));
    await db.collection("users").doc(BOB_UID).collection("charts").doc("c1").set(validChart(BOB_UID));
  });
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("charts").doc("c1").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("charts").get());
});

test("Owner can manage charts, append chats, and save readings with strict validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("charts").doc("chart_1").set(validChart(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("charts").orderBy("createdAt", "desc").get()
  );
  // Reject @DocumentId `id` inside payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("charts").doc("chart_2").set({
      id: "chart_2",
      ...validChart(ALICE_UID),
    })
  );

  // Append chat
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chats").doc("msg_1").set({
      userId: ALICE_UID,
      chartId: "chart_1",
      role: "user",
      text: "What does my Saturn transit mean?",
      topic: "Dasha",
      createdAt: ts,
    })
  );
  // Update forbidden on chats
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chats").doc("msg_1").update({
      text: "Tampered",
    })
  );

  // Saved reading
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("r_1").set({
      userId: ALICE_UID,
      kind: "tarot",
      title: "The Sun",
      summary: "Warm vitality and clarity shine through.",
      metaTag: "Tarot Draw",
      createdAt: ts,
    })
  );
  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("r_2").set({
      userId: ALICE_UID,
      kind: "tarot",
      title: "Future",
      summary: "Invalid timestamp test",
      createdAt: new Date(Date.now() + 120000),
    })
  );
});
