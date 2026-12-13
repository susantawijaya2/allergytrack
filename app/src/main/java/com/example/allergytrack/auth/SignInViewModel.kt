package com.example.allergytrack.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class SignInViewModel(private val gateway: AuthGateway) : ViewModel() {
    var isSigningIn by mutableStateOf(false)
        private set
    var signInFailed by mutableStateOf(false)
        private set

    fun signIn(idToken: String) {
        if (isSigningIn) return
        signInFailed = idToken.isBlank()
        if (signInFailed) return
        isSigningIn = true
        viewModelScope.launch {
            try {
                gateway.signIn(idToken)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                signInFailed = true
            } finally {
                isSigningIn = false
            }
        }
    }
}
