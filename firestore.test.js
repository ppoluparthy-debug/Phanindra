const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_eng_123";
const BOB_UID = "bob_eng_456";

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

function sampleProject(uid, overrides = {}) {
  const ts = new Date(Date.now() - 1000);
  return {
    userId: uid,
    title: "Rear Brake Caliper Bracket Concept",
    vehicle: "Motorcycle",
    part: "Brakes",
    material: "Aluminium alloy 6061-T6 (verify suitability)",
    dimensions: "110 x 45 x 12 mm",
    notes: "Repair checklist completed: 5/7. Verify clearance to wheel spokes.",
    checklistCompleted: 5,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

test("Unauthenticated users cannot access projects or lesson progress", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).collection("projects").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("lesson_progress").get());
});

test("Student can create, update, list, and delete own engineering project", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const projects = aliceDb.collection("users").doc(ALICE_UID).collection("projects");

  await assertSucceeds(projects.get());
  await assertSucceeds(projects.doc("proj_1").set(sampleProject(ALICE_UID)));

  await assertSucceeds(
    projects.doc("proj_1").update({
      title: "Revised Caliper Bracket v2",
      checklistCompleted: 7,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid vehicle
  await assertFails(
    projects.doc("bad_v").set(sampleProject(ALICE_UID, { vehicle: "Spaceship" }))
  );
  // Reject checklist > 7
  await assertFails(
    projects.doc("bad_c").set(sampleProject(ALICE_UID, { checklistCompleted: 9 }))
  );
  // Reject ghost field
  await assertFails(
    projects.doc("bad_id").set(sampleProject(ALICE_UID, { id: "bad_id" }))
  );
  // Reject immutable createdAt edit
  await assertFails(
    projects.doc("proj_1").update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  await assertSucceeds(projects.doc("proj_1").delete());
});

test("Student can record lesson completion and is isolated from other students", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const aliceLesson = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("lesson_progress")
    .doc("workshop_safety");

  await assertSucceeds(
    aliceLesson.set({
      userId: ALICE_UID,
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("lesson_progress")
      .doc("workshop_safety")
      .get()
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("projects").get()
  );
});
