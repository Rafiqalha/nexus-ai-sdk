# Execution Playbook — NexusPay x Antigravity

Dokumen ini berisi perintah konkret: apa yang dijalankan di terminal, file konfigurasi apa yang dibuat, urutan dispatch antar-epic, dan teks goal yang tinggal ditempel ke Manager View Antigravity.

---

## 1. Setup Awal (dijalankan sekali di awal)

```bash
mkdir nexuspay && cd nexuspay
git init

mkdir -p docs .agent/rules .agent/workflows

# pindahkan 5 file dokumen ke docs/
mv /path/ke/1_PRD_NexusPay.md docs/
mv /path/ke/2_Technical_Architecture_Document.md docs/
mv /path/ke/3_system_architecture.mermaid docs/
mv /path/ke/4_Antigravity_Agent_Brief.md docs/
mv /path/ke/5_Execution_Playbook.md docs/

# AGENTS.md WAJIB di root, bukan di docs/
mv /path/ke/AGENTS.md .

git add .
git commit -m "chore: initial docs, agent context, and folder structure"
```
# [Tambahkan setelah git commit pertama, sebelum dispatch Epic 1]
# 1. Buat file gradle/wrapper/gradle-wrapper.properties dengan isi wajib:
mkdir -p gradle/wrapper
cat > gradle/wrapper/gradle-wrapper.properties << EOF
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.5-bin.zip
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
EOF

