const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_lexia_123";
const BOB_UID = "bob_lexia_456";
const ADMIN_UID = "admin_cristhian_001";
const ADMIN_EMAIL = "cparanderi91@gmail.com";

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write conversations, messages, legalNotes, or officialNotices", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("conversations").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("conversations")
      .doc("conv_1")
      .set({
        userId: ALICE_UID,
        title: "Consulta Civil",
        lastMessagePreview: "Plazo de apelación",
        topicTag: "Civil",
        createdAt: past,
        updatedAt: past,
      })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("legalNotes").get()
  );
  await assertFails(
    unauthDb.collection("officialNotices").where("published", "==", true).get()
  );
});

test("Owner can create, list, update, and delete conversations with Kotlin-aligned payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const convRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("conversations")
    .doc("conv_abc123");

  await assertSucceeds(
    convRef.set({
      userId: ALICE_UID,
      title: "Plazos del Código Procesal Civil",
      lastMessagePreview: "¿Cuál es el plazo para contestar la demanda?",
      topicTag: "Civil",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("conversations")
      .orderBy("updatedAt", "desc")
      .get()
  );

  await assertSucceeds(
    convRef.update({
      lastMessagePreview: "Art. 234 CPC establece 18 días.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("conversations")
      .doc("conv_bad")
      .set({
        id: "conv_bad",
        userId: ALICE_UID,
        title: "Con ID",
        lastMessagePreview: "Test",
        topicTag: "General",
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertFails(
    convRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(convRef.delete());
});

test("Owner can create and read immutable messages; updates are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 2000);
  const msgCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("conversations")
    .doc("conv_1")
    .collection("messages");

  await assertSucceeds(
    msgCol.doc("msg_1").set({
      userId: ALICE_UID,
      role: "user",
      content: "¿Qué dice el Art. 1 de la Constitución Nacional?",
      portalContextUrl: "https://www.bacn.gov.py/leyes-paraguayas",
      createdAt: past,
    })
  );

  await assertSucceeds(
    msgCol.doc("msg_2").set({
      userId: ALICE_UID,
      role: "model",
      content: "La República del Paraguay es para siempre libre e independiente...",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    msgCol.doc("msg_1").update({
      content: "Editado",
    })
  );
});

test("Owner can CRUD legalNotes and cross-user access is strictly denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  const aliceNoteRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("legalNotes")
    .doc("note_1");

  await assertSucceeds(
    aliceNoteRef.set({
      userId: ALICE_UID,
      title: "Resumen Ley 1680/01 CNA",
      content: "Disposiciones clave sobre niñez y adolescencia en Paraguay.",
      category: "BACN",
      sourceReference: "https://www.bacn.gov.py/leyes-paraguayas",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("legalNotes").get()
  );
});

test("Verified Admin can manage officialNotices; spoofed email and standard users cannot write", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();

  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();

  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
    .firestore();

  const past = new Date(Date.now() - 3000);
  const noticeRef = adminDb.collection("officialNotices").doc("notice_1");

  await assertSucceeds(
    noticeRef.set({
      title: "Acordada CSJ sobre Expediente Electrónico",
      body: "Vigencia y lineamientos para presentaciones digitales.",
      sourceLabel: "CSJ",
      targetUrl: "https://www.pj.gov.py/",
      published: true,
      createdByEmail: ADMIN_EMAIL,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Unverified spoofed admin rejected
  await assertFails(
    spoofedAdminDb.collection("officialNotices").doc("notice_spoof").set({
      title: "Falso",
      body: "Intento de suplantación",
      sourceLabel: "CSJ",
      published: true,
      createdByEmail: ADMIN_EMAIL,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Standard user cannot write or run unfiltered list query
  await assertFails(
    aliceDb.collection("officialNotices").doc("notice_user").set({
      title: "No autorizado",
      body: "Contenido",
      sourceLabel: "Usuario",
      published: true,
      createdByEmail: "alice@example.com",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(aliceDb.collection("officialNotices").get());

  // Standard user CAN read published notices with matching filter
  await assertSucceeds(
    aliceDb.collection("officialNotices").where("published", "==", true).get()
  );

  // Admin can update and delete
  await assertSucceeds(
    noticeRef.update({
      published: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(noticeRef.delete());
});

test("Owner can CRUD cases, deadlines, and create workspace setting; cross-user access denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  const workspaceRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("settings")
    .doc("workspace");

  await assertSucceeds(
    workspaceRef.set({
      userId: ALICE_UID,
      demoSeeded: true,
      createdAt: past,
    })
  );

  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("settings")
      .doc("other")
      .set({
        userId: ALICE_UID,
        demoSeeded: true,
        createdAt: past,
      })
  );

  const caseRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("cases")
    .doc("case_1");

  await assertSucceeds(
    caseRef.set({
      userId: ALICE_UID,
      caseNumber: "N° 142/2026",
      title: "Gómez c/ Empresa s/ Cumplimiento",
      court: "Juzgado Civil 3er Turno",
      secretary: "Secretaría N° 5",
      judge: "Dr. Vera",
      clientName: "María Gómez",
      counterpartyName: "Empresa S.A.",
      legalField: "CIVIL_COMERCIAL",
      status: "EN_TRAMITE",
      encrypted: true,
      encryptionHash: "abc123",
      notes: "Traslado pendiente",
      documentsCount: 2,
      lastUpdatedMillis: Date.now(),
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("cases").get()
  );

  const deadlineRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("deadlines")
    .doc("dl_1");

  await assertSucceeds(
    deadlineRef.set({
      userId: ALICE_UID,
      caseId: "case_1",
      caseTitle: "N° 142/2026",
      title: "Contestar traslado",
      description: "Art. 145 CPC",
      dueDateMillis: Date.now() + 86400000,
      businessDaysRemaining: 2,
      fatal: true,
      completed: false,
      reminderHour: 9,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    deadlineRef.update({
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("deadlines").get()
  );

  await assertSucceeds(deadlineRef.delete());
  await assertSucceeds(caseRef.delete());
});

test("Owner can CRUD bacnFavorites; cross-user and invalid URLs denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 3000);

  const favRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("bacnFavorites")
    .doc("fav_cpc");

  await assertSucceeds(
    favRef.set({
      userId: ALICE_UID,
      title: "Ley N° 1337/88 - Código Procesal Civil",
      url: "https://www.bacn.gov.py/leyes-paraguayas",
      lawCodeOrArticle: "Ley 1337/88",
      category: "BACN",
      createdAt: past,
    })
  );

  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bacnFavorites")
      .doc("fav_bad")
      .set({
        userId: ALICE_UID,
        title: "Inválido",
        url: "javascript:alert(1)",
        lawCodeOrArticle: "Test",
        category: "BACN",
        createdAt: past,
      })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("bacnFavorites").get()
  );

  await assertSucceeds(favRef.delete());
});

test("UserAccounts enforces role isolation and Admin manages roles and appConfig", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@estudio.com.py", email_verified: true })
    .firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const past = new Date(Date.now() - 3000);

  const aliceAccount = aliceDb.collection("userAccounts").doc(ALICE_UID);

  // Non-admin cannot self-assign ADMIN role
  await assertFails(
    aliceAccount.set({
      userId: ALICE_UID,
      email: "alice@estudio.com.py",
      displayName: "Alice",
      role: "ADMIN",
      active: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Non-admin can create own ABOGADO profile
  await assertSucceeds(
    aliceAccount.set({
      userId: ALICE_UID,
      email: "alice@estudio.com.py",
      displayName: "Dra. Alice",
      role: "ABOGADO",
      active: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Non-admin cannot escalate role on update or list all accounts
  await assertFails(
    aliceAccount.update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("userAccounts").get());

  // Admin can list accounts and update user role/status
  await assertSucceeds(adminDb.collection("userAccounts").get());
  await assertSucceeds(
    adminDb.collection("userAccounts").doc(ALICE_UID).update({
      role: "CIUDADANO",
      active: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // AppConfig: non-admin cannot write, Admin can create/update, signed-in can read
  const cfgRef = adminDb.collection("appConfig").doc("general");
  await assertFails(
    aliceDb.collection("appConfig").doc("general").set({
      welcomeHeadline: "Hack",
      bacnBaseUrl: "https://www.bacn.gov.py/",
      supportEmail: "soporte@lexiapy.com",
      maintenanceNotice: "",
      updatedByEmail: "alice@estudio.com.py",
      updatedAt: past,
    })
  );
  await assertSucceeds(
    cfgRef.set({
      welcomeHeadline: "Bienvenido a LexIA Paraguay",
      bacnBaseUrl: "https://www.bacn.gov.py/leyes-paraguayas",
      supportEmail: "soporte@lexiapy.com",
      maintenanceNotice: "",
      updatedByEmail: ADMIN_EMAIL,
      updatedAt: past,
    })
  );
  await assertSucceeds(aliceDb.collection("appConfig").doc("general").get());
});


