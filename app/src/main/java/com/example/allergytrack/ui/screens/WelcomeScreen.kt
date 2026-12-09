package com.example.allergytrack.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.allergytrack.R
import com.example.allergytrack.ui.components.AllergyPrimaryButton
import com.example.allergytrack.ui.components.AllergyScreenBackground
import com.example.allergytrack.ui.theme.AllergyTrackTheme

@Composable
fun WelcomeScreen(onStart: () -> Unit, modifier: Modifier = Modifier) {
    AllergyScreenBackground(modifier) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
            val viewportHeight = maxHeight
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                // Keep the gradient aligned with the content on short screens and large text.
                AllergyScreenBackground {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = viewportHeight)
                            .padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.fillMaxWidth()) {
                            Text(
                                stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                stringResource(R.string.welcome_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                            Spacer(Modifier.height(21.dp))
                            Image(
                                painter = painterResource(R.drawable.illustration_welcome),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .widthIn(max = 342.dp)
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(MaterialTheme.shapes.extraLarge)
                            )
                            Spacer(Modifier.height(30.dp))
                            Text(
                                stringResource(R.string.welcome_title),
                                style = MaterialTheme.typography.displaySmall.copy(lineHeight = 40.sp),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.height(22.dp))
                            Text(
                                stringResource(R.string.welcome_description),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(24.dp))
                        }
                        Column(Modifier.fillMaxWidth()) {
                            AllergyPrimaryButton(
                                label = stringResource(R.string.welcome_start),
                                onClick = onStart,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(30.dp))
                            Text(
                                stringResource(R.string.welcome_footer),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Selamat datang", widthDp = 412, heightDp = 892, showBackground = true)
@Preview(name = "Ponsel kecil, teks besar", widthDp = 320, heightDp = 640, fontScale = 1.5f)
@Composable
private fun WelcomeScreenPreview() {
    AllergyTrackTheme { WelcomeScreen(onStart = {}) }
}
