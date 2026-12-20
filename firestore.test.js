const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_1";
const BOB_UID = "bob_user_2";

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

test("Unauthenticated users cannot read or write profiles, workouts, or plans", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("workouts").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("plans").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("workouts").doc("w1").set({
      userId: ALICE_UID,
      title: "Sneaky Workout",
      focusArea: "Full Body",
      durationSeconds: 900,
      exercisesCompleted: 6,
      estimatedCalories: 120,
      effortRating: "solid",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("User profile: owner create, partial update, reject ghost fields & cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      fitnessLevel: "intermediate",
      primaryGoal: "strength",
      weeklyGoalDays: 4,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Update allowed mutable fields while keeping createdAt unchanged
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fitnessLevel: "advanced",
      weeklyGoalDays: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt change
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // List on root users collection denied
  await assertFails(aliceDb.collection("users").get());
});

test("Workout logs: valid create/list/update/delete, rejects future timestamp, @DocumentId id, and bad enum", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Empty collection list succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("workouts").get()
  );

  // Valid create matching Kotlin payload (no "id" field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("workouts").doc("workout_1").set({
      userId: ALICE_UID,
      title: "Full Body Ignition",
      focusArea: "Full Body",
      durationSeconds: 1080,
      exercisesCompleted: 8,
      estimatedCalories: 165,
      effortRating: "tough",
      coachNote: "Solid push-up tempo!",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial update on effortRating / coachNote succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("workouts").doc("workout_1").update({
      effortRating: "brutal",
      coachNote: "Felt great on round 3.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject adding @DocumentId "id" key inside document body
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("workouts").doc("workout_bad_id").set({
      id: "workout_bad_id",
      userId: ALICE_UID,
      title: "Bad ID Field",
      focusArea: "Core",
      durationSeconds: 600,
      exercisesCompleted: 5,
      estimatedCalories: 90,
      effortRating: "solid",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("workouts").doc("workout_future").set({
      userId: ALICE_UID,
      title: "Future Log",
      focusArea: "Core",
      durationSeconds: 600,
      exercisesCompleted: 5,
      estimatedCalories: 90,
      effortRating: "solid",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject invalid effort enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("workouts").doc("workout_bad_enum").set({
      userId: ALICE_UID,
      title: "Bad Enum",
      focusArea: "Core",
      durationSeconds: 600,
      exercisesCompleted: 5,
      estimatedCalories: 90,
      effortRating: "TOUGH",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob cannot list/read/delete Alice's workouts
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("workouts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("workouts").doc("workout_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("workouts").doc("workout_1").delete());

  // Alice can delete her own workout
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("workouts").doc("workout_1").delete()
  );
});

test("Workout plans: valid create/list/delete, rejects empty exercises list & cross-user writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("plans").doc("plan_1").set({
      userId: ALICE_UID,
      title: "Apartment HIIT Flow",
      summary: "Low-impact cardio and core finisher with zero jumping.",
      focusArea: "Fat Burn",
      level: "intermediate",
      estimatedMinutes: 20,
      exercises: [
        {
          name: "Step-Back Burpees",
          durationSeconds: 45,
          reps: 0,
          restSeconds: 15,
          timed: true,
          formCue: "Brace core and keep hips level stepping back.",
          easierMod: "Use an elevated surface for hands.",
        },
      ],
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("plans").get()
  );

  // Reject empty exercises array
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("plans").doc("plan_empty").set({
      userId: ALICE_UID,
      title: "Empty Plan",
      summary: "No moves",
      focusArea: "Core",
      level: "beginner",
      estimatedMinutes: 10,
      exercises: [],
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob cannot read or delete Alice's plans
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("plans").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("plans").doc("plan_1").delete());

  // Alice can delete her own plan
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("plans").doc("plan_1").delete()
  );
});
