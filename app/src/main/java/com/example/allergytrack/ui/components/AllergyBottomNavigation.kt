package com.example.allergytrack.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.allergytrack.R
import com.example.allergytrack.ui.theme.AllergyColors

enum class AppTab { HOME, JOURNAL, INSIGHTS, GUIDE }

@Composable
fun AllergyBottomNavigation(
    selected: AppTab,
    onHome: () -> Unit,
    onJournal: () -> Unit,
    onInsights: () -> Unit = {},
    onGuide: () -> Unit = {}
) {
    val home = stringResource(R.string.home_nav_home)
    val journal = stringResource(R.string.home_nav_journal)
    val insights = stringResource(R.string.home_nav_insights)
    val guide = stringResource(R.string.home_nav_guide)
    Surface(
        modifier = Modifier.navigationBarsPadding().padding(horizontal = 20.dp),
        shape = RoundedCornerShape(28.dp),
        color = AllergyColors.NavigationSurface,
        border = BorderStroke(1.dp, AllergyColors.Border)
    ) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(horizontal = 16.dp, vertical = 7.dp)) {
            Tab(home, R.drawable.ic_home_house, selected == AppTab.HOME, onHome, Modifier.weight(1f))
            Tab(journal, R.drawable.ic_home_book, selected == AppTab.JOURNAL, onJournal, Modifier.weight(1f))
            Tab(insights, R.drawable.ic_home_insights, selected == AppTab.INSIGHTS, onInsights, Modifier.weight(1f))
            Tab(guide, R.drawable.ic_home_guide, selected == AppTab.GUIDE, onGuide, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Tab(label: String, @DrawableRes icon: Int, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    Column(
        modifier.fillMaxHeight().heightIn(min = 64.dp).selectable(selected = selected, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape)
                .background(if (selected) AllergyColors.NavigationSelected else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = if (selected) Color.White else AllergyColors.Ink
            )
        }
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = if (selected) AllergyColors.Ink else AllergyColors.Muted
        )
    }
}
