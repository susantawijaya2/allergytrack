package com.example.allergytrack.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.allergytrack.R
import com.example.allergytrack.ui.components.*
import com.example.allergytrack.ui.theme.AllergyColors

enum class GuideArticle { DIARY, LABEL }

@Composable
fun GuideScreen(
    onHome: () -> Unit,
    onJournal: () -> Unit,
    onInsights: () -> Unit,
    onDiaryArticle: () -> Unit,
    onLabelArticle: () -> Unit
) {
    AllergyScreenBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = { AllergyBottomNavigation(AppTab.GUIDE, onHome, onJournal, onInsights, onGuide = {}) }
        ) { inner ->
            Column(
                Modifier.fillMaxSize().padding(inner).statusBarsPadding().verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Ruang belajar", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                Text("Sedikit bacaan untuk diary yang lebih jelas.", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                Spacer(Modifier.height(8.dp))
                GuideV2Hero("Mulai dari\ndetail kecil.", "Belajar mencatat tanpa harus terburu-buru.", R.drawable.illustration_environment)
                Spacer(Modifier.height(8.dp))
                GuideV2Link(R.drawable.illustration_diary_consultation, "MEMULAI · 3 MENIT", "Mulai membuat diary", onDiaryArticle)
                GuideV2Link(R.drawable.illustration_reading_label, "LABEL MAKANAN · 3 MENIT", "Kenali isi kemasan", onLabelArticle)
                GuideV2Link(R.drawable.illustration_consultation_summary, "KONSULTASI · 2 MENIT", "Siapkan ceritamu", onInsights)
            }
        }
        GuideStatusBar()
    }
}

@Composable
private fun GuideV2Hero(title: String, body: String, @DrawableRes image: Int) {
    AllergyCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(176.dp).padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).height(140.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = AllergyColors.Ink)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Muted)
            }
            Image(painterResource(image), null, Modifier.size(width = 152.dp, height = 156.dp), contentScale = ContentScale.Fit)
        }
    }
}

@Composable
private fun GuideV2Link(@DrawableRes image: Int, eyebrow: String, title: String, onClick: () -> Unit) {
    AllergyCard(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth().height(122.dp).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(image), null, Modifier.size(100.dp), contentScale = ContentScale.Fit)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(eyebrow, style = MaterialTheme.typography.labelSmall, color = AllergyColors.Muted)
                Text(title, style = MaterialTheme.typography.titleMedium, color = AllergyColors.Ink)
            }
            Text("→", style = MaterialTheme.typography.titleLarge, color = AllergyColors.Ink)
        }
    }
}

@Composable
fun GuideArticleScreen(article: GuideArticle, onBack: () -> Unit) {
    val isDiary = article == GuideArticle.DIARY
    val uriHandler = LocalUriHandler.current
    AllergyScreenBackground {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.size(44.dp).clip(CircleShape).background(Color.White)) {
                    Icon(painterResource(R.drawable.ic_journal_back), stringResource(R.string.detail_back), tint = AllergyColors.Ink)
                }
                Column {
                    Text(if (isDiary) "Mulai membuat diary" else "Kenali isi kemasan",
                        style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(if (isDiary) "MEMULAI · 3 MENIT BACA" else "LABEL MAKANAN · 3 MENIT",
                        style = MaterialTheme.typography.bodySmall, color = Color.White)
                }
            }
            Spacer(Modifier.height(32.dp))
            GuideV2Hero(
                if (isDiary) "Detail kecil,\ncerita jelas." else "Baca dulu,\ncatat detailnya.",
                if (isDiary) "Tulis hal yang ingin kamu ingat kembali." else "Mulai dari daftar bahan pada kemasan.",
                if (isDiary) R.drawable.illustration_diary_consultation else R.drawable.illustration_reading_label
            )
            Spacer(Modifier.height(34.dp))
            val steps = if (isDiary) listOf(
                "01  Makanan dan waktunya" to "Catat nama makanan, jam makan, serta bahan yang kamu ketahui.",
                "02  Keluhan yang kamu rasakan" to "Tulis rincian keluhan dan kapan mulai muncul. Gunakan bahasamu sendiri.",
                "03  Bawa saat konsultasi" to "Ringkasan membantu mengingat urutan kejadian saat berbicara dengan tenaga kesehatan."
            ) else listOf(
                "Lihat daftar komposisi" to "Cari bahan yang ingin kamu perhatikan. Simpan bahan yang diketahui dalam diarymu.",
                "Periksa lagi saat membeli" to "Komposisi produk dapat berubah. Tampilan kemasan saja tidak memberi informasi lengkap.",
                "Tulis jika belum tahu" to "Bahan yang belum diketahui boleh kamu kosongkan, lalu dilengkapi nanti."
            )
            steps.forEach { (heading, body) ->
                Text(heading, style = MaterialTheme.typography.titleMedium, color = AllergyColors.Ink)
                Spacer(Modifier.height(12.dp))
                Text(body, style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Muted)
                Spacer(Modifier.height(38.dp))
            }
            Text(if (isDiary) "Referensi: ACAAI · Food allergy diagnosis" else "Sumber: FARE · foodallergy.org",
                style = MaterialTheme.typography.bodySmall, color = AllergyColors.Muted,
                modifier = Modifier.clickable {
                    uriHandler.openUri(if (isDiary) "https://acaai.org/allergies/diagnosis/"
                        else "https://www.foodallergy.org/resources/how-read-food-label")
                })
        }
        GuideStatusBar()
    }
}

@Composable
private fun BoxScope.GuideStatusBar() {
    Spacer(Modifier.align(Alignment.TopCenter).fillMaxWidth()
        .windowInsetsTopHeight(WindowInsets.statusBars).background(AllergyColors.GradientTop))
}
