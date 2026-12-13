package com.example.allergytrack.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.allergytrack.R
import com.example.allergytrack.ui.components.AllergyPrimaryButton
import com.example.allergytrack.ui.components.AllergyScreenBackground
import com.example.allergytrack.ui.theme.AllergyColors
import com.example.allergytrack.ui.theme.AllergyTrackTheme

@Composable
fun LoginScreen(
    isLoading: Boolean,
    onGoogleSignIn: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    isConfigured: Boolean = true
) {
    AllergyScreenBackground(modifier) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
            val viewportHeight = maxHeight
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                AllergyScreenBackground {
                    Column(
                        Modifier.widthIn(max = 600.dp).fillMaxWidth()
                            .heightIn(min = viewportHeight)
                            .padding(horizontal = 20.dp, vertical = 24.dp)
                            .align(Alignment.TopCenter),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                IconButton(
                                    onClick = onBack,
                                    enabled = !isLoading,
                                    modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White)
                                ) {
                                    Icon(painterResource(R.drawable.ic_journal_back),
                                        contentDescription = stringResource(R.string.detail_back), tint = AllergyColors.Ink)
                                }
                                Column {
                                    Text(stringResource(R.string.auth_login_header),
                                        style = MaterialTheme.typography.titleLarge, color = Color.White)
                                    Text(stringResource(R.string.auth_login_subtitle),
                                        style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                }
                            }
                            Spacer(Modifier.height(32.dp))
                            Image(
                                painter = painterResource(R.drawable.illustration_login),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                                    .widthIn(max = 278.dp).fillMaxWidth().aspectRatio(1f)
                                    .clip(MaterialTheme.shapes.extraLarge)
                            )
                            Spacer(Modifier.height(32.dp))
                            Text(stringResource(R.string.auth_login_title),
                                style = MaterialTheme.typography.displaySmall.copy(lineHeight = 40.sp), color = AllergyColors.Ink)
                            Spacer(Modifier.height(20.dp))
                            Text(stringResource(R.string.auth_login_description),
                                style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Muted)
                            Spacer(Modifier.height(24.dp))
                        }
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            if (!isConfigured) {
                                Text(stringResource(R.string.auth_setup_pending),
                                    style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Muted)
                            }
                            errorMessage?.let {
                                Text(it, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                                    style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Error)
                            }
                            AllergyPrimaryButton(
                                label = stringResource(if (isLoading) R.string.auth_connecting else R.string.auth_google_sign_in),
                                onClick = onGoogleSignIn,
                                modifier = Modifier.fillMaxWidth(),
                                enabled = isConfigured && !isLoading
                            )
                            Text(stringResource(R.string.auth_login_footer),
                                style = MaterialTheme.typography.bodySmall, color = AllergyColors.Muted)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.align(Alignment.TopCenter).fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars).background(AllergyColors.GradientTop))
    }
}

@Preview(name = "Masuk Google", widthDp = 412, heightDp = 892)
@Preview(name = "Masuk layar kecil", widthDp = 320, heightDp = 640, fontScale = 1.5f)
@Composable
private fun LoginScreenPreview() {
    AllergyTrackTheme { LoginScreen(isLoading = false, onGoogleSignIn = {}, onBack = {}) }
}
