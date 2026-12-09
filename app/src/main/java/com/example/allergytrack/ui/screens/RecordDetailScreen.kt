package com.example.allergytrack.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.allergytrack.R
import com.example.allergytrack.model.AllergyRecord
import com.example.allergytrack.ui.components.AllergyPrimaryButton
import com.example.allergytrack.ui.components.AllergyScreenBackground
import com.example.allergytrack.ui.theme.AllergyColors
import com.example.allergytrack.ui.theme.AllergyTrackTheme
import androidx.compose.ui.res.stringResource

@Composable
fun RecordDetailScreen(
    record: AllergyRecord?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    isDeleting: Boolean = false,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    val backLabel = stringResource(R.string.detail_back)
    var showDeleteConfirmation by rememberSaveable { mutableStateOf(false) }
    if (showDeleteConfirmation && record != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { if (!isDeleting) showDeleteConfirmation = false },
            title = { Text(stringResource(R.string.detail_delete_title)) },
            text = { Text(stringResource(R.string.detail_delete_body, record.namaMakanan, record.tanggalPaparan)) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmation = false
                        onDelete()
                    },
                    enabled = !isDeleting,
                    modifier = Modifier.testTag("detail-confirm-delete"),
                    colors = ButtonDefaults.buttonColors(containerColor = AllergyColors.Error)
                ) { Text(stringResource(R.string.detail_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }, enabled = !isDeleting) {
                    Text(stringResource(R.string.detail_delete_cancel))
                }
            }
        )
    }
    AllergyScreenBackground(modifier) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .statusBarsPadding().navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        enabled = !isDeleting,
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White)
                            .semantics { contentDescription = backLabel }
                    ) {
                        Icon(painterResource(R.drawable.ic_journal_back), contentDescription = null,
                            tint = AllergyColors.Ink)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(stringResource(R.string.detail_title), style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(stringResource(R.string.detail_subtitle), style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }
                Spacer(Modifier.height(28.dp))

                if (record == null && isLoading) {
                    DetailCard {
                        Text(stringResource(R.string.detail_loading), style = MaterialTheme.typography.titleMedium)
                    }
                } else if (record == null) {
                    DetailCard {
                        Text(stringResource(R.string.detail_missing_title), style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.detail_missing_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = AllergyColors.Muted
                        )
                        Spacer(Modifier.height(20.dp))
                        AllergyPrimaryButton(stringResource(R.string.detail_back), onBack,
                            Modifier.fillMaxWidth(), enabled = !isDeleting)
                    }
                } else {
                    DetailCard {
                        Text(stringResource(R.string.detail_food_label), style = MaterialTheme.typography.labelMedium, color = AllergyColors.Primary)
                        Spacer(Modifier.height(12.dp))
                        Text(record.namaMakanan, style = MaterialTheme.typography.headlineLarge, color = AllergyColors.Ink)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            record.kategoriKeluhan,
                            modifier = Modifier.clip(RoundedCornerShape(100.dp))
                                .background(AllergyColors.PrimaryContainer).padding(horizontal = 14.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = AllergyColors.Primary
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(record.tanggalPaparan, style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Muted)
                    }
                    Spacer(Modifier.height(16.dp))

                    DetailCard {
                        Text(stringResource(R.string.detail_timeline), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(16.dp))
                        TimelinePoint(stringResource(R.string.detail_eating), record.jamMakan, AllergyColors.RecentAccent)
                        Spacer(Modifier.height(16.dp))
                        TimelinePoint(stringResource(R.string.detail_complaint), record.jamKeluhan, AllergyColors.Primary)
                    }
                    Spacer(Modifier.height(16.dp))

                    DetailCard {
                        Text(stringResource(R.string.detail_notes_title), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(16.dp))
                        DetailField(stringResource(R.string.detail_action), record.tindakan)
                        Spacer(Modifier.height(16.dp))
                        DetailField(stringResource(R.string.detail_notes), record.catatanTambahan)
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(
                        stringResource(R.string.home_safety),
                        style = MaterialTheme.typography.bodySmall,
                        color = AllergyColors.Muted
                    )
                    if (onEdit != null && onDelete != null) {
                        Spacer(Modifier.height(24.dp))
                        AllergyPrimaryButton(
                            stringResource(R.string.detail_edit),
                            onClick = onEdit,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isDeleting
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { showDeleteConfirmation = true },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                            enabled = !isDeleting,
                            shape = RoundedCornerShape(20.dp)
                        ) { Text(stringResource(R.string.detail_delete), color = AllergyColors.Error) }
                    }
                }
            }
        }
        Spacer(Modifier.align(Alignment.TopCenter).fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars).background(AllergyColors.GradientTop))
    }
}

@Composable
private fun DetailCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, AllergyColors.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.fillMaxWidth().heightIn(min = 112.dp).padding(20.dp), content = content)
    }
}

@Composable
private fun TimelinePoint(label: String, time: String, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.size(14.dp).clip(CircleShape).background(accent))
        Column {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Muted)
            Text(time, style = MaterialTheme.typography.titleMedium, color = AllergyColors.Ink)
        }
    }
}

@Composable
private fun DetailField(label: String, value: String) {
    Text(label, style = MaterialTheme.typography.labelMedium, color = AllergyColors.Muted)
    Spacer(Modifier.height(4.dp))
    Text(
        value.ifBlank { stringResource(R.string.detail_not_recorded) },
        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
        color = AllergyColors.Ink
    )
}

@Preview(name = "Detail kejadian", widthDp = 412, heightDp = 892)
@Preview(name = "Detail layar kecil", widthDp = 320, heightDp = 720, fontScale = 1.5f)
@Composable
private fun DetailPreview() {
    AllergyTrackTheme {
        RecordDetailScreen(
            AllergyRecord(1, "06 Des 2026", "08:00", "Roti telur", "Kulit", "09:00", "Istirahat", "Kulit gatal"),
            onBack = {}
        )
    }
}
