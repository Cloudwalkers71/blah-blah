const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_gloss_1";
const BOB_UID = "bob_gloss_2";
const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated user cannot read or write clipboard items", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("clipboard").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("clipboard").doc("clip_1").set({
      userId: ALICE_UID,
      text: "Hello",
      pinned: false,
      sourceDevice: "Pixel",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can list empty clipboard, create, partial update pin/text, and delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("clipboard");

  // Empty subcollection list must succeed
  await assertSucceeds(col.get());

  // Mirror Kotlin create payload (no @DocumentId `id` field)
  await assertSucceeds(
    col.doc("clip_1").set({
      userId: ALICE_UID,
      text: "Namaste from GlossKey",
      pinned: false,
      sourceDevice: "Pixel 8",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Mirror partial pin update
  await assertSucceeds(
    col.doc("clip_1").update({
      pinned: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Mirror partial text update
  await assertSucceeds(
    col.doc("clip_1").update({
      text: "Namaste updated",
      sourceDevice: "Pixel 8",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Delete succeeds for owner
  await assertSucceeds(col.doc("clip_1").delete());
});

test("Security bounds reject cross-user access, ghost fields, immutable mutation, future timestamps, and oversized text", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).collection("clipboard").doc("bob_clip").set({
      userId: BOB_UID,
      text: "Private clip",
      pinned: false,
      sourceDevice: "Tablet",
      createdAt: created,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const aliceCol = aliceDb.collection("users").doc(ALICE_UID).collection("clipboard");
  const bobCol = aliceDb.collection("users").doc(BOB_UID).collection("clipboard");

  // Cross-user isolation
  await assertFails(bobCol.get());
  await assertFails(bobCol.doc("bob_clip").get());
  await assertFails(bobCol.doc("bob_clip").update({ pinned: true, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bobCol.doc("bob_clip").delete());

  // Spoofed userId on create
  await assertFails(
    aliceCol.doc("spoof_1").set({
      userId: BOB_UID,
      text: "Spoof",
      pinned: false,
      sourceDevice: "Phone",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Extra ghost field (`id` forbidden because @DocumentId)
  await assertFails(
    aliceCol.doc("ghost_1").set({
      id: "ghost_1",
      userId: ALICE_UID,
      text: "Extra field",
      pinned: false,
      sourceDevice: "Phone",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Oversized text (> 10000 chars)
  await assertFails(
    aliceCol.doc("big_1").set({
      userId: ALICE_UID,
      text: "a".repeat(10001),
      pinned: false,
      sourceDevice: "Phone",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Future timestamp
  await assertFails(
    aliceCol.doc("future_1").set({
      userId: ALICE_UID,
      text: "Future",
      pinned: false,
      sourceDevice: "Phone",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Valid doc then attempt immutable createdAt update
  await assertSucceeds(
    aliceCol.doc("imm_1").set({
      userId: ALICE_UID,
      text: "Keep timestamp",
      pinned: false,
      sourceDevice: "Phone",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceCol.doc("imm_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
