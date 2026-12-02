const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_jubayer";
const USER_ALICE = "user_alice";
const USER_BOB = "user_bob";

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

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: "heyiamjubayer@gmail.com",
    email_verified: true,
  });
}

test("PublicPortalConfig: non-admin cannot write or list, client can get live_directory only", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(USER_ALICE, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = adminContext().firestore();

  const past = new Date(Date.now() - 2000);
  const validConfig = {
    updatedByUid: ADMIN_UID,
    version: 1,
    appNameBn: "স্মার্ট সেবা বিডি",
    appNameEn: "Smart Seba BD",
    taglineBn: "সকল সরকারি সেবা হাতের মুঠোয়",
    taglineEn: "All Govt Services at Your Fingertips",
    banglaFontKey: "hind_siliguri",
    englishFontKey: "plus_jakarta_sans",
    deletedKeys: [],
    createdAt: past,
    updatedAt: past,
  };

  await assertFails(
    unauthDb.collection("public_portal_config").doc("live_directory").set({
      ...validConfig,
      updatedByUid: "anon",
    })
  );
  await assertFails(
    aliceDb.collection("public_portal_config").doc("live_directory").set({
      ...validConfig,
      updatedByUid: USER_ALICE,
    })
  );
  await assertFails(aliceDb.collection("public_portal_config").get());

  // Admin write succeeds
  await assertSucceeds(
    adminDb.collection("public_portal_config").doc("live_directory").set(validConfig)
  );

  // Public get of live_directory succeeds; get of arbitrary docId fails
  await assertSucceeds(unauthDb.collection("public_portal_config").doc("live_directory").get());
  await assertFails(unauthDb.collection("public_portal_config").doc("other_doc").get());
  await assertFails(unauthDb.collection("public_portal_config").get());

  // Partial font update succeeds for admin
  await assertSucceeds(
    adminDb.collection("public_portal_config").doc("live_directory").update({
      banglaFontKey: "baloo_da_2",
      englishFontKey: "inter",
      version: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow update with extra ghost key or invalid font fails
  await assertFails(
    adminDb.collection("public_portal_config").doc("live_directory").update({
      banglaFontKey: "baloo_da_2",
      ghostField: "hack",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    adminDb.collection("public_portal_config").doc("live_directory").update({
      banglaFontKey: "comic_sans",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Email spoofing: unverified admin email is rejected", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: "heyiamjubayer@gmail.com",
    email_verified: false,
  }).firestore();

  const past = new Date(Date.now() - 2000);
  await assertFails(
    spoofDb.collection("public_portal_config").doc("live_directory").set({
      updatedByUid: "spoof_uid",
      version: 1,
      banglaFontKey: "noto_sans_bengali",
      englishFontKey: "plus_jakarta_sans",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("PublicPortalEntries: active filter query succeeds, unfiltered list fails, non-admin write fails", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(USER_ALICE, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  const past = new Date(Date.now() - 2000);
  const entryPayload = {
    entryType: "website",
    entityId: "site_custom_1",
    parentId: "cat_essential",
    titleBn: "নতুন পোর্টাল",
    titleEn: "New Portal",
    url: "https://bangladesh.gov.bd",
    keywords: ["portal", "bd"],
    popular: true,
    officeDirectory: false,
    active: true,
    updatedByUid: ADMIN_UID,
    createdAt: past,
    updatedAt: past,
  };

  await assertFails(
    aliceDb.collection("public_portal_entries").doc("website_site_custom_1").set({
      ...entryPayload,
      updatedByUid: USER_ALICE,
    })
  );
  await assertSucceeds(
    adminDb.collection("public_portal_entries").doc("website_site_custom_1").set(entryPayload)
  );

  // Filtered query succeeds, unfiltered query fails for non-admin
  await assertSucceeds(
    unauthDb.collection("public_portal_entries").where("active", "==", true).get()
  );
  await assertFails(unauthDb.collection("public_portal_entries").get());
  await assertFails(aliceDb.collection("public_portal_entries").get());

  // Admin cannot mutate immutable entityId or createdAt
  await assertFails(
    adminDb.collection("public_portal_entries").doc("website_site_custom_1").update({
      entityId: "tampered_id",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Users collection: strict owner isolation & PII protection", async () => {
  const aliceDb = testEnv.authenticatedContext(USER_ALICE, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(USER_BOB, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  const past = new Date(Date.now() - 2000);
  await assertSucceeds(
    aliceDb.collection("users").doc(USER_ALICE).set({
      userId: USER_ALICE,
      email: "alice@example.com",
      displayName: "Alice",
      banglaFontKey: "noto_sans_bengali",
      englishFontKey: "roboto",
      pinnedIds: ["bank_bb"],
      bookmarkedIds: ["nid_service"],
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob & unauthenticated cannot read/write Alice's user doc or list users
  await assertFails(bobDb.collection("users").doc(USER_ALICE).get());
  await assertFails(bobDb.collection("users").doc(USER_ALICE).update({ displayName: "Hacked" }));
  await assertFails(unauthDb.collection("users").doc(USER_ALICE).get());
  await assertFails(aliceDb.collection("users").get());

  // Alice can update her fonts
  await assertSucceeds(
    aliceDb.collection("users").doc(USER_ALICE).update({
      banglaFontKey: "tiro_bangla",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Admins registry: non-bootstrapped user cannot self-escalate", async () => {
  const aliceDb = testEnv.authenticatedContext(USER_ALICE, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = adminContext().firestore();

  const past = new Date(Date.now() - 2000);
  await assertFails(
    aliceDb.collection("admins").doc(USER_ALICE).set({
      uid: USER_ALICE,
      role: "admin",
      grantedByUid: USER_ALICE,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    adminDb.collection("admins").doc(USER_ALICE).set({
      uid: USER_ALICE,
      role: "admin",
      grantedByUid: ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );
});
