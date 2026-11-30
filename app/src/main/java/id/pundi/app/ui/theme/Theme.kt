package id.pundi.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Token Pundi yang tidak punya padanan langsung di ColorScheme Material 3. */
@Immutable
data class PundiColors(
    val accent: Color,
    val accentContainer: Color,
    val textSecondary: Color,
    val statusSafe: Color,
    val statusWarning: Color,
    val statusDanger: Color,
    val warningContainer: Color,
    val dangerContainer: Color,
)

private val LightPundiColors = PundiColors(
    accent = SageAccent,
    accentContainer = SageAccentContainer,
    textSecondary = SageTextSecondary,
    statusSafe = SageStatusSafe,
    statusWarning = SageStatusWarning,
    statusDanger = SageStatusDanger,
    warningContainer = SageWarningContainer,
    dangerContainer = SageDangerContainer,
)

private val DarkPundiColors = PundiColors(
    accent = SageDarkAccent,
    accentContainer = SageDarkAccentContainer,
    textSecondary = SageDarkTextSecondary,
    statusSafe = SageDarkStatusSafe,
    statusWarning = SageDarkStatusWarning,
    statusDanger = SageDarkStatusDanger,
    warningContainer = SageDarkWarningContainer,
    dangerContainer = SageDarkDangerContainer,
)

private val LightColorScheme = lightColorScheme(
    primary = SagePrimary,
    onPrimary = SageOnPrimary,
    primaryContainer = SagePrimaryContainer,
    onPrimaryContainer = SageOnPrimaryContainer,
    secondary = SageAccent,
    onSecondary = SageTextPrimary,
    secondaryContainer = SageAccentContainer,
    onSecondaryContainer = SageTextPrimary,
    background = SageBackground,
    onBackground = SageTextPrimary,
    surface = SageSurface,
    onSurface = SageTextPrimary,
    surfaceVariant = SageSurfaceVariant,
    onSurfaceVariant = SageTextSecondary,
    outline = SageOutline,
    outlineVariant = SageOutline,
    error = SageStatusDanger,
    onError = SageOnPrimary,
    errorContainer = SageDangerContainer,
    onErrorContainer = SageTextPrimary,
)

private val DarkColorScheme = darkColorScheme(
    primary = SageDarkPrimary,
    onPrimary = SageDarkOnPrimary,
    primaryContainer = SageDarkPrimaryContainer,
    onPrimaryContainer = SageDarkOnPrimaryContainer,
    secondary = SageDarkAccent,
    onSecondary = SageDarkOnPrimary,
    secondaryContainer = SageDarkAccentContainer,
    onSecondaryContainer = SageDarkTextPrimary,
    background = SageDarkBackground,
    onBackground = SageDarkTextPrimary,
    surface = SageDarkSurface,
    onSurface = SageDarkTextPrimary,
    surfaceVariant = SageDarkSurfaceVariant,
    onSurfaceVariant = SageDarkTextSecondary,
    outline = SageDarkOutline,
    outlineVariant = SageDarkOutline,
    error = SageDarkStatusDanger,
    onError = SageDarkOnPrimary,
    errorContainer = SageDarkDangerContainer,
    onErrorContainer = SageDarkTextPrimary,
)

private val LocalPundiColors = staticCompositionLocalOf { LightPundiColors }
private val LocalPundiTextStyles = staticCompositionLocalOf { PundiTextStyles() }

object PundiTheme {
    val colors: PundiColors
        @Composable @ReadOnlyComposable get() = LocalPundiColors.current
    val textStyles: PundiTextStyles
        @Composable @ReadOnlyComposable get() = LocalPundiTextStyles.current
}

@Composable
fun PundiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalPundiColors provides if (darkTheme) DarkPundiColors else LightPundiColors,
        LocalPundiTextStyles provides PundiTextStyles(),
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            content = content,
        )
    }
}
