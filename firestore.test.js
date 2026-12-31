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
const CHARLIE_UID = "charlie_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, now) {
  return {
    userId: uid,
    displayName: "NightWing",
    highScore: 420,
    totalBlood: 55,
    totalBatFriends: 3,
    totalRuns: 5,
    bestCombo: 7,
    dragonsSurvived: 1,
    inversionsSurvived: 2,
    totalDistance: 2500,
    unlockedAchievementIds: ["first_flight"],
    soundEnabled: true,
    selectedSkin: "OBSIDIAN",
    dailyChallengeDay: "2026-12-27",
    dailyChallengeProgress: 5,
    dailyChallengeClaimedDay: "",
    dailyQuestProgressMap: { q0: 5, q1: 1, q2: 0 },
    dailyQuestClaimedIds: [],
    createdAt: now,
    updatedAt: now,
  };
}

function validLeaderboard(uid, now) {
  return {
    userId: uid,
    playerName: "NightWing",
    bestScore: 420,
    totalBlood: 55,
    totalBatFriends: 3,
    skin: "OBSIDIAN",
    avatarPreset: "cat",
    weekKey: "2026-W53",
    weeklyGamesPlayed: 4,
    weeklyHighScore: 420,
    weeklyCoins: 180,
    weeklyBlood: 55,
    weeklyBatFriends: 3,
    weeklySkinsUnlocked: 1,
    weeklyQuestsAchieved: 2,
    weeklyLevel: 3,
    visibility: "PUBLIC",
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, now)));
  await assertFails(unauth.collection("leaderboards").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauth.collection("challenges").where("status", "==", "OPEN").get());
});

test("User profile enforces owner isolation, dailyChallenge bounds, and immutable createdAt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );

  // Cross-user read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: updated }));

  // Owner partial update allowed including dailyChallenge fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      highScore: 900,
      selectedSkin: "CRIMSON",
      dailyChallengeProgress: 20,
      dailyChallengeClaimedDay: "2026-12-27",
      dailyQuestProgressMap: { q0: 20, q1: 6, q2: 2 },
      dailyQuestClaimedIds: ["q0", "q1"],
      lastWeeklyPrizeWeek: "2026-W52",
      updatedAt: updated,
    })
  );

  // Oversized lastWeeklyPrizeWeek denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      lastWeeklyPrizeWeek: "2026-W52-EXTRA-LONG-KEY",
      updatedAt: updated,
    })
  );

  // Out-of-bounds dailyChallengeProgress denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyChallengeProgress: 999999,
      updatedAt: updated,
    })
  );

  // Negative dailyChallengeProgress denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyChallengeProgress: -5,
      updatedAt: updated,
    })
  );

  // Shadow/ghost field denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: updated,
    })
  );

  // Immutable createdAt mutation denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: updated,
      updatedAt: updated,
    })
  );

  // Future timestamp denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      highScore: 950,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Invalid skin enum denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedSkin: "GOLD_VIP",
      updatedAt: updated,
    })
  );
});

test("User runs subcollection enforces owner-only list/create and immutability", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  const runPayload = {
    userId: ALICE_UID,
    score: 520,
    blood: 24,
    batFriends: 2,
    bestCombo: 5,
    dragonsSurvived: 1,
    inversions: 1,
    distance: 1800,
    createdAt: now,
  };

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("runs").doc("run_abc").set(runPayload));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("runs").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("runs").get());
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("runs").doc("run_abc").update({ score: 99999 }));
  // Extra @DocumentId 'id' rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("runs").doc("run_2").set({
      id: "run_2",
      ...runPayload,
    })
  );
});

