package com.example.allergytrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.allergytrack.R
import com.example.allergytrack.ui.components.AllergyCard
import com.example.allergytrack.ui.components.AllergyScreenBackground
import com.example.allergytrack.ui.theme.AllergyColors
import com.example.allergytrack.ui.theme.AllergyTrackTheme

@Composable
fun AccountScreen(
    displayName: String?,
    email: String?,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
    isSigningOut: Boolean = false,
    syncStatus: String? = null,
    onSync: (() -> Unit)? = null,
    isSyncing: Boolean = false,
    onOpenReminder: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    var confirmSignOut by rememberSaveable { mutableStateOf(false) }
    if (confirmSignOut) {
        AlertDialog(
            onDismissRequest = { if (!isSigningOut) confirmSignOut = false },
            title = { Text(stringResource(R.string.account_sign_out_title)) },
            text = { Text(stringResource(R.string.account_sign_out_body)) },
            confirmButton = {
                TextButton(onClick = { confirmSignOut = false; onSignOut() }, enabled = !isSigningOut) {
                    Text(stringResource(R.string.account_sign_out_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmSignOut = false }, enabled = !isSigningOut) {
                    Text(stringResource(R.string.account_sign_out_cancel))
                }
            }
        )
    }
    AllergyScreenBackground(modifier) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    IconButton(
                        onClick = onBack,
                        enabled = !isSigningOut,
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White)
                    ) {
                        Icon(painterResource(R.drawable.ic_journal_back),
                            contentDescription = stringResource(R.string.detail_back), tint = AllergyColors.Ink)
                    }
                    Column {
                        Text(stringResource(R.string.account_title), style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(stringResource(R.string.account_subtitle), style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }
                Spacer(Modifier.height(28.dp))
                AllergyCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            Box(Modifier.size(66.dp).clip(CircleShape).background(AllergyColors.MetricIconBackground),
                                contentAlignment = Alignment.Center) {
                                Text(displayName?.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "A",
                                    style = MaterialTheme.typography.titleLarge, color = AllergyColors.Ink)
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(displayName?.takeIf { it.isNotBlank() } ?: stringResource(R.string.account_name_fallback),
                                    style = MaterialTheme.typography.titleLarge, color = AllergyColors.Ink)
                                Text(email?.takeIf { it.isNotBlank() } ?: stringResource(R.string.account_email_unavailable),
                                    style = MaterialTheme.typography.bodySmall, color = AllergyColors.Muted)
                            }
                        }
                        Text(stringResource(R.string.account_google_connected),
                            style = MaterialTheme.typography.labelLarge, color = AllergyColors.Primary)
                    }
                }
                Spacer(Modifier.height(24.dp))
                SecondaryMenuRow("Pengaturan aplikasi", "Pengingat dan preferensi tampilan", onOpenSettings)
                Spacer(Modifier.height(12.dp))
                AllergyCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.reminder_title), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.reminder_profile_body), style = MaterialTheme.typography.bodyMedium,
                            color = AllergyColors.Muted)
                        OutlinedButton(onClick = onOpenReminder, enabled = !isSigningOut) {
                            Text(stringResource(R.string.reminder_profile_link))
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
                AllergyCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(if (onSync != null) R.string.sync_title else R.string.account_local_title), style = MaterialTheme.typography.titleMedium)
                        Text(syncStatus ?: stringResource(R.string.account_local_description),
                            style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Muted)
                        if (onSync != null) {
                            OutlinedButton(onClick = onSync, enabled = !isSigningOut && !isSyncing) {
                                Text(stringResource(R.string.sync_now))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(32.dp))
                OutlinedButton(
                    onClick = { confirmSignOut = true },
                    enabled = !isSigningOut,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(stringResource(if (isSigningOut) R.string.account_signing_out else R.string.account_sign_out),
                        modifier = Modifier.padding(vertical = 10.dp), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        Spacer(Modifier.align(Alignment.TopCenter).fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars).background(AllergyColors.GradientTop))
    }
}

@Preview(name = "Profil Google", widthDp = 412, heightDp = 892)
@Composable
private fun AccountScreenPreview() {
    AllergyTrackTheme { AccountScreen("Nama pengguna", "nama@example.com", {}, {}) }
}
