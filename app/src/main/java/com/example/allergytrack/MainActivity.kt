package com.example.allergytrack

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.allergytrack.data.AllergyDatabase
import com.example.allergytrack.data.AllergyRecordDao
import com.example.allergytrack.data.ProfilePreferences
import com.example.allergytrack.auth.AuthUser
import com.example.allergytrack.auth.FirebaseSession
import com.example.allergytrack.reminder.ReminderScheduler
import com.example.allergytrack.reminder.ReminderStore
import com.example.allergytrack.ui.AccountDataGate
import com.example.allergytrack.sync.SyncedDiary
import com.example.allergytrack.data.toRecord
import com.example.allergytrack.ui.DiaryViewModel
import com.example.allergytrack.ui.SaveResult
import com.example.allergytrack.ui.screens.DiaryFormScreen
import com.example.allergytrack.ui.screens.HomeScreen
import com.example.allergytrack.ui.screens.JournalScreen
import com.example.allergytrack.ui.screens.InsightsScreen
import com.example.allergytrack.ui.screens.GuideScreen
import com.example.allergytrack.ui.screens.GuideArticle
import com.example.allergytrack.ui.screens.GuideArticleScreen
import com.example.allergytrack.ui.screens.RecordDetailScreen
import com.example.allergytrack.ui.screens.AccountScreen
import com.example.allergytrack.ui.screens.ReminderScreen
import com.example.allergytrack.ui.screens.SettingsScreen
import com.example.allergytrack.ui.screens.DataStorageScreen
import com.example.allergytrack.ui.screens.PrivacyScreen
import com.example.allergytrack.ui.screens.AboutScreen
import com.example.allergytrack.ui.screens.SummarySelectionScreen
import com.example.allergytrack.ui.screens.SummaryPreviewScreen
import com.example.allergytrack.ui.screens.SummaryReadyScreen
import com.example.allergytrack.ui.screens.ProfileSetupScreen
import com.example.allergytrack.ui.screens.WatchedFoodsScreen
import com.example.allergytrack.ui.screens.SavedFoodsScreen
import com.example.allergytrack.ui.screens.RecordSavedScreen
import com.example.allergytrack.ui.theme.AllergyTrackTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        val session = FirebaseSession.getInstance(this)
        val expectedUid = session.user.value?.uid
        setContent {
            AllergyTrackTheme {
                val user by session.user.collectAsState()
                val account = user
                if (account == null || account.uid != expectedUid) {
                    LaunchedEffect(account?.uid) {
                        startActivity(Intent(this@MainActivity, LoginActivity::class.java).addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        ))
                        finish()
                    }
                } else {
                    LaunchedEffect(account.uid) { ReminderScheduler.activate(this@MainActivity, account.uid) }
                    var signingOut by remember { mutableStateOf(false) }
                    val scope = rememberCoroutineScope()
                    val signOut: () -> Unit = {
                        if (!signingOut) {
                            signingOut = true
                            scope.launch {
                                try {
                                    ReminderScheduler.deactivate(this@MainActivity)
                                    session.signOut()
                                } finally { signingOut = false }
                            }
                        }
                    }
                    AccountDataGate(account, signOut) { databaseName ->
                        val dao = remember(databaseName) { AllergyDatabase.getInstance(this@MainActivity, databaseName).allergyRecordDao() }
                        SyncedDiary(dao, account, signOut, signingOut)
                    }
                }
            }
        }
    }
}

private object Destinations {
    const val HOME = "home"
    const val FORM = "form"
    const val JOURNAL = "journal"
    const val INSIGHTS = "insights"
    const val GUIDE = "guide"
    const val GUIDE_DIARY = "guide/diary"
    const val GUIDE_LABEL = "guide/label"
    const val ACCOUNT = "account"
    const val REMINDER = "reminder"
    const val SETTINGS = "settings"
    const val STORAGE = "storage"
    const val PRIVACY = "privacy"
    const val ABOUT = "about"
    const val SUMMARY = "summary"
    const val SUMMARY_PREVIEW = "summary/preview"
    const val SUMMARY_READY = "summary/ready"
    const val PROFILE_SETUP = "profile/setup"
    const val WATCHED_FOODS = "profile/watched"
    const val SAVED_FOODS = "profile/foods"
    const val RECORD_ID = "recordId"
    const val RECORD_SAVED = "record/saved/{$RECORD_ID}"
    fun saved(id: Long) = "record/saved/$id"
    const val DETAIL = "detail/{$RECORD_ID}"
    const val EDIT = "edit/{$RECORD_ID}"
    fun detail(id: Long) = "detail/$id"
    fun edit(id: Long) = "edit/$id"
}

