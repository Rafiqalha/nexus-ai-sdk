# Product Requirements Document (PRD)
# NexusPay — Aplikasi Keuangan Digital dengan e-KYC Cognitive Defense Engine

| | |
|---|---|
| **Versi** | 1.0 |
| **Tanggal** | 2 Agustus 2026 |
| **Status** | Draft untuk pengembangan tim |
| **Tim** | HINOISHI (Rafiq Alhariri Andriansyah, Muhammad Bagus Kurniawan, Nur Fatima) |
| **Basis teknis** | Proposal Hackathon WRECK-IT 7.0 — *NexusAI: On-Device Cognitive Defense Engine* |
| **Dokumen terkait** | `2_Technical_Architecture_Document.md`, `3_system_architecture.mermaid`, `4_Antigravity_Agent_Brief.md` |

> **Catatan asumsi:** Nama produk "NexusPay" dan cakupan fitur di bawah adalah asumsi kerja berdasarkan permintaan "aplikasi seperti BRImo atau DANA". Sesuaikan nama, branding, dan entitas penerbit (bank/PJP) sebelum development lanjut. Modul **NexusAI Cognitive Defense Engine** dari proposal hackathon dipakai apa adanya (tanpa revisi) sebagai *security layer* di dalam alur e-KYC, bukan sebagai keseluruhan aplikasi.

---

## 1. Ringkasan Eksekutif

NexusPay adalah aplikasi keuangan digital (hybrid antara e-wallet dan mobile banking, mengacu pada model DANA dan BRImo) yang memungkinkan pengguna membuka akun, menyimpan saldo, transfer dana, membayar tagihan/QRIS, dan memantau riwayat transaksi — dengan proses **e-KYC (electronic Know Your Customer) yang diperkuat modul anti-deepfake on-device (NexusAI Engine)**.

Diferensiasi utama produk ini dibanding kompetitor: proses verifikasi wajah saat pendaftaran/re-KYC tidak hanya mengandalkan liveness check cloud konvensional, tetapi melewati **arsitektur pertahanan 5 lapis berbasis native C++** yang berjalan di perangkat pengguna (device-side), sehingga:
- Mendeteksi injeksi virtual camera/stream-injection sebelum sampai ke model AI.
- Mendeteksi video deepfake yang diputar ulang dari layar (pola Moiré) dan hasil generative AI (deepfake classifier on-device).
- Tidak mengirim data biometrik mentah ke server pihak ketiga mana pun (privacy-by-design), selaras dengan UU PDP No. 27/2022 dan POJK No. 21/2023.

## 2. Latar Belakang & Peluang Bisnis

- Fraud identitas digital pada proses KYC daring perbankan Indonesia meningkat signifikan seiring makin mudahnya teknologi *generative AI* (mis. model video generatif) menghasilkan wajah palsu dari satu foto KTP.
- Arsitektur KYC berbasis cloud konvensional punya tiga kelemahan: (1) risiko kebocoran data biometrik ke pihak ketiga, (2) latensi 300–800 ms yang membuka celah serangan real-time, (3) biaya *pay-per-API-call* yang memberatkan bank kecil/BPR.
- NexusPay memosisikan diri sebagai aplikasi keuangan yang *KYC-nya lebih aman dan lebih murah dioperasikan* dibanding solusi cloud-based, karena inti deteksi deepfake berjalan on-device.

## 3. Tujuan Produk & Metrik Keberhasilan

### 3.1 Tujuan Bisnis
- Menyediakan aplikasi keuangan digital yang dapat diadopsi bank umum, BPR, atau perusahaan PJP (Penyelenggara Jasa Pembayaran).
- Menurunkan tingkat fraud identitas pada proses onboarding dan re-verifikasi.
- Menurunkan biaya operasional KYC dibanding solusi cloud-only.

### 3.2 Tujuan Produk
- Onboarding nasabah baru end-to-end (registrasi → e-KYC → aktivasi akun) dalam satu sesi, < 5 menit.
- Transaksi harian (cek saldo, transfer, bayar) terasa instan dan andal.
- Kepatuhan penuh terhadap regulasi OJK dan perlindungan data pribadi.

### 3.3 Metrik Keberhasilan (KPI)

