const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const STUDENT_A = "stu_aarav_123456";
const STUDENT_B = "stu_rohan_789012";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
}

function validUserPayload(uid, overrides = {}) {
  const ts = pastDate(5000);
  return {
    userId: uid,
    rollNumber: "CM-2026-1024",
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

test("Default-deny blocks arbitrary unknown collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("unknown_secret").doc("doc_1").get());
  await assertFails(db.collection("unknown_secret").doc("doc_1").set({ foo: "bar" }));
  await assertFails(db.collection("live_state").get());
  await assertFails(db.collection("app_config").get());
});

test("Direct student enrollment succeeds with strict schema and blocks privilege escalation on create", async () => {
  const db = testEnv.unauthenticatedContext().firestore();

  // Valid enrollment succeeds
  await assertSucceeds(db.collection("users").doc(STUDENT_A).set(validUserPayload(STUDENT_A)));

  // Admin Vault list query succeeds
  await assertSucceeds(db.collection("users").get());

  // Self-assigning admin role or unlocked courses on create is denied
  await assertFails(db.collection("users").doc(STUDENT_B).set(validUserPayload(STUDENT_B, { role: "admin" })));
  await assertFails(db.collection("users").doc(STUDENT_B).set(validUserPayload(STUDENT_B, { unlockedCourseIds: ["python_3"] })));

  // Invalid age, tampered future timestamp, or extra shadow field denied
  await assertFails(db.collection("users").doc(STUDENT_B).set(validUserPayload(STUDENT_B, { age: 2 })));
  await assertFails(db.collection("users").doc(STUDENT_B).set(validUserPayload(STUDENT_B, { createdAt: new Date(Date.now() + 60000) })));
  await assertFails(db.collection("users").doc(STUDENT_B).set(validUserPayload(STUDENT_B, { hackFlag: true })));

  // Valid partial update succeeds (profile edit + admin unlock)
  await assertSucceeds(db.collection("users").doc(STUDENT_A).update({
    bio: "Cyber Security learner",
    languageCode: "hi",
    updatedAt: pastDate(1000),
    lastActiveAt: pastDate(1000),
  }));

  // Immutable createdAt mutation denied
  await assertFails(db.collection("users").doc(STUDENT_A).update({
    createdAt: pastDate(100),
    updatedAt: pastDate(100),
  }));
});

test("UPI payment requests enforce 12-digit UTR regex and pending initial status", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const ts = pastDate();

  await assertSucceeds(db.collection("payment_requests").doc("pay_1").set({
    userId: STUDENT_A,
    userName: "Aarav Verma",
    studentRollNumber: "CM-2026-1024",
    studentPhone: "9876543210",
    studentEmail: "aarav@example.com",
    courseId: "python_3",
    courseTitle: "Python 3 Mastery",
    amountInr: 4999,
    utrNumber: "123456789012",
    status: "pending",
    createdAt: ts,
    updatedAt: ts,
  }));

  // Bad UTR rejected
  await assertFails(db.collection("payment_requests").doc("pay_bad_utr").set({
    userId: STUDENT_A,
    userName: "Aarav Verma",
    courseId: "python_3",
    courseTitle: "Python 3 Mastery",
    amountInr: 4999,
    utrNumber: "ABC123",
    status: "pending",
    createdAt: ts,
    updatedAt: ts,
  }));

  // Self-approved status on create rejected
  await assertFails(db.collection("payment_requests").doc("pay_cheat").set({
    userId: STUDENT_A,
    userName: "Aarav Verma",
    courseId: "python_3",
    courseTitle: "Python 3 Mastery",
    amountInr: 4999,
    utrNumber: "123456789012",
    status: "approved",
    createdAt: ts,
    updatedAt: ts,
  }));

  // Scoped student query and admin list succeed
  await assertSucceeds(db.collection("payment_requests").where("userId", "==", STUDENT_A).get());
  await assertSucceeds(db.collection("payment_requests").get());
});

test("Public profiles, courses, announcements, community posts, and global chat enforce query filters and schema", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const ts = pastDate();

  await assertSucceeds(db.collection("public_profiles").doc(STUDENT_A).set({
    userId: STUDENT_A,
    rollNumber: "CM-2026-1024",
    name: "Aarav Verma",
    nameLower: "aarav verma",
    bio: "Ethical hacker",
    avatarBase64: "",
    streakDays: 1,
    completedCount: 0,
    visibility: "public",
    updatedAt: ts,
  }));
  await assertSucceeds(db.collection("public_profiles").where("visibility", "==", "public").get());
  await assertFails(db.collection("public_profiles").get());

  await assertSucceeds(db.collection("courses").where("published", "==", true).get());
  await assertSucceeds(db.collection("announcements").where("active", "==", true).get());

  await assertSucceeds(db.collection("global_chat").doc("msg_1").set({
    roomId: "global",
    senderId: STUDENT_A,
    triggeredByUid: STUDENT_A,
    senderName: "Aarav Verma",
    senderRollNumber: "CM-2026-1024",
    senderAvatarBase64: "",
    aiBot: false,
    botModelLabel: "",
    messageType: "TEXT",
    text: "Hello Cyber Mind!",
    attachmentName: "",
    attachmentMime: "",
    attachmentBase64: "",
    createdAt: ts,
  }));
  await assertSucceeds(db.collection("global_chat").where("roomId", "==", "global").get());
  await assertFails(db.collection("global_chat").get());
});

test("YouTube videos, Instagram profile fields, live online presence, XP stats, and custom live room URL validate cleanly", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const ts = pastDate(3000);

  // Extended student profile with Instagram fields & presence
  await assertSucceeds(db.collection("users").doc(STUDENT_A).set(validUserPayload(STUDENT_A, {
    username: "aarav_cyber",
    websiteUrl: "https://github.com/aarav",
    skills: ["Ethical Hacking", "Python", "Linux"],
    onlineNow: true,
    xpPoints: 120,
    focusMinutes: 50,
    studyDates: ["2026-12-07"],
  })));

  // Extended public profile for live leaderboard
  await assertSucceeds(db.collection("public_profiles").doc(STUDENT_A).set({
    userId: STUDENT_A,
    rollNumber: "CM-2026-1024",
    name: "Aarav Verma",
    username: "aarav_cyber",
    nameLower: "aarav verma",
    bio: "Cyber learner",
    websiteUrl: "https://github.com/aarav",
    skills: ["Ethical Hacking"],
    avatarBase64: "",
    onlineNow: true,
    dayLevel: 6,
    xpPoints: 120,
    focusMinutes: 50,
    streakDays: 6,
    completedCount: 1,
    visibility: "public",
    updatedAt: ts,
    lastActiveAt: ts,
  }));

  // YouTube video create, active list query, and invalid payload rejection
  await assertSucceeds(db.collection("youtube_videos").doc("yt_1").set({
    videoId: "dQw4w9WgXcQ",
    youtubeUrl: "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
    thumbnailUrl: "https://img.youtube.com/vi/dQw4w9WgXcQ/hqdefault.jpg",
    title: "Ethical Hacking Full Lab Setup",
    description: "Step by step Kali Linux tutorial",
    category: "Cyber Security",
    active: true,
    authorName: "Ravinder Shrma",
    createdAt: ts,
  }));
  await assertSucceeds(db.collection("youtube_videos").where("active", "==", true).get());
  await assertFails(db.collection("youtube_videos").get());
  await assertFails(db.collection("youtube_videos").doc("yt_bad").set({
    videoId: "bad",
    youtubeUrl: "short",
    thumbnailUrl: "",
    title: "x",
    description: "",
    category: "AI",
    active: true,
    authorName: "Ravinder Shrma",
    createdAt: ts,
  }));

  // Live state with customRoomUrl succeeds
  await assertSucceeds(db.collection("live_state").doc("current").set({
    liveActive: true,
    sessionId: "live_123456",
    title: "Live Python & Hacking Class",
    roomName: "CyberMindRoom123",
    customRoomUrl: "https://vdo.ninja/?room=CyberMindRoom123",
    hostName: "Ravinder Shrma",
    broadcastText: "Join now!",
    broadcastId: "ring_123456",
    updatedAt: ts,
  }));
});

test("Device installs, Instagram follow arrays, and 1-to-1 private DM threads validate cleanly", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const ts = pastDate(3000);

  // Device install registration & Admin listing
  await assertSucceeds(db.collection("device_installs").doc("dev_phone_1").set({
    deviceId: "dev_phone_1",
    deviceModel: "Samsung SM-A546E",
    androidVersion: "Android 14",
    appVersion: "1.0",
    enrolled: true,
    studentId: STUDENT_A,
    studentName: "Aarav Verma",
    studentRollNumber: "CM-2026-1024",
    onlineNow: true,
    firstInstalledAt: ts,
    lastOpenedAt: ts,
  }));
  await assertSucceeds(db.collection("device_installs").get());
  await assertFails(db.collection("device_installs").doc("dev_phone_1").update({
    firstInstalledAt: pastDate(100),
    lastOpenedAt: pastDate(100),
  }));

  // Public profile with followerIds & followingIds
  await assertSucceeds(db.collection("public_profiles").doc(STUDENT_A).set({
    userId: STUDENT_A,
    rollNumber: "CM-2026-1024",
    name: "Aarav Verma",
    nameLower: "aarav verma",
    bio: "Cyber learner",
    avatarBase64: "",
    followerIds: [STUDENT_B],
    followingIds: [STUDENT_B],
    streakDays: 2,
    completedCount: 0,
    visibility: "public",
    updatedAt: ts,
  }));

  // Private 1-to-1 DM thread and messages
  const threadId = `dm_${STUDENT_A}_${STUDENT_B}`;
  await assertSucceeds(db.collection("dm_threads").doc(threadId).set({
    threadId,
    participantIds: [STUDENT_A, STUDENT_B],
    userAId: STUDENT_A,
    userAName: "Aarav Verma",
    userARoll: "CM-2026-1024",
    userAAvatar: "",
    userBId: STUDENT_B,
    userBName: "Rohan Singh",
    userBRoll: "CM-2026-2048",
    userBAvatar: "",
    lastMessageText: "Hi bro, joined Cyber Mind!",
    lastSenderId: STUDENT_A,
    updatedAt: ts,
  }));
  await assertSucceeds(db.collection("dm_threads").where("participantIds", "array-contains", STUDENT_A).get());

  await assertSucceeds(
    db.collection("dm_threads").doc(threadId).collection("messages").doc("m_1").set({
      threadId,
      senderId: STUDENT_A,
      senderName: "Aarav Verma",
      text: "Hi bro, joined Cyber Mind!",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    db.collection("dm_threads").doc(threadId).collection("messages").where("threadId", "==", threadId).get()
  );
  await assertFails(
    db.collection("dm_threads").doc(threadId).collection("messages").doc("m_bad").set({
      threadId: "wrong_thread",
      senderId: STUDENT_A,
      senderName: "Aarav Verma",
      text: "Spoof",
      createdAt: ts,
    })
  );
});


