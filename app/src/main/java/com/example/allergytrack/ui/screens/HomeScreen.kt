package com.example.allergytrack.ui.screens

import android.app.Activity
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.allergytrack.R
import com.example.allergytrack.model.AllergyRecord
import com.example.allergytrack.ui.components.AllergyCard
import com.example.allergytrack.ui.components.AllergyScreenBackground
import com.example.allergytrack.ui.theme.AllergyColors
import com.example.allergytrack.ui.theme.AllergyTrackTheme
import com.example.allergytrack.util.HomeWeekDay
import com.example.allergytrack.util.calculateHomeStatistics
import com.example.allergytrack.util.homeWeekDays
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    records: List<AllergyRecord>,
    onAdd: () -> Unit,
    onOpenJournal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recordSnapshot = records.toList()
    val statistics = remember(recordSnapshot) { calculateHomeStatistics(recordSnapshot) }
    val today = System.currentTimeMillis()
    val week = homeWeekDays(today, recordSnapshot)
    val context = LocalContext.current
    val resources = LocalResources.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val unavailable: (String) -> Unit = { name ->
        scope.launch { snackbar.showSnackbar(resources.getString(R.string.home_unavailable, name)) }
    }
    val activity = context as? Activity
    DisposableEffect(activity) {
        val controller = activity?.let { WindowCompat.getInsetsController(it.window, it.window.decorView) }
        val previous = controller?.isAppearanceLightStatusBars
        controller?.isAppearanceLightStatusBars = false
        onDispose { if (previous != null) controller?.isAppearanceLightStatusBars = previous }
    }

    AllergyScreenBackground(modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = { HomeNavigation(onOpenJournal, unavailable) }
        ) { padding ->
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(bottom = padding.calculateBottomPadding())
            ) {
                AllergyScreenBackground {
                    Column(
                        Modifier.fillMaxWidth().statusBarsPadding()
                            .padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 24.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.home_greeting), Modifier.weight(1f),
                                style = MaterialTheme.typography.titleLarge, color = Color.White)
                            val profile = stringResource(R.string.home_profile)
                            IconButton(
                                onClick = { unavailable(profile) },
                                modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White)
                            ) { HomeIcon(R.drawable.ic_home_profile, description = profile) }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(R.string.home_ready), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Spacer(Modifier.height(32.dp))
                        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            HomeMetric(statistics.total.toString(), stringResource(R.string.home_metric_events), R.drawable.ic_home_book, Modifier.weight(1f))
                            HomeMetric(statistics.categoryCount.toString(), stringResource(R.string.home_metric_categories), R.drawable.ic_home_categories, Modifier.weight(1f))
                            HomeMetric(statistics.frequentFoodCount.toString(),
                                statistics.frequentFood?.let { stringResource(R.string.home_metric_food, it) }
                                    ?: stringResource(R.string.home_metric_no_food), R.drawable.ic_home_clock, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(24.dp))
                        HomeHero(onAdd)
                        Spacer(Modifier.height(12.dp))
                        Text(stringResource(R.string.home_week), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        HomeWeek(week)
                        Spacer(Modifier.height(16.dp))
                        Text(stringResource(R.string.home_latest), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(10.dp))
                        LatestRecord(statistics.latest, onAdd, onOpenJournal)
                        Spacer(Modifier.height(16.dp))
                        Text(stringResource(R.string.home_safety), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(Modifier.align(Alignment.TopCenter).fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars).background(AllergyColors.GradientTop))
    }
}

@Composable
private fun HomeIcon(@DrawableRes icon: Int, modifier: Modifier = Modifier, description: String? = null) {
    Icon(painterResource(icon), contentDescription = description, modifier = modifier.size(24.dp), tint = Color.Unspecified)
}

@Composable
private fun HomeMetric(value: String, label: String, @DrawableRes icon: Int, modifier: Modifier) {
    AllergyCard(modifier.fillMaxHeight().heightIn(min = 132.dp)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Box(Modifier.size(36.dp).clip(CircleShape).background(AllergyColors.MetricIconBackground), contentAlignment = Alignment.Center) {
                HomeIcon(icon, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontSize = 25.sp, lineHeight = 32.sp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, color = AllergyColors.Muted,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun HomeHero(onAdd: () -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = AllergyColors.Primary)) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 22.dp, bottom = 24.dp)) {
            if (maxWidth < 300.dp || LocalDensity.current.fontScale > 1.2f) {
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    HeroCopy(onAdd, Modifier.fillMaxWidth())
                    HeroIllustration(Modifier.align(Alignment.CenterHorizontally))
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HeroCopy(onAdd, Modifier.weight(1f).heightIn(min = 142.dp))
                    HeroIllustration()
                }
            }
        }
    }
}

