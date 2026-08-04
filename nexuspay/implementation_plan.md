# Implementation Plan - Epic 2: Auth Service & Initial Registration Flow (without e-KYC)

Implement the initial authentication and user registration flow (without e-KYC) across `backend/auth-service` and Android mobile app (`feature-onboarding`, `core-network`, `core-security`, `app`).

## User Review Required

> [!IMPORTANT]
> - **Dynamic OTP Generator**: OTP is dynamically generated on each request (not hardcoded/static). For dev convenience, the API response includes a `mock_otp` field (and logs it) so developers/testers can easily demo and verify the flow in the emulator.
> - **NIK Validation Rules (FR-03)**: NIK format is validated for 16 numeric digits and basic structure before saving. NIK is stored as a hash/encrypted in compliance with privacy guidelines.
> - **Registration Status**: Newly created user drafts are stored with status `"PENDING"` (Belum Aktif), ready for subsequent e-KYC verification.

## Open Questions

None. Requirements follow PRD FR-01 to FR-05 and TAD Section 7.

---

## Proposed Changes

### Backend (`backend/auth-service`)

#### [MODIFY] [package.json](file:///e:/PROJECT/nexuspay/backend/auth-service/package.json)
- Add `@nestjs/jwt` (`10.2.0`), `class-validator` (`0.14.1`), `class-transformer` (`0.5.1`) for JWT token creation and DTO input validation.

#### [NEW] [src/auth/dto/request-otp.dto.ts](file:///e:/PROJECT/nexuspay/backend/auth-service/src/auth/dto/request-otp.dto.ts)
- DTO for `POST /v1/auth/otp/request` validating phone number format (`phone_number`).

#### [NEW] [src/auth/dto/verify-otp.dto.ts](file:///e:/PROJECT/nexuspay/backend/auth-service/src/auth/dto/verify-otp.dto.ts)
- DTO for `POST /v1/auth/otp/verify` validating `phone_number` and 6-digit `otp`.

#### [NEW] [src/auth/dto/register-draft.dto.ts](file:///e:/PROJECT/nexuspay/backend/auth-service/src/auth/dto/register-draft.dto.ts)
- DTO for `POST /v1/auth/register/draft` validating `full_name`, 16-digit `nik`, and `date_of_birth` (YYYY-MM-DD).

#### [NEW] [src/auth/auth.service.ts](file:///e:/PROJECT/nexuspay/backend/auth-service/src/auth/auth.service.ts)
- `requestOtp`: Generates dynamic 6-digit OTP, stores it in memory repository with 5-minute expiration, logs and returns `mock_otp` in response for dev environment.
- `verifyOtp`: Validates OTP against stored records and expiration, generates JWT session token containing user payload (`sub`, `phone_number`).
- `registerDraft`: Hashing NIK, saving user registration draft in repository with status `PENDING`.

#### [NEW] [src/auth/auth.controller.ts](file:///e:/PROJECT/nexuspay/backend/auth-service/src/auth/auth.controller.ts)
- Routes:
  - `POST /v1/auth/otp/request`
  - `POST /v1/auth/otp/verify`
  - `POST /v1/auth/register/draft`

#### [NEW] [src/auth/auth.service.spec.ts](file:///e:/PROJECT/nexuspay/backend/auth-service/src/auth/auth.service.spec.ts)
- Unit tests verifying:
  - Dynamic OTP request and generation.
  - OTP verification with valid/invalid/expired OTP.
  - Draft registration creation and NIK validation.

#### [MODIFY] [src/app.module.ts](file:///e:/PROJECT/nexuspay/backend/auth-service/src/app.module.ts)
- Register `AuthModule` and `JwtModule`.

---

### Mobile App (Android)

#### [MODIFY] [gradle/libs.versions.toml](file:///e:/PROJECT/nexuspay/gradle/libs.versions.toml)
- Add `converter-gson` (`2.9.0`) for Retrofit JSON parsing.

#### [MODIFY] [core-network/build.gradle.kts](file:///e:/PROJECT/nexuspay/core-network/build.gradle.kts)
- Add dependency `retrofit2:converter-gson`.

#### [NEW] [core-network/src/main/java/com/nexuspay/core/network/api/AuthApiService.kt](file:///e:/PROJECT/nexuspay/core-network/src/main/java/com/nexuspay/core/network/api/AuthApiService.kt)
- Define Retrofit interface for `/v1/auth/otp/request`, `/v1/auth/otp/verify`, `/v1/auth/register/draft`.

#### [MODIFY] [core-network/src/main/java/com/nexuspay/core/network/NetworkModule.kt](file:///e:/PROJECT/nexuspay/core-network/src/main/java/com/nexuspay/core/network/NetworkModule.kt)
- Add GsonConverterFactory and provide `AuthApiService`.

#### [NEW] [core-security/src/main/java/com/nexuspay/core/security/SessionManager.kt](file:///e:/PROJECT/nexuspay/core-security/src/main/java/com/nexuspay/core/security/SessionManager.kt)
- Secure session storage for JWT token and current registration state.

#### [NEW] [feature-onboarding/src/main/java/com/nexuspay/feature/onboarding/OnboardingViewModel.kt](file:///e:/PROJECT/nexuspay/feature-onboarding/src/main/java/com/nexuspay/feature/onboarding/OnboardingViewModel.kt)
- ViewModel managing onboarding UI state:
  - Phone entry state -> request OTP API call -> transition to OTP screen.
  - OTP entry state -> verify OTP API call -> transition to Basic Data screen.
  - Basic Data entry state (Name, NIK, DOB) -> validate NIK -> save draft API call -> transition to Draft Saved screen.

#### [MODIFY] [feature-onboarding/src/main/java/com/nexuspay/feature/onboarding/OnboardingScreen.kt](file:///e:/PROJECT/nexuspay/feature-onboarding/src/main/java/com/nexuspay/feature/onboarding/OnboardingScreen.kt)
- Build Jetpack Compose UI screens with rich aesthetic design (NexusPay branding, gradient accents, modern text inputs, feedback snackbars/alerts, OTP display banner for dev):
  - Step 1: Input Phone Number
  - Step 2: Input 6-Digit OTP
  - Step 3: Input Basic Personal Information (Nama, NIK, Tanggal Lahir)
  - Step 4: Status Draft Registrasi (Belum Aktif - Pending e-KYC)

#### [MODIFY] [app/src/main/java/com/nexuspay/app/MainActivity.kt](file:///e:/PROJECT/nexuspay/app/src/main/java/com/nexuspay/app/MainActivity.kt)
- Host `OnboardingScreen` in `MainActivity`.

---

## Verification Plan

### Automated Tests
- Backend Unit Tests: Run `npm test` inside `backend/auth-service`.
- Mobile Build: Run `.\gradlew.bat assembleDebug` in root.
- Mobile Unit Tests: Run `.\gradlew.bat test` in root.

### Manual Verification
- Start `auth-service` backend (`npm run start:dev` inside `backend/auth-service` or docker compose).
- Run registration flow:
  1. Input phone number `081234567890` -> Tap "Kirim OTP".
  2. Observe dynamic `mock_otp` displayed on screen / API logs.
  3. Enter 6-digit OTP -> Tap "Verifikasi". Verify JWT session token generated.
  4. Enter Full Name ("Budi Santoso"), NIK ("3171012345670001"), Date of Birth ("1995-05-20").
  5. Tap "Simpan Draft Registrasi".
  6. Confirm success banner showing status "PENDING" (Belum Aktif).
