package com.example.allergytrack.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.allergytrack.R
import com.example.allergytrack.reminder.ReminderScheduler
import com.example.allergytrack.reminder.ReminderSettings
import com.example.allergytrack.reminder.ReminderStore
import com.example.allergytrack.ui.components.AllergyCard
import com.example.allergytrack.ui.components.AllergyPrimaryButton
import com.example.allergytrack.ui.components.AllergyScreenBackground
import com.example.allergytrack.ui.theme.AllergyColors
import com.example.allergytrack.ui.theme.AllergyTrackTheme
import java.util.Locale

private val reminderDays = listOf(
    2 to R.string.reminder_monday, 3 to R.string.reminder_tuesday,
    4 to R.string.reminder_wednesday, 5 to R.string.reminder_thursday,
    6 to R.string.reminder_friday, 7 to R.string.reminder_saturday,
    1 to R.string.reminder_sunday
)

@Composable
fun ReminderScreen(uid: String, onBack: () -> Unit, onSaved: () -> Unit = {}) {
    val context = LocalContext.current
    val store = remember(context) { ReminderStore(context) }
    val saved = remember(uid) { store.read(uid) }
    var enabled by rememberSaveable(uid) { mutableStateOf(saved.enabled) }
    var hour by rememberSaveable(uid) { mutableIntStateOf(saved.hour) }
    var minute by rememberSaveable(uid) { mutableIntStateOf(saved.minute) }
    var daysMask by rememberSaveable(uid) { mutableIntStateOf(saved.daysMask) }
    var savedNotice by rememberSaveable(uid) { mutableStateOf(false) }
    var permissionGranted by remember {
        mutableStateOf(Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context,
            Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
    }
    val requestPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permissionGranted = it
    }

    AllergyScreenBackground {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White)) {
                    Icon(painterResource(R.drawable.ic_journal_back),
                        contentDescription = stringResource(R.string.detail_back), tint = AllergyColors.Ink)
                }
                Column {
                    Text(stringResource(R.string.reminder_title), style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(stringResource(R.string.reminder_subtitle), style = MaterialTheme.typography.bodySmall, color = Color.White)
                }
            }

            AllergyCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.reminder_enable), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.reminder_enable_body), style = MaterialTheme.typography.bodySmall,
                            color = AllergyColors.Muted)
                    }
                    Switch(checked = enabled, onCheckedChange = { enabled = it; savedNotice = false })
                }
            }

            AllergyCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(stringResource(R.string.reminder_time), style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick = {
                        TimePickerDialog(context, { _, selectedHour, selectedMinute ->
                            hour = selectedHour
                            minute = selectedMinute
                            savedNotice = false
                        }, hour, minute, true).show()
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(String.format(Locale.ROOT, "%02d.%02d", hour, minute),
                            modifier = Modifier.padding(vertical = 7.dp), style = MaterialTheme.typography.titleMedium)
                    }
                    Text(stringResource(R.string.reminder_days), style = MaterialTheme.typography.titleMedium)
                    reminderDays.chunked(4).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { (day, label) ->
                                FilterChip(
                                    selected = daysMask and (1 shl day) != 0,
                                    onClick = { daysMask = daysMask xor (1 shl day); savedNotice = false },
                                    label = { Text(stringResource(label)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            Text(stringResource(R.string.reminder_timing_note), style = MaterialTheme.typography.bodySmall,
                color = AllergyColors.Muted)
            if (enabled && daysMask == 0) {
                Text(stringResource(R.string.reminder_choose_day), color = AllergyColors.Error)
            }
            if (savedNotice) {
                Text(stringResource(if (enabled && !permissionGranted) R.string.reminder_permission_missing
                    else R.string.reminder_saved), color = AllergyColors.Primary)
            }
            AllergyPrimaryButton(
                stringResource(R.string.reminder_save),
                onClick = {
                    store.write(uid, ReminderSettings(enabled, hour, minute, daysMask))
                    ReminderScheduler.activate(context, uid)
                    onSaved()
                    savedNotice = true
                    if (enabled && !permissionGranted && Build.VERSION.SDK_INT >= 33) {
                        requestPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !enabled || daysMask != 0
            )
            Spacer(Modifier.height(20.dp))
        }
        Spacer(Modifier.align(Alignment.TopCenter).fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars).background(AllergyColors.GradientTop))
    }
}

@Preview(widthDp = 412, heightDp = 892)
@Composable
private fun PreviewReminder() {
    AllergyTrackTheme { ReminderScreen("preview", {}) }
}
