const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_UID = "owner_shingha";
const OWNER_EMAIL = "shinghadebajit0@gmail.com";
const CUSTOMER_UID = "customer_123";
const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function ownerDb() {
  return testEnv
    .authenticatedContext(OWNER_UID, { email: OWNER_EMAIL, email_verified: true })
    .firestore();
}

function spoofedOwnerDb() {
  return testEnv
    .authenticatedContext("spoof_uid", { email: OWNER_EMAIL, email_verified: false })
    .firestore();
}

function customerDb() {
  return testEnv
    .authenticatedContext(CUSTOMER_UID, { email: "customer@example.com", email_verified: true })
    .firestore();
}

function validRates(uid = OWNER_UID) {
  return {
    gold22kPerGram: 7650.0,
    gold18kPerGram: 6260.0,
    gold9kPerGram: 3130.0,
    silverPerGram: 98.0,
    makingNoteEn: "Rates exclude GST",
    makingNoteAs: "দৰত জিএছটি অন্তৰ্ভুক্ত নহয়",
    updatedBy: uid,
    updatedAt: new Date(Date.now() - 1000),
  };
}

function validItem(uid = OWNER_UID) {
  const ts = new Date(Date.now() - 2000);
  return {
    titleEn: "Assamese Bridal Golpota",
    titleAs: "অসমীয়া গলপতা হাৰ",
    descriptionEn: "Handcrafted 22K hallmark gold necklace.",
    descriptionAs: "হাতে গঢ়া ২২ কেৰেট হলমাৰ্ক সোণৰ হাৰ।",
    category: "BRIDAL",
    metalPurity: "GOLD_22K",
    weightGrams: 32.5,
    makingCharge: 18500.0,
    stoneCharge: 4200.0,
    stoneDetailsEn: "Ruby accents",
    stoneDetailsAs: "ৰুবী পাথৰ",
    imagePreset: "GOLD_NECKLACE",
    featured: true,
    available: true,
    ownerUid: uid,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validStoreInfo(uid = OWNER_UID) {
  return {
    nameEn: "Shingha Jewellery",
    nameAs: "সিংহ জুৱেলৰী",
    establishedYear: 1925,
    addressEn: "Main Road, Fancy Bazar, Guwahati, Assam - 781001",
    addressAs: "মেইন ৰোড, ফেন্সী বজাৰ, গুৱাহাটী, অসম - ৭৮১০০১",
    hoursEn: "Mon–Sat: 10:30 AM – 8:00 PM",
    hoursAs: "সোম–শনি: পুৱা ১০:৩০ – নিশা ৮:০০",
    phone: "+91 361 254 1925",
    taglineEn: "Finest gold, silver, diamond jewellery & precious stones since 1925.",
    taglineAs: "আমাৰ ইয়াত সৰ্বোত্তম গুণৰ সোণ, ৰূপ আৰু হীৰাৰ অলংকাৰৰ সৈতে বহুমূলীয়া পাথৰ পোৱা যায়।",
    updatedBy: uid,
    updatedAt: new Date(Date.now() - 1000),
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Verified owner can publish and update metal_rates/current", async () => {
  const db = ownerDb();
  await assertSucceeds(db.collection("metal_rates").doc("current").set(validRates()));
  await assertSucceeds(
    db.collection("metal_rates").doc("current").update({
      gold22kPerGram: 7720.0,
      updatedBy: OWNER_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Customers and unauthenticated users can read live rates
  await assertSucceeds(testEnv.unauthenticatedContext().firestore().collection("metal_rates").doc("current").get());
  await assertSucceeds(customerDb().collection("metal_rates").doc("current").get());
  // Deleting rates is denied even for owner
  await assertFails(db.collection("metal_rates").doc("current").delete());
});

test("Customers, unauthenticated users, and spoofed unverified emails cannot write rates or catalogue", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("metal_rates").doc("current").set(validRates("anon")));
  await assertFails(customerDb().collection("metal_rates").doc("current").set(validRates(CUSTOMER_UID)));
  await assertFails(spoofedOwnerDb().collection("metal_rates").doc("current").set(validRates("spoof_uid")));

  await assertFails(customerDb().collection("catalogue").doc("item_1").set(validItem(CUSTOMER_UID)));
  await assertFails(spoofedOwnerDb().collection("catalogue").doc("item_1").set(validItem("spoof_uid")));
  await assertFails(unauthDb.collection("store_info").doc("main").set(validStoreInfo("anon")));
});

test("Owner catalogue CRUD, shadow fields, immutable createdAt, and future timestamps", async () => {
  const db = ownerDb();
  await assertSucceeds(db.collection("catalogue").doc("golpota_1").set(validItem()));

  // Extra @DocumentId 'id' key must fail
  await assertFails(db.collection("catalogue").doc("golpota_2").set({ ...validItem(), id: "golpota_2" }));
  // Shadow ghost field must fail
  await assertFails(db.collection("catalogue").doc("golpota_3").set({ ...validItem(), isVerified: true }));
  // Future timestamp must fail
  await assertFails(
    db.collection("catalogue").doc("golpota_4").set({
      ...validItem(),
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Valid partial update preserving createdAt
  await assertSucceeds(
    db.collection("catalogue").doc("golpota_1").update({
      titleEn: "Royal Assamese Golpota",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Mutating createdAt must fail
  await assertFails(
    db.collection("catalogue").doc("golpota_1").update({
      createdAt: new Date(Date.now() - 300),
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Customer can list available == true items, cannot list unfiltered
  await assertSucceeds(customerDb().collection("catalogue").where("available", "==", true).get());
  await assertFails(customerDb().collection("catalogue").get());

  // Customer cannot delete; owner can delete
  await assertFails(customerDb().collection("catalogue").doc("golpota_1").delete());
  await assertSucceeds(db.collection("catalogue").doc("golpota_1").delete());
});

test("Store info owner-only writes and public read", async () => {
  const db = ownerDb();
  await assertSucceeds(db.collection("store_info").doc("main").set(validStoreInfo()));
  await assertSucceeds(testEnv.unauthenticatedContext().firestore().collection("store_info").doc("main").get());
  await assertFails(customerDb().collection("store_info").doc("main").update({ phone: "000" }));
});

test("Per-user preferences strictly isolated and admin self-grant blocked", async () => {
  const cDb = customerDb();
  await assertSucceeds(
    cDb.collection("users").doc(CUSTOMER_UID).set({
      userId: CUSTOMER_UID,
      language: "AS",
      savedBudget: 75000,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Cross-user read/write blocked
  await assertFails(ownerDb().collection("users").doc(CUSTOMER_UID).get());
  await assertFails(cDb.collection("users").doc("other_uid").set({
    userId: "other_uid",
    language: "EN",
    savedBudget: 50000,
    updatedAt: new Date(Date.now() - 500),
  }));
  // Self-grant admin blocked
  await assertFails(cDb.collection("admins").doc(CUSTOMER_UID).set({ role: "admin" }));
});