@Composable
private fun HeroCopy(onAdd: () -> Unit, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.SpaceBetween) {
        Text(stringResource(R.string.home_hero), style = MaterialTheme.typography.titleMedium.copy(fontSize = 22.sp), color = Color.White)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onAdd, modifier = Modifier.widthIn(max = 184.dp).fillMaxWidth().heightIn(min = 52.dp),
            shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = AllergyColors.Primary)) {
            Text(stringResource(R.string.home_add), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun HeroIllustration(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Image(painterResource(R.drawable.illustration_home), contentDescription = null,
        modifier = modifier.size(width = 136.dp, height = 142.dp).clip(RoundedCornerShape(18.dp)), contentScale = ContentScale.Fit)
}

@Composable
private fun HomeWeek(days: List<HomeWeekDay>) {
    val recorded = stringResource(R.string.home_day_recorded)
    val today = stringResource(R.string.home_day_today)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        days.forEach { day ->
            Surface(Modifier.weight(1f).heightIn(min = 64.dp).semantics(mergeDescendants = true) {
                contentDescription = day.date + (if (day.isToday) today else "") + (if (day.hasRecords) recorded else "")
            }, shape = CircleShape,
                color = if (day.isToday) AllergyColors.Primary else Color.White,
                border = if (day.isToday) null else BorderStroke(1.dp, AllergyColors.ControlBorder)) {
                Column(Modifier.padding(vertical = 8.dp, horizontal = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(day.label, style = MaterialTheme.typography.bodySmall, color = if (day.isToday) Color.White else AllergyColors.Muted)
                    Text(day.number, style = MaterialTheme.typography.titleMedium, color = if (day.isToday) Color.White else AllergyColors.Ink)
                    if (day.hasRecords) Box(Modifier.size(4.dp).clip(CircleShape).background(if (day.isToday) Color.White else AllergyColors.Primary))
                }
            }
        }
    }
}

@Composable
private fun LatestRecord(record: AllergyRecord?, onAdd: () -> Unit, onOpenJournal: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = if (record == null) onAdd else onOpenJournal),
        shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = AllergyColors.SurfaceSoft)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 112.dp).padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(5.dp).height(72.dp).clip(RoundedCornerShape(3.dp)).background(AllergyColors.RecentAccent))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.home_latest_label), style = MaterialTheme.typography.bodySmall)
                Text(record?.namaMakanan ?: stringResource(R.string.home_empty_title), style = MaterialTheme.typography.titleMedium)
                Text(record?.let { stringResource(R.string.home_latest_meta, it.tanggalPaparan, it.jamMakan) }
                    ?: stringResource(R.string.home_empty_body), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun HomeNavigation(onOpenJournal: () -> Unit, unavailable: (String) -> Unit) {
    val home = stringResource(R.string.home_nav_home)
    val journal = stringResource(R.string.home_nav_journal)
    val insights = stringResource(R.string.home_nav_insights)
    val guide = stringResource(R.string.home_nav_guide)
    Surface(Modifier.navigationBarsPadding().padding(horizontal = 20.dp), shape = RoundedCornerShape(28.dp),
        color = AllergyColors.NavigationSurface, border = BorderStroke(1.dp, AllergyColors.Border)) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(horizontal = 16.dp, vertical = 7.dp)) {
            HomeTab(home, R.drawable.ic_home_house, true, {}, Modifier.weight(1f))
            HomeTab(journal, R.drawable.ic_home_book, false, onOpenJournal, Modifier.weight(1f))
            HomeTab(insights, R.drawable.ic_home_insights, false, { unavailable(insights) }, Modifier.weight(1f))
            HomeTab(guide, R.drawable.ic_home_guide, false, { unavailable(guide) }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun HomeTab(label: String, @DrawableRes icon: Int, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    Column(modifier.fillMaxHeight().heightIn(min = 64.dp).selectable(selected = selected, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(if (selected) AllergyColors.NavigationSelected else Color.Transparent), contentAlignment = Alignment.Center) {
            HomeIcon(icon)
        }
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = if (selected) AllergyColors.Ink else AllergyColors.Muted)
    }
}

@Preview(name = "Beranda kosong", widthDp = 412, heightDp = 892)
@Preview(name = "Beranda kecil teks besar", widthDp = 320, heightDp = 720, fontScale = 1.5f)
@Composable
private fun HomePreview() {
    AllergyTrackTheme { HomeScreen(emptyList(), onAdd = {}, onOpenJournal = {}) }
}