test("Leaderboard enforces filtered PUBLIC list query and owner-only writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("leaderboards").doc(ALICE_UID).set(validLeaderboard(ALICE_UID, created))
  );

  await assertSucceeds(
    bobDb.collection("leaderboards").where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(bobDb.collection("leaderboards").get());
  await assertFails(
    bobDb.collection("leaderboards").doc(ALICE_UID).update({ bestScore: 1, updatedAt: updated })
  );
  await assertSucceeds(
    aliceDb.collection("leaderboards").doc(ALICE_UID).update({
      bestScore: 888,
      avatarPreset: "alien",
      weekKey: "2027-W01",
      weeklyGamesPlayed: 1,
      weeklyHighScore: 888,
      weeklyCoins: 90,
      weeklyBlood: 12,
      weeklyBatFriends: 1,
      weeklySkinsUnlocked: 0,
      weeklyQuestsAchieved: 1,
      weeklyLevel: 2,
      prevWeekKey: "2026-W53",
      prevWeekPoints: 1200,
      prevWeekBestScore: 420,
      prevWeekBlood: 55,
      prevWeekBatFriends: 3,
      updatedAt: updated,
    })
  );
  // Negative weekly counter denied
  await assertFails(
    aliceDb.collection("leaderboards").doc(ALICE_UID).update({
      weeklyGamesPlayed: -1,
      updatedAt: updated,
    })
  );
  // Out-of-bounds weeklySkinsUnlocked denied
  await assertFails(
    aliceDb.collection("leaderboards").doc(ALICE_UID).update({
      weeklySkinsUnlocked: 5000,
      updatedAt: updated,
    })
  );
  // Negative prevWeekPoints denied
  await assertFails(
    aliceDb.collection("leaderboards").doc(ALICE_UID).update({
      prevWeekPoints: -10,
      updatedAt: updated,
    })
  );
  // Oversized prevWeekKey denied
  await assertFails(
    aliceDb.collection("leaderboards").doc(ALICE_UID).update({
      prevWeekKey: "2026-W53-INVALID-KEY",
      updatedAt: updated,
    })
  );
});

