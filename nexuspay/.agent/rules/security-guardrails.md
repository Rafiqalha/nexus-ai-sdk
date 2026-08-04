# Security & Compliance Guardrails — NexusPay

- Kontrak publik NexusAI SDK (initializeEngine, unCognitiveDefense, elease) bersifat FINAL. Jangan pernah memodifikasi, mem-fork, atau "memperbaiki" isi 
exusai-sdk-release.aar.
- Data biometrik (frame wajah, foto KTP) tidak boleh: disimpan permanen di client, di-log ke Logcat/console, dikirim ke crash reporting (mis. Firebase Crashlytics) atau analytics pihak ketiga, ditulis ke test fixture dalam bentuk asli.
- Semua test/fixture yang butuh "foto KTP" atau "wajah" wajib pakai data sintetis (generated placeholder), bukan foto orang sungguhan.
- Perubahan pada folder berikut WAJIB direview manusia sebelum merge, tidak boleh auto-merge meskipun test lulus: eature-onboarding/, core-security/, kyc-orchestrator-service/.
- Endpoint yang menerima OTP atau hasil e-KYC wajib punya rate limiting; jangan submit kode tanpa itu.
- Simpan NIK dalam bentuk hash/terenkripsi di database, jangan plaintext.
