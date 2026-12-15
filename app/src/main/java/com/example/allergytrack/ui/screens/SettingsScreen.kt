package com.example.allergytrack.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.allergytrack.R
import com.example.allergytrack.ui.components.AllergyCard
import com.example.allergytrack.ui.components.AllergyScreenBackground
import com.example.allergytrack.ui.theme.AllergyColors
import com.example.allergytrack.reminder.ReminderSettings
import java.util.Locale

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onReminder: () -> Unit,
    onPrivacy: () -> Unit,
    onSignOut: () -> Unit,
    reminderSettings: ReminderSettings = ReminderSettings()
) {
    var confirmSignOut by remember { mutableStateOf(false) }
    if (confirmSignOut) {
        AlertDialog(
            onDismissRequest = { confirmSignOut = false },
            title = { Text(stringResource(R.string.account_sign_out_title)) },
            text = { Text(stringResource(R.string.account_sign_out_body)) },
            confirmButton = {
                TextButton(onClick = { confirmSignOut = false; onSignOut() }) {
                    Text(stringResource(R.string.account_sign_out_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmSignOut = false }) {
                    Text(stringResource(R.string.account_sign_out_cancel))
                }
            }
        )
    }
    AllergyScreenBackground {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SecondaryHeader("Pengaturan", "Buat diary terasa lebih sesuai untukmu.", onBack)
            Spacer(Modifier.height(18.dp))
            SecondaryHero("Atur sesuai\nkebiasaanmu.", R.drawable.illustration_health_kit)
            Spacer(Modifier.height(20.dp))
            SecondaryMenuRow("Pengingat mencatat", reminderSettings.summaryLabel(), onReminder)
            SecondaryMenuRow("Tampilan", "Terang", onClick = null)
            SecondaryMenuRow("Penyimpanan data", "Lokal & sinkronisasi Google", onPrivacy)
            SecondaryMenuRow("Privasi & batas penggunaan", "Pelajari cara diary digunakan", onPrivacy)
            SecondaryMenuRow("Tentang AllergyTrack", "Versi rancangan UAS · HT-08", onPrivacy)
            Spacer(Modifier.height(32.dp))
            Surface(onClick = { confirmSignOut = true }, modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(20.dp), color = AllergyColors.SurfaceSoft,
                border = androidx.compose.foundation.BorderStroke(1.dp, AllergyColors.Border)) {
                Box(contentAlignment = Alignment.Center) {
                    Text("Keluar dari akun", style = MaterialTheme.typography.labelLarge, color = AllergyColors.Ink)
                }
            }
        }
        SecondaryStatusBar()
    }
}

internal fun ReminderSettings.summaryLabel(): String {
    if (!enabled) return "Nonaktif"
    val selectedDays = (1..7).count { includes(it) }
    val days = if (selectedDays == 7) "Setiap hari" else "$selectedDays hari dipilih"
    return "$days · " + String.format(Locale.ROOT, "%02d.%02d", hour, minute)
}

@Composable
fun PrivacyScreen(onBack: () -> Unit, onSummary: () -> Unit) {
    AllergyScreenBackground {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            SecondaryHeader("Data & privasi", "Kamu mengendalikan catatanmu.", onBack)
            Spacer(Modifier.height(32.dp))
            AllergyCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().height(188.dp).padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                        Text("Lokal + cloud", style = MaterialTheme.typography.titleMedium, color = AllergyColors.Ink)
                        Text("Tersimpan lokal dan tersinkron ke akun Google.",
                            style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Muted)
                        Text("Sinkron otomatis saat terhubung.", style = MaterialTheme.typography.bodySmall,
                            color = AllergyColors.Ink)
                    }
                    Image(painterResource(R.drawable.illustration_privacy_shield), null,
                        Modifier.size(width = 130.dp, height = 134.dp), contentScale = ContentScale.Fit)
                }
            }
            Spacer(Modifier.height(36.dp))
            Text("Simpan salinan catatan", style = MaterialTheme.typography.titleMedium, color = AllergyColors.Ink)
            Spacer(Modifier.height(16.dp))
            Text("Buat salinan ringkasan untuk disimpan sendiri atau dibawa saat konsultasi.",
                style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Muted)
            Spacer(Modifier.height(36.dp))
            Surface(onClick = onSummary, modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(20.dp), color = AllergyColors.SurfaceSoft,
                border = androidx.compose.foundation.BorderStroke(1.dp, AllergyColors.Border)) {
                Box(contentAlignment = Alignment.Center) { Text("Buat ringkasan PDF", color = AllergyColors.Ink) }
            }
            Spacer(Modifier.height(44.dp))
            Text("Tentang AllergyTrack", style = MaterialTheme.typography.titleMedium, color = AllergyColors.Ink)
            Spacer(Modifier.height(16.dp))
            Text("Diary makanan dan keluhan untuk membantu pencatatan. Aplikasi tidak menentukan diagnosis atau terapi.",
                style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Muted)
            Spacer(Modifier.height(68.dp))
            Text("Jika terjadi keadaan darurat, segera cari pertolongan medis.",
                style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Ink)
            Spacer(Modifier.height(32.dp))
            Text("HT-08 · Proyek UAS", style = MaterialTheme.typography.bodySmall, color = AllergyColors.Muted)
        }
        SecondaryStatusBar()
    }
}

@Composable
fun SecondaryHeader(title: String, subtitle: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        IconButton(onClick = onBack, modifier = Modifier.size(44.dp).clip(CircleShape).background(Color.White)) {
            Icon(painterResource(R.drawable.ic_journal_back), stringResource(R.string.detail_back), tint = AllergyColors.Ink)
        }
        Column {
            Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White)
        }
    }
}

@Composable
fun SecondaryHero(title: String, @DrawableRes image: Int) {
    AllergyCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(152.dp).padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = AllergyColors.Ink)
            Image(painterResource(image), null, Modifier.size(128.dp), contentScale = ContentScale.Fit)
        }
    }
}

@Composable
fun SecondaryMenuRow(title: String, subtitle: String, onClick: (() -> Unit)?) {
    val modifier = if (onClick == null) Modifier else Modifier.clickable(onClick = onClick)
    Row(
        Modifier.fillMaxWidth().height(72.dp).clip(RoundedCornerShape(20.dp))
            .background(AllergyColors.SurfaceSoft).then(modifier).padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = AllergyColors.Ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AllergyColors.Muted)
        }
        if (onClick != null) Text("›", style = MaterialTheme.typography.headlineSmall, color = AllergyColors.Ink)
    }
}

@Composable
private fun BoxScope.SecondaryStatusBar() {
    Spacer(Modifier.align(Alignment.TopCenter).fillMaxWidth()
        .windowInsetsTopHeight(WindowInsets.statusBars).background(AllergyColors.GradientTop))
}
