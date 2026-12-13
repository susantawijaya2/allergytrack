package com.example.allergytrack

import com.example.allergytrack.auth.AuthGateway
import com.example.allergytrack.auth.AuthUser
import com.example.allergytrack.auth.SignInViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SignInViewModelTest {
    @Before fun prepare() { Dispatchers.setMain(StandardTestDispatcher()) }
    @After fun finish() { Dispatchers.resetMain() }

    @Test fun pendingSignInRejectsDuplicateTapAndWaitsForFirebase() = runTest {
        val gateway = FakeAuth()
        val vm = SignInViewModel(gateway)
        vm.signIn("token")
        vm.signIn("token")
        runCurrent()
        assertEquals(1, gateway.calls)
        assertTrue(vm.isSigningIn)
        assertNull(gateway.user.value)
        gateway.result.complete(Unit)
        runCurrent()
        assertFalse(vm.isSigningIn)
        assertEquals("uid-one", gateway.user.value?.uid)
        assertFalse(vm.signInFailed)
    }

    @Test fun failedExchangeDoesNotCreateASession() = runTest {
        val gateway = FakeAuth()
        val vm = SignInViewModel(gateway)
        vm.signIn("token")
        runCurrent()
        gateway.result.completeExceptionally(java.io.IOException("Offline"))
        runCurrent()
        assertTrue(vm.signInFailed)
        assertFalse(vm.isSigningIn)
        assertNull(gateway.user.value)
    }

    @Test fun emptyTokenNeverReachesFirebase() = runTest {
        val gateway = FakeAuth()
        val vm = SignInViewModel(gateway)
        vm.signIn("")
        runCurrent()
        assertEquals(0, gateway.calls)
        assertTrue(vm.signInFailed)
    }

    @Test fun cancelledExchangeDoesNotInventASessionOrFailure() = runTest {
        val gateway = FakeAuth()
        val vm = SignInViewModel(gateway)
        vm.signIn("token")
        runCurrent()
        gateway.result.completeExceptionally(kotlinx.coroutines.CancellationException())
        runCurrent()
        assertNull(gateway.user.value)
        assertFalse(vm.isSigningIn)
        assertFalse(vm.signInFailed)
    }

    private class FakeAuth : AuthGateway {
        override val user = MutableStateFlow<AuthUser?>(null)
        val result = CompletableDeferred<Unit>()
        var calls = 0
        override suspend fun signIn(idToken: String) {
            calls++
            result.await()
            user.value = AuthUser("uid-one", "Nama", "name@example.com")
        }
    }
}
