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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, now) {
  return {
    userId: uid,
    displayName: "Alice",
    title: "Club",
    rating: 1200,
    puzzleRating: 1100,
    wins: 0,
    losses: 0,
    draws: 0,
    streak: 0,
    bestStreak: 0,
    puzzlesSolved: 0,
    darkMode: true,
    boardTheme: "EMERALD_GLASS",
    soundEnabled: true,
    hapticsEnabled: true,
    notificationsEnabled: true,
    createdAt: now,
    updatedAt: now,
  };
}

function validMatch(roomCode, whiteUid, now) {
  return {
    roomCode,
    whiteUserId: whiteUid,
    whiteName: "Alice",
    whiteRating: 1200,
    blackUserId: "",
    blackName: "Waiting…",
    blackRating: 0,
    status: "WAITING",
    turn: "WHITE",
    fen: "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
    pgn: "",
    lastMoveUci: "",
    moveCount: 0,
    timeControl: "5+0 Blitz",
    whiteClockMs: 300000,
    blackClockMs: 300000,
    winner: "NONE",
    resultReason: "",
    drawOfferedBy: "",
    participantIds: [whiteUid],
    createdAt: now,
    updatedAt: now,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write profiles, leaderboard, or matches", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, now)));
  await assertFails(db.collection("leaderboard").where("publicProfile", "==", true).get());
  await assertFails(db.collection("matches").where("status", "==", "WAITING").get());
});

test("Owner can create, update, and isolate private user profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, now)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).update({
    darkMode: false,
    boardTheme: "WALNUT_ATELIER",
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ rating: 2900, updatedAt: now }));

  // Listing /users denied
  await assertFails(aliceDb.collection("users").get());

  // Future timestamp rejected
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({
    rating: 1300,
    updatedAt: new Date(Date.now() + 60000),
  }));

  // Invalid theme rejected
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({
    boardTheme: "FAKE_THEME",
    updatedAt: new Date(Date.now() - 500),
  }));
});

test("Public leaderboard enforces ownership on write and publicProfile filter on list", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(aliceDb.collection("leaderboard").doc(ALICE_UID).set({
    userId: ALICE_UID,
    displayName: "Alice",
    title: "Club",
    rating: 1280,
    puzzleRating: 1150,
    wins: 3,
    losses: 1,
    draws: 0,
    streak: 2,
    publicProfile: true,
    updatedAt: now,
  }));

  await assertSucceeds(bobDb.collection("leaderboard").where("publicProfile", "==", true).get());
  await assertFails(bobDb.collection("leaderboard").get());
  await assertFails(bobDb.collection("leaderboard").doc(ALICE_UID).update({ rating: 100, updatedAt: now }));
});

test("Saved games subcollection enforces owner isolation and rejects extra id field", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("games").doc("g1").set({
    opponentName: "Astra",
    opponentRating: 1250,
    playerColor: "WHITE",
    mode: "AI",
    result: "WIN",
    resultReason: "Checkmate",
    timeControl: "5+0 Blitz",
    pgn: "1. e4 e5 2. Qh5 Nc6 3. Bc4 Nf6 4. Qxf7# 1-0",
    fen: "r1bqkb1r/pppp1Qpp/2n2n2/4p3/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 0 4",
    moveCount: 7,
    accuracy: 92,
    ratingDelta: 15,
    createdAt: now,
    updatedAt: now,
  }));

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("games").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("games").get());
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("games").doc("g2").set({
    id: "g2",
    opponentName: "Astra",
    opponentRating: 1250,
    playerColor: "WHITE",
    mode: "AI",
    result: "WIN",
    resultReason: "Checkmate",
    timeControl: "5+0 Blitz",
    pgn: "",
    fen: "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
    moveCount: 0,
    accuracy: 80,
    ratingDelta: 10,
    createdAt: now,
    updatedAt: now,
  }));
});

test("Online match lifecycle: create, open lobby list, join, and move", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(aliceDb.collection("matches").doc("AB12CD").set(validMatch("AB12CD", ALICE_UID, now)));
  await assertSucceeds(bobDb.collection("matches").where("status", "==", "WAITING").get());
  await assertFails(bobDb.collection("matches").get());

  // Bob joins match
  await assertSucceeds(bobDb.collection("matches").doc("AB12CD").update({
    blackUserId: BOB_UID,
    blackName: "Bob",
    blackRating: 1220,
    status: "ACTIVE",
    participantIds: [ALICE_UID, BOB_UID],
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Alice plays first move
  await assertSucceeds(aliceDb.collection("matches").doc("AB12CD").update({
    fen: "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1",
    pgn: "1. e4",
    turn: "BLACK",
    lastMoveUci: "e2e4",
    moveCount: 1,
    whiteClockMs: 298000,
    blackClockMs: 300000,
    status: "ACTIVE",
    winner: "NONE",
    resultReason: "",
    drawOfferedBy: "",
    updatedAt: new Date(Date.now() - 500),
  }));

  // Query own matches
  await assertSucceeds(bobDb.collection("matches").where("participantIds", "array-contains", BOB_UID).get());
});
