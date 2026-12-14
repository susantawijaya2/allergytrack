package com.example.allergytrack.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.allergytrack.R
import com.example.allergytrack.model.AllergyCategories
import com.example.allergytrack.model.AllergyRecord
import com.example.allergytrack.ui.components.AllergyCard
import com.example.allergytrack.ui.components.AllergyPrimaryButton
import com.example.allergytrack.ui.components.AllergyScreenBackground
import com.example.allergytrack.ui.theme.AllergyColors
import com.example.allergytrack.util.calendarDayKey
import com.example.allergytrack.util.journalRecordDayKey
import com.example.allergytrack.util.selectConsultationRecords
import com.example.allergytrack.util.writeConsultationPdf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val summaryLocale = Locale.forLanguageTag("id-ID")
private val summaryUtc = TimeZone.getTimeZone("UTC")

private fun summaryDate(key: String): String = try {
    val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
        isLenient = false; timeZone = summaryUtc
    }.parse(key) ?: return key
    SimpleDateFormat("d MMM yyyy", summaryLocale).apply { timeZone = summaryUtc }.format(parsed)
} catch (_: Exception) { key }

private fun summaryMillis(key: String): Long? = try {
    SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
        isLenient = false; timeZone = summaryUtc
    }.parse(key)?.time
} catch (_: Exception) { null }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummarySelectionScreen(
    records: List<AllergyRecord>,
    onBack: () -> Unit,
    onPreview: (String, String, String?) -> Unit
) {
    val validDates = remember(records) { records.mapNotNull { journalRecordDayKey(it.tanggalPaparan) } }
    val today = remember { calendarDayKey(System.currentTimeMillis()) }
    var start by rememberSaveable { mutableStateOf(validDates.minOrNull() ?: today) }
    var end by rememberSaveable { mutableStateOf(validDates.maxOrNull() ?: today) }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(validDates) {
        if (validDates.isNotEmpty() && start == today && end == today) {
            start = validDates.minOrNull() ?: today
            end = validDates.maxOrNull() ?: today
        }
    }
    var choosingStart by remember { mutableStateOf<Boolean?>(null) }
    var showCategory by remember { mutableStateOf(false) }
    val selected = remember(records, start, end, category) {
        selectConsultationRecords(records, start, end, category)
    }
    if (choosingStart != null) {
        val initial = if (choosingStart == true) start else end
        val picker = rememberDatePickerState(initialSelectedDateMillis = summaryMillis(initial))
        DatePickerDialog(onDismissRequest = { choosingStart = null },
            confirmButton = {
                TextButton(onClick = {
                    picker.selectedDateMillis?.let {
                        val key = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { timeZone = summaryUtc }.format(Date(it))
                        if (choosingStart == true) start = key else end = key
                    }
                    choosingStart = null
                }) { Text("Pilih") }
            }, dismissButton = { TextButton(onClick = { choosingStart = null }) { Text("Batal") } }) {
            DatePicker(picker)
        }
    }
    if (showCategory) {
        AlertDialog(onDismissRequest = { showCategory = false },
            title = { Text("Kategori keluhan") },
            text = {
                Column {
                    listOf<String?>(null) .plus(AllergyCategories.list).forEach { choice ->
                        Text(
                            choice ?: "Semua kategori",
                            Modifier.fillMaxWidth().clickable { category = choice; showCategory = false }
                                .padding(vertical = 12.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }, confirmButton = { TextButton(onClick = { showCategory = false }) { Text("Tutup") } })
    }
    AllergyScreenBackground {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            SecondaryHeader("Untuk konsultasi", "Pilih cerita yang ingin kamu bawa.", onBack)
            Spacer(Modifier.height(28.dp))
            AllergyCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().height(180.dp).padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                        Text("Catatan rapi.\nCerita jelas.", style = MaterialTheme.typography.titleMedium)
                        Text("Ringkas diary sesuai periode pilihanmu.", style = MaterialTheme.typography.bodyMedium,
                            color = AllergyColors.Muted)
                    }
                    Image(painterResource(R.drawable.illustration_consultation_summary), null,
                        Modifier.size(144.dp), contentScale = ContentScale.Fit)
                }
            }
            Spacer(Modifier.height(28.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SummaryField("Tanggal mulai", summaryDate(start), Modifier.weight(1f)) { choosingStart = true }
                SummaryField("Tanggal akhir", summaryDate(end), Modifier.weight(1f)) { choosingStart = false }
            }
            Spacer(Modifier.height(20.dp))
            SummaryField("Kategori", category ?: "Semua kategori", Modifier.fillMaxWidth()) { showCategory = true }
            Spacer(Modifier.height(32.dp))
            AllergyCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(selected.size.toString().padStart(2, '0'), style = MaterialTheme.typography.headlineLarge)
                        Text("catatan terpilih", style = MaterialTheme.typography.titleMedium)
                    }
                    Text("Makanan, waktu, keluhan, dan tindakan.", style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(26.dp))
            Text("Periode " + summaryDate(start) + " – " + summaryDate(end),
                style = MaterialTheme.typography.bodySmall, color = AllergyColors.Muted)
            if (start > end) {
                Spacer(Modifier.height(12.dp))
                Text("Tanggal akhir harus sama atau setelah tanggal mulai.", color = AllergyColors.Error)
            } else if (selected.isEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("Belum ada catatan pada pilihan ini.", color = AllergyColors.Muted)
            }
            Spacer(Modifier.height(38.dp))
            AllergyPrimaryButton("Pratinjau ringkasan",
                { onPreview(start, end, category) }, Modifier.fillMaxWidth(), enabled = start <= end && selected.isNotEmpty())
        }
    }
}

@Composable
private fun SummaryField(label: String, value: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier.height(78.dp), shape = RoundedCornerShape(18.dp),
        color = AllergyColors.SurfaceSoft) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = AllergyColors.Muted)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Ink)
        }
    }
}

@Composable
fun SummaryPreviewScreen(
    records: List<AllergyRecord>,
    startKey: String,
    endKey: String,
    category: String?,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val selected = remember(records, startKey, endKey, category) {
        selectConsultationRecords(records, startKey, endKey, category)
    }
    val period = summaryDate(startKey) + " – " + summaryDate(endKey)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) {
            try {
                writeConsultationPdf(context, uri, selected, period)
                onSaved()
            } catch (_: Exception) {
                Toast.makeText(context, "PDF belum berhasil disimpan. Coba lagi.", Toast.LENGTH_LONG).show()
            }
        }
    }
    AllergyScreenBackground {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            SecondaryHeader("Pratinjau ringkasan", period + " · " + selected.size + " catatan", onBack)
            Spacer(Modifier.height(30.dp))
            AllergyCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("AllergyTrack", style = MaterialTheme.typography.titleMedium)
                    Text("Diary makanan & keluhan", style = MaterialTheme.typography.bodyMedium)
                    Text(period, style = MaterialTheme.typography.bodySmall, color = AllergyColors.Muted)
                    HorizontalDivider(color = AllergyColors.Border)
                    Text(selected.size.toString() + " kejadian", style = MaterialTheme.typography.titleLarge)
                    selected.forEach { record ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(record.tanggalPaparan.take(6), Modifier.width(54.dp),
                                style = MaterialTheme.typography.bodySmall, color = AllergyColors.Muted)
                            Text(record.namaMakanan, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            Text(record.kategoriKeluhan.take(12), style = MaterialTheme.typography.bodySmall,
                                color = AllergyColors.Muted)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Ringkasan menggambarkan isi diary, bukan hasil diagnosis.",
                        style = MaterialTheme.typography.bodySmall, color = AllergyColors.Muted)
                }
            }
            Spacer(Modifier.height(28.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                AllergyPrimaryButton("Simpan PDF", {
                    launcher.launch("AllergyTrack-ringkasan-" + startKey + "-" + endKey + ".pdf")
                }, Modifier.weight(1f), enabled = selected.isNotEmpty())
                Surface(onClick = {
                    val message = selected.joinToString("\n") {
                        it.tanggalPaparan + " · " + it.namaMakanan + " · " + it.kategoriKeluhan
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Ringkasan AllergyTrack\n" + period + "\n" + message)
                    }
                    context.startActivity(Intent.createChooser(intent, "Bagikan ringkasan"))
                }, modifier = Modifier.weight(1f).height(54.dp),
                    shape = RoundedCornerShape(18.dp), color = AllergyColors.SurfaceSoft) {
                    Box(contentAlignment = Alignment.Center) { Text("Bagikan teks", style = MaterialTheme.typography.labelLarge) }
                }
            }
        }
    }
}

@Composable
fun SummaryReadyScreen(onInsights: () -> Unit, onPreview: () -> Unit) {
    AllergyScreenBackground {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Ringkasan siap", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Spacer(Modifier.height(64.dp))
                Image(painterResource(R.drawable.illustration_consultation_summary), null,
                    Modifier.fillMaxWidth().height(286.dp), contentScale = ContentScale.Fit)
                Spacer(Modifier.height(28.dp))
                Text("Siap dibawa\nsaat konsultasi.", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(20.dp))
                Text("Catatan dirangkum untuk membantu mengingat makanan, keluhan, dan urutan waktunya.",
                    style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Muted)
            }
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                AllergyPrimaryButton("Kembali ke wawasan", onInsights, Modifier.fillMaxWidth())
                Surface(onClick = onPreview, modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(18.dp), color = AllergyColors.SurfaceSoft) {
                    Box(contentAlignment = Alignment.Center) { Text("Lihat pratinjau") }
                }
            }
        }
    }
}
