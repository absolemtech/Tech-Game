package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import com.example.data.FontChoice
import com.example.data.TextScale

private val DarkColorScheme =
  darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    secondary = SecondaryDark,
    tertiary = TertiaryDark,
    background = CyberDarkBg,
    surface = CyberCardBg,
    onBackground = Color.White,
    onSurface = Color.White,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    secondary = SecondaryLight,
    tertiary = TertiaryLight,
    background = LightBg,
    surface = LightCardBg,
    onBackground = Color(0xFF0F111E),
    onSurface = Color(0xFF0F111E),
  )

/**
 * Tema de la app. `textScale`/`fontChoice` (P2, ver AppPreferences) se aplican acá
 * — nunca tocando cada Text() individualmente:
 *  - textScale: multiplica `LocalDensity.fontScale`. Compose escala TODO `.sp` de
 *    la app automáticamente a partir de esto (mismo mecanismo que la accesibilidad
 *    de tamaño de letra del sistema).
 *  - fontChoice: pisa `Typography.bodyLarge.fontFamily`. Scaffold/Surface exponen
 *    `typography.bodyLarge` como `LocalTextStyle` por defecto, así que cualquier
 *    `Text()` que no fije su propio `fontFamily` hereda la familia elegida.
 */
@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Default to gorgeous dark mode for cyber-gaming vibes
  dynamicColor: Boolean = false, // Force custom theme to avoid default Android colors overriding the brand
  textScale: TextScale = TextScale.MEDIUM,
  fontChoice: FontChoice = FontChoice.SANS,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  val fontFamily = when (fontChoice) {
    FontChoice.SANS -> FontFamily.SansSerif
    FontChoice.SERIF -> FontFamily.Serif
    FontChoice.MONO -> FontFamily.Monospace
  }
  val scaledTypography = Typography.copy(
    bodyLarge = Typography.bodyLarge.copy(fontFamily = fontFamily)
  )

  val baseDensity = LocalDensity.current
  CompositionLocalProvider(
    LocalDensity provides Density(
      density = baseDensity.density,
      fontScale = baseDensity.fontScale * textScale.multiplier
    )
  ) {
    MaterialTheme(colorScheme = colorScheme, typography = scaledTypography, content = content)
  }
}
