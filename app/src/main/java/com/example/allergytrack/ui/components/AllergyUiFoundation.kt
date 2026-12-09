package com.example.allergytrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.allergytrack.ui.theme.AllergyColors
import com.example.allergytrack.ui.theme.AllergyTrackTheme

@Composable
fun AllergyScreenBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize().drawWithCache {
            val gradient = Brush.verticalGradient(
                0f to AllergyColors.GradientTop,
                0.14f to AllergyColors.GradientUpper,
                0.30f to AllergyColors.GradientFade,
                0.48f to AllergyColors.Surface,
                1f to AllergyColors.Surface,
                endY = size.height
            )
            onDrawBehind { drawRect(gradient) }
        },
        content = content
    )
}

@Composable
fun AllergyCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        content = content
    )
}

@Composable
fun AllergyPrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 54.dp),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

@Preview(name = "Fondasi UI", widthDp = 390, heightDp = 844, showBackground = true)
@Preview(name = "Teks besar", widthDp = 320, heightDp = 720, fontScale = 1.5f)
@Composable
private fun AllergyUiFoundationPreview() {
    AllergyTrackTheme {
        AllergyScreenBackground {
            Column(
                modifier = Modifier.safeDrawingPadding().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Text("AllergyTrack", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text("Fondasi tampilan", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                AllergyCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Satu catatan dulu.", style = MaterialTheme.typography.titleMedium)
                        Text("Catat makanan dan keluhanmu dalam diary.", style = MaterialTheme.typography.bodyMedium)
                        AllergyPrimaryButton("Catat kejadian", onClick = {}, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}
