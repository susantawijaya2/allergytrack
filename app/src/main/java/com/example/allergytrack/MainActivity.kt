package com.example.allergytrack

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.app.Activity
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.allergytrack.data.AllergyDatabase
import com.example.allergytrack.data.toRecord
import com.example.allergytrack.ui.DiaryViewModel
import com.example.allergytrack.ui.SaveResult
import com.example.allergytrack.ui.components.FormButtons
import com.example.allergytrack.ui.components.FormSection
import com.example.allergytrack.ui.screens.HomeScreen
import com.example.allergytrack.ui.screens.JournalScreen
import com.example.allergytrack.ui.screens.RecordDetailScreen
import com.example.allergytrack.ui.theme.AllergyTrackTheme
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
    const val RECORD_ID = "recordId"
    const val DETAIL = "detail/{$RECORD_ID}"
    fun detail(id: Long) = "detail/$id"
}

@Composable
fun AllergyTrackApp(modifier: Modifier = Modifier) {
    val savedMessage = stringResource(R.string.home_saved)
    val saveFailedMessage = stringResource(R.string.home_save_failed)
    val context = LocalContext.current
    val dao = remember(context) { AllergyDatabase.getInstance(context).allergyRecordDao() }
    val recordsFlow = remember(dao) { dao.observeAll() }
    val entities by recordsFlow.collectAsState(initial = null)
    val allergyRecords = remember(entities) { entities?.map { it.toRecord() } ?: emptyList() }
    val diary: DiaryViewModel = viewModel { DiaryViewModel(dao) }
    val isSaving = diary.isSaving
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val activity = context as? Activity
    SideEffect {
        activity?.let {
            WindowCompat.getInsetsController(it.window, it.window.decorView).isAppearanceLightStatusBars =
                currentRoute == Destinations.FORM
        }
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val noticeScope = rememberCoroutineScope()

    LaunchedEffect(diary.saveResult) {
        val result = diary.saveResult ?: return@LaunchedEffect
        if (result == SaveResult.SAVED) {
            navController.navigate(Destinations.HOME) {
                popUpTo(Destinations.HOME) { inclusive = false }
                launchSingleTop = true
            }
        }
        diary.consumeSaveResult()
        noticeScope.launch {
            snackbarHostState.showSnackbar(if (result == SaveResult.SAVED) savedMessage else saveFailedMessage)
        }
    }

    BackHandler(enabled = isSaving && currentRoute == Destinations.FORM) { }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = if (currentRoute == Destinations.FORM) MaterialTheme.colorScheme.background else Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = Destinations.HOME) {
            composable(Destinations.HOME) { HomeScreen(
                records = allergyRecords,
                isLoading = entities == null,
                onAdd = { navController.navigate(Destinations.FORM) },
                onOpenJournal = { navController.navigate(Destinations.JOURNAL) },
                onOpenDetail = { navController.navigate(Destinations.detail(it)) }
            ) }
            composable(Destinations.FORM) { Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                TextButton(onClick = { navController.popBackStack() }, enabled = !isSaving) { Text(stringResource(R.string.form_back)) }
                Text("Tambah catatan", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(16.dp))
                FormSection(formState = diary.formState, onFormStateChange = diary::updateForm)
                Spacer(Modifier.height(16.dp))
                FormButtons(
                    onAddClick = diary::save,
                    onResetClick = diary::resetForm,
                    enabled = !isSaving
                )
            } }
            composable(Destinations.JOURNAL) { JournalScreen(
                records = allergyRecords,
                isLoading = entities == null,
                onHome = {
                    navController.navigate(Destinations.HOME) {
                        popUpTo(Destinations.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onAdd = { navController.navigate(Destinations.FORM) },
                onOpenDetail = { navController.navigate(Destinations.detail(it)) }
            ) }
            composable(
                Destinations.DETAIL,
                arguments = listOf(navArgument(Destinations.RECORD_ID) { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong(Destinations.RECORD_ID)
                RecordDetailScreen(
                    record = allergyRecords.firstOrNull { it.id == id },
                    onBack = { navController.popBackStack() },
                    isLoading = entities == null
                )
            }
        }
    }
}
