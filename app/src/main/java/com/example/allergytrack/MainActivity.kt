package com.example.allergytrack

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.allergytrack.data.AllergyDatabase
import com.example.allergytrack.data.toRecord
import com.example.allergytrack.ui.DiaryViewModel
import com.example.allergytrack.ui.SaveResult
import com.example.allergytrack.ui.components.FormButtons
import com.example.allergytrack.ui.components.FormSection
import com.example.allergytrack.ui.components.HistorySection
import com.example.allergytrack.ui.components.SummarySection
import com.example.allergytrack.ui.screens.HomeScreen
import com.example.allergytrack.ui.theme.AllergyTrackTheme
import com.example.allergytrack.util.AllergySummaryCalculator
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        setContent { AllergyTrackTheme { AllergyTrackApp() } }
    }
}

private object Destinations {
    const val HOME = "home"
    const val FORM = "form"
    const val JOURNAL = "journal"
}

@Composable
fun AllergyTrackApp(modifier: Modifier = Modifier) {
    val savedMessage = stringResource(R.string.home_saved)
    val saveFailedMessage = stringResource(R.string.home_save_failed)
    val context = LocalContext.current
    val dao = remember(context) { AllergyDatabase.getInstance(context).allergyRecordDao() }
    val recordsFlow = remember(dao) { dao.observeAll() }
    val entities by recordsFlow.collectAsState(initial = emptyList())
    val allergyRecords = remember(entities) { entities.map { it.toRecord() } }
    val diary: DiaryViewModel = viewModel { DiaryViewModel(dao) }
    val isSaving = diary.isSaving
    var destination by rememberSaveable { mutableStateOf(Destinations.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }
    val noticeScope = rememberCoroutineScope()
    val isHome = destination == Destinations.HOME

    LaunchedEffect(diary.saveResult) {
        val result = diary.saveResult ?: return@LaunchedEffect
        if (result == SaveResult.SAVED) destination = Destinations.HOME
        diary.consumeSaveResult()
        noticeScope.launch {
            snackbarHostState.showSnackbar(if (result == SaveResult.SAVED) savedMessage else saveFailedMessage)
        }
    }

    BackHandler(enabled = !isHome) { if (!isSaving) destination = Destinations.HOME }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = if (isHome) Color.Transparent else MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        when (destination) {
            Destinations.HOME -> HomeScreen(
                records = allergyRecords,
                onAdd = { destination = Destinations.FORM },
                onOpenJournal = { destination = Destinations.JOURNAL }
            )
            Destinations.FORM -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                TextButton(onClick = { destination = Destinations.HOME }, enabled = !isSaving) { Text(stringResource(R.string.home_back)) }
                Text("Tambah catatan", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(16.dp))
                FormSection(formState = diary.formState, onFormStateChange = diary::updateForm)
                Spacer(Modifier.height(16.dp))
                FormButtons(
                    onAddClick = diary::save,
                    onResetClick = diary::resetForm,
                    enabled = !isSaving
                )
            }
            Destinations.JOURNAL -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                TextButton(onClick = { destination = Destinations.HOME }) { Text(stringResource(R.string.home_back)) }
                Text("Jurnal alergi", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { destination = Destinations.FORM }) { Text("Tambah catatan") }
                Spacer(Modifier.height(24.dp))
                SummarySection(summary = AllergySummaryCalculator.calculate(allergyRecords))
                Spacer(Modifier.height(24.dp))
                HistorySection(records = allergyRecords)
            }
        }
    }
}
