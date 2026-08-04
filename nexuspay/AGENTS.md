# AGENTS.md — NexusPay

> Letakkan file ini di **root repo** (bukan di dalam `docs/`). Antigravity (dan agent coding lain yang mengikuti standar AGENTS.md) otomatis membaca file ini di setiap sesi.

## Ringkasan Proyek
NexusPay: aplikasi keuangan digital (mobile banking/e-wallet) dengan e-KYC yang diperkuat modul anti-deepfake on-device (**NexusAI Cognitive Defense Engine**, C++ native via JNI, dari proposal hackathon WRECK-IT 7.0).

## Dokumen Sumber Kebenaran (baca sebelum membuat Implementation Plan apa pun)
- `docs/1_PRD_NexusPay.md` — requirement produk, prioritas fitur (FR-xx), compliance
- `docs/2_Technical_Architecture_Document.md` — tech stack, struktur modul, model data, desain API
- `docs/3_system_architecture.mermaid` — diagram arsitektur
- `docs/4_Antigravity_Agent_Brief.md` — pembagian epic & guardrail
- `docs/5_Execution_Playbook.md` — urutan dispatch & goal prompt per epic

## Tech Stack
- **Mobile**: Kotlin, Jetpack Compose, Hilt, Retrofit, CameraX — arsitektur MVVM + Clean Architecture
- **Native security**: C++17 (NDK) — dependency biner `nexusai-sdk-release.aar` (NexusAI Core SDK). **Jangan pernah mengedit isi SDK ini**, hanya dikonsumsi lewat kontrak publik.
- **Backend**: pilih satu stack (Spring Boot **atau** NestJS) dan pertahankan konsisten di semua service.
- **Database**: PostgreSQL (ledger & akun), Redis (cache)
- **Message queue**: Kafka atau RabbitMQ

## Command Penting
- Build mobile: `.\gradlew.bat assembleDebug` (atau `./gradlew assembleDebug` di Linux/macOS)
- Test mobile: `.\gradlew.bat test` (atau `./gradlew test` di Linux/macOS)
- Jalankan backend (dev): `docker compose up --build`
- Test backend: `npm test` (di masing-masing folder backend/auth-service, backend/kyc-orchestrator-service, backend/ledger-service)

## Aturan Keras (Deny Rules)
Detail lengkap ada di `.agent/rules/security-guardrails.md`. Ringkasan:
1. Jangan pernah mengubah kontrak publik NexusAI SDK (`initializeEngine`, `runCognitiveDefense`, `release`) atau kode sumber di dalam `nexusai-sdk-release.aar`.
2. Jangan menyimpan, meng-log, atau mengirim gambar wajah/KTP mentah ke analytics, crash reporting, atau file log apa pun — di mobile maupun backend.
3. Jangan meng-auto-merge perubahan yang menyentuh alur e-KYC (`feature-onboarding`, `core-security`, `kyc-orchestrator-service`) tanpa review manusia eksplisit.
4. Gunakan hanya data KTP/wajah **sintetis/dummy** untuk seluruh test dan fixture — tidak boleh data asli siapa pun.
5. Jangan mengubah file di folder `docs/` — folder ini adalah sumber kebenaran requirement, bukan output kerja agent.

## Cara Kerja yang Diharapkan
1. Baca dokumen relevan di `docs/` sebelum membuat Task List/Implementation Plan.
2. Kerjakan **satu epic per dispatch** (lihat `docs/5_Execution_Playbook.md`), jangan gabung beberapa epic dalam satu goal.
3. Sertakan Task List, Implementation Plan, dan Walkthrough yang bisa direview manusia sebelum merge.
4. Untuk epic yang menyentuh e-KYC/keamanan (Epic 3, 4, 7), tandai eksplisit di Walkthrough bagian mana yang butuh review manual ekstra.

## Environment Versions (WAJIB — Jangan Diganti)
- **JDK**: 17.0.10 (Temurin/Corretto) — **JANGAN** pakai JDK 21.
- **Gradle**: 8.5 (via wrapper) — **JANGAN** upgrade ke 8.6/8.7.
- **Kotlin**: 1.9.22 — **JANGAN** upgrade ke 2.0.0.
- **Android**: compileSdk = 34, targetSdk = 34, minSdk = 24, AGP = 8.2.2.
- **Backend (pilih SATU)**:
  - Spring Boot: **3.2.2** + Java 17.
  - NestJS: **10.3.2** + Node.js **20.11.0 LTS**.
- **Infrastructure (Docker)**:
  - PostgreSQL: **16.2-alpine**.
  - Redis: **7.2.4-alpine**.