package com.example.ternakku.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val SkemaTerang = lightColorScheme(
    primary = HijauUtama,
    onPrimary = Color.White,
    primaryContainer = HijauTerang,
    onPrimaryContainer = HijauGelap,

    secondary = LimeUtama,
    onSecondary = Color.White,
    secondaryContainer = LimeTerang,
    onSecondaryContainer = LimeGelap,

    tertiary = EmasUtama,
    onTertiary = Color.White,
    tertiaryContainer = EmasTerang,
    onTertiaryContainer = EmasGelap,

    error = MerahUtama,
    onError = Color.White,
    errorContainer = MerahTerang,
    onErrorContainer = MerahGelap,

    background = LatarTerang,
    onBackground = TeksTerang,
    surface = PermukaanTerang,
    onSurface = TeksTerang,
    surfaceVariant = VarianPermukaanTerang,
    onSurfaceVariant = TeksSekunderTerang,

    outline = GarisTerang,
    outlineVariant = GarisHalusTerang,

    inverseSurface = TeksTerang,
    inverseOnSurface = PermukaanTerang,
    inversePrimary = HijauUtamaGelap,

    surfaceTint = HijauUtama,
    surfaceBright = PermukaanTerang,
    surfaceDim = PermukaanRedupTerang,
    surfaceContainerLowest = KontainerTerendahTerang,
    surfaceContainerLow = KontainerRendahTerang,
    surfaceContainer = KontainerSedangTerang,
    surfaceContainerHigh = KontainerTinggiTerang,
    surfaceContainerHighest = KontainerTertinggiTerang,

    scrim = Color.Black
)

private val SkemaGelap = darkColorScheme(
    primary = HijauUtamaGelap,
    onPrimary = HijauGelap,
    primaryContainer = HijauTerangGelap,
    onPrimaryContainer = HijauGelapGelap,

    secondary = LimeUtamaGelap,
    onSecondary = LimeGelap,
    secondaryContainer = LimeTerangGelap,
    onSecondaryContainer = LimeGelapGelap,

    tertiary = EmasUtamaGelap,
    onTertiary = EmasGelap,
    tertiaryContainer = EmasTerangGelap,
    onTertiaryContainer = EmasGelapGelap,

    error = MerahUtamaGelap,
    onError = Color(0xFF450A0A),
    errorContainer = MerahTerangGelap,
    onErrorContainer = MerahGelapGelap,

    background = LatarGelap,
    onBackground = TeksGelap,
    surface = PermukaanGelap,
    onSurface = TeksGelap,
    surfaceVariant = VarianPermukaanGelap,
    onSurfaceVariant = TeksSekunderGelap,

    outline = GarisGelap,
    outlineVariant = GarisHalusGelap,

    inverseSurface = TeksGelap,
    inverseOnSurface = TeksTerang,
    inversePrimary = HijauUtama,

    surfaceTint = HijauUtamaGelap,
    surfaceBright = KontainerTinggiGelap,
    surfaceDim = PermukaanRedupGelap,
    surfaceContainerLowest = KontainerTerendahGelap,
    surfaceContainerLow = KontainerRendahGelap,
    surfaceContainer = KontainerSedangGelap,
    surfaceContainerHigh = KontainerTinggiGelap,
    surfaceContainerHighest = KontainerTertinggiGelap,

    scrim = Color.Black
)

@Composable
fun TernakKUTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color dimatikan agar identitas hijau TernakKU konsisten.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = androidx.compose.ui.platform.LocalContext.current
            if (darkTheme) {
                androidx.compose.material3.dynamicDarkColorScheme(context)
            } else {
                androidx.compose.material3.dynamicLightColorScheme(context)
            }
        }

        darkTheme -> SkemaGelap
        else -> SkemaTerang
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = TernakShapes,
        content = content
    )
}
