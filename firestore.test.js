const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";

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

test("Unauthenticated user cannot read or write leaderboard or matches", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("leaderboard").where("visibility", "==", "public").get());
  await assertFails(
    unauthDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      playerName: "Wanjiku",
      teamName: "Team Simba",
      topCategory: "Sheng & Mtaa Slang",
      totalPoints: 24,
      bestRoundScore: 14,
      gamesPlayed: 1,
      visibility: "public",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("matches").get());
});

test("Authenticated owner: valid leaderboard create, update, and public query succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      playerName: "Wanjiku",
      teamName: "Team Simba",
      topCategory: "Sheng & Mtaa Slang",
      totalPoints: 18,
      bestRoundScore: 18,
      gamesPlayed: 1,
      visibility: "public",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update matching ScoreRepository update payload
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      playerName: "Wanjiku K.",
      teamName: "Team Chui",
      topCategory: "Kenyan Cuisine",
      totalPoints: 34,
      bestRoundScore: 18,
      gamesPlayed: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Nickname-only update branch
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      playerName: "Shiku",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Filtered query matching Kotlin repository succeeds
  await assertSucceeds(
    aliceDb.collection("leaderboard").where("visibility", "==", "public").get()
  );
});

test("Leaderboard security bounds: reject ghost fields, @DocumentId id key, impersonation, and future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Reject @DocumentId 'id' inside document payload
  await assertFails(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      id: ALICE_UID,
      userId: ALICE_UID,
      playerName: "Wanjiku",
      teamName: "Team Simba",
      topCategory: "Sheng & Mtaa Slang",
      totalPoints: 10,
      bestRoundScore: 10,
      gamesPlayed: 1,
      visibility: "public",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject writing into another user's doc ID
  await assertFails(
    aliceDb.collection("leaderboard").doc(BOB_UID).set({
      userId: ALICE_UID,
      playerName: "Spoofer",
      teamName: "Team Simba",
      topCategory: "Sheng & Mtaa Slang",
      totalPoints: 10,
      bestRoundScore: 10,
      gamesPlayed: 1,
      visibility: "public",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      playerName: "Wanjiku",
      teamName: "Team Simba",
      topCategory: "Sheng & Mtaa Slang",
      totalPoints: 10,
      bestRoundScore: 10,
      gamesPlayed: 1,
      visibility: "public",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Create valid Alice entry, then test Bob cannot modify it and Alice cannot mutate createdAt or inject ghost field
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      playerName: "Wanjiku",
      teamName: "Team Simba",
      topCategory: "Sheng & Mtaa Slang",
      totalPoints: 10,
      bestRoundScore: 10,
      gamesPlayed: 1,
      visibility: "public",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      playerName: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  await assertFails(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("User match history subcollection: owner create/list succeeds; cross-user and invalid payloads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("matches").doc("match_001").set({
      userId: ALICE_UID,
      categoryId: "sheng",
      categoryName: "Sheng & Mtaa Slang",
      winningTeam: "Team Simba",
      winningScore: 14,
      teamSummaries: ["Team Simba: 14 pts", "Team Chui: 11 pts"],
      roundSeconds: 60,
      totalCorrect: 25,
      totalPassed: 6,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner list query matching Kotlin repository succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("matches").orderBy("createdAt", "desc").get()
  );

  // Cross-user read and write fail
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("matches").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("matches").doc("match_001").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("matches").doc("match_002").set({
      userId: BOB_UID,
      categoryId: "sheng",
      categoryName: "Sheng & Mtaa Slang",
      winningTeam: "Team Bob",
      winningScore: 99,
      teamSummaries: ["Team Bob: 99 pts"],
      roundSeconds: 60,
      totalCorrect: 99,
      totalPassed: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Invalid roundSeconds (< 15) rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("matches").doc("match_bad").set({
      userId: ALICE_UID,
      categoryId: "sheng",
      categoryName: "Sheng & Mtaa Slang",
      winningTeam: "Team Simba",
      winningScore: 5,
      teamSummaries: ["Team Simba: 5 pts"],
      roundSeconds: 5,
      totalCorrect: 5,
      totalPassed: 0,
      createdAt: created,
      updatedAt: created,
    })
  );
});
