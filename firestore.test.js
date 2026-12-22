const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "raj_admin_uid";
const CUSTOMER_UID = "cust_alice_uid";
const OTHER_UID = "cust_bob_uid";
const MANAGER_UID = "surya_manager_uid";
const STYLIST_UID = "thomas_stylist_uid";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowPast() {
  return new Date(Date.now() - 2000);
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

async function seedRoles() {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const ts = nowPast();
    await db.collection("user_profiles").doc(ADMIN_UID).set({
      userId: ADMIN_UID,
      fullName: "Raj Thakur",
      phone: "9800000000",
      email: "rajt76212@gmail.com",
      role: "admin",
      status: "approved",
      membershipId: "PUS-ADMIN1",
      loyaltyPoints: 0,
      totalVisits: 0,
      vipTier: "PLATINUM",
      preferredLanguage: "en",
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("user_profiles").doc(MANAGER_UID).set({
      userId: MANAGER_UID,
      fullName: "Surya Gurung",
      phone: "9800000001",
      email: "surya@polite.local",
      role: "manager",
      status: "approved",
      membershipId: "PUS-MGR001",
      loyaltyPoints: 0,
      totalVisits: 0,
      vipTier: "GOLD",
      preferredLanguage: "en",
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("user_profiles").doc(STYLIST_UID).set({
      userId: STYLIST_UID,
      fullName: "Thomas Bhantawa",
      phone: "9800000002",
      email: "thomas@polite.local",
      role: "stylist",
      status: "approved",
      staffId: "thomas_bhantawa",
      membershipId: "PUS-STY001",
      loyaltyPoints: 0,
      totalVisits: 0,
      vipTier: "GOLD",
      preferredLanguage: "en",
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("user_profiles").doc(CUSTOMER_UID).set({
      userId: CUSTOMER_UID,
      fullName: "Alice Shrestha",
      phone: "9841000001",
      email: "alice@example.com",
      role: "customer",
      status: "approved",
      membershipId: "PUS-100001",
      loyaltyPoints: 100,
      totalVisits: 2,
      vipTier: "BRONZE",
      preferredLanguage: "en",
      createdAt: ts,
      updatedAt: ts,
    });
  });
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("user_profiles").get());
  await assertFails(unauth.collection("services").get());
  await assertFails(unauth.collection("appointments").get());
  await assertFails(unauth.collection("transactions").get());
});

test("Customer registration starts pending and prevents privilege escalation", async () => {
  const bobDb = testEnv.authenticatedContext(OTHER_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const ts = nowPast();

  // Attempting self-approved or admin role fails
  await assertFails(
    bobDb.collection("user_profiles").doc(OTHER_UID).set({
      userId: OTHER_UID,
      fullName: "Bob Tamang",
      phone: "9841000002",
      email: "bob@example.com",
      role: "customer",
      status: "approved",
      membershipId: "PUS-100002",
      loyaltyPoints: 0,
      totalVisits: 0,
      vipTier: "BRONZE",
      preferredLanguage: "en",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid pending customer registration succeeds
  await assertSucceeds(
    bobDb.collection("user_profiles").doc(OTHER_UID).set({
      userId: OTHER_UID,
      fullName: "Bob Tamang",
      phone: "9841000002",
      email: "bob@example.com",
      role: "customer",
      status: "pending",
      membershipId: "PUS-100002",
      loyaltyPoints: 0,
      totalVisits: 0,
      vipTier: "BRONZE",
      preferredLanguage: "en",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Customer cannot mutate loyalty points or status
  await assertFails(
    bobDb.collection("user_profiles").doc(OTHER_UID).update({
      status: "approved",
      updatedAt: nowPast(),
    })
  );
});

test("Bootstrap admin email spoofing with unverified email is rejected", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: "rajt76212@gmail.com",
    email_verified: false,
  }).firestore();
  const ts = nowPast();

  await assertFails(
    spoofDb.collection("user_profiles").doc("spoof_uid").set({
      userId: "spoof_uid",
      fullName: "Fake Raj",
      phone: "9800009999",
      email: "rajt76212@gmail.com",
      role: "admin",
      status: "approved",
      membershipId: "PUS-FAKE01",
      loyaltyPoints: 0,
      totalVisits: 0,
      vipTier: "PLATINUM",
      preferredLanguage: "en",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("PII isolation: customers cannot read other profiles or list user_profiles", async () => {
  await seedRoles();
  const aliceDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "rajt76212@gmail.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(aliceDb.collection("user_profiles").doc(CUSTOMER_UID).get());
  await assertFails(aliceDb.collection("user_profiles").doc(ADMIN_UID).get());
  await assertFails(aliceDb.collection("user_profiles").get());
  await assertSucceeds(adminDb.collection("user_profiles").get());
});

test("Approved customer can book appointment with slot lock, read own list, and cancel", async () => {
  await seedRoles();
  const aliceDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const ts = nowPast();
  const lockKey = "thomas_bhantawa_2026-12-25_10-00";

  await assertSucceeds(
    aliceDb.collection("appointments").doc("appt_1").set({
      customerUid: CUSTOMER_UID,
      customerName: "Alice Shrestha",
      customerPhone: "9841000001",
      serviceId: "svc_haircut",
      serviceName: "Executive Haircut",
      priceNpr: 600,
      discountNpr: 0,
      finalPriceNpr: 600,
      durationMinutes: 45,
      staffId: "thomas_bhantawa",
      staffName: "Thomas Bhantawa",
      dateKey: "2026-12-25",
      timeSlot: "10:00",
      slotLockKey: lockKey,
      status: "pending",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("slot_locks").doc(lockKey).set({
      appointmentId: "appt_1",
      staffId: "thomas_bhantawa",
      dateKey: "2026-12-25",
      timeSlot: "10:00",
      createdBy: CUSTOMER_UID,
      createdAt: ts,
    })
  );

  // Customer filtered query succeeds; unfiltered query fails
  await assertSucceeds(
    aliceDb.collection("appointments").where("customerUid", "==", CUSTOMER_UID).get()
  );
  await assertFails(aliceDb.collection("appointments").get());

  // Customer cancel succeeds
  await assertSucceeds(
    aliceDb.collection("appointments").doc("appt_1").update({
      status: "cancelled",
      updatedAt: nowPast(),
    })
  );
});

test("Transactions are restricted to management roles only", async () => {
  await seedRoles();
  const aliceDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const stylistDb = testEnv.authenticatedContext(STYLIST_UID).firestore();
  const managerDb = testEnv.authenticatedContext(MANAGER_UID).firestore();
  const ts = nowPast();

  await assertFails(aliceDb.collection("transactions").get());
  await assertFails(stylistDb.collection("transactions").get());
  await assertSucceeds(managerDb.collection("transactions").get());

  await assertSucceeds(
    managerDb.collection("transactions").doc("tx_1").set({
      entryType: "income",
      category: "Hair Service",
      title: "Executive Haircut",
      amountNpr: 600,
      dateKey: "2026-12-22",
      monthKey: "2026-12",
      paymentMethod: "esewa",
      recordedBy: MANAGER_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Notifications query alignment & approval_request creation", async () => {
  await seedRoles();
  const bobDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "rajt76212@gmail.com",
    email_verified: true,
  }).firestore();
  const ts = nowPast();

  await assertSucceeds(
    bobDb.collection("notifications").doc("notif_req").set({
      recipientUid: "ADMIN",
      title: "New Customer Approval",
      body: "Bob Tamang requested account approval",
      notifType: "approval_request",
      read: false,
      createdAt: ts,
    })
  );

  await assertFails(bobDb.collection("notifications").where("recipientUid", "==", "ADMIN").get());
  await assertSucceeds(adminDb.collection("notifications").where("recipientUid", "==", "ADMIN").get());
});
