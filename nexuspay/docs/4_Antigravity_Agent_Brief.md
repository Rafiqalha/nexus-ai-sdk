# Antigravity Agent Brief — NexusPay

Dokumen ini bukan pengganti PRD/TAD, melainkan ringkasan siap-pakai untuk ditempel sebagai *goal* di Manager View Antigravity (atau agent coding lain), plus pembagian kerja per-epic yang bisa didelegasikan ke agent secara paralel. Sertakan juga `1_PRD_NexusPay.md` dan `2_Technical_Architecture_Document.md` sebagai file konteks di repo agar agent bisa membaca detail lengkap saat riset/plan.

## Cara Pakai
1. Taruh ketiga file (`1_PRD...`, `2_Technical...`, `3_system_architecture.mermaid`) di root repo, misalnya folder `/docs`.
2. Buat repo kosong, commit awal (`git status` bersih), sesuai rekomendasi praktik Antigravity sebelum agent mulai bekerja.
3. Di Manager View, dispatch agent per-epic di bawah (satu goal = satu agent run), jangan gabungkan semua epic dalam satu goal supaya Task List & Implementation Plan yang dihasilkan tetap mudah direview.
4. Selalu baca **Implementation Plan** sebelum agent eksekusi, dan **Walkthrough**/screenshot setelah selesai — terutama untuk epic yang menyentuh alur e-KYC (area paling sensitif secara keamanan & compliance).
5. Karena tim terdiri dari mobile developer + AI engineer, agent untuk Epic native/AI (Epic 3, 4) sebaiknya di-review lebih ketat oleh AI engineer; agent untuk Epic UI/backend (Epic 2, 5, 6) oleh mobile developer.

## ⚠️ ENVIRONMENT & VERSION LOCK (PRE-FLIGHT CHECK WAJIB)

Sebelum agent menulis **satu baris kode pun**, agent WAJIB membaca daftar di bawah ini dan memastikan semua file konfigurasi (build.gradle, Dockerfile, package.json) MEREFER ke versi ini. **Jika agent ragu, agent WAJIB bertanya melalui komentar di Task List, jangan menebak.**

### 🔒 Android Mobile (Wajib)
- **JDK**: `17.0.10` (Amazon Corretto atau Eclipse Temurin) — **JANGAN** pakai JDK 21 meskipun lebih baru.
- **Gradle Wrapper**: `distributionUrl=https\://services.gradle.org/distributions/gradle-8.5-bin.zip`
- **Android Gradle Plugin (AGP)**: `8.2.2`
- **Kotlin**: `1.9.22` (Hati-hati: Kotlin 2.0 mengubah ABI dan belum sepenuhnya stabil untuk AGP 8.2)
- **compileSdk & targetSdk**: `34`
- **minSdk**: `24` (agar mencakup ARM64 dan CameraX support)

### 🔒 Backend (Pilih Salah Satu, Agent tidak boleh membuat mix)
- **Opsi A (Spring Boot)**: Java 17, Spring Boot 3.2.2, Gradle 8.5 (atau Maven 3.9.6).
- **Opsi B (NestJS)**: Node.js 20.11.0 LTS, npm 10.2.4, NestJS CLI 10.3.2.
- **Base Image**: WAJIB pakai `eclipse-temurin:17-jre-alpine` (untuk Java) atau `node:20-alpine` (untuk Node).

### 🔒 Infrastructure (Docker Compose)
- **PostgreSQL**: `16.2-alpine` (jangan pakai `latest`)
- **Redis**: `7.2.4-alpine` (jangan pakai `latest`)

> **Action Item untuk Agent**: Jika dalam proses scaffolding Anda menemukan tidak ada file `gradle/wrapper/gradle-wrapper.properties` atau `libs.versions.toml`, **BUAT** file tersebut dengan versi di atas sebagai prioritas mutlak.

## Keputusan Teknis yang Sudah Ditetapkan (jangan diubah tanpa diskusi tim)
- Kontrak publik NexusAI SDK tetap: `initializeEngine(apiKey, context)`, `runCognitiveDefense()`, `release()` — agent **tidak boleh** memodifikasi source SDK ini, hanya mengonsumsinya sebagai `.aar` dependency.
- `runCognitiveDefense()` wajib dipanggil di background thread (`Dispatchers.IO`).
- Tidak boleh ada frame wajah mentah / gambar biometrik yang di-log, dikirim ke analytics pihak ketiga, atau disimpan permanen di client maupun server.
- Bahasa UI: Kotlin + Jetpack Compose. Arsitektur: MVVM + Clean Architecture.
- Backend: pilih satu stack (Spring Boot **atau** NestJS) dan konsisten di semua service — jangan campur.

## Pembagian Epic untuk Dispatch Agent

### Epic 1 — Project Scaffolding
**Goal untuk agent:** "Setup monorepo/multi-module Android project (Kotlin, Jetpack Compose, Hilt, Retrofit) sesuai struktur modul di `2_Technical_Architecture_Document.md` §4.1, plus scaffolding backend microservices kosong (auth-service, kyc-orchestrator-service, ledger-service) dengan health-check endpoint."
**Verifikasi:** project build sukses, health-check endpoint masing-masing service merespons 200.

### Epic 2 — Auth & Onboarding (tanpa e-KYC dulu)
**Goal untuk agent:** "Implementasikan `auth-service` (OTP request/verify, JWT session) dan layar mobile registrasi awal (input nomor HP, OTP, data diri dasar) sesuai FR-01 s/d FR-05 di PRD."
**Verifikasi:** unit test lulus, flow OTP end-to-end bisa didemokan di emulator.

### Epic 3 — Integrasi NexusAI Engine (Native Security)
**Goal untuk agent:** "Integrasikan `nexusai-sdk-release.aar` ke modul `core-security`, buat Kotlin wrapper yang memanggil `initializeEngine` dan `runCognitiveDefense`, tangani `LivenessResult` sesuai statusCode 200/401/403/406 sesuai FR-10 s/d FR-17 di PRD. **Jangan ubah kode internal SDK.**"
**Verifikasi:** simulasi tiap statusCode menghasilkan UI state yang benar; tidak ada frame gambar yang ter-log di logcat/analytics.

### Epic 4 — KYC Orchestrator (OCR, Face Match, Dukcapil)
**Goal untuk agent:** "Bangun `kyc-orchestrator-service` yang menerima hasil `LivenessResult` dari app, memanggil provider OCR KTP, menghitung face-match score, memanggil (mock dulu) API Dukcapil, dan menentukan status akhir e-KYC sesuai model data `KycSession` di TAD §6."
**Verifikasi:** endpoint `/v1/kyc/liveness/result` dan `/v1/kyc/status/{sessionId}` berfungsi dengan data mock, audit log tidak menyimpan gambar mentah.

### Epic 5 — Wallet & Ledger
**Goal untuk agent:** "Implementasikan `ledger-service` (double-entry saldo), endpoint `/v1/accounts/me`, `/v1/topup/virtual-account`, `/v1/transfer`, plus layar dashboard saldo & transfer di mobile sesuai FR-30 s/d FR-53."
**Verifikasi:** skenario top up (mock webhook) dan transfer antar dua user test berhasil, saldo konsisten (tidak ada race condition).

### Epic 6 — Riwayat, Notifikasi & Profil
**Goal untuk agent:** "Implementasikan `notification-service` (push via FCM) dan layar riwayat transaksi + pengaturan profil sesuai FR-70 s/d FR-82."
**Verifikasi:** notifikasi push diterima di device test saat transaksi terjadi; filter riwayat transaksi berfungsi.

### Epic 7 — Hardening & QA
**Goal untuk agent:** "Tambahkan root/jailbreak detection, certificate pinning, rate limiting pada endpoint OTP dan submit hasil e-KYC, serta uji beban dasar untuk memvalidasi target latensi API p95 <800ms di PRD §8."
**Verifikasi:** laporan hasil load test terlampir sebagai artifact; checklist keamanan di TAD §8 terpenuhi.

## Batasan & Guardrail untuk Semua Agent
- Semua perubahan yang menyentuh alur e-KYC atau penyimpanan data pribadi **wajib** direview manusia sebelum merge, tidak auto-merge meskipun test lulus.
- Jangan biarkan agent men-generate atau menyimpan data KTP/wajah sungguhan sebagai test fixture — gunakan data sintetis/dummy.
- Untuk epic yang berinteraksi dengan browser (uji UI), gunakan Browser surface Antigravity untuk merekam walkthrough sebagai bukti verifikasi, bukan hanya screenshot statis.

- **Larangan Keras "Versi Terbaru"**: Agent **dilarang** menggunakan kata "latest" atau "current" di dalam `build.gradle`, `package.json`, atau `Dockerfile`. Selalu tulis angka versi eksplisit (major.minor.patch). Jika agent menemukan dependency yang tidak tercantum di `libs.versions.toml`, agent harus menambahkan versi yang **telah dirilis setidaknya 3 bulan lalu** (stabil), bukan versi release candidate (RC) atau alpha.
- **Pengecekan Kompatibilitas**: Sebelum mengusulkan solusi, agent WAJIB mengecek apakah library tersebut kompatibel dengan **Kotlin 1.9.22** dan **AGP 8.2.2**. Jika tidak, agent wajib mencari alternatif yang kompatibel.