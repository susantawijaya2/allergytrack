package com.example.allergytrack.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.allergytrack.R
import com.example.allergytrack.model.AllergyRecord
import com.example.allergytrack.ui.components.AllergyBottomNavigation
import com.example.allergytrack.ui.components.AllergyCard
import com.example.allergytrack.ui.components.AllergyScreenBackground
import com.example.allergytrack.ui.components.AppTab
import com.example.allergytrack.ui.theme.AllergyColors
import com.example.allergytrack.ui.theme.AllergyTrackTheme
import com.example.allergytrack.util.InsightsStatistics
import com.example.allergytrack.util.calculateInsights
import kotlinx.coroutines.launch

private val barColors = listOf(
    Color(0xFF735ECF), Color(0xFFEC8D7E), Color(0xFF69BFAA), Color(0xFFE8AA53)
)

@Composable
fun InsightsScreen(
    records: List<AllergyRecord>,
    onHome: () -> Unit,
    onJournal: () -> Unit,
    isLoading: Boolean = false
) {
    val stats = calculateInsights(records)
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    val unavailable: (String) -> Unit = { name ->
        scope.launch { snackbar.showSnackbar(resources.getString(R.string.home_unavailable, name)) }
    }
    AllergyScreenBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                AllergyBottomNavigation(
                    AppTab.INSIGHTS, onHome, onJournal, unavailable,
                    onInsights = {}
                )
            }
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(stringResource(R.string.insights_title), style = MaterialTheme.typography.headlineSmall,
                    color = Color.White)
                Text(stringResource(R.string.insights_subtitle), style = MaterialTheme.typography.bodyMedium,
                    color = Color.White)
                if (isLoading) {
                    InsightCard { Text(stringResource(R.string.home_loading)) }
                } else if (stats.total == 0) {
                    InsightCard {
                        Text(stringResource(R.string.insights_empty_title), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.insights_empty_body), color = AllergyColors.Muted)
                    }
                } else {
                    MetricRow(stats)
                    InsightCard {
                        Text(stringResource(R.string.insights_week_title), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.insights_week_body), style = MaterialTheme.typography.bodySmall,
                            color = AllergyColors.Muted)
                        Spacer(Modifier.height(8.dp))
                        val peak = stats.days.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1
                        Row(Modifier.fillMaxWidth().height(112.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Bottom) {
                            stats.days.forEachIndexed { index, day ->
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(day.count.toString(), style = MaterialTheme.typography.labelSmall,
                                        color = AllergyColors.Muted)
                                    Spacer(Modifier.height(4.dp))
                                    Box(Modifier.fillMaxWidth().height((12 + day.count * 54 / peak).dp)
                                        .background(if (day.count == 0) AllergyColors.SurfaceSoft
                                            else barColors[index % barColors.size], RoundedCornerShape(10.dp)))
                                    Spacer(Modifier.height(5.dp))
                                    Text(day.label, style = MaterialTheme.typography.labelSmall,
                                        color = AllergyColors.Muted)
                                }
                            }
                        }
                    }
                    InsightCard {
                        Text(stringResource(R.string.insights_category_title), style = MaterialTheme.typography.titleMedium)
                        stats.categories.forEachIndexed { index, category ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Text(category.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                Text(category.count.toString(), style = MaterialTheme.typography.titleSmall,
                                    color = barColors[index])
                            }
                            Box(Modifier.fillMaxWidth().height(8.dp)
                                .background(AllergyColors.SurfaceSoft, RoundedCornerShape(8.dp))) {
                                if (category.count > 0) Box(Modifier.fillMaxWidth(category.count.toFloat() / stats.total)
                                    .height(8.dp).background(barColors[index], RoundedCornerShape(8.dp)))
                            }
                        }
                    }
                    InsightCard {
                        Text(stringResource(R.string.insights_food_title), style = MaterialTheme.typography.titleMedium)
                        Text(stats.frequentFood ?: stringResource(R.string.insights_no_food),
                            style = MaterialTheme.typography.headlineSmall, color = AllergyColors.Primary)
                        Text(pluralStringResource(R.plurals.insights_food_count,
                            stats.frequentFoodCount, stats.frequentFoodCount),
                            style = MaterialTheme.typography.bodySmall, color = AllergyColors.Muted)
                    }
                }
                Text(stringResource(R.string.insights_disclaimer), style = MaterialTheme.typography.bodySmall,
                    color = AllergyColors.Muted)
            }
        }
        Spacer(Modifier.align(Alignment.TopCenter).fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars).background(AllergyColors.GradientTop))
    }
}

@Composable
private fun MetricRow(stats: InsightsStatistics) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Metric(stringResource(R.string.insights_total), stats.total.toString(), barColors[0], Modifier.weight(1f))
        Metric(stringResource(R.string.insights_week), stats.lastSevenDays.toString(), barColors[2], Modifier.weight(1f))
    }
}

@Composable
private fun Metric(label: String, value: String, color: Color, modifier: Modifier) {
    AllergyCard(modifier.heightIn(min = 116.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(10.dp).background(color, RoundedCornerShape(5.dp)))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = AllergyColors.Ink)
            Text(label, style = MaterialTheme.typography.bodySmall, color = AllergyColors.Muted)
        }
    }
}

@Composable
private fun InsightCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    AllergyCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Preview(widthDp = 412, heightDp = 892)
@Composable
private fun PreviewInsights() {
    AllergyTrackTheme { InsightsScreen(emptyList(), {}, {}) }
}