# 2. Buat Version Catalog (gradle/libs.versions.toml) untuk mencegah agent menebak-nebak versi di build.gradle.kts
mkdir -p gradle
cat > gradle/libs.versions.toml << 'EOF'
[versions]
agp = "8.2.2"
kotlin = "1.9.22"
coreKtx = "1.13.1"
lifecycle = "2.8.0"
composeBom = "2024.10.00"
camerax = "1.4.0"
hilt = "2.51.1"
retrofit = "2.9.0"
okhttp = "4.12.0"
room = "2.6.1"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
androidx-lifecycle-viewmodel = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-ktx", version.ref = "lifecycle" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-camerax-core = { group = "androidx.camera", name = "camera-core", version.ref = "camerax" }
androidx-camerax-view = { group = "androidx.camera", name = "camera-view", version.ref = "camerax" }
androidx-hilt = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
squareup-retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
squareup-okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
androidx-room = { group = "androidx.room", name = "room-ktx", version.ref = "room" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-kapt = { id = "org.jetbrains.kotlin.kapt", version.ref = "kotlin" }
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
EOF

# 3. (Opsional) Jika pakai asdf-vm, buat .tool-versions agar environment developer konsisten
cat > .tool-versions << EOF
java temurin-17.0.10+7
nodejs 20.11.0
EOF

# 4. Commit version lock ini sebelum agent mulai menulis kode
git add gradle/wrapper/gradle-wrapper.properties gradle/libs.versions.toml .tool-versions
git commit -m "chore: lock gradle, kotlin, jdk, and node versions to prevent hallucination"

Lalu:
1. Isi `.agent/rules/security-guardrails.md` dengan konten di **Bagian 2** di bawah.
2. Buka folder `nexuspay` di Antigravity (`Open Folder`).
3. Di Settings → Agent, cek opsi **"Load nested AGENTS.md files"** — aktifkan jika nanti tim menambah `AGENTS.md` per-modul (mis. `feature-onboarding/AGENTS.md`).
4. Set **Terminal Command Auto-Execution Policy** ke **"Auto"** (bukan "Turbo") selama fase awal ini, supaya command yang dijalankan agent tetap lewat konfirmasi ringan.
5. Tambahkan ke **Deny List**: perintah yang menghapus/menimpa isi `docs/`, dan perintah `git push --force` ke branch utama.
6. Buat branch baru per-epic sebelum dispatch (`git checkout -b epic/1-scaffolding`, dst.) dan pastikan `git status` bersih sebelum setiap dispatch — ini praktik yang direkomendasikan resmi untuk agent run yang aman.

---

## 2. Isi `.agent/rules/security-guardrails.md`

Rules ini otomatis aktif di background untuk setiap sesi agent di workspace ini (tidak perlu ditempel ulang tiap prompt):

```markdown
# Security & Compliance Guardrails — NexusPay

- Kontrak publik NexusAI SDK (`initializeEngine`, `runCognitiveDefense`, `release`) bersifat FINAL. Jangan pernah memodifikasi, mem-fork, atau "memperbaiki" isi `nexusai-sdk-release.aar`.
- Data biometrik (frame wajah, foto KTP) tidak boleh: disimpan permanen di client, di-log ke Logcat/console, dikirim ke crash reporting (mis. Firebase Crashlytics) atau analytics pihak ketiga, ditulis ke test fixture dalam bentuk asli.
- Semua test/fixture yang butuh "foto KTP" atau "wajah" wajib pakai data sintetis (generated placeholder), bukan foto orang sungguhan.
- Perubahan pada folder berikut WAJIB direview manusia sebelum merge, tidak boleh auto-merge meskipun test lulus: `feature-onboarding/`, `core-security/`, `kyc-orchestrator-service/`.
- Endpoint yang menerima OTP atau hasil e-KYC wajib punya rate limiting; jangan submit kode tanpa itu.
- Simpan NIK dalam bentuk hash/terenkripsi di database, jangan plaintext.
```

---

## 3. Urutan Dispatch Antar-Epic

```
Epic 1 (Scaffolding)
   │  wajib selesai & di-review dulu
   ├──> Epic 2 (Auth & Onboarding)         ─┐
   ├──> Epic 3 (Integrasi NexusAI Engine)   ├─ bisa paralel (agent berbeda)
   └──> Epic 5 (Wallet & Ledger)           ─┘

Epic 3 selesai & direview ──> Epic 4 (KYC Orchestrator)

Epic 2 + Epic 5 selesai ──> Epic 6 (Riwayat, Notifikasi, Profil)

Semua epic inti (2–6) selesai ──> Epic 7 (Hardening & QA)  [terakhir]
```

Catatan: Epic 3 dan 4 saling terkait erat (Epic 4 butuh kontrak `LivenessResult` dari Epic 3), jadi dispatch Epic 4 **setelah** Epic 3 di-merge, bukan bersamaan.

---

## 4. Goal Prompt Siap Tempel (Manager View)

Setiap goal di bawah bisa langsung ditempel ke Antigravity Manager View sebagai satu dispatch. Pastikan branch sudah dibuat dan `git status` bersih sebelum dispatch.

### Epic 1 — Scaffolding
```
Setup scaffolding awal proyek NexusPay.

Baca docs/2_Technical_Architecture_Document.md bagian 4.1 (Mobile App) dan 4.3
(Backend Microservices) sebelum mulai.

Buat:
1. Project Android multi-module (Kotlin + Jetpack Compose) dengan modul: app,
   core-network, core-security, core-database, feature-onboarding,
   feature-wallet, feature-transfer, feature-profile. Gunakan Hilt untuk DI,
   Retrofit untuk networking.
2. Tiga service backend kosong: auth-service, kyc-orchestrator-service,
   ledger-service, masing-masing dengan endpoint health-check (GET /health -> 200).
3. Dockerfile dasar untuk tiap service backend + docker-compose.yml.

Jangan implementasikan business logic apa pun di epic ini, murni scaffolding.

Definition of done: `./gradlew build` sukses, `docker compose up` menjalankan
3 service dengan health-check merespons 200. Update bagian "Command Penting"
di AGENTS.md dengan command build/test/run yang benar.
```

### Epic 2 — Auth & Onboarding
```
Implementasikan auth-service dan alur registrasi awal (tanpa e-KYC).

Baca docs/1_PRD_NexusPay.md FR-01 s/d FR-05 dan docs/2_Technical_Architecture_Document.md
bagian 7 (endpoint /v1/auth/otp/request, /v1/auth/otp/verify).

Implementasikan:
1. Endpoint kirim OTP (provider SMS di-mock untuk dev, OTP tidak boleh statis/hardcoded).
2. Endpoint verifikasi OTP -> generate JWT session.
3. Layar mobile: input nomor HP -> input OTP -> input data diri dasar
   (nama, NIK, tanggal lahir) -> simpan sebagai draft registrasi (belum aktif).

Definition of done: unit test auth-service lulus, alur registrasi bisa
didemokan end-to-end di emulator dengan OTP mock.
```

### Epic 3 — Integrasi NexusAI Engine
```
Integrasikan NexusAI Core SDK ke modul core-security.

WAJIB baca docs/1_PRD_NexusPay.md FR-10 s/d FR-17 dan
docs/2_Technical_Architecture_Document.md bagian 4.2 sebelum mulai.
Kontrak SDK (initializeEngine, runCognitiveDefense, release) TIDAK BOLEH diubah
— lihat juga .agent/rules/security-guardrails.md.

Implementasikan:
1. Wrapper Kotlin di core-security yang memanggil initializeEngine() sekali
   di Application.onCreate(), dan runCognitiveDefense() di Dispatchers.IO
   setiap sesi verifikasi wajah dimulai.
2. State handling untuk LivenessResult: statusCode 200 (lanjut ke face-match),
   401 (retry sesi), 403 (blokir + catat fraud attempt), 406 (blokir + catat
   fraud attempt).
3. Layar UI sesi verifikasi wajah menggunakan CameraX, menampilkan pesan
   berbeda per statusCode, termasuk peringatan LOW_LIGHT.

Jika binary SDK asli belum tersedia di environment ini, buat fake/mock
implementasi dengan interface yang identik agar epic berikutnya bisa lanjut,
dan tandai jelas di Walkthrough bahwa ini masih mock.

Definition of done: simulasi keempat statusCode menghasilkan UI state yang
sesuai; tidak ada frame gambar tersimpan di disk/log.
```

### Epic 4 — KYC Orchestrator
```
Bangun kyc-orchestrator-service. Dispatch epic ini HANYA setelah Epic 3
selesai dan di-merge.

Baca docs/2_Technical_Architecture_Document.md bagian 6 (model data KycSession)
dan bagian 7 (endpoint /v1/kyc/*).

Implementasikan:
1. POST /v1/kyc/ktp/ocr — terima foto KTP, panggil OCR provider (mock jika
   belum ada kredensial provider asli), kembalikan NIK/nama/tanggal lahir/alamat.
2. POST /v1/kyc/liveness/result — terima LivenessResult dari app, hitung
   face-match score (mock), panggil verifikasi Dukcapil (mock), simpan
   KycSession, tentukan status akhir e-KYC.
3. GET /v1/kyc/status/{sessionId}.
4. Audit log setiap request TANPA menyimpan gambar mentah (hanya skor & status).

Definition of done: ketiga endpoint punya integration test dengan data mock,
tidak ada field gambar biner tersimpan di database.
```

### Epic 5 — Wallet & Ledger
```
Implementasikan ledger-service dan fitur wallet dasar.

Baca docs/1_PRD_NexusPay.md FR-30 s/d FR-53.

Implementasikan:
1. ledger-service dengan model double-entry, endpoint GET /v1/accounts/me,
   POST /v1/topup/virtual-account, POST /v1/transfer.
2. Layar mobile dashboard saldo dan layar transfer (dengan konfirmasi PIN
   sebelum eksekusi).
3. Pastikan operasi saldo atomik (gunakan transaction/lock database) untuk
   mencegah race condition saat transfer bersamaan.

Definition of done: test concurrency sederhana (dua transfer bersamaan dari
saldo yang sama) tidak menghasilkan saldo negatif/inkonsisten.
```

### Epic 6 — Riwayat, Notifikasi & Profil
```
Implementasikan notification-service, riwayat transaksi, dan profil.
Dispatch setelah Epic 2 dan Epic 5 selesai.

Baca docs/1_PRD_NexusPay.md FR-70 s/d FR-82.

Implementasikan:
1. notification-service yang subscribe ke event transaksi dan kirim push
   via FCM (mock token untuk testing).
2. Layar riwayat transaksi dengan filter tanggal/jenis/status.
3. Layar profil: ubah PIN, toggle notifikasi.

Definition of done: notifikasi push muncul di device test saat ada transaksi
baru; filter riwayat berfungsi dengan minimal 20 data transaksi dummy.
```

### Epic 7 — Hardening & QA
```
Hardening keamanan & uji performa dasar. Dispatch terakhir, setelah semua
epic inti (2-6) di-merge.

Baca docs/2_Technical_Architecture_Document.md bagian 8 (kontrol keamanan)
dan docs/1_PRD_NexusPay.md bagian 8 (Non-Functional Requirements).

Implementasikan:
1. Root/jailbreak detection dasar di mobile app.
2. Certificate pinning di layer networking.
3. Rate limiting di endpoint OTP dan /v1/kyc/liveness/result.
4. Load test dasar (mis. k6/JMeter) untuk validasi target p95 <800ms pada
   endpoint transaksi utama, hasil disertakan sebagai artifact laporan.

Definition of done: checklist keamanan di TAD bagian 8 terpenuhi, laporan
load test terlampir sebagai artifact.
```

---

## 5. Tips Tambahan

- **Review manual wajib** untuk hasil Epic 3, 4, dan 7 — ini area yang menyentuh data pribadi/keamanan, jangan hanya andalkan verifikasi otomatis agent.
- **Satu goal = satu epic.** Jangan gabungkan beberapa epic dalam satu dispatch, supaya Task List dan Implementation Plan yang dihasilkan tetap mudah direview per potongan kecil.
- **Refinement lewat komentar di Artifact**, bukan mengulang prompt dari nol — misalnya highlight bagian Implementation Plan dan tulis "pakai Room bukan SQLDelight" jika ada preferensi baru; agent akan menyesuaikan run yang sedang berjalan.
- **Pemilihan model**: default (Gemini) cukup baik untuk epic UI/scaffolding (1, 2, 5, 6). Untuk Epic 3 (integrasi native/JNI + reasoning keamanan) dan Epic 7 (hardening), coba bandingkan hasil dengan model lain yang tersedia di selector (mis. Claude) — tidak ada aturan baku, sebaiknya dicoba dan dibandingkan langsung untuk kasus proyek ini.
- **Buat Workflow** `.agent/workflows/pre-merge-review.md` berisi checklist tetap (jalankan test, cek tidak ada log data biometrik, cek tidak ada perubahan di `docs/`) yang bisa dipanggil dengan `/pre-merge-review` sebelum setiap merge — supaya proses review konsisten di semua epic.
