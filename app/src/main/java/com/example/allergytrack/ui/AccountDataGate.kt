package com.example.allergytrack.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.allergytrack.R
import com.example.allergytrack.auth.AuthUser
import com.example.allergytrack.data.AccountLocalStorage
import com.example.allergytrack.ui.components.AllergyCard
import com.example.allergytrack.ui.components.AllergyScreenBackground
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private class AccountDataViewModel(private val storage: AccountLocalStorage, private val uid: String) : ViewModel() {
    var databaseName by mutableStateOf<String?>(null)
        private set
    var needsChoice by mutableStateOf(false)
        private set
    var busy by mutableStateOf(false)
        private set
    var failed by mutableStateOf(false)
        private set

    init { open() }
    fun open(useLegacy: Boolean? = null) {
        if (busy) return
        busy = true
        failed = false
        viewModelScope.launch {
            try {
                val name = withContext(Dispatchers.IO) {
                    when (useLegacy) {
                        true -> storage.useLegacy(uid)
                        false -> storage.startEmpty(uid)
                        null -> Unit
                    }
                    if (storage.needsLegacyChoice(uid)) null else storage.databaseName(uid)
                }
                databaseName = name
                needsChoice = name == null
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                failed = true
            } finally {
                busy = false
            }
        }
    }
}

@Composable
fun AccountDataGate(user: AuthUser, onSignOut: () -> Unit, content: @Composable (String) -> Unit) {
    val context = LocalContext.current
    val storage = remember(context) { AccountLocalStorage(context) }
    val model: AccountDataViewModel = viewModel(key = "local-data-${user.uid}") { AccountDataViewModel(storage, user.uid) }
    val name = model.databaseName
    if (name != null) {
        content(name)
        return
    }
    AllergyScreenBackground {
        Box(Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp), contentAlignment = Alignment.Center) {
            AllergyCard(Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (model.busy) {
                        CircularProgressIndicator()
                        Text(stringResource(R.string.auth_opening_notes))
                    } else if (model.failed) {
                        Text(stringResource(R.string.auth_local_data_failed))
                        Button(onClick = { model.open() }) { Text(stringResource(R.string.auth_retry)) }
                        TextButton(onClick = onSignOut) { Text(stringResource(R.string.account_sign_out)) }
                    } else if (model.needsChoice) {
                        Text(stringResource(R.string.auth_legacy_title), style = MaterialTheme.typography.headlineSmall)
                        Text(stringResource(R.string.auth_legacy_body, user.email ?: user.displayName ?: ""))
                        Button(onClick = { model.open(true) }) { Text(stringResource(R.string.auth_legacy_use)) }
                        OutlinedButton(onClick = { model.open(false) }) { Text(stringResource(R.string.auth_legacy_empty)) }
                    }
                }
            }
        }
    }
}