test("Blood Arena enforces strict OPEN -> ACCEPTED -> COMPLETED -> winnerClaimed escrow lifecycle", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const accepted = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  const challengeRef = aliceDb.collection("challenges").doc("ch_escrow_1");
  await assertSucceeds(
    challengeRef.set({
      creatorId: ALICE_UID,
      creatorName: "NightWing",
      creatorScore: 300,
      wagerBlood: 25,
      status: "OPEN",
      winnerClaimed: false,
      participantUids: [ALICE_UID],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Open query works; unfiltered denied
  await assertSucceeds(bobDb.collection("challenges").where("status", "==", "OPEN").get());
  await assertFails(bobDb.collection("challenges").get());

  // Direct OPEN -> COMPLETED bypass denied (must lock wager via ACCEPTED first)
  await assertFails(
    bobDb.collection("challenges").doc("ch_escrow_1").update({
      opponentId: BOB_UID,
      opponentName: "ShadowFang",
      opponentScore: 450,
      status: "COMPLETED",
      winnerId: BOB_UID,
      winnerClaimed: true,
      participantUids: [ALICE_UID, BOB_UID],
      updatedAt: updated,
    })
  );

  // Creator cannot accept own duel
  await assertFails(
    challengeRef.update({
      status: "ACCEPTED",
      opponentId: ALICE_UID,
      opponentName: "NightWing",
      participantUids: [ALICE_UID, ALICE_UID],
      acceptedAt: accepted,
      updatedAt: accepted,
    })
  );

  // Bob accepts duel and locks wager
  await assertSucceeds(
    bobDb.collection("challenges").doc("ch_escrow_1").update({
      status: "ACCEPTED",
      opponentId: BOB_UID,
      opponentName: "ShadowFang",
      participantUids: [ALICE_UID, BOB_UID],
      acceptedAt: accepted,
      updatedAt: accepted,
    })
  );

  // Double-accept by Charlie denied
  await assertFails(
    charlieDb.collection("challenges").doc("ch_escrow_1").update({
      status: "ACCEPTED",
      opponentId: CHARLIE_UID,
      opponentName: "StormBat",
      participantUids: [ALICE_UID, CHARLIE_UID],
      acceptedAt: updated,
      updatedAt: updated,
    })
  );

  // Creator cannot cancel/delete an ACCEPTED duel
  await assertFails(challengeRef.delete());

  // Non-opponent (Charlie) cannot complete Bob's accepted duel
  await assertFails(
    charlieDb.collection("challenges").doc("ch_escrow_1").update({
      opponentScore: 999,
      status: "COMPLETED",
      winnerId: CHARLIE_UID,
      winnerClaimed: true,
      updatedAt: updated,
    })
  );

  // Bob completes duel and LOSES to Alice (winnerClaimed must be false so Alice can claim pot once)
  await assertFails(
    bobDb.collection("challenges").doc("ch_escrow_1").update({
      opponentScore: 180,
      status: "COMPLETED",
      winnerId: ALICE_UID,
      winnerClaimed: true,
      updatedAt: updated,
    })
  );
  await assertSucceeds(
    bobDb.collection("challenges").doc("ch_escrow_1").update({
      opponentScore: 180,
      status: "COMPLETED",
      winnerId: ALICE_UID,
      winnerClaimed: false,
      updatedAt: updated,
    })
  );

  // Loser (Bob) cannot claim Alice's winning pot
  await assertFails(
    bobDb.collection("challenges").doc("ch_escrow_1").update({
      winnerClaimed: true,
      updatedAt: updated,
    })
  );

  // Winner (Alice) claims pot once
  await assertSucceeds(
    challengeRef.update({
      winnerClaimed: true,
      updatedAt: updated,
    })
  );

  // Duplicate claim denied
  await assertFails(
    challengeRef.update({
      winnerClaimed: true,
      updatedAt: updated,
    })
  );

  // Participant history queries succeed for Alice and Bob
  await assertSucceeds(
    aliceDb.collection("challenges").where("participantUids", "array-contains", ALICE_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("challenges").where("participantUids", "array-contains", BOB_UID).get()
  );
});

test("Creator may cancel and delete only their own OPEN challenge", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const challengeRef = aliceDb.collection("challenges").doc("ch_cancel_1");
  await assertSucceeds(
    challengeRef.set({
      creatorId: ALICE_UID,
      creatorName: "NightWing",
      creatorScore: 150,
      wagerBlood: 15,
      status: "OPEN",
      winnerClaimed: false,
      participantUids: [ALICE_UID],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(bobDb.collection("challenges").doc("ch_cancel_1").delete());
  await assertSucceeds(challengeRef.delete());
});

test("Support tickets allow owner-scoped immutable creation and deny cross-user reads or tampering", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  const ticket = {
    userId: ALICE_UID,
    senderEmail: "alice@example.com",
    description: "My bat hit a spike after pausing and unpausing.",
    hasAttachment: true,
    attachmentBase64: "dGVzdA==",
    status: "OPEN",
    createdAt: now,
  };

  // Unauthenticated denied
  await assertFails(unauth.collection("support_tickets").doc("tk_1").set(ticket));

  // Spoofed userId denied
  await assertFails(bobDb.collection("support_tickets").doc("tk_spoof").set(ticket));

  // Invalid status denied
  await assertFails(
    aliceDb.collection("support_tickets").doc("tk_bad_status").set({
      ...ticket,
      status: "CLOSED",
    })
  );

  // Valid creation succeeds (with and without attachmentBase64)
  await assertSucceeds(aliceDb.collection("support_tickets").doc("tk_1").set(ticket));
  await assertSucceeds(
    aliceDb.collection("support_tickets").doc("tk_2").set({
      userId: ALICE_UID,
      senderEmail: "alice@example.com",
      description: "Audio stayed quiet after rotating screen.",
      hasAttachment: false,
      status: "OPEN",
      createdAt: now,
    })
  );

  // Owner read & scoped list allowed
  await assertSucceeds(aliceDb.collection("support_tickets").doc("tk_1").get());
  await assertSucceeds(aliceDb.collection("support_tickets").where("userId", "==", ALICE_UID).get());

  // Cross-user read & unfiltered list denied
  await assertFails(bobDb.collection("support_tickets").doc("tk_1").get());
  await assertFails(bobDb.collection("support_tickets").get());

  // Update and delete denied (immutable tickets)
  await assertFails(aliceDb.collection("support_tickets").doc("tk_1").update({ description: "Changed" }));
  await assertFails(aliceDb.collection("support_tickets").doc("tk_1").delete());
});
