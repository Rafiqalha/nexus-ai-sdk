package com.nexuspay.feature.onboarding

import com.nexuspay.core.network.api.*
import com.nexuspay.core.security.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var authApiService: AuthApiService
    private lateinit var sessionManager: SessionManager
    private lateinit var viewModel: OnboardingViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        authApiService = mock(AuthApiService::class.java)
        sessionManager = SessionManager()
        viewModel = OnboardingViewModel(authApiService, sessionManager)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `validateNikFormat should return true for valid 16 digit NIK`() {
        assertTrue(viewModel.validateNikFormat("3171012345670001"))
    }

    @Test
    fun `validateNikFormat should return false for invalid NIK`() {
        assertFalse(viewModel.validateNikFormat("12345"))
        assertFalse(viewModel.validateNikFormat("0171012345670001")) // starts with 0
        assertFalse(viewModel.validateNikFormat("abcdefghijklmnop"))
    }

    @Test
    fun `requestOtp success should update step to OTP_INPUT and store mockOtp`() = runTest {
        val phone = "081234567890"
        val mockResponse = RequestOtpResponse(
            status = "success",
            message = "OTP sent",
            phone_number = "+6281234567890",
            mock_otp = "123456",
            expires_in_seconds = 300
        )

        `when`(authApiService.requestOtp(RequestOtpRequest(phone))).thenReturn(Response.success(mockResponse))

        viewModel.onPhoneNumberChanged(phone)
        viewModel.requestOtp()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(OnboardingStep.OTP_INPUT, state.step)
        assertEquals("123456", state.mockOtpDisplay)
        assertNull(state.errorMessage)
    }

    @Test
    fun `verifyOtp success should update step to BASIC_DATA_INPUT and save session`() = runTest {
        val phone = "081234567890"
        val otp = "123456"

        val mockUser = UserDto(id = "usr_123", phone_number = "+6281234567890", full_name = null, status = "PENDING")
        val mockVerifyResponse = VerifyOtpResponse(
            access_token = "jwt_token_sample",
            token_type = "Bearer",
            expires_in = 86400,
            is_new_user = true,
            user = mockUser
        )

        `when`(authApiService.verifyOtp(VerifyOtpRequest(phone, otp))).thenReturn(Response.success(mockVerifyResponse))

        viewModel.onPhoneNumberChanged(phone)
        viewModel.onOtpCodeChanged(otp)
        viewModel.verifyOtp()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(OnboardingStep.BASIC_DATA_INPUT, state.step)
        assertEquals("jwt_token_sample", sessionManager.getAuthToken())
        assertEquals("usr_123", sessionManager.getUserId())
    }

    @Test
    fun `saveDraftRegistration success should update step to DRAFT_CREATED`() = runTest {
        sessionManager.saveSession("jwt_token_sample", "usr_123", "+6281234567890")

        val draftUser = DraftUserDto(
            id = "usr_123",
            phone_number = "+6281234567890",
            full_name = "Budi Santoso",
            date_of_birth = "1995-05-20",
            status = "PENDING",
            created_at = "2026-08-04T12:00:00Z"
        )
        val mockDraftResponse = RegisterDraftResponse(
            status = "success",
            message = "Draft created",
            user = draftUser
        )

        `when`(
            authApiService.registerDraft(
                token = "Bearer jwt_token_sample",
                body = RegisterDraftRequest(full_name = "Budi Santoso", nik = "3171012345670001", date_of_birth = "1995-05-20")
            )
        ).thenReturn(Response.success(mockDraftResponse))

        viewModel.onFullNameChanged("Budi Santoso")
        viewModel.onNikChanged("3171012345670001")
        viewModel.onDateOfBirthChanged("1995-05-20")
        viewModel.saveDraftRegistration()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(OnboardingStep.DRAFT_CREATED, state.step)
        assertEquals("Budi Santoso", state.draftRegisteredName)
        assertEquals("PENDING", state.registrationStatus)
    }
}
