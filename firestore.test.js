const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const STUDENT_A = "student_a_123";
const STUDENT_B = "student_b_456";
const ADMIN_UID = "founder_admin_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
}

function validUserPayload(uid, overrides = {}) {
  const ts = pastDate(5000);
  return {
    userId: uid,
    name: "Aarav Verma",
    age: 20,
    email: "aarav@example.com",
    phone: "9876543210",
    bio: "Learning Ethical Hacking",
    avatarBase64: "",
    languageCode: "system",
    role: "student",
    blocked: false,
    streakDays: 1,
    lastStudyDate: "2026-12-07",
    unlockedCourseIds: [],
    completedCourseIds: [],
    createdAt: ts,
    updatedAt: ts,
    lastActiveAt: ts,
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

test("Unauthenticated users are denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(STUDENT_A).get());
  await assertFails(unauth.collection("public_profiles").where("visibility", "==", "public").get());
  await assertFails(unauth.collection("courses").where("published", "==", true).get());
  await assertFails(unauth.collection("live_state").doc("current").get());
  await assertFails(unauth.collection("payment_requests").doc("req_1").set({
    userId: STUDENT_A,
    userName: "Fake",
    courseId: "python_3",
    courseTitle: "Python 3",
    amountInr: 4999,
    utrNumber: "123456789012",
    status: "pending",
    createdAt: pastDate(),
    updatedAt: pastDate(),
  }));
});

test("Student profile isolation, anti-privilege-escalation, and partial update", async () => {
  const studentA = testEnv.authenticatedContext(STUDENT_A, { email: "aarav@example.com", email_verified: true }).firestore();
  const studentB = testEnv.authenticatedContext(STUDENT_B, { email: "rohan@example.com", email_verified: true }).firestore();

  // Valid create succeeds
  await assertSucceeds(studentA.collection("users").doc(STUDENT_A).set(validUserPayload(STUDENT_A)));

  // Student cannot self-assign admin role or unlock paid courses on create
  await assertFails(studentB.collection("users").doc(STUDENT_B).set(validUserPayload(STUDENT_B, { role: "admin" })));
  await assertFails(studentB.collection("users").doc(STUDENT_B).set(validUserPayload(STUDENT_B, { unlockedCourseIds: ["python_3"] })));

  // Cross-user PII read & list denied
  await assertFails(studentB.collection("users").doc(STUDENT_A).get());
  await assertFails(studentB.collection("users").get());

  // Valid partial update succeeds
  await assertSucceeds(studentA.collection("users").doc(STUDENT_A).update({
    bio: "CEH aspirant",
    languageCode: "hi",
    updatedAt: pastDate(1000),
    lastActiveAt: pastDate(1000),
  }));

  // Shadow update & self-unlock denied
  await assertFails(studentA.collection("users").doc(STUDENT_A).update({
    unlockedCourseIds: ["python_3"],
    updatedAt: pastDate(500),
  }));
  await assertFails(studentA.collection("users").doc(STUDENT_A).update({
    role: "admin",
    updatedAt: pastDate(500),
  }));
  await assertFails(studentA.collection("users").doc(STUDENT_A).update({
    ghostField: true,
    updatedAt: pastDate(500),
  }));
});

test("Admin email spoofing (email_verified: false) is rejected; verified founder admin succeeds", async () => {
  const spoofedAdmin = testEnv.authenticatedContext("attacker_1", {
    email: "ravindershrma008@gmail.com",
    email_verified: false,
  }).firestore();
  const verifiedAdmin = testEnv.authenticatedContext(ADMIN_UID, {
    email: "ravindershrma008@gmail.com",
    email_verified: true,
  }).firestore();

  const livePayload = {
    liveActive: true,
    sessionId: "sess_101",
    title: "Ethical Hacking Live Lab",
    roomName: "CyberMindLive_sess_101",
    hostName: "Ravinder Shrma",
    broadcastText: "Class starting now!",
    broadcastId: "b_101",
    updatedAt: pastDate(1000),
  };

  await assertFails(spoofedAdmin.collection("live_state").doc("current").set(livePayload));
  await assertSucceeds(verifiedAdmin.collection("live_state").doc("current").set(livePayload));
});

test("Public profiles & community posts enforce visibility filter and ownership", async () => {
  const studentA = testEnv.authenticatedContext(STUDENT_A).firestore();
  const studentB = testEnv.authenticatedContext(STUDENT_B).firestore();

  await assertSucceeds(studentA.collection("public_profiles").doc(STUDENT_A).set({
    userId: STUDENT_A,
    name: "Aarav Verma",
    nameLower: "aarav verma",
    bio: "Cyber learner",
    avatarBase64: "",
    streakDays: 3,
    completedCount: 1,
    visibility: "public",
    updatedAt: pastDate(1000),
  }));

  // Filtered query matches rule; unfiltered fails
  await assertSucceeds(studentB.collection("public_profiles").where("visibility", "==", "public").get());
  await assertFails(studentB.collection("public_profiles").get());

  // Community post create & delete rules
  await assertSucceeds(studentA.collection("community_posts").doc("post_1").set({
    authorId: STUDENT_A,
    authorName: "Aarav Verma",
    authorAvatarBase64: "",
    content: "How to use Nmap safely in lab?",
    topicTag: "Cyber Security",
    visibility: "public",
    createdAt: pastDate(1000),
  }));
  await assertSucceeds(studentB.collection("community_posts").where("visibility", "==", "public").get());
  await assertFails(studentB.collection("community_posts").doc("post_1").delete());

  // Verified admin can moderate & delete any community post
  const admin = testEnv.authenticatedContext(ADMIN_UID, {
    email: "ravindershrma008@gmail.com",
    email_verified: true,
  }).firestore();
  await assertSucceeds(admin.collection("community_posts").doc("post_1").delete());
});

test("UPI Payment requests enforce 12-digit UTR, student isolation, and Admin approval", async () => {
  const studentA = testEnv.authenticatedContext(STUDENT_A).firestore();
  const studentB = testEnv.authenticatedContext(STUDENT_B).firestore();
  const admin = testEnv.authenticatedContext(ADMIN_UID, {
    email: "ravindershrma008@gmail.com",
    email_verified: true,
  }).firestore();

  // Invalid UTR (not 12 digits) rejected
  await assertFails(studentA.collection("payment_requests").doc("pay_bad").set({
    userId: STUDENT_A,
    userName: "Aarav",
    courseId: "python_3",
    courseTitle: "Python 3",
    amountInr: 4999,
    utrNumber: "12345",
    status: "pending",
    createdAt: pastDate(1000),
    updatedAt: pastDate(1000),
  }));

  // Student cannot submit already-approved status
  await assertFails(studentA.collection("payment_requests").doc("pay_cheat").set({
    userId: STUDENT_A,
    userName: "Aarav",
    courseId: "python_3",
    courseTitle: "Python 3",
    amountInr: 4999,
    utrNumber: "123456789012",
    status: "approved",
    createdAt: pastDate(1000),
    updatedAt: pastDate(1000),
  }));

  // Valid pending request succeeds
  await assertSucceeds(studentA.collection("payment_requests").doc("pay_1").set({
    userId: STUDENT_A,
    userName: "Aarav",
    courseId: "python_3",
    courseTitle: "Python 3",
    amountInr: 4999,
    utrNumber: "123456789012",
    status: "pending",
    createdAt: pastDate(2000),
    updatedAt: pastDate(2000),
  }));

  // Student A can list own requests; Student B cannot; unfiltered list fails for student
  await assertSucceeds(studentA.collection("payment_requests").where("userId", "==", STUDENT_A).get());
  await assertFails(studentB.collection("payment_requests").where("userId", "==", STUDENT_A).get());
  await assertFails(studentA.collection("payment_requests").get());

  // Admin can list all and approve
  await assertSucceeds(admin.collection("payment_requests").get());
  await assertSucceeds(admin.collection("payment_requests").doc("pay_1").update({
    status: "approved",
    updatedAt: pastDate(500),
  }));
});

test("Course progress subcollection & Live class attendance + messages work cleanly", async () => {
  const studentA = testEnv.authenticatedContext(STUDENT_A).firestore();
  const studentB = testEnv.authenticatedContext(STUDENT_B).firestore();

  // Course progress subcollection
  await assertSucceeds(
    studentA.collection("users").doc(STUDENT_A).collection("progress").doc("ai_course").set({
      courseId: "ai_course",
      completedLessonIds: ["l1", "l2"],
      quizBestScore: 100,
      quizPassed: true,
      certificateId: "CM-CERT-AI-001",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(studentA.collection("users").doc(STUDENT_A).collection("progress").get());
  await assertFails(studentB.collection("users").doc(STUDENT_A).collection("progress").get());

  // Live class attendance & messages
  await assertSucceeds(
    studentA.collection("live_sessions").doc("sess_1").collection("attendees").doc(STUDENT_A).set({
      userId: STUDENT_A,
      sessionId: "sess_1",
      name: "Aarav",
      activeNow: true,
      joinedAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );
  await assertSucceeds(
    studentB.collection("live_sessions").doc("sess_1").collection("attendees").where("sessionId", "==", "sess_1").get()
  );
  await assertSucceeds(
    studentA.collection("live_sessions").doc("sess_1").collection("messages").doc("msg_1").set({
      sessionId: "sess_1",
      senderId: STUDENT_A,
      senderName: "Aarav",
      text: "Sir please explain SQL injection lab!",
      createdAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    studentB.collection("live_sessions").doc("sess_1").collection("messages").where("sessionId", "==", "sess_1").get()
  );
});

test("v2 Global Chat, AI Bot replies, Student Document Vault, and Feed Likes/Comments enforce strict rules", async () => {
  const studentA = testEnv.authenticatedContext(STUDENT_A).firestore();
  const studentB = testEnv.authenticatedContext(STUDENT_B).firestore();
  const admin = testEnv.authenticatedContext(ADMIN_UID, {
    email: "ravindershrma008@gmail.com",
    email_verified: true,
  }).firestore();

  // Private student document vault (Resume/PDF)
  await assertSucceeds(
    studentA.collection("users").doc(STUDENT_A).collection("documents").doc("doc_resume_1").set({
      docId: "doc_resume_1",
      userId: STUDENT_A,
      title: "My Cyber Security Resume",
      docType: "RESUME",
      fileName: "aarav_resume.pdf",
      mimeType: "application/pdf",
      fileBase64: "JVBERi0xLjQK",
      sizeKb: 12,
      createdAt: pastDate(1000),
    })
  );
  await assertFails(studentB.collection("users").doc(STUDENT_A).collection("documents").get());
  await assertSucceeds(admin.collection("users").doc(STUDENT_A).collection("documents").get());

  // Global chat user message + AI Bot auto-reply triggered by user
  await assertSucceeds(
    studentA.collection("global_chat").doc("gmsg_1").set({
      roomId: "global",
      senderId: STUDENT_A,
      triggeredByUid: STUDENT_A,
      senderName: "Aarav Verma",
      senderRollNumber: "CM-2026-1001",
      senderAvatarBase64: "",
      aiBot: false,
      botModelLabel: "",
      messageType: "TEXT",
      text: "@ai Explain Nmap SYN scan!",
      attachmentName: "",
      attachmentMime: "",
      attachmentBase64: "",
      createdAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    studentA.collection("global_chat").doc("gmsg_ai_1").set({
      roomId: "global",
      senderId: "bot_radha_ai",
      triggeredByUid: STUDENT_A,
      senderName: "Radha Cyber AI",
      senderRollNumber: "AI-BOT",
      senderAvatarBase64: "",
      aiBot: true,
      botModelLabel: "Gemini 4 Hydrogen",
      messageType: "TEXT",
      text: "Nmap -sS performs a stealth TCP SYN half-open scan.",
      attachmentName: "",
      attachmentMime: "",
      attachmentBase64: "",
      createdAt: pastDate(500),
    })
  );
  // Spoofing another user's message fails
  await assertFails(
    studentB.collection("global_chat").doc("gmsg_spoof").set({
      roomId: "global",
      senderId: STUDENT_A,
      triggeredByUid: STUDENT_B,
      senderName: "Fake",
      senderRollNumber: "CM-2026-9999",
      senderAvatarBase64: "",
      aiBot: false,
      botModelLabel: "",
      messageType: "TEXT",
      text: "Impersonation attempt",
      attachmentName: "",
      attachmentMime: "",
      attachmentBase64: "",
      createdAt: pastDate(500),
    })
  );
  await assertSucceeds(studentB.collection("global_chat").where("roomId", "==", "global").get());

  // Instagram-style feed post like & comment
  await assertSucceeds(
    studentA.collection("community_posts").doc("post_insta_1").set({
      authorId: STUDENT_A,
      authorName: "Aarav Verma",
      authorRollNumber: "CM-2026-1001",
      authorAvatarBase64: "",
      content: "Completed SQLi lab today!",
      imageBase64: "",
      topicTag: "Ethical Hacking",
      likedByUserIds: [],
      visibility: "public",
      createdAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    studentB.collection("community_posts").doc("post_insta_1").update({
      likedByUserIds: [STUDENT_B],
    })
  );
  await assertFails(
    studentB.collection("community_posts").doc("post_insta_1").update({
      content: "Hacked content",
    })
  );
  await assertSucceeds(
    studentB.collection("community_posts").doc("post_insta_1").collection("comments").doc("c_1").set({
      postId: "post_insta_1",
      authorId: STUDENT_B,
      authorName: "Rohan",
      authorRollNumber: "CM-2026-1002",
      text: "Awesome work bhai!",
      createdAt: pastDate(500),
    })
  );
});