| Metrik | Target |
|---|---|
| Tingkat penyelesaian onboarding (registration completion rate) | ≥ 85% |
| Waktu rata-rata proses e-KYC (end-to-end di aplikasi) | ≤ 15 detik |
| Latensi pipeline deteksi NexusAI Engine (on-device) | ≤ 10 ms (sesuai desain proposal) |
| True Positive Rate deteksi deepfake | ≥ 92% |
| False Acceptance Rate deepfake lolos | < 3% |
| Crash-free session rate aplikasi mobile | ≥ 99.5% |
| Waktu respons API transaksi (p95) | < 800 ms |
| Uptime layanan backend | ≥ 99.9% |
| Skor kepuasan pengguna (CSAT) onboarding | ≥ 4.2 / 5 |

## 4. Target Pengguna

| Persona | Deskripsi | Kebutuhan Utama |
|---|---|---|
| **Nasabah Ritel Urban** | Pekerja/mahasiswa perkotaan, terbiasa pakai e-wallet | Onboarding cepat, UI modern, QRIS, transfer instan |
| **Nasabah Daerah/BPR** | Pengguna di wilayah dengan konektivitas terbatas | KYC tetap bisa berjalan meski sinyal lemah (bagian offline-capable), biaya transaksi rendah |
| **Merchant/UMKM** | Pemilik usaha kecil menengah | Terima pembayaran QRIS, riwayat transaksi harian, pencairan dana |
| **Tim Operasional Bank (internal)** | Staf compliance/fraud ops | Dashboard monitoring hasil e-KYC, status gate mana yang menolak transaksi (401/403/406) |

## 5. Lingkup Produk (Scope)

### 5.1 MVP (Fase 1 — Prioritas Development Awal)
- Registrasi akun & e-KYC (integrasi NexusAI Engine untuk Gate 1/2A/2B + modul tambahan OCR KTP & face-match)
- Login (PIN + biometric device-level)
- Dashboard saldo & rekening
- Top up saldo (transfer bank/virtual account)
- Transfer dana antar pengguna NexusPay
- Riwayat transaksi
- Notifikasi transaksi

### 5.2 Fase 2 (Pasca-MVP)
- Transfer antar bank (BI-FAST)
- Pembayaran QRIS merchant
- Pembayaran tagihan (listrik, pulsa, BPJS, dll.)
- Kartu virtual/fisik
- Customer support in-app (live chat/chatbot)

### 5.3 Fase 3 (Roadmap Lanjutan)
- Ekspansi ke iOS (mengikuti roadmap `.xcframework` di proposal NexusAI)
- Federated learning untuk update model deepfake tanpa mengekspos data biometrik
- Sertifikasi Common Criteria (ISO/IEC 15408) untuk ekspansi pasar

### 5.4 Di Luar Lingkup (Out of Scope)
- Produk pinjaman/kredit (fitur lending)
- Investasi/reksa dana/trading
- Integrasi langsung ke core banking system bank mitra (diasumsikan lewat API gateway pihak bank, bukan dibangun dari nol)

## 6. Alur Pengguna Utama (Key User Flows)

### 6.1 Registrasi & e-KYC
1. Pengguna input nomor HP → verifikasi OTP.
2. Input data diri dasar (nama, NIK, tanggal lahir).
3. Scan KTP → OCR ekstrak data → cross-check dengan input manual.
4. Sesi verifikasi wajah dimulai → **NexusAI Cognitive Defense Engine** dijalankan:
   - Gate 0 (DRM/lisensi SDK) → Gate 1 (deteksi virtual camera/HAL) → Gate 2A (deteksi pola Moiré) → Gate 2B (klasifikasi deepfake EfficientNet-B0 INT8) → Secure Memory Wipe.
   - Ditambah modul **Face Match** (bandingkan wajah live vs foto KTP) dan **verifikasi Dukcapil** (cross-check NIK ke Disdukcapil via bank/partner) — dua komponen ini **belum ada di proposal NexusAI** dan perlu dibangun terpisah, lihat Technical Architecture Document §4.3.
5. Jika semua gate lolos (status 200) → akun aktif. Jika gagal (401/403/406) → pengguna diarahkan ke alur retry/eskalasi ke verifikasi manual (video call CS).

### 6.2 Login Harian
- Buka app → verifikasi PIN atau biometric (fingerprint/face unlock bawaan OS, bukan NexusAI) → dashboard.

### 6.3 Top Up & Transfer
- Pilih metode top up (VA/transfer bank) → konfirmasi → saldo bertambah (via webhook payment gateway).
- Transfer: pilih penerima → nominal → konfirmasi PIN → notifikasi real-time ke kedua pihak.

