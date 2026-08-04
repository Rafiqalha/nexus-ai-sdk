# Technical Architecture Document (TAD)
# NexusPay — Arsitektur Sistem & Tech Stack

| | |
|---|---|
| **Versi** | 1.0 |
| **Tanggal** | 2 Agustus 2026 |
| **Terkait** | `1_PRD_NexusPay.md`, `3_system_architecture.mermaid`, `4_Antigravity_Agent_Brief.md` |

---

## 1. Tujuan Dokumen

Menerjemahkan requirement pada PRD menjadi keputusan teknis konkret: komponen sistem, tech stack, model data, desain API, dan kontrol keamanan — agar tim mobile developer & AI engineer (dan agent coding seperti Antigravity) punya konteks implementasi yang sama.

## 2. Prinsip Arsitektur

1. **Privacy-by-design** — data biometrik mentah tidak pernah meninggalkan perangkat (mewarisi prinsip Zero Data Transmission dari NexusAI Engine).
2. **Defense-in-depth** — keamanan berlapis: native engine on-device (anti-spoofing) + backend fraud checks + audit trail.
3. **Offline-first untuk e-KYC** — proses deteksi anti-spoofing tidak bergantung koneksi; hanya hasil akhir yang perlu disinkronkan ke server.
4. **Microservices per domain** — auth, KYC orchestration, ledger, payment dipisah agar bisa di-scale & dikembangkan independen.
5. **Native-first untuk komponen sensitif performa/keamanan** — mengikuti pendekatan proposal (C++ via JNI) untuk modul yang butuh latensi rendah & resistansi reverse-engineering tinggi.

## 3. Ringkasan Arsitektur

Sistem terdiri dari tiga lapisan besar:

1. **Mobile App (Android)** — antarmuka pengguna + NexusAI Core SDK (native C++ via JNI) yang berjalan lokal di perangkat.
2. **Backend Microservices** — mengelola akun, saldo, transaksi, orkestrasi KYC, notifikasi.
3. **Integrasi Eksternal** — Dukcapil, payment switching (BI-FAST/QRIS), SMS/OTP gateway, push notification, core banking system bank mitra.

Diagram visual tersedia di `3_system_architecture.mermaid` (bisa dibuka langsung sebagai artifact).

## 4. Komponen Sistem

### 4.1 Mobile App (Android)

| Aspek | Keputusan |
|---|---|
| Bahasa UI | Kotlin |
| UI Toolkit | Jetpack Compose |
| Arsitektur | MVVM + Clean Architecture (data/domain/presentation layer) |
| Dependency Injection | Hilt |
| Networking | Retrofit + OkHttp (dengan certificate pinning) |
| Local storage | DataStore (preferensi) + EncryptedSharedPreferences/Android Keystore (kredensial) |
| Kamera | CameraX (untuk capture KTP & sesi liveness, terintegrasi ke NexusAI Engine) |
| Native bridge | JNI ke `nexus_engine.so` (lihat §4.2) |
| Build system | Gradle 8.x (Kotlin DSL) |
| Minimum SDK | Android arm64-v8a, API level disesuaikan dengan cakupan perangkat kelas menengah target |

Struktur modul yang disarankan:
```
app/                     -> UI, navigation, ViewModel
core-network/            -> API client, DTO, interceptor
core-security/           -> wrapper Kotlin ke NexusAI SDK, session manager
core-database/           -> Room (cache transaksi lokal)
feature-onboarding/      -> registrasi + e-KYC flow
feature-wallet/          -> dashboard, saldo
feature-transfer/        -> top up, transfer
feature-payment/         -> QRIS, bill payment (Fase 2)
feature-profile/         -> pengaturan akun
nexusai-sdk/ (.aar)      -> dependency eksternal, TIDAK dimodifikasi
```

### 4.2 Native Security Engine (NexusAI Core SDK)

Diambil langsung dari proposal hackathon, dipakai sebagai *dependency* biner (`nexusai-sdk-release.aar`), bukan dibangun ulang:

- **Public API (kontrak tetap):** `initializeEngine(apiKey, context): Boolean`, `runCognitiveDefense(): LivenessResult`, `release()`.
- **Isi internal (5-Gate Defense):** Gate 0 DRM Validator (Ed25519/Libsodium) → Gate 1 HAL Interceptor (deteksi virtual camera, target <4ms) → Gate 2A Moiré DFT Analyzer (OpenCV, threshold 0.45) → Gate 2B EfficientNet-B0 INT8 (LibTorch Lite, threshold P(fake)>0.15) → Secure Memory Wipe.
- **Objek hasil `LivenessResult`:** `statusCode` (200/401/403/406), `status` (enum `NexusStatus`), `inferenceTimeMs`, `pFakeScore`, `cvScore`.
- **Integrasi tambahan yang perlu dibangun di luar SDK ini** (tidak tercakup di proposal):
  - **OCR KTP** — ekstraksi NIK/nama/alamat dari foto KTP (mis. ML Kit Text Recognition atau model OCR kustom).
  - **Face Match** — membandingkan wajah hasil sesi liveness (yang sudah lolos NexusAI Engine) dengan foto di KTP.
  - **Verifikasi Dukcapil** — panggilan ke API resmi bank/partner untuk cross-check NIK.

  Ketiga modul tambahan ini sebaiknya berjalan sebagai service backend terpisah (`kyc-orchestrator-service`), memanggil provider OCR/face-match yang sudah tersertifikasi, agar tidak menambah beban ke binary native yang sudah dioptimasi untuk anti-spoofing.

### 4.3 Backend Microservices

| Service | Tanggung Jawab | Catatan |
|---|---|---|
| `auth-service` | Registrasi, login, OTP, manajemen sesi/token (JWT) | Rate limiting ketat pada endpoint OTP |
| `kyc-orchestrator-service` | Menerima hasil `LivenessResult` dari app, memanggil OCR, face-match, verifikasi Dukcapil, menentukan status akhir e-KYC | Menyimpan hanya metadata & skor, bukan gambar mentah |
| `ledger-service` | Saldo, buku besar transaksi (double-entry) | Sumber kebenaran (source of truth) saldo pengguna |
| `payment-gateway-service` | Integrasi top up (VA), BI-FAST, QRIS | Menangani webhook dari payment provider |
| `notification-service` | Push notification (FCM), email/SMS transaksional | Idempoten terhadap pengiriman ulang |
| `fraud-risk-service` | Agregasi sinyal fraud (statusCode e-KYC, pola transaksi anomali) | Trigger alert ke tim ops |
| `admin-backoffice-service` | Dashboard internal compliance/ops | Akses dibatasi RBAC |

Komunikasi antar-service: REST/JSON untuk sinkron, message queue (mis. Kafka/RabbitMQ) untuk event asinkron (mis. `kyc.completed`, `topup.succeeded`).

### 4.4 Integrasi Eksternal

| Integrasi | Fungsi |
|---|---|
| Dukcapil (via bank/partner) | Validasi NIK terhadap data kependudukan |
| Payment switching BI-FAST | Transfer antar bank real-time |
| QRIS acquirer/switching | Pembayaran merchant |
| SMS/WhatsApp OTP gateway | Verifikasi nomor HP |
| FCM (Firebase Cloud Messaging) | Push notification |
| Object storage terenkripsi (S3-compatible) | Menyimpan foto KTP (bukan frame liveness) dengan enkripsi at-rest |
| Core Banking System bank mitra | Sumber rekening/VA resmi, settlement |

## 5. Ringkasan Tech Stack (Dengan Versi Terkunci)

| Layer | Teknologi | **Versi Wajib / Spesifikasi** |
|---|---|---|
| **Mobile (Android)** | Kotlin, Jetpack Compose, CameraX | **Kotlin 1.9.22** (bukan 2.0+), **Compose BOM 2024.10.00**, **CameraX 1.4.0**, **AGP 8.2.2**, **Gradle 8.5** (bukan 8.6/8.7), **JDK 17** (bukan 21), **Min SDK 24**, **Target SDK 34** |
| **Native Security Engine** | C++17, Android NDK, ARM NEON | **NDK r26d**, **CMake 3.22.1** (dari proposal, tidak diubah) |
| **Backend (Pilih SATU)** | Kotlin/Spring Boot **ATAU** Node.js/NestJS | **Jika Spring Boot**: `Spring Boot 3.2.2` + `Java 17` (OpenJDK Temurin). <br> **Jika NestJS**: `Node.js 20.11.0 LTS` + `NestJS 10.x` + `npm 10.2.4`. <br> ***(Keputusan: WAJIB pilih salah satu di awal dan konsisten di seluruh service)*** |
| **Database Transaksional** | PostgreSQL | **PostgreSQL 16.2** (alpine) |
| **Cache** | Redis | **Redis 7.2.4** (alpine) |
| **Message Queue** | Kafka atau RabbitMQ | **Kafka 3.6.0** (jika pakai) / **RabbitMQ 3.13** (jika pakai) |
| **Object Storage** | S3-compatible | **MinIO RELEASE.2024-02-24** (untuk dev) |
| **API Gateway** | Kong | **Kong 3.6.0** (community edition) |
| **Container & Orchestration** | Docker & Kubernetes | **Docker 24.x**, **Kubernetes 1.28** (minikube/k3s untuk dev) |
| **Base Docker Image** | - | **Spring Boot**: `eclipse-temurin:17-jre-alpine` <br> **NestJS**: `node:20-alpine` |
| **CI/CD & Observability** | GitHub Actions, Prometheus, Grafana | **Prometheus 2.52**, **Grafana 10.4** |

## 6. Model Data (Entitas Utama)

| Entitas | Field Kunci |
|---|---|
| `User` | id, phone_number, full_name, nik_hash, status (pending/verified/blocked), created_at |
| `KycSession` | id, user_id, gate1_status, gate2a_score, gate2b_score, final_status_code, ocr_result_ref, face_match_score, dukcapil_verified, created_at |
| `Account` | id, user_id, account_number/VA, balance, currency, status |
| `Transaction` | id, account_id, type (topup/transfer/payment), amount, counterparty, status, reference_id, created_at |
| `Device` | id, user_id, device_fingerprint, is_rooted, last_seen_at |
| `AuditLog` | id, user_id, event_type, metadata (tanpa data biometrik mentah), created_at |

> Catatan: `nik_hash` disimpan dalam bentuk hash/terenkripsi, bukan plaintext, sesuai prinsip minimisasi data UU PDP.

## 7. Ringkasan Desain API (REST)

| Endpoint | Method | Deskripsi |
|---|---|---|
| `/v1/auth/otp/request` | POST | Kirim OTP ke nomor HP |
| `/v1/auth/otp/verify` | POST | Verifikasi OTP, buat sesi registrasi |
| `/v1/kyc/ktp/ocr` | POST | Upload foto KTP, dapatkan hasil OCR |
| `/v1/kyc/liveness/result` | POST | Kirim `LivenessResult` dari NexusAI Engine (statusCode, skor) + hasil face-match |
| `/v1/kyc/status/{sessionId}` | GET | Cek status akhir e-KYC |
| `/v1/accounts/me` | GET | Info saldo & rekening pengguna |
| `/v1/topup/virtual-account` | POST | Generate VA untuk top up |
| `/v1/transfer` | POST | Eksekusi transfer dana |
| `/v1/transactions` | GET | Riwayat transaksi (dengan filter) |
| `/v1/payments/qris` | POST | Eksekusi pembayaran QRIS (Fase 2) |

## 8. Kontrol Keamanan

- TLS 1.3 di seluruh komunikasi client-server + certificate pinning di mobile app.
- Tokenisasi data sensitif (nomor rekening/VA) saat disimpan di database non-ledger.
- Enkripsi at-rest AES-256 untuk foto KTP di object storage; kunci dikelola via KMS/HSM.
- Rate limiting & anomaly detection pada endpoint OTP dan `runCognitiveDefense` result submission (mencegah brute-force/replay).
- Root/jailbreak & app-tampering detection di sisi mobile sebagai lapisan tambahan di luar NexusAI Engine.
- RBAC ketat untuk dashboard backoffice/admin.

## 9. Observability

- Metrics: latensi API per endpoint, distribusi `statusCode` e-KYC, tingkat sukses transaksi.
- Logging terstruktur (JSON) tanpa PII/data biometrik.
- Tracing terdistribusi antar-microservice (OpenTelemetry) untuk debug alur e-KYC end-to-end.
- Alerting: lonjakan status 403/406, error rate API di atas threshold, keterlambatan webhook payment.

## 10. Strategi Pengujian

| Jenis Uji | Cakupan |
|---|---|
| Unit test | Logika bisnis per service, ViewModel mobile |
| Integration test | Alur e-KYC end-to-end (mock Dukcapil/OCR di lingkungan staging) |
| Performance test | Validasi target latensi PRD (pipeline ≤10ms on-device, API p95 <800ms) |
| Security test / Pentest | Sebelum rilis produksi, wajib melibatkan pihak ketiga independen |
| UAT | Skenario dari PRD §6 (Alur Pengguna Utama) diuji end-to-end oleh tim internal |
