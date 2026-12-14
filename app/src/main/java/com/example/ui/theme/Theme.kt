package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
  primary = IndigoPrimary,
  onPrimary = Color.White,
  primaryContainer = IndigoContainer,
  onPrimaryContainer = OnIndigoContainer,
  secondary = TealSecondary,
  onSecondary = Color.White,
  secondaryContainer = TealContainer,
  onSecondaryContainer = OnTealContainer,
  tertiary = AmberTertiary,
  onTertiary = Color.White,
  tertiaryContainer = AmberContainer,
  onTertiaryContainer = OnAmberContainer,
  background = LightBackground,
  onBackground = LightOnBackground,
  surface = LightSurface,
  onSurface = LightOnBackground,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightOnSurfaceVariant,
  outline = LightOutline,
  error = ErrorRed,
)

private val DarkColors = darkColorScheme(
  primary = Color(0xFF748FFC),
  onPrimary = Color(0xFF0A1B5C),
  primaryContainer = Color(0xFF1F3584),
  onPrimaryContainer = Color(0xFFDBE4FF),
  secondary = Color(0xFF38D9A9),
  onSecondary = Color(0xFF023827),
  secondaryContainer = Color(0xFF0A5C44),
  onSecondaryContainer = Color(0xFFC3FAE8),
  tertiary = Color(0xFFFBBF24),
  onTertiary = Color(0xFF452400),
  tertiaryContainer = Color(0xFF784600),
  onTertiaryContainer = Color(0xFFFEF3C7),
  background = DarkBackground,
  onBackground = DarkOnBackground,
  surface = DarkSurface,
  onSurface = DarkOnBackground,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceVariant,
  outline = DarkOutline,
  error = Color(0xFFF87171),
)

val KuadraXShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun KuadraXTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColors
      else -> LightColors
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = KuadraXTypography,
    shapes = KuadraXShapes,
    content = content,
  )
}