### 6.4 Pembayaran QRIS (Fase 2)
- Scan QR merchant → tampil nominal & nama merchant → konfirmasi PIN → notifikasi sukses.

## 7. Functional Requirements

Notasi prioritas mengikuti MoSCoW: **M**ust have, **S**hould have, **C**ould have.

### 7.1 Modul Onboarding & Registrasi

| ID | Requirement | Prioritas |
|---|---|---|
| FR-01 | Sistem dapat memverifikasi nomor HP via OTP (SMS/WhatsApp) | M |
| FR-02 | Sistem dapat melakukan OCR pada foto KTP dan mengekstrak NIK, nama, tanggal lahir, alamat | M |
| FR-03 | Sistem dapat memvalidasi format NIK (16 digit, checksum wilayah) | M |
| FR-04 | Sistem menampilkan status verifikasi real-time (loading, sukses, gagal dengan alasan) | M |
| FR-05 | Sistem menyediakan alur eskalasi manual (video call CS) jika e-KYC otomatis gagal berulang | S |

### 7.2 Modul e-KYC / Cognitive Defense (integrasi NexusAI)

| ID | Requirement | Prioritas |
|---|---|---|
| FR-10 | Aplikasi memanggil `NexusAI.initializeEngine(apiKey, context)` sekali saat aplikasi start | M |
| FR-11 | Aplikasi memanggil `NexusAI.runCognitiveDefense()` di background thread (Dispatchers.IO) setiap sesi verifikasi wajah dimulai | M |
| FR-12 | Aplikasi menampilkan pesan berbeda berdasarkan `statusCode` hasil: 200 (lanjut), 401 (lisensi/sesi tidak valid → retry), 403 (kamera tidak sah terdeteksi → blokir & log fraud attempt), 406 (deepfake terdeteksi → blokir & log fraud attempt) | M |
| FR-13 | Sistem tidak menyimpan frame wajah mentah ke disk/log di sisi aplikasi maupun backend, sesuai prinsip Secure Memory Wipe pada engine | M |
| FR-14 | Sistem melakukan face-match antara frame live (setelah lolos NexusAI Engine) dengan foto KTP hasil OCR, dengan skor kemiripan minimum yang dikonfigurasi | M |
| FR-15 | Sistem melakukan verifikasi silang NIK ke data Dukcapil (via API bank/partner) sebelum akun diaktifkan penuh | M |
| FR-16 | Sistem mencatat setiap percobaan e-KYC (berhasil/gagal + gate penyebab) ke audit log untuk keperluan compliance & fraud analytics | M |
| FR-17 | Sistem menampilkan peringatan `LOW_LIGHT` dari engine dan meminta pengguna pindah ke tempat lebih terang, tanpa menghitungnya sebagai percobaan gagal | S |

### 7.3 Modul Autentikasi & Keamanan Sesi

| ID | Requirement | Prioritas |
|---|---|---|
| FR-20 | Pengguna dapat login dengan PIN 6 digit | M |
| FR-21 | Pengguna dapat login dengan biometric device (fingerprint/face unlock OS) sebagai opsi cepat | M |
| FR-22 | Sistem mengunci akun sementara setelah 5x percobaan PIN salah berturut-turut | M |
| FR-23 | Sesi otomatis logout setelah periode tidak aktif (idle timeout dikonfigurasi) | S |
| FR-24 | Sistem mendeteksi perangkat root/jailbreak dan membatasi akses fitur sensitif jika terdeteksi | S |

### 7.4 Modul Dashboard & Rekening

| ID | Requirement | Prioritas |
|---|---|---|
| FR-30 | Pengguna dapat melihat saldo dan nomor rekening/VA di halaman utama | M |
| FR-31 | Pengguna dapat menyembunyikan/menampilkan saldo (privacy toggle) | S |
| FR-32 | Pengguna dapat melihat ringkasan transaksi 5 terbaru di dashboard | M |

### 7.5 Modul Top Up

| ID | Requirement | Prioritas |
|---|---|---|
| FR-40 | Pengguna dapat generate Virtual Account untuk top up via transfer bank | M |
| FR-41 | Sistem menerima notifikasi webhook dari payment gateway dan otomatis update saldo | M |
| FR-42 | Pengguna menerima notifikasi push saat top up berhasil | M |

