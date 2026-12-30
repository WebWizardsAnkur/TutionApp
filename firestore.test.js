const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_uid_001";
const ADMIN_EMAIL = "somethingrandomformyself2@gmail.com";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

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

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function makeAccount(ownerUid, email, role = "STUDENT") {
  const ts = pastDate(10000);
  return {
    ownerUid,
    fullName: "Aarav Sharma",
    email,
    rollNumber: "APX-2026-042",
    batchName: "JEE Zenith A1",
    instituteName: "Apex Academy",
    phone: "+1-555-0101",
    parentPhone: "+1-555-0199",
    role,
    targetAttendance: 75,
    streakDays: 12,
    xpPoints: 1450,
    accentKey: "CYAN",
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users cannot read or write accounts or subcollections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("accounts").get());
  await assertFails(db.collection("accounts").doc(ALICE_UID).set(makeAccount(ALICE_UID, "alice@example.com")));
  await assertFails(db.collection("accounts").doc(ALICE_UID).collection("subjects").get());
});

test("Email spoofing attack: unverified admin email is rejected", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(spoofDb.collection("accounts").get());
  await assertFails(
    spoofDb.collection("accounts").doc("target_student").set(makeAccount("unclaimed", "s@example.com"))
  );
});

test("Student can create own profile (STUDENT only) and query only own account", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  // Valid self-create
  await assertSucceeds(
    aliceDb.collection("accounts").doc(ALICE_UID).set(makeAccount(ALICE_UID, "alice@example.com", "STUDENT"))
  );

  // Reject self-assigned ADMIN role
  await assertFails(
    aliceDb.collection("accounts").doc(BOB_UID).set(makeAccount(BOB_UID, "bob@example.com", "ADMIN"))
  );

  // Reject @DocumentId 'id' field in write map
  await assertFails(
    aliceDb.collection("accounts").doc("bad_doc").set({
      id: "bad_doc",
      ...makeAccount("bad_doc", "bad@example.com"),
    })
  );

  // Filtered query matches rule
  await assertSucceeds(aliceDb.collection("accounts").where("ownerUid", "==", ALICE_UID).get());
  // Unfiltered list fails for non-admin
  await assertFails(aliceDb.collection("accounts").get());
});

test("Student cannot escalate role, mutate createdAt, or delete account", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb.collection("accounts").doc(ALICE_UID).set(makeAccount(ALICE_UID, "alice@example.com", "STUDENT"))
  );

  // Allowed profile preference update
  await assertSucceeds(
    aliceDb.collection("accounts").doc(ALICE_UID).update({
      targetAttendance: 80,
      accentKey: "EMERALD",
      updatedAt: pastDate(1000),
    })
  );

  // Forbidden role escalation
  await assertFails(
    aliceDb.collection("accounts").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: pastDate(1000),
    })
  );

  // Forbidden createdAt mutation
  await assertFails(
    aliceDb.collection("accounts").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Forbidden future timestamp
  await assertFails(
    aliceDb.collection("accounts").doc(ALICE_UID).update({
      targetAttendance: 85,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Forbidden delete by non-admin
  await assertFails(aliceDb.collection("accounts").doc(ALICE_UID).delete());
});

test("Cross-user isolation: Alice cannot read or modify Bob's account or subcollections", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("accounts").doc(BOB_UID).set(makeAccount(BOB_UID, "bob@example.com"));
    await db.collection("accounts").doc(BOB_UID).collection("tests").doc("t1").set({
      title: "Unit Test 1",
      subject: "Physics",
      dateLabel: "Dec 20, 2026",
      obtainedMarks: 88,
      totalMarks: 100,
      classAvg: 71,
      rank: 3,
      totalStudents: 60,
      percentile: 95.0,
      remarks: "Strong mechanics",
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertFails(aliceDb.collection("accounts").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("accounts").doc(BOB_UID).collection("tests").get());
  await assertFails(
    aliceDb.collection("accounts").doc(BOB_UID).update({
      fullName: "Hacked",
      updatedAt: pastDate(1000),
    })
  );
});

test("Verified Admin can list, add, edit, and delete ANY account and subcollection records", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  // Admin creates another student account
  await assertSucceeds(
    adminDb.collection("accounts").doc("stu_maya").set(makeAccount("unclaimed", "maya@apex.edu", "STUDENT"))
  );

  // Admin lists all accounts unfiltered
  await assertSucceeds(adminDb.collection("accounts").get());

  // Admin updates student account batch and role
  await assertSucceeds(
    adminDb.collection("accounts").doc("stu_maya").update({
      batchName: "NEET Nova B2",
      rollNumber: "APX-2026-118",
      updatedAt: pastDate(500),
    })
  );

  // Admin adds & deletes subject, material, fee, notice under student account
  const ts = pastDate(2000);
  await assertSucceeds(
    adminDb.collection("accounts").doc("stu_maya").collection("subjects").doc("sub_phy").set({
      name: "Physics",
      code: "PHY-101",
      faculty: "Dr. Mehta",
      room: "Hall B",
      attendedClasses: 18,
      totalClasses: 22,
      colorKey: "CYAN",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    adminDb.collection("accounts").doc("stu_maya").collection("fees").doc("fee_1").set({
      title: "Quarter 1 Tuition",
      amount: 12000,
      dueDate: "Jan 15, 2027",
      paidDate: "",
      status: "PENDING",
      receiptNo: "",
      paymentMode: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    adminDb.collection("accounts").doc("stu_maya").collection("subjects").doc("sub_phy").delete()
  );
  await assertSucceeds(
    adminDb.collection("accounts").doc("stu_maya").collection("fees").doc("fee_1").delete()
  );

  // Admin deletes student account
  await assertSucceeds(adminDb.collection("accounts").doc("stu_maya").delete());
});

test("Student subcollection actions: bookmark material, mark notice read, log focus session", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const ts = pastDate(3000);

  await assertSucceeds(
    aliceDb.collection("accounts").doc(ALICE_UID).collection("materials").doc("mat_1").set({
      title: "Electrostatics Formula Deck",
      subject: "Physics",
      category: "FORMULA",
      fileSizeLabel: "2.4 MB",
      uploadedBy: "Dr. Mehta",
      dateLabel: "Dec 28, 2026",
      summaryText: "Coulomb law, Gauss theorem, dipole potential formulas.",
      downloaded: false,
      bookmarked: false,
      reviewed: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Allowed partial update on material flags
  await assertSucceeds(
    aliceDb.collection("accounts").doc(ALICE_UID).collection("materials").doc("mat_1").update({
      bookmarked: true,
      downloaded: true,
      updatedAt: pastDate(500),
    })
  );

  // Forbidden content tampering by student
  await assertFails(
    aliceDb.collection("accounts").doc(ALICE_UID).collection("materials").doc("mat_1").update({
      title: "Tampered",
      updatedAt: pastDate(500),
    })
  );

  // Student cannot delete materials
  await assertFails(
    aliceDb.collection("accounts").doc(ALICE_UID).collection("materials").doc("mat_1").delete()
  );

  // Allowed focus session create
  await assertSucceeds(
    aliceDb.collection("accounts").doc(ALICE_UID).collection("focusSessions").doc("fs_1").set({
      subjectName: "Physics",
      durationMinutes: 25,
      modeLabel: "Pomodoro 25m",
      dayLabel: "Wed",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});