@Composable
fun AllergyTrackApp(
    dao: AllergyRecordDao,
    user: AuthUser,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
    isSigningOut: Boolean = false,
    onLocalCommit: () -> Unit = {},
    onSync: (() -> Unit)? = null,
    syncStatus: String? = null,
    isSyncing: Boolean = false
) {
    val savedMessage = stringResource(R.string.home_saved)
    val saveFailedMessage = stringResource(R.string.home_save_failed)
    val updatedMessage = stringResource(R.string.detail_updated)
    val editCopiedMessage = stringResource(R.string.detail_edit_copied)
    val deletedMessage = stringResource(R.string.detail_deleted)
    val updateFailedMessage = stringResource(R.string.detail_update_failed)
    val deleteFailedMessage = stringResource(R.string.detail_delete_failed)
    val missingMessage = stringResource(R.string.detail_record_missing)
    val recordsFlow = remember(dao) { dao.observeAll() }
    val entities by recordsFlow.collectAsState(initial = null)
    val allergyRecords = remember(entities) { entities?.map { it.toRecord() } ?: emptyList() }
    val diary: DiaryViewModel = viewModel(key = "diary-${user.uid}") { DiaryViewModel(dao, onLocalCommit) }
    val context = LocalContext.current
    val profile = remember(user.uid) { ProfilePreferences(context, user.uid) }
    val setupDone = remember(user.uid) { profile.isSetupComplete }
    var nickname by rememberSaveable(user.uid) { mutableStateOf(profile.nickname) }
    var watchedFoods by rememberSaveable(user.uid) { mutableStateOf(profile.watchedFoods.toList()) }
    var savedTemplates by remember { mutableStateOf(profile.readTemplates()) }
    var reminderSettings by remember(user.uid) { mutableStateOf(ReminderStore(context).read(user.uid)) }
    val isSaving = diary.isSaving
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val noticeScope = rememberCoroutineScope()
    var summaryStartKey by rememberSaveable { mutableStateOf("") }
    var summaryEndKey by rememberSaveable { mutableStateOf("") }
    var summaryCategory by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(diary.saveResult) {
        val result = diary.saveResult ?: return@LaunchedEffect
        when (result) {
            SaveResult.SAVED -> navController.navigate(Destinations.saved(diary.lastSavedId ?: 0L)) {
                popUpTo(Destinations.HOME) { inclusive = false }
                launchSingleTop = true
            }
            SaveResult.UPDATED, SaveResult.EDIT_COPIED, SaveResult.DELETED -> navController.popBackStack()
            else -> Unit
        }
        diary.consumeSaveResult()
        if (result != SaveResult.SAVED) noticeScope.launch {
            val message = when (result) {
                SaveResult.SAVED -> savedMessage
                SaveResult.UPDATED -> updatedMessage
                SaveResult.EDIT_COPIED -> editCopiedMessage
                SaveResult.DELETED -> deletedMessage
                SaveResult.FAILED -> saveFailedMessage
                SaveResult.UPDATE_FAILED -> updateFailedMessage
                SaveResult.DELETE_FAILED -> deleteFailedMessage
                SaveResult.NOT_FOUND -> missingMessage
            }
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = isSaving && currentRoute in setOf(Destinations.FORM, Destinations.EDIT, Destinations.DETAIL)) { }
    BackHandler(enabled = !isSaving && currentRoute == Destinations.EDIT) {
        diary.cancelEdit()
        navController.popBackStack()
    }
    BackHandler(enabled = isSigningOut) { }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        NavHost(navController = navController,
            startDestination = if (setupDone) Destinations.HOME else Destinations.PROFILE_SETUP,
            modifier = Modifier.padding(innerPadding)) {
            composable(Destinations.PROFILE_SETUP) {
                ProfileSetupScreen(
                    initialName = nickname.ifBlank { user.displayName?.substringBefore(' ').orEmpty() },
                    initialFoods = watchedFoods.toSet(),
                    onSave = { name, foods ->
                        profile.save(name, foods)
                        nickname = name
                        watchedFoods = foods.toList()
                        navController.navigate(Destinations.HOME) {
                            popUpTo(Destinations.PROFILE_SETUP) { inclusive = true }
                        }
                    },
                    onBack = onSignOut
                )
            }
            composable(Destinations.HOME) { HomeScreen(
                records = allergyRecords,
                isLoading = entities == null,
                displayName = nickname.ifBlank { user.displayName?.substringBefore(' ').orEmpty() },
                onAdd = { diary.beginCreate(); navController.navigate(Destinations.FORM) },
                onOpenJournal = { navController.navigate(Destinations.JOURNAL) },
                onOpenDetail = { navController.navigate(Destinations.detail(it)) },
                onOpenAccount = { navController.navigate(Destinations.ACCOUNT) },
                onOpenInsights = { navController.navigate(Destinations.INSIGHTS) { launchSingleTop = true } },
                onOpenGuide = { navController.navigate(Destinations.GUIDE) { launchSingleTop = true } }
            ) }
            composable(Destinations.ACCOUNT) {
                AccountScreen(nickname.ifBlank { user.displayName.orEmpty() }, user.email,
                    onBack = { navController.popBackStack() },
                    syncStatus = syncStatus, onSync = onSync, isSyncing = isSyncing,
                    onWatchedFoods = { navController.navigate(Destinations.WATCHED_FOODS) },
                    onSavedFoods = { navController.navigate(Destinations.SAVED_FOODS) },
                    onSettings = { navController.navigate(Destinations.SETTINGS) },
                    onSummary = { navController.navigate(Destinations.SUMMARY) })
            }
            composable(Destinations.WATCHED_FOODS) {
                WatchedFoodsScreen(watchedFoods.toSet(),
                    onBack = { navController.popBackStack() },
                    onSave = { foods ->
                        profile.saveWatchedFoods(foods)
                        watchedFoods = foods.toList()
                        navController.popBackStack()
                    })
            }
            composable(Destinations.SAVED_FOODS) {
                SavedFoodsScreen(
                    records = allergyRecords,
                    savedTemplates = savedTemplates,
                    onSaveTemplate = {
                        profile.saveTemplate(it)
                        savedTemplates = profile.readTemplates()
                    },
                    onUse = { name ->
                        diary.beginCreate()
                        diary.updateForm(diary.formState.copy(namaMakanan = name))
                        navController.navigate(Destinations.FORM)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Destinations.RECORD_SAVED,
                arguments = listOf(navArgument(Destinations.RECORD_ID) { type = NavType.LongType })) { entry ->
                val savedId = entry.arguments?.getLong(Destinations.RECORD_ID) ?: 0L
                RecordSavedScreen(
                    foodName = allergyRecords.firstOrNull { it.id == savedId }?.namaMakanan
                        ?: diary.lastSavedFoodName,
                    onDetail = { if (savedId > 0L) navController.navigate(Destinations.detail(savedId)) },
                    onHome = { navController.navigate(Destinations.HOME) {
                        popUpTo(Destinations.HOME) { inclusive = false }
                        launchSingleTop = true
                    } }
                )
            }
            composable(Destinations.REMINDER) {
                ReminderScreen(uid = user.uid, onBack = { navController.popBackStack() },
                    onSaved = { reminderSettings = ReminderStore(context).read(user.uid) })
            }
            composable(Destinations.SETTINGS) {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onReminder = { navController.navigate(Destinations.REMINDER) },
                    onStorage = { navController.navigate(Destinations.STORAGE) },
                    onPrivacy = { navController.navigate(Destinations.PRIVACY) },
                    onAbout = { navController.navigate(Destinations.ABOUT) },
                    onSignOut = { if (!isSaving && !isSigningOut) onSignOut() },
                    reminderSettings = reminderSettings
                )
            }
            composable(Destinations.STORAGE) {
                DataStorageScreen(
                    onBack = { navController.popBackStack() },
                    onSummary = { navController.navigate(Destinations.SUMMARY) }
                )
            }
            composable(Destinations.PRIVACY) {
                PrivacyScreen(onBack = { navController.popBackStack() })
            }
            composable(Destinations.ABOUT) {
                AboutScreen(onBack = { navController.popBackStack() })
            }
            composable(Destinations.SUMMARY) {
                SummarySelectionScreen(allergyRecords,
                    onBack = { navController.popBackStack() },
                    onPreview = { start, end, category ->
                        summaryStartKey = start
                        summaryEndKey = end
                        summaryCategory = category
                        navController.navigate(Destinations.SUMMARY_PREVIEW)
                    })
            }
            composable(Destinations.SUMMARY_PREVIEW) {
                SummaryPreviewScreen(allergyRecords, summaryStartKey, summaryEndKey, summaryCategory,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.navigate(Destinations.SUMMARY_READY) })
            }
            composable(Destinations.SUMMARY_READY) {
                SummaryReadyScreen(
                    onInsights = { navController.navigate(Destinations.INSIGHTS) {
                        popUpTo(Destinations.HOME)
                        launchSingleTop = true
                    } },
                    onPreview = { navController.popBackStack() }
                )
            }
            composable(Destinations.FORM) { DiaryFormScreen(
                formState = diary.formState,
                onFormStateChange = diary::updateForm,
                isEditing = false,
                isSaving = isSaving,
                onSave = diary::save,
                onBack = { navController.popBackStack() }
            ) }
            composable(Destinations.JOURNAL) { JournalScreen(
                records = allergyRecords,
                isLoading = entities == null,
                onHome = {
                    navController.navigate(Destinations.HOME) {
                        popUpTo(Destinations.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onAdd = { diary.beginCreate(); navController.navigate(Destinations.FORM) },
                onOpenDetail = { navController.navigate(Destinations.detail(it)) },
                onInsights = { navController.navigate(Destinations.INSIGHTS) { launchSingleTop = true } },
                onGuide = { navController.navigate(Destinations.GUIDE) { launchSingleTop = true } }
            ) }
            composable(Destinations.INSIGHTS) { InsightsScreen(
                records = allergyRecords,
                isLoading = entities == null,
                onHome = { navController.navigate(Destinations.HOME) {
                    popUpTo(Destinations.HOME) { inclusive = false }
                    launchSingleTop = true
                } },
                onJournal = { navController.navigate(Destinations.JOURNAL) { launchSingleTop = true } },
                onGuide = { navController.navigate(Destinations.GUIDE) { launchSingleTop = true } },
                onSummary = { navController.navigate(Destinations.SUMMARY) }
            ) }
            composable(Destinations.GUIDE) { GuideScreen(
                onHome = { navController.navigate(Destinations.HOME) {
                    popUpTo(Destinations.HOME) { inclusive = false }
                    launchSingleTop = true
                } },
                onJournal = { navController.navigate(Destinations.JOURNAL) { launchSingleTop = true } },
                onInsights = { navController.navigate(Destinations.INSIGHTS) { launchSingleTop = true } },
                onDiaryArticle = { navController.navigate(Destinations.GUIDE_DIARY) },
                onLabelArticle = { navController.navigate(Destinations.GUIDE_LABEL) }
            ) }
            composable(Destinations.GUIDE_DIARY) {
                GuideArticleScreen(GuideArticle.DIARY) { navController.popBackStack() }
            }
            composable(Destinations.GUIDE_LABEL) {
                GuideArticleScreen(GuideArticle.LABEL) { navController.popBackStack() }
            }
            composable(
                Destinations.DETAIL,
                arguments = listOf(navArgument(Destinations.RECORD_ID) { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong(Destinations.RECORD_ID)
                val record = allergyRecords.firstOrNull { it.id == id }
                RecordDetailScreen(
                    record = record,
                    onBack = { navController.popBackStack() },
                    isLoading = entities == null,
                    isDeleting = isSaving,
                    onEdit = record?.let { { diary.beginEdit(it); navController.navigate(Destinations.edit(it.id)) } },
                    onDelete = record?.let { { diary.delete(it.id) } }
                )
            }
            composable(
                Destinations.EDIT,
                arguments = listOf(navArgument(Destinations.RECORD_ID) { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong(Destinations.RECORD_ID)
                val record = allergyRecords.firstOrNull { it.id == id }
                LaunchedEffect(id, record?.id) { if (record != null) diary.beginEdit(record) }
                if (record != null && diary.editingId == id) {
                    DiaryFormScreen(
                        formState = diary.formState,
                        onFormStateChange = diary::updateForm,
                        isEditing = true,
                        isSaving = isSaving,
                        onSave = diary::saveEdit,
                        onBack = { diary.cancelEdit(); navController.popBackStack() }
                    )
                } else {
                    RecordDetailScreen(
                        record = null,
                        onBack = { diary.cancelEdit(); navController.popBackStack() },
                        isLoading = entities == null || record != null
                    )
                }
            }
        }
    }
}