### 7.6 Modul Transfer Dana

| ID | Requirement | Prioritas |
|---|---|---|
| FR-50 | Pengguna dapat transfer ke sesama pengguna NexusPay menggunakan nomor HP/ID | M |
| FR-51 | Pengguna dapat transfer antar bank (BI-FAST) | S (Fase 2) |
| FR-52 | Sistem menampilkan konfirmasi rincian transfer sebelum eksekusi (nama penerima, nominal, biaya) | M |
| FR-53 | Sistem membutuhkan input PIN untuk konfirmasi setiap transfer | M |

### 7.7 Modul Pembayaran (Fase 2)

| ID | Requirement | Prioritas |
|---|---|---|
| FR-60 | Pengguna dapat scan QRIS dan membayar merchant | S |
| FR-61 | Pengguna dapat membayar tagihan (listrik, pulsa, BPJS, internet) | S |
| FR-62 | Merchant dapat melihat riwayat pembayaran masuk dan melakukan pencairan dana | C |

### 7.8 Modul Riwayat & Notifikasi

| ID | Requirement | Prioritas |
|---|---|---|
| FR-70 | Pengguna dapat melihat riwayat transaksi dengan filter (tanggal, jenis, status) | M |
| FR-71 | Pengguna dapat mengunduh/membagikan bukti transaksi (e-receipt) | S |
| FR-72 | Sistem mengirim notifikasi push untuk setiap transaksi masuk/keluar | M |

### 7.9 Modul Profil & Pengaturan

| ID | Requirement | Prioritas |
|---|---|---|
| FR-80 | Pengguna dapat mengubah PIN | M |
| FR-81 | Pengguna dapat mengaktifkan/menonaktifkan notifikasi | S |
| FR-82 | Pengguna dapat mengajukan re-KYC bila data berubah (mis. ganti KTP) | S |

### 7.10 Modul Internal (Backoffice — ringkas)

| ID | Requirement | Prioritas |
|---|---|---|
| FR-90 | Tim compliance dapat melihat dashboard hasil e-KYC (jumlah 200/401/403/406 per periode) | S |
| FR-91 | Tim ops dapat melakukan review manual untuk kasus e-KYC yang dieskalasi | S |

## 8. Non-Functional Requirements

| Kategori | Requirement | Target |
|---|---|---|
| **Performa** | Latensi pipeline NexusAI Engine on-device | ≤ 10 ms total, deteksi Gate 1 < 4 ms |
| **Performa** | Waktu cold start aplikasi | < 2 detik |
| **Performa** | Waktu respons API inti (p95) | < 800 ms |
| **Keamanan** | Enkripsi data in-transit | TLS 1.3 + certificate pinning |
| **Keamanan** | Enkripsi data at-rest (data sensitif/biometrik hasil OCR/foto KTP) | AES-256 |
| **Keamanan** | Tidak ada transmisi frame wajah mentah ke server (mengikuti Zero Data Transmission Architecture NexusAI) | Wajib |
| **Keamanan** | Penyimpanan kredensial di device | Android Keystore |
| **Kepatuhan** | UU PDP No. 27/2022 — minimisasi & perlindungan data pribadi | Wajib |
| **Kepatuhan** | POJK No. 21/2023 — keamanan layanan perbankan digital | Wajib |
| **Kepatuhan** | Prinsip autentikasi biometrik NIST SP 800-63B | Wajib (acuan desain) |
| **Reliabilitas** | Uptime layanan backend | ≥ 99.9% |
| **Reliabilitas** | Crash-free session rate | ≥ 99.5% |
| **Skalabilitas** | Backend dapat menangani lonjakan traffic saat jam sibuk (payday) | Auto-scaling horizontal |
| **Ketersediaan Offline** | Proses e-KYC (deteksi anti-spoofing) tetap dapat berjalan tanpa koneksi internet aktif (sesuai desain on-device NexusAI); sinkronisasi hasil ke server dilakukan setelah koneksi tersedia | Diinginkan (S) |
| **Aksesibilitas** | UI mendukung dynamic font size & screen reader dasar | S |
| **Lokalisasi** | Bahasa Indonesia sebagai bahasa utama | M |

## 9. Kepatuhan Regulasi (Compliance Matrix)

