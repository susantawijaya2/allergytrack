package com.example.allergytrack.auth

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.exceptions.ClearCredentialException
import com.example.allergytrack.R
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

data class AuthUser(val uid: String, val displayName: String?, val email: String?)

interface AuthGateway {
    val user: StateFlow<AuthUser?>
    suspend fun signIn(idToken: String)
}

class FirebaseSession private constructor(context: Context) : AuthGateway {
    private val appContext = context.applicationContext
    val webClientId = appContext.getString(R.string.default_web_client_id)
    private val firebaseApp = FirebaseApp.initializeApp(appContext)
    private val auth = firebaseApp?.takeIf { webClientId.isNotBlank() }?.let { FirebaseAuth.getInstance(it) }
    val isConfigured get() = auth != null
    private val mutableUser = MutableStateFlow(auth?.currentUser?.let { AuthUser(it.uid, it.displayName, it.email) })
    override val user: StateFlow<AuthUser?> = mutableUser

    init {
        auth?.addAuthStateListener { firebase ->
            mutableUser.value = firebase.currentUser?.let { AuthUser(it.uid, it.displayName, it.email) }
        }
    }

    override suspend fun signIn(idToken: String) {
        require(idToken.isNotBlank())
        val firebase = checkNotNull(auth) { "Firebase belum dikonfigurasi" }
        firebase.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
    }

    suspend fun signOut() {
        try {
            CredentialManager.create(appContext).clearCredentialState(ClearCredentialStateRequest())
        } catch (_: ClearCredentialException) {
            // Provider cleanup must not keep the Firebase session signed in.
        } finally {
            auth?.signOut()
        }
    }

    companion object {
        @Volatile private var instance: FirebaseSession? = null
        fun getInstance(context: Context) = instance ?: synchronized(this) {
            instance ?: FirebaseSession(context).also { instance = it }
        }
    }
}
