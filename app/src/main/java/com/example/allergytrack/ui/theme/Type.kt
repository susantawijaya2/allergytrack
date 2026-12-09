package com.example.allergytrack.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.allergytrack.R

val NunitoSans = FontFamily(
    Font(R.font.nunito_sans_regular, FontWeight.Normal),
    Font(R.font.nunito_sans_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_sans_bold, FontWeight.Bold)
)

private fun textStyle(size: Int, lineHeight: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = NunitoSans,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = 0.sp
)

val Typography = Typography(
    displayLarge = textStyle(40, 48, FontWeight.Bold),
    displayMedium = textStyle(34, 42, FontWeight.Bold),
    displaySmall = textStyle(30, 38, FontWeight.Bold),
    headlineLarge = textStyle(30, 38, FontWeight.Bold),
    headlineMedium = textStyle(28, 36, FontWeight.Bold),
    headlineSmall = textStyle(24, 34, FontWeight.Bold),
    titleLarge = textStyle(24, 34, FontWeight.Bold),
    titleMedium = textStyle(18, 26, FontWeight.Bold),
    titleSmall = textStyle(16, 24, FontWeight.SemiBold),
    bodyLarge = textStyle(16, 24),
    bodyMedium = textStyle(14, 21),
    bodySmall = textStyle(12, 18),
    labelLarge = textStyle(14, 20, FontWeight.SemiBold),
    labelMedium = textStyle(12, 16, FontWeight.SemiBold),
    labelSmall = textStyle(12, 16)
)