| Regulasi | Poin Relevan | Implementasi di Produk |
|---|---|---|
| UU No. 27/2022 (PDP) | Minimisasi pengumpulan & pemrosesan data pribadi (Pasal 16) | Zero Data Transmission pada e-KYC; audit log tanpa data biometrik mentah |
| POJK No. 21/2023 | Keamanan sistem layanan perbankan digital | Multi-gate defense, enkripsi end-to-end, MFA (PIN + biometric) |
| NIST SP 800-63B | Pedoman autentikasi digital & biometrik | Acuan desain threshold TPR/FAR pada model deepfake classifier |
| Ketentuan APU-PPT (anti pencucian uang) | Verifikasi identitas nasabah sebelum aktivasi penuh | Integrasi verifikasi Dukcapil sebelum status akun "aktif penuh" |

> **Catatan:** Sertifikasi/audit resmi ke OJK dan penetration testing pihak ketiga tetap wajib dilakukan sebelum produksi; PRD ini menjelaskan desain fungsional, bukan pengganti proses sertifikasi.

## 10. Asumsi & Ketergantungan

- Aplikasi berjalan di bawah lisensi entitas keuangan berizin (bank/PJP mitra); NexusPay tidak dianggap sebagai bank baru dari nol.
- Integrasi Dukcapil, BI-FAST, dan switching QRIS dilakukan lewat API yang disediakan bank/partner (bukan dibangun sendiri).
- Modul NexusAI Core SDK (.aar) dari proposal hackathon dipakai sebagai *dependency* pada layer native Android, tidak dimodifikasi kontraknya (tiga fungsi publik: `initializeEngine`, `runCognitiveDefense`, `release`).
- Perangkat target minimum: Android arm64-v8a, sesuai desain optimasi ARM NEON SIMD pada proposal.

## 11. Risiko & Mitigasi

| Risiko | Dampak | Mitigasi |
|---|---|---|
| Model deepfake classifier belum diuji pada dataset generatif terbaru (Veo 3/Sora/Kling) | False negative meningkat | Rencana fine-tuning berkelanjutan (sudah tercantum di roadmap proposal) |
| Kondisi cahaya rendah menurunkan akurasi | Pengguna sah gagal verifikasi | Brightness pre-check (`LOW_LIGHT`) + alur retry yang jelas |
| Ketergantungan pada API Dukcapil/bank mitra yang mungkin lambat/down | Onboarding terhambat | Circuit breaker + antrian retry + fallback verifikasi manual |
| Perangkat Android sangat beragam (fragmentasi) | Perbedaan performa engine on-device | Uji pada matrix perangkat kelas menengah representatif sebelum rilis |
| Regulasi berubah (mis. aturan baru OJK) | Perlu penyesuaian desain | Modul compliance dipisah agar mudah di-update tanpa mengubah core engine |

## 12. Rencana Analitik & Monitoring

- Event tracking: `registration_started`, `kyc_gate_result` (dengan gate & statusCode), `topup_success`, `transfer_success`, `payment_success`, `login_success/failed`.
- Dashboard fraud: distribusi status 401/403/406 per hari, per versi model, per wilayah (agregat, bukan data biometrik individual).
- Alerting: lonjakan tiba-tiba status 403/406 (indikasi upaya serangan massal) memicu notifikasi ke tim keamanan.

## 13. Roadmap & Milestone

| Fase | Cakupan | Estimasi |
|---|---|---|
| M0 — Fondasi | Setup proyek, arsitektur, integrasi NexusAI Core SDK sebagai dependency | 2 minggu |
| M1 — MVP | Registrasi, e-KYC, login, dashboard, top up, transfer sesama pengguna, riwayat | 4–6 minggu |
| M2 — Pembayaran | QRIS, bill payment, BI-FAST | 4 minggu |
| M3 — Pengerasan (Hardening) | Pentest, load test, audit compliance | 2–3 minggu |
| M4 — Ekspansi | iOS, federated learning, sertifikasi Common Criteria | Roadmap jangka panjang |

## 14. Lampiran

- Detail arsitektur teknis & tech stack → `2_Technical_Architecture_Document.md`
- Diagram arsitektur sistem (visual) → `3_system_architecture.mermaid`
- Panduan pemakaian dokumen ini bersama Antigravity → `4_Antigravity_Agent_Brief.md`
- Referensi teknis modul e-KYC → Proposal Hackathon *NexusAI: On-Device Cognitive Defense Engine* (dokumen asli, tidak direvisi)
