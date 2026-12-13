package com.example.allergytrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.allergytrack.R
import com.example.allergytrack.ui.components.AllergyBottomNavigation
import com.example.allergytrack.ui.components.AllergyCard
import com.example.allergytrack.ui.components.AllergyPrimaryButton
import com.example.allergytrack.ui.components.AllergyScreenBackground
import com.example.allergytrack.ui.components.AppTab
import com.example.allergytrack.ui.theme.AllergyColors
import com.example.allergytrack.ui.theme.AllergyTrackTheme

@Composable
fun GuideScreen(
    onHome: () -> Unit,
    onJournal: () -> Unit,
    onInsights: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    AllergyScreenBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                AllergyBottomNavigation(
                    selected = AppTab.GUIDE,
                    onHome = onHome,
                    onJournal = onJournal,
                    onInsights = onInsights,
                    onGuide = {}
                )
            }
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(stringResource(R.string.guide_title), style = MaterialTheme.typography.headlineSmall,
                    color = Color.White)
                Text(stringResource(R.string.guide_subtitle), style = MaterialTheme.typography.bodyMedium,
                    color = Color.White)

                GuideCard {
                    Text(stringResource(R.string.guide_diary_title), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.guide_diary_body), style = MaterialTheme.typography.bodyMedium,
                        color = AllergyColors.Muted)
                    AllergyPrimaryButton(stringResource(R.string.guide_open_journal), onJournal,
                        Modifier.fillMaxWidth())
                }

                GuideCard {
                    Text(stringResource(R.string.guide_label_title), style = MaterialTheme.typography.titleMedium)
                    GuideStep("01", stringResource(R.string.guide_label_step_one), AllergyColors.JournalPeach)
                    GuideStep("02", stringResource(R.string.guide_label_step_two), AllergyColors.JournalMint)
                    GuideStep("03", stringResource(R.string.guide_label_step_three), AllergyColors.JournalLavender)
                    TextButton(onClick = { uriHandler.openUri("https://www.foodallergy.org/resources/how-read-food-label") }) {
                        Text(stringResource(R.string.guide_label_source))
                    }
                }

                GuideCard {
                    Text(stringResource(R.string.guide_emergency_title), style = MaterialTheme.typography.titleMedium,
                        color = AllergyColors.Error)
                    Text(stringResource(R.string.guide_emergency_body), style = MaterialTheme.typography.bodyMedium,
                        color = AllergyColors.Ink)
                    Text(stringResource(R.string.guide_emergency_action), style = MaterialTheme.typography.bodyMedium,
                        color = AllergyColors.Ink)
                    TextButton(onClick = { uriHandler.openUri("https://www.nhs.uk/conditions/anaphylaxis/") }) {
                        Text(stringResource(R.string.guide_emergency_source))
                    }
                }

                Text(stringResource(R.string.guide_disclaimer), style = MaterialTheme.typography.bodySmall,
                    color = AllergyColors.Muted)
            }
        }
        Spacer(Modifier.align(Alignment.TopCenter).fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars).background(AllergyColors.GradientTop))
    }
}

@Composable
private fun GuideCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    AllergyCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content)
    }
}

@Composable
private fun GuideStep(number: String, body: String, background: Color) {
    Row(Modifier.fillMaxWidth().background(background, RoundedCornerShape(16.dp)).padding(14.dp),
        verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(number, style = MaterialTheme.typography.titleSmall, color = AllergyColors.Primary)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Ink)
    }
}

@Preview(widthDp = 412, heightDp = 892)
@Composable
private fun PreviewGuide() {
    AllergyTrackTheme { GuideScreen({}, {}, {}) }
}
