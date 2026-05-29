package com.passwordmanager.domain.usecase

import com.passwordmanager.domain.model.AuthState
import com.passwordmanager.domain.model.AuthError
import com.passwordmanager.domain.repository.AuthRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlin.test.assertIs

class AuthenticateUseCaseTest {

    // Simple mock implementation for testing
    private class MockAuthRepository : AuthRepository {
        var hasPinResult = false
        var biometricAvailableResult = false
        var biometricEnabledResult = false
        var authenticateWithPinResult: AuthState = AuthState.Authenticated("test-token")
        var authenticateWithBiometricResult: AuthState = AuthState.Authenticated("bio-token")
        var verifyPinResult = true
        var changePinResult = true
        var logoutCalled = false
        var setBiometricEnabledValue: Boolean? = null
        var lastPin: String? = null

        override suspend fun authenticateWithBiometric(): AuthState = authenticateWithBiometricResult
        override suspend fun authenticateWithPin(pin: String): AuthState {
            lastPin = pin
            return authenticateWithPinResult
        }
        override suspend fun setPin(pin: String) { lastPin = pin }
        override suspend fun hasPin(): Boolean = hasPinResult
        override suspend fun verifyPin(pin: String): Boolean = verifyPinResult
        override suspend fun changePin(oldPin: String, newPin: String): Boolean = changePinResult
        override suspend fun isBiometricAvailable(): Boolean = biometricAvailableResult
        override suspend fun isBiometricEnabled(): Boolean = biometricEnabledResult
        override suspend fun setBiometricEnabled(enabled: Boolean) { setBiometricEnabledValue = enabled }
        override fun getAuthState(): AuthState = AuthState.Idle
        override fun setAuthState(state: AuthState) {}
        override suspend fun logout() { logoutCalled = true }
    }

    @Test
    fun `authenticateWithPin should return Authenticated on success`() = runTest {
        val mockRepo = MockAuthRepository()
        mockRepo.authenticateWithPinResult = AuthState.Authenticated("test-token")
        val useCase = AuthenticateUseCase(mockRepo)

        val result = useCase.authenticateWithPin("1234")

        assertIs<AuthState.Authenticated>(result)
        assertEquals("test-token", result.token)
    }

    @Test
    fun `authenticateWithPin should pass correct pin to repository`() = runTest {
        val mockRepo = MockAuthRepository()
        val useCase = AuthenticateUseCase(mockRepo)

        useCase.authenticateWithPin("my-secret-pin")

        assertEquals("my-secret-pin", mockRepo.lastPin)
    }

    @Test
    fun `authenticateWithBiometric should return Failed if biometric unavailable`() = runTest {
        val mockRepo = MockAuthRepository()
        mockRepo.biometricAvailableResult = false
        val useCase = AuthenticateUseCase(mockRepo)

        val result = useCase.authenticateWithBiometric()

        assertIs<AuthState.Failed>(result)
        assertEquals(AuthError.BIOMETRIC_UNAVAILABLE, result.error)
    }

    @Test
    fun `authenticateWithBiometric should authenticate if biometric available`() = runTest {
        val mockRepo = MockAuthRepository()
        mockRepo.biometricAvailableResult = true
        mockRepo.authenticateWithBiometricResult = AuthState.Authenticated("bio-token")
        val useCase = AuthenticateUseCase(mockRepo)

        val result = useCase.authenticateWithBiometric()

        assertIs<AuthState.Authenticated>(result)
        assertEquals("bio-token", result.token)
    }

    @Test
    fun `hasPin should delegate to repository`() = runTest {
        val mockRepo = MockAuthRepository()
        mockRepo.hasPinResult = true
        val useCase = AuthenticateUseCase(mockRepo)

        assertTrue(useCase.hasPin())

        mockRepo.hasPinResult = false
        assertFalse(useCase.hasPin())
    }

    @Test
    fun `isBiometricAvailable should delegate to repository`() = runTest {
        val mockRepo = MockAuthRepository()
        mockRepo.biometricAvailableResult = true
        val useCase = AuthenticateUseCase(mockRepo)

        assertTrue(useCase.isBiometricAvailable())
    }

    @Test
    fun `isBiometricEnabled should delegate to repository`() = runTest {
        val mockRepo = MockAuthRepository()
        mockRepo.biometricEnabledResult = true
        val useCase = AuthenticateUseCase(mockRepo)

        assertTrue(useCase.isBiometricEnabled())
    }

    @Test
    fun `setBiometricEnabled should delegate to repository`() = runTest {
        val mockRepo = MockAuthRepository()
        val useCase = AuthenticateUseCase(mockRepo)

        useCase.setBiometricEnabled(true)

        assertEquals(true, mockRepo.setBiometricEnabledValue)
    }

    @Test
    fun `verifyPin should delegate to repository`() = runTest {
        val mockRepo = MockAuthRepository()
        mockRepo.verifyPinResult = true
        val useCase = AuthenticateUseCase(mockRepo)

        assertTrue(useCase.verifyPin("1234"))
    }

    @Test
    fun `changePin should delegate to repository`() = runTest {
        val mockRepo = MockAuthRepository()
        mockRepo.changePinResult = true
        val useCase = AuthenticateUseCase(mockRepo)

        assertTrue(useCase.changePin("old", "new"))
    }

    @Test
    fun `logout should delegate to repository`() = runTest {
        val mockRepo = MockAuthRepository()
        val useCase = AuthenticateUseCase(mockRepo)

        useCase.logout()

        assertTrue(mockRepo.logoutCalled)
    }

    @Test
    fun `setPin should delegate to repository`() = runTest {
        val mockRepo = MockAuthRepository()
        val useCase = AuthenticateUseCase(mockRepo)

        useCase.setPin("new-pin")

        assertEquals("new-pin", mockRepo.lastPin)
    }
}

// Helper function for running suspend tests
private fun runTest(block: suspend () -> Unit) {
    kotlinx.coroutines.runBlocking { block() }
}
