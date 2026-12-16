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
    reminderSettings: ReminderSettings = ReminderSettings(),
    onStorage: () -> Unit = onPrivacy,
    onAbout: () -> Unit = onPrivacy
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
            SecondaryMenuRow("Penyimpanan data", "Lokal & sinkronisasi Google", onStorage)
            SecondaryMenuRow("Privasi & batas penggunaan", "Pelajari cara diary digunakan", onPrivacy)
            SecondaryMenuRow("Tentang AllergyTrack", "Versi rancangan UAS · HT-08", onAbout)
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
fun DataStorageScreen(onBack: () -> Unit, onSummary: () -> Unit) {
    AllergyScreenBackground {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SecondaryHeader("Penyimpanan data", "Lokal offline-first & sinkronisasi Google.", onBack)
            Spacer(Modifier.height(8.dp))
            AllergyCard(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 172.dp).padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Lokal + cloud", style = MaterialTheme.typography.titleMedium, color = AllergyColors.Ink)
                        Text(
                            "Catatan tersimpan di Room Database perangkat dan tersinkron ke akun Google.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AllergyColors.Muted
                        )
                        Text(
                            "Sinkron otomatis saat terhubung internet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AllergyColors.Ink
                        )
                    }
                    Image(
                        painterResource(R.drawable.illustration_privacy_shield),
                        null,
                        Modifier.size(width = 124.dp, height = 128.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }
            AllergyCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Cara kerja penyimpanan", style = MaterialTheme.typography.titleMedium, color = AllergyColors.Ink)
                    Text(
                        "• Database lokal dipisahkan per akun Google (UID) sehingga catatan antar-akun tidak bercampur.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AllergyColors.Muted
                    )
                    Text(
                        "• Setelah masuk akun, catatan tetap dapat dibaca, ditambah, diubah, dan dihapus tanpa koneksi internet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AllergyColors.Muted
                    )
                    Text(
                        "• Backup sistem Android dinonaktifkan. Pemulihan di perangkat lain bergantung pada catatan yang sudah tersinkron ke Firestore.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AllergyColors.Muted
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Simpan salinan catatan", style = MaterialTheme.typography.titleMedium, color = AllergyColors.Ink)
                Text(
                    "Buat salinan ringkasan dalam bentuk PDF untuk disimpan sendiri atau dibawa saat konsultasi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AllergyColors.Muted
                )
                Spacer(Modifier.height(4.dp))
                Surface(
                    onClick = onSummary,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = AllergyColors.SurfaceSoft,
                    border = androidx.compose.foundation.BorderStroke(1.dp, AllergyColors.Border)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Buat ringkasan PDF", style = MaterialTheme.typography.labelLarge, color = AllergyColors.Ink)
                    }
                }
            }
        }
        SecondaryStatusBar()
    }
}

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    AllergyScreenBackground {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SecondaryHeader("Privasi & batas penggunaan", "Kamu mengendalikan catatanmu.", onBack)
            Spacer(Modifier.height(8.dp))
            AllergyCard(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 160.dp).padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Privasi akun pribadi", style = MaterialTheme.typography.titleMedium, color = AllergyColors.Ink)
                        Text(
                            "Akses catatan dibatasi hanya untuk akun Google pemiliknya dan tidak dibagikan otomatis ke pihak lain.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AllergyColors.Muted
                        )
                    }
                    Image(
                        painterResource(R.drawable.illustration_privacy_shield),
                        null,
                        Modifier.size(width = 116.dp, height = 120.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }
            AllergyCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Batas penggunaan diary", style = MaterialTheme.typography.titleMedium, color = AllergyColors.Ink)
                    Text(
                        "• AllergyTrack bersifat edukatif dan self-monitoring untuk membantu mencatat makanan serta keluhan yang muncul.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AllergyColors.Muted
                    )
                    Text(
                        "• Aplikasi tidak mendiagnosis alergi, tidak menetapkan terapi atau dosis obat, dan bukan pengganti tenaga kesehatan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AllergyColors.Muted
                    )
                    Text(
                        "• Pada tahap proyek perkuliahan, aplikasi digunakan memakai data simulasi dan tidak ditujukan untuk rekam medis nyata.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AllergyColors.Muted
                    )
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFFFFF0C6),
                border = androidx.compose.foundation.BorderStroke(1.dp, AllergyColors.Border)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Perhatian keadaan darurat", style = MaterialTheme.typography.titleSmall, color = AllergyColors.Ink)
                    Text(
                        "Jika terjadi reaksi berat atau keadaan darurat medis, segera cari pertolongan tenaga kesehatan atau fasilitas medis terdekat.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AllergyColors.Ink
                    )
                }
            }
        }
        SecondaryStatusBar()
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    AllergyScreenBackground {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SecondaryHeader("Tentang AllergyTrack", "Informasi aplikasi & modul HT-08.", onBack)
            Spacer(Modifier.height(8.dp))
            SecondaryHero("AllergyTrack\nModul HT-08", R.drawable.illustration_health_kit)
            AllergyCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Identitas aplikasi", style = MaterialTheme.typography.titleMedium, color = AllergyColors.Ink)
                    AboutInfoRow("Nama Modul", "AllergyTrack (HT-08)")
                    AboutInfoRow("Tema", "Paparan makanan dan keluhan alergi")
                    AboutInfoRow("Versi", "1.0 · Proyek UAS")
                    AboutInfoRow("Mata Kuliah", "Pemrograman Bergerak (SSI3140)")
                    AboutInfoRow("Institusi", "Program Studi Sistem Informasi, Universitas Ma Chung")
                    AboutInfoRow(
                        "Kelompok 8",
                        "Gede Susanta Wijaya (322410006)\nTimothy Nathaniel Christopher (322410016)"
                    )
                }
            }
            AllergyCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tujuan aplikasi", style = MaterialTheme.typography.titleMedium, color = AllergyColors.Ink)
                    Text(
                        "Membantu mencatat makanan yang dikonsumsi, waktu munculnya keluhan, dan tindakan sebagai diary pribadi yang terstruktur untuk disampaikan kepada tenaga kesehatan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AllergyColors.Muted
                    )
                }
            }
            Text(
                "HealthTrack Mobile Suite · HT-08 · Proyek UAS",
                style = MaterialTheme.typography.bodySmall,
                color = AllergyColors.Muted
            )
        }
        SecondaryStatusBar()
    }
}

@Composable
private fun AboutInfoRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = AllergyColors.Muted)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Ink)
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
