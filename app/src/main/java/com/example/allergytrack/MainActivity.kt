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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.allergytrack.model.AllergyCategories
import com.example.allergytrack.model.AllergyFormState
import com.example.allergytrack.model.AllergyRecord
import com.example.allergytrack.ui.components.FormButtons
import com.example.allergytrack.ui.components.FormSection
import com.example.allergytrack.ui.components.HistorySection
import com.example.allergytrack.ui.components.SummarySection
import com.example.allergytrack.ui.screens.HomeScreen
import com.example.allergytrack.ui.theme.AllergyTrackTheme
import com.example.allergytrack.util.AllergySummaryCalculator
import com.example.allergytrack.util.AllergyValidator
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
    // shortcut: catatan hanya bertahan selama sesi; persistensi masuk pada tahap data.
    val allergyRecords = remember { mutableStateListOf<AllergyRecord>() }
    var formState by remember { mutableStateOf(AllergyFormState()) }
    var destination by rememberSaveable { mutableStateOf(Destinations.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isHome = destination == Destinations.HOME

    BackHandler(enabled = !isHome) { destination = Destinations.HOME }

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
                TextButton(onClick = { destination = Destinations.HOME }) { Text(stringResource(R.string.home_back)) }
                Text("Tambah catatan", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(16.dp))
                FormSection(formState = formState, onFormStateChange = { formState = it })
                Spacer(Modifier.height(16.dp))
                FormButtons(
                    onAddClick = {
                        val (validatedState, isValid) = AllergyValidator.validate(formState)
                        formState = validatedState
                        if (isValid) {
                            val kategoriFinal = if (
                                validatedState.kategoriKeluhan == AllergyCategories.LAINNYA &&
                                validatedState.keluhanLainnya.isNotBlank()
                            ) {
                                "Lainnya (${validatedState.keluhanLainnya.trim()})"
                            } else {
                                validatedState.kategoriKeluhan.trim()
                            }
                            allergyRecords.add(
                                0,
                                AllergyRecord(
                                    id = (allergyRecords.maxOfOrNull { it.id } ?: 0L) + 1L,
                                    tanggalPaparan = validatedState.tanggalPaparan.trim(),
                                    jamMakan = validatedState.jamMakan.trim(),
                                    namaMakanan = validatedState.namaMakanan.trim(),
                                    kategoriKeluhan = kategoriFinal,
                                    jamKeluhan = validatedState.jamKeluhan.trim(),
                                    tindakan = validatedState.tindakan.trim(),
                                    catatanTambahan = validatedState.catatanTambahan.trim()
                                )
                            )
                            formState = AllergyFormState()
                            destination = Destinations.HOME
                            scope.launch { snackbarHostState.showSnackbar(savedMessage) }
                        }
                    },
                    onResetClick = { formState = AllergyFormState() }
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
