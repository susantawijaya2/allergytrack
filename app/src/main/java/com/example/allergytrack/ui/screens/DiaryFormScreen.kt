package com.example.allergytrack.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.allergytrack.R
import com.example.allergytrack.model.AllergyCategories
import com.example.allergytrack.model.AllergyFormState
import com.example.allergytrack.ui.components.AllergyPrimaryButton
import com.example.allergytrack.ui.components.AllergyScreenBackground
import com.example.allergytrack.ui.theme.AllergyColors
import com.example.allergytrack.ui.theme.AllergyTrackTheme
import com.example.allergytrack.util.AllergyValidator
import com.example.allergytrack.util.latestExposureDateUtc
import java.util.Calendar
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** The form uses only the fields in Room v1; its draft and save operation are owned by DiaryViewModel. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryFormScreen(
    formState: AllergyFormState,
    onFormStateChange: (AllergyFormState) -> Unit,
    isEditing: Boolean,
    isSaving: Boolean,
    onSave: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val foodRequired = stringResource(R.string.diary_form_food_required)
    val foodShort = stringResource(R.string.diary_form_food_short)
    val dateRequired = stringResource(R.string.diary_form_date_required)
    val mealTimeRequired = stringResource(R.string.diary_form_meal_time_required)
    var step by rememberSaveable(isEditing) { mutableIntStateOf(1) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showMealTimePicker by remember { mutableStateOf(false) }
    var showSymptomTimePicker by remember { mutableStateOf(false) }
    val foodStepScroll = rememberScrollState()
    val symptomStepScroll = rememberScrollState()

    BackHandler(enabled = step == 2 && !isSaving) { step = 1 }
    LaunchedEffect(formState.namaMakananError, formState.tanggalError, formState.jamMakanError) {
        if (formState.namaMakananError != null || formState.tanggalError != null || formState.jamMakanError != null) {
            step = 1
        }
    }

    if (showDatePicker) {
        val now = System.currentTimeMillis()
        val latestDateUtc = latestExposureDateUtc(now)
        val latestYear = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.YEAR)
        val selectableDates = remember(latestDateUtc, latestYear) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= latestDateUtc
                override fun isSelectableYear(year: Int) = year <= latestYear
            }
        }
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = parseExposureDateUtc(formState.tanggalPaparan)?.takeIf { it <= latestDateUtc },
            selectableDates = selectableDates
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    enabled = dateState.selectedDateMillis?.let { it <= latestDateUtc } == true,
                    onClick = {
                        dateState.selectedDateMillis?.takeIf { it <= latestDateUtc }?.let { selected ->
                            val format = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            onFormStateChange(formState.copy(tanggalPaparan = format.format(Date(selected)), tanggalError = null))
                            showDatePicker = false
                        }
                    }
                ) { Text(stringResource(R.string.diary_form_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.diary_form_cancel)) }
            }
        ) { DatePicker(state = dateState) }
    }
    if (showMealTimePicker) {
        val (hour, minute) = parseTime(formState.jamMakan)
        val state = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showMealTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    onFormStateChange(formState.copy(jamMakan = "%02d:%02d".format(Locale.ROOT, state.hour, state.minute), jamMakanError = null))
                    showMealTimePicker = false
                }) { Text(stringResource(R.string.diary_form_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showMealTimePicker = false }) { Text(stringResource(R.string.diary_form_cancel)) }
            },
            text = { TimePicker(state = state) }
        )
    }
    if (showSymptomTimePicker) {
        val (hour, minute) = parseTime(formState.jamKeluhan)
        val state = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showSymptomTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    onFormStateChange(formState.copy(jamKeluhan = "%02d:%02d".format(Locale.ROOT, state.hour, state.minute), jamKeluhanError = null))
                    showSymptomTimePicker = false
                }) { Text(stringResource(R.string.diary_form_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showSymptomTimePicker = false }) { Text(stringResource(R.string.diary_form_cancel)) }
            },
            text = { TimePicker(state = state) }
        )
    }

    AllergyScreenBackground(modifier) {
        Column(Modifier.fillMaxSize().imePadding().statusBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                IconButton(
                    onClick = { if (step == 2) step = 1 else onBack() },
                    enabled = !isSaving,
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White)
                ) {
                    Icon(painterResource(R.drawable.ic_journal_back), contentDescription = stringResource(R.string.detail_back),
                        tint = AllergyColors.Ink)
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(if (isEditing) R.string.diary_form_edit_title else R.string.diary_form_add_title),
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        stringResource(if (step == 1) R.string.diary_form_step_one else R.string.diary_form_step_two),
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(Modifier.weight(1f).height(4.dp).clip(CircleShape).background(Color.White))
                Box(Modifier.weight(1f).height(4.dp).clip(CircleShape)
                    .background(if (step == 2) Color.White else Color.White.copy(alpha = 0.45f)))
            }
            Surface(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 16.dp),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = Color.White
            ) {
                Column(Modifier.fillMaxSize()) {
                    Column(
                        Modifier.weight(1f).verticalScroll(if (step == 1) foodStepScroll else symptomStepScroll)
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (step == 1) {
                            Text(stringResource(R.string.diary_form_food_heading), style = MaterialTheme.typography.headlineSmall)
                            Text(stringResource(R.string.diary_form_food_hint), style = MaterialTheme.typography.bodyMedium,
                                color = AllergyColors.Muted)
                            FormTextField(
                                value = formState.namaMakanan,
                                onValueChange = { onFormStateChange(formState.copy(namaMakanan = it, namaMakananError = null)) },
                                label = stringResource(R.string.diary_form_food_name),
                                placeholder = stringResource(R.string.diary_form_food_placeholder),
                                error = formState.namaMakananError,
                                enabled = !isSaving,
                                singleLine = true
                            )
                            PickerField(
                                label = stringResource(R.string.diary_form_exposure_date),
                                value = formState.tanggalPaparan,
                                emptyLabel = stringResource(R.string.diary_form_choose_date),
                                error = formState.tanggalError,
                                enabled = !isSaving,
                                onClick = { showDatePicker = true }
                            )
                            PickerField(
                                label = stringResource(R.string.diary_form_exposure_time),
                                value = formState.jamMakan,
                                emptyLabel = stringResource(R.string.diary_form_choose_meal_time),
                                error = formState.jamMakanError,
                                enabled = !isSaving,
                                onClick = { showMealTimePicker = true }
                            )
                        } else {
                            Text(stringResource(R.string.diary_form_symptom_heading), style = MaterialTheme.typography.headlineSmall)
                            Text(stringResource(R.string.diary_form_symptom_hint), style = MaterialTheme.typography.bodyMedium,
                                color = AllergyColors.Muted)
                            Text(stringResource(R.string.diary_form_category), style = MaterialTheme.typography.titleSmall)
                            AllergyCategories.list.chunked(2).forEach { row ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    row.forEach { category ->
                                        FilterChip(
                                            selected = formState.kategoriKeluhan == category,
                                            onClick = {
                                                onFormStateChange(formState.copy(kategoriKeluhan = category, kategoriError = null))
                                            },
                                            label = { Text(category) },
                                            modifier = Modifier.weight(1f).heightIn(min = 54.dp),
                                            enabled = !isSaving,
                                            shape = RoundedCornerShape(18.dp),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = AllergyColors.PrimaryContainer,
                                                selectedLabelColor = AllergyColors.Primary
                                            ),
                                            border = FilterChipDefaults.filterChipBorder(
                                                enabled = !isSaving,
                                                selected = formState.kategoriKeluhan == category,
                                                borderColor = AllergyColors.ControlBorder,
                                                selectedBorderColor = AllergyColors.Primary
                                            )
                                        )
                                    }
                                }
                            }
                            formState.kategoriError?.let { Text(it, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error) }
                            if (formState.kategoriKeluhan == AllergyCategories.LAINNYA) {
                                FormTextField(
                                    value = formState.keluhanLainnya,
                                    onValueChange = { onFormStateChange(formState.copy(keluhanLainnya = it)) },
                                    label = stringResource(R.string.diary_form_other),
                                    enabled = !isSaving,
                                    singleLine = true
                                )
                            }
                            PickerField(
                                label = stringResource(R.string.diary_form_symptom_time),
                                value = formState.jamKeluhan,
                                emptyLabel = stringResource(R.string.diary_form_choose_symptom_time),
                                error = formState.jamKeluhanError,
                                enabled = !isSaving,
                                onClick = { showSymptomTimePicker = true }
                            )
                            FormTextField(
                                value = formState.tindakan,
                                onValueChange = { onFormStateChange(formState.copy(tindakan = it)) },
                                label = stringResource(R.string.diary_form_action),
                                enabled = !isSaving,
                                singleLine = true
                            )
                            FormTextField(
                                value = formState.catatanTambahan,
                                onValueChange = { onFormStateChange(formState.copy(catatanTambahan = it)) },
                                label = stringResource(R.string.diary_form_notes),
                                enabled = !isSaving,
                                singleLine = false
                            )
                        }
                    }
                    AllergyPrimaryButton(
                        label = stringResource(
                            when {
                                step == 1 -> R.string.diary_form_next
                                isEditing -> R.string.diary_form_save_edit
                                else -> R.string.diary_form_save_new
                            }
                        ),
                        onClick = {
                            if (step == 1) {
                                val nameError = when {
                                    formState.namaMakanan.isBlank() -> foodRequired
                                    formState.namaMakanan.trim().length < 2 -> foodShort
                                    else -> null
                                }
                                val dateError = if (formState.tanggalPaparan.isBlank()) dateRequired
                                    else AllergyValidator.validate(formState).first.tanggalError
                                val timeError = if (formState.jamMakan.isBlank()) mealTimeRequired else null
                                onFormStateChange(formState.copy(
                                    namaMakananError = nameError,
                                    tanggalError = dateError,
                                    jamMakanError = timeError
                                ))
                                if (nameError == null && dateError == null && timeError == null) step = 2
                            } else onSave()
                        },
                        modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 16.dp),
                        enabled = !isSaving
                    )
                }
            }
        }
        Spacer(Modifier.align(Alignment.TopCenter).fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars).background(AllergyColors.GradientTop))
    }
}

