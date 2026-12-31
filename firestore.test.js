const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function makeValidProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Minh Anh",
    dailyGoalMinutes: 20,
    reminderEnabled: true,
    reminderHour: 7,
    reminderMinute: 0,
    reminderDays: [1, 2, 3, 4, 5],
    reminderMessage: "Đến giờ tập luyện để nạp năng lượng!",
    createdAt: ts,
    updatedAt: ts,
  };
}

function makeValidWorkoutLog(uid, ts, includeNote = false) {
  const payload = {
    userId: uid,
    workoutId: "morning_warmup",
    workoutTitle: "Khởi động buổi sáng",
    category: "FULL_BODY",
    durationMinutes: 7,
    caloriesBurned: 55,
    completedExercises: 5,
    dateKey: "2026-12-25",
    createdAt: ts,
    updatedAt: ts,
  };
  if (includeNote) {
    payload.note = "Cảm thấy rất sảng khoái!";
  }
  return payload;
}

function makeValidCustomWorkout(uid, ts) {
  return {
    userId: uid,
    title: "Bài tập chiều nhanh",
    category: "CUSTOM",
    durationMinutes: 15,
    estimatedCalories: 130,
    exerciseNames: ["Chống đẩy", "Squat", "Plank"],
    createdAt: ts,
    updatedAt: ts,
  };
}

// --- UNAUTHENTICATED DENIAL ---

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(makeValidProfile(ALICE_UID, now))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("workout_logs").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("custom_workouts")
      .doc("w1")
      .set(makeValidCustomWorkout(ALICE_UID, now))
  );
});

// --- USER PROFILE TESTS ---

test("Owner can create, read, update goal & reminders; rejects shadow fields & immutability breaks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  // Create valid profile (matches Kotlin FitnessRepository.ensureUserProfile)
  await assertSucceeds(profileRef.set(makeValidProfile(ALICE_UID, created)));
  await assertSucceeds(profileRef.get());

  // Listing /users is forbidden
  await assertFails(aliceDb.collection("users").get());

  // Action: update dailyGoalMinutes
  await assertSucceeds(
    profileRef.update({
      dailyGoalMinutes: 30,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action: update reminder settings
  await assertSucceeds(
    profileRef.update({
      reminderEnabled: false,
      reminderHour: 18,
      reminderMinute: 30,
      reminderDays: [1, 3, 5],
      reminderMessage: "Tập 15 phút buổi tối nào!",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    profileRef.update({
      dailyGoalMinutes: 25,
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject future timestamp
  await assertFails(
    profileRef.update({
      dailyGoalMinutes: 25,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject shadow/ghost field
  await assertFails(
    profileRef.update({
      dailyGoalMinutes: 25,
      isAdmin: true,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject out-of-bounds dailyGoalMinutes
  await assertFails(
    profileRef.update({
      dailyGoalMinutes: 500,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

// --- WORKOUT LOGS TESTS ---

test("Owner can create, list, update note, and delete workout_logs; rejects invalid payloads & @DocumentId 'id'", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const logsCol = aliceDb.collection("users").doc(ALICE_UID).collection("workout_logs");

  // Empty subcollection list succeeds
  await assertSucceeds(logsCol.get());

  // Create without optional note (Kotlin omits null/blank note)
  await assertSucceeds(logsCol.doc("log_1").set(makeValidWorkoutLog(ALICE_UID, created, false)));

  // Create with optional note
  await assertSucceeds(logsCol.doc("log_2").set(makeValidWorkoutLog(ALICE_UID, created, true)));

  // List subcollection (matches Kotlin observeWorkoutLogs)
  await assertSucceeds(logsCol.get());

  // Partial update on note succeeds
  await assertSucceeds(
    logsCol.doc("log_1").update({
      note: "Hoàn thành tốt!",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject including @DocumentId 'id' in payload
  const withId = makeValidWorkoutLog(ALICE_UID, created, false);
  withId.id = "log_3";
  await assertFails(logsCol.doc("log_3").set(withId));

  // Reject invalid dateKey format
  const badDate = makeValidWorkoutLog(ALICE_UID, created, false);
  badDate.dateKey = "25-12-2026";
  await assertFails(logsCol.doc("log_4").set(badDate));

  // Reject invalid category
  const badCat = makeValidWorkoutLog(ALICE_UID, created, false);
  badCat.category = "UNKNOWN";
  await assertFails(logsCol.doc("log_5").set(badCat));

  // Delete succeeds for owner
  await assertSucceeds(logsCol.doc("log_1").delete());
});

// --- CUSTOM WORKOUTS TESTS ---

test("Owner can CRUD custom_workouts; rejects invalid exerciseNames or spoofed userId", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const customCol = aliceDb.collection("users").doc(ALICE_UID).collection("custom_workouts");

  await assertSucceeds(customCol.get());
  await assertSucceeds(customCol.doc("cw_1").set(makeValidCustomWorkout(ALICE_UID, created)));

  // Update allowed fields
  await assertSucceeds(
    customCol.doc("cw_1").update({
      title: "Bài tập chiều nâng cao",
      durationMinutes: 20,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject empty exerciseNames
  const emptyEx = makeValidCustomWorkout(ALICE_UID, created);
  emptyEx.exerciseNames = [];
  await assertFails(customCol.doc("cw_2").set(emptyEx));

  // Reject spoofed userId
  const spoofed = makeValidCustomWorkout(BOB_UID, created);
  await assertFails(customCol.doc("cw_3").set(spoofed));

  await assertSucceeds(customCol.doc("cw_1").delete());
});

// --- CROSS-USER ISOLATION TESTS ---

test("Cross-user read, list, write, and delete are strictly denied", async () => {
  const ts = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set(makeValidProfile(BOB_UID, ts));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("workout_logs")
      .doc("bob_log")
      .set(makeValidWorkoutLog(BOB_UID, ts, false));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("custom_workouts")
      .doc("bob_cw")
      .set(makeValidCustomWorkout(BOB_UID, ts));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      dailyGoalMinutes: 10,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("workout_logs").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("workout_logs")
      .doc("bob_log")
      .delete()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("custom_workouts").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("custom_workouts")
      .doc("bob_cw")
      .delete()
  );
});
