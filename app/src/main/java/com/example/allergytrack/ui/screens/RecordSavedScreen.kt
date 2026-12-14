package com.example.allergytrack.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.allergytrack.R
import com.example.allergytrack.ui.components.AllergyPrimaryButton
import com.example.allergytrack.ui.components.AllergyScreenBackground
import com.example.allergytrack.ui.theme.AllergyColors

@Composable
fun RecordSavedScreen(foodName: String, onDetail: () -> Unit, onHome: () -> Unit) {
    AllergyScreenBackground {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Catatan tersimpan", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text("Detail kecilmu sudah tercatat.", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                Spacer(Modifier.height(44.dp))
                Image(painterResource(R.drawable.illustration_consultation_summary), null,
                    Modifier.fillMaxWidth().height(270.dp), contentScale = ContentScale.Fit)
                Spacer(Modifier.height(28.dp))
                Text("Satu cerita baru\ndi diarymu.", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(30.dp))
                Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
                    color = AllergyColors.JournalPeach) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("✓  Tersimpan di perangkat", style = MaterialTheme.typography.labelLarge)
                        Text(foodName, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                AllergyPrimaryButton("Lihat catatan", onDetail, Modifier.fillMaxWidth())
                Surface(onClick = onHome, modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(18.dp), color = AllergyColors.SurfaceSoft) {
                    Box(contentAlignment = Alignment.Center) { Text("Kembali ke beranda") }
                }
            }
        }
    }
}