private val Indonesian = Locale.forLanguageTag("id-ID")

private fun parseExposureDateUtc(value: String): Long? {
    val format = SimpleDateFormat("dd MMM yyyy", Indonesian).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("UTC")
    }
    val position = ParsePosition(0)
    return format.parse(value.trim(), position)?.takeIf { position.index == value.trim().length }?.time
}

private fun parseTime(value: String): Pair<Int, Int> {
    val hour = value.substringBefore(':').toIntOrNull() ?: 12
    val minute = value.substringAfter(':', "").toIntOrNull() ?: 0
    return if (hour in 0..23 && minute in 0..59) hour to minute else 12 to 0
}

@Composable
private fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    enabled: Boolean,
    singleLine: Boolean,
    placeholder: String? = null,
    error: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        enabled = enabled,
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else 4,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = AllergyColors.SurfaceSoft,
            unfocusedContainerColor = AllergyColors.SurfaceSoft,
            focusedBorderColor = AllergyColors.Primary,
            unfocusedBorderColor = AllergyColors.ControlBorder
        )
    )
}

@Composable
private fun PickerField(
    label: String,
    value: String,
    emptyLabel: String,
    error: String?,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp),
            shape = RoundedCornerShape(18.dp),
            color = AllergyColors.SurfaceSoft,
            border = BorderStroke(1.dp, if (error == null) AllergyColors.ControlBorder else AllergyColors.Error)
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.Center) {
                Text(label, style = MaterialTheme.typography.bodySmall, color = AllergyColors.Muted)
                Spacer(Modifier.height(4.dp))
                Text(value.ifBlank { emptyLabel }, style = MaterialTheme.typography.bodyLarge,
                    color = if (value.isBlank()) AllergyColors.Muted else AllergyColors.Ink)
            }
        }
        error?.let { Text(it, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(start = 16.dp)) }
    }
}

@Preview(name = "Tambah catatan", widthDp = 412, heightDp = 892)
@Composable
private fun NewFormPreview() {
    AllergyTrackTheme {
        DiaryFormScreen(AllergyFormState(), {}, isEditing = false, isSaving = false, onSave = {}, onBack = {})
    }
}
