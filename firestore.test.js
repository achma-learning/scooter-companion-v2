const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_scooter_uid";
const BOB_UID = "bob_scooter_uid";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validBackupPayload(overrides = {}) {
  return {
    payloadJson: JSON.stringify({
      format: "scooter-companion-v2",
      version: 2,
      profile: { name: "Kymco Agility 50" },
    }),
    updatedAt: new Date(Date.now() - 1000),
    updatedAtMillis: Date.now() - 1000,
    appVersion: "9.0",
    recordCount: 12,
    scooterSummary: "Kymco Agility 50 • 4 200 km",
    schemaVersion: 2,
    photosOmitted: false,
    ...overrides,
  };
}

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

test("Unauthenticated user cannot read or write backups", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("backups").doc("latest").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("backups")
      .doc("latest")
      .set(validBackupPayload())
  );
});

test("Owner can create, read, update, and delete users/{uid}/backups/latest", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const docRef = aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("latest");

  await assertSucceeds(docRef.set(validBackupPayload()));
  await assertSucceeds(docRef.get());
  await assertSucceeds(
    docRef.set(
      validBackupPayload({
        recordCount: 18,
        photosOmitted: true,
        updatedAt: new Date(Date.now() - 500),
      })
    )
  );
  await assertSucceeds(docRef.delete());
});

test("Cross-user access to another rider's backup is denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("backups")
      .doc("latest")
      .set(validBackupPayload());
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobBackup = aliceDb.collection("users").doc(BOB_UID).collection("backups").doc("latest");

  await assertFails(bobBackup.get());
  await assertFails(bobBackup.set(validBackupPayload()));
  await assertFails(bobBackup.delete());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("backups").get());
});

test("Rejects arbitrary backup doc IDs, ghost fields, future timestamps, and oversized payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const backups = aliceDb.collection("users").doc(ALICE_UID).collection("backups");

  // Only 'latest' slot is allowed
  await assertFails(backups.doc("other_slot").set(validBackupPayload()));

  // Ghost field rejected
  await assertFails(
    backups.doc("latest").set(validBackupPayload({ isAdmin: true }))
  );

  // Future timestamp rejected
  await assertFails(
    backups.doc("latest").set(validBackupPayload({ updatedAt: new Date(Date.now() + 60000) }))
  );

  // Oversized payloadJson rejected (> 900,000 chars)
  await assertFails(
    backups.doc("latest").set(validBackupPayload({ payloadJson: "a".repeat(900005) }))
  );

  // Missing required field rejected
  const missingField = validBackupPayload();
  delete missingField.schemaVersion;
  await assertFails(backups.doc("latest").set(missingField));
});
