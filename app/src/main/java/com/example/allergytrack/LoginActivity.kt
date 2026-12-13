package com.example.allergytrack

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.allergytrack.auth.FirebaseSession
import com.example.allergytrack.auth.SignInViewModel
import com.example.allergytrack.ui.screens.LoginScreen
import com.example.allergytrack.ui.theme.AllergyTrackTheme
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        val session = FirebaseSession.getInstance(this)
        val credentials = CredentialManager.create(this)
        setContent {
            AllergyTrackTheme {
                val model: SignInViewModel = viewModel { SignInViewModel(session) }
                val user by session.user.collectAsState()
                var choosingAccount by remember { mutableStateOf(false) }
                var credentialError by remember { mutableStateOf<Int?>(null) }
                val scope = rememberCoroutineScope()
                val busy = choosingAccount || model.isSigningIn
                LaunchedEffect(user?.uid) {
                    if (user != null) {
                        startActivity(Intent(this@LoginActivity, MainActivity::class.java).addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        ))
                        finish()
                    }
                }
                BackHandler(enabled = busy) { }
                LoginScreen(
                    isLoading = busy,
                    isConfigured = session.isConfigured,
                    errorMessage = if (busy) null else credentialError?.let { stringResource(it) }
                        ?: if (model.signInFailed) stringResource(R.string.auth_sign_in_failed) else null,
                    onBack = { finish() },
                    onGoogleSignIn = {
                        if (!busy && session.isConfigured) {
                            choosingAccount = true
                            credentialError = null
                            scope.launch {
                                try {
                                    val option = GetSignInWithGoogleOption.Builder(session.webClientId).build()
                                    val response = credentials.getCredential(this@LoginActivity,
                                        GetCredentialRequest.Builder().addCredentialOption(option).build())
                                    val credential = response.credential
                                    check(credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)
                                    model.signIn(GoogleIdTokenCredential.createFrom(credential.data).idToken)
                                } catch (_: GetCredentialCancellationException) {
                                    // Closing the account chooser leaves the login screen ready to retry.
                                } catch (_: NoCredentialException) {
                                    credentialError = R.string.auth_no_google_account
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (_: Exception) {
                                    credentialError = R.string.auth_sign_in_failed
                                } finally {
                                    choosingAccount = false
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}
