package com.curissystem.curishmi.ui.theme

import androidx.compose.ui.graphics.Color

// MAUI Resources/Styles/Colors.xaml palette
val MauiPrimary = Color(0xFF512BD4)
val MauiSecondary = Color(0xFFDFD8F7)
val MauiTertiary = Color(0xFF2B0B98)
val MauiWhite = Color(0xFFFFFFFF)
val MauiBlack = Color(0xFF000000)
val MauiGray100 = Color(0xFFE1E1E1)
val MauiGray200 = Color(0xFFC8C8C8)
val MauiGray300 = Color(0xFFACACAC)
val MauiGray400 = Color(0xFF919191)
val MauiGray500 = Color(0xFF6E6E6E)
val MauiGray600 = Color(0xFF404040)
val MauiGray900 = Color(0xFF212121)
val MauiGray950 = Color(0xFF141414)
val MauiYellow100Accent = Color(0xFFF7B548)
val MauiYellow200Accent = Color(0xFFFFD590)
val MauiYellow300Accent = Color(0xFFFFE5B9)
val MauiCyan100Accent = Color(0xFF28C2D1)
val MauiCyan200Accent = Color(0xFF7BDDEF)
val MauiCyan300Accent = Color(0xFFC3F2F4)
val MauiBlue100Accent = Color(0xFF3E8EED)
val MauiBlue200Accent = Color(0xFF72ACF1)
val MauiBlue300Accent = Color(0xFFA7CBF6)

// Existing app semantic colors, now mapped to imported MAUI palette.
val CurisPrimary = MauiPrimary
val CurisOnPrimary = Color(0xFFFFFFFF)
val CurisPrimaryContainer = MauiSecondary
val CurisOnPrimaryContainer = MauiTertiary

val CurisSecondary = MauiBlue100Accent
val CurisOnSecondary = Color(0xFFFFFFFF)
val CurisSecondaryContainer = MauiBlue300Accent
val CurisOnSecondaryContainer = MauiTertiary

val CurisBackground = MauiWhite
val CurisSurface = MauiWhite
val CurisOnBackground = MauiGray600
val CurisOnSurface = MauiGray600

// MAUI app-specific semantic colors (parity)
val CurisButton = Color(0xFF1C4CA1)        // Primary buttons, borders, links
val CurisLabelBlue = Color(0xFF173e82)    // MAUI "Select Enclosure" / "Phase" labels
val CurisBodyText = Color(0xFF595959)     // Labels, body, grid text
val CurisProgressTrack = Color(0xFFe6e6e6) // MAUI progress bar track
val CurisLoading = Color(0xFF0A6CBF)      // ActivityIndicator, loading text
val CurisAbort = Color(0xFFEA3323)        // Abort button, error actions
val CurisGridHeaderBg = Color(0xFFdcdde1) // DataGrid header background
val CurisBorderCyan = Color(0xFF1DACDD)   // Dialog border (Question, Signature)

val CurisError = CurisAbort
val CurisOnError = Color(0xFFFFFFFF)

val StatusRunning = Color(0xFF2E7D32)
val StatusIdle = MauiPrimary
val StatusError = CurisAbort
val StatusDisconnected = MauiGray400
val StatusComplete = Color(0xFF388E3C)
