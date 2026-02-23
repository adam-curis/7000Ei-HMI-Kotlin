package com.curissystem.curishmi.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// MAUI parity: 40sp titles, 25sp subtitle, 23sp grid header, 20sp body/list, 17sp buttons
val CurisTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 40.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 35.sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 25.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 20.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 18.sp),
    bodyLarge = TextStyle(fontSize = 17.sp),
    bodyMedium = TextStyle(fontSize = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 17.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 23.sp),
    labelSmall = TextStyle(fontSize = 14.sp)
)
