package com.example.allergytrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.allergytrack.ui.components.AllergyCard
import com.example.allergytrack.ui.components.AllergyScreenBackground
import com.example.allergytrack.ui.theme.AllergyColors

@Composable
fun AccountScreen(
    displayName: String?,
    email: String?,
    syncStatus: String?,
    isSyncing: Boolean,
    onSync: (() -> Unit)?,
    onBack: () -> Unit,
    onWatchedFoods: () -> Unit,
    onSavedFoods: () -> Unit,
    onSettings: () -> Unit,
    onSummary: () -> Unit
) {
    AllergyScreenBackground {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            SecondaryHeader("Profilmu", "Ruang kecil untuk preferensi pribadi.", onBack)
            Spacer(Modifier.height(32.dp))
            AllergyCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        Box(Modifier.size(64.dp).clip(CircleShape).background(AllergyColors.MetricIconBackground),
                            contentAlignment = Alignment.Center) {
                            Text(displayName?.firstOrNull()?.uppercase() ?: "A",
                                style = MaterialTheme.typography.titleLarge, color = AllergyColors.Ink)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(displayName?.takeIf { it.isNotBlank() } ?: "Pengguna",
                                style = MaterialTheme.typography.titleLarge, color = AllergyColors.Ink)
                            Text(email.orEmpty(), style = MaterialTheme.typography.bodySmall, color = AllergyColors.Muted)
                        }
                    }
                    Text("Terhubung dengan Google", style = MaterialTheme.typography.bodyMedium)
                    if (onSync != null) {
                        TextButton(onClick = onSync, enabled = !isSyncing, contentPadding = PaddingValues(0.dp)) {
                            Text(syncStatus ?: "Catatan tersinkron", style = MaterialTheme.typography.bodyMedium,
                                color = AllergyColors.Ink)
                        }
                    } else {
                        Text(syncStatus ?: "Catatan tersimpan di perangkat",
                            style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Ink)
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
            SecondaryMenuRow("Makanan yang diperhatikan", "Daftar pilihan yang kamu isi sendiri", onWatchedFoods)
            Spacer(Modifier.height(10.dp))
            SecondaryMenuRow("Makanan tersimpan", "Template untuk catatan berikutnya", onSavedFoods)
            Spacer(Modifier.height(10.dp))
            SecondaryMenuRow("Pengaturan aplikasi", "Pengingat dan preferensi tampilan", onSettings)
            Spacer(Modifier.height(10.dp))
            SecondaryMenuRow("Ringkasan konsultasi", "Pilih catatan yang ingin dibawa", onSummary)
            Spacer(Modifier.height(88.dp))
            Text("Catatan nyata yang kamu simpan di perangkat.",
                style = MaterialTheme.typography.bodySmall, color = AllergyColors.Muted)
        }
        Spacer(Modifier.align(Alignment.TopCenter).fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars).background(AllergyColors.GradientTop))
    }
}
