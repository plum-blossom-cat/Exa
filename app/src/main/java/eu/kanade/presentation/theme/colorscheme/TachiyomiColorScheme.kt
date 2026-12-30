package eu.kanade.presentation.theme.colorscheme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Colors for Default theme
 *
 * Neutral grays, so that covers bring the colour, with a single blue for everything interactive.
 */
internal object TachiyomiColorScheme : BaseColorScheme() {

    override val darkScheme = darkColorScheme(
        primary = Color(0xFF4DA3FF),
        onPrimary = Color(0xFF001D3D),
        primaryContainer = Color(0xFF004A94),
        onPrimaryContainer = Color(0xFFD6E8FF),
        inversePrimary = Color(0xFF0066CC),
        secondary = Color(0xFF4DA3FF), // Unread badge
        onSecondary = Color(0xFF001D3D), // Unread badge text
        secondaryContainer = Color(0xFF0B3A6B), // Navigation bar selector pill & pro
        onSecondaryContainer = Color(0xFFD6E8FF), // Navigation bar selector icon
        tertiary = Color(0xFF63D37A), // Downloaded badge
        onTertiary = Color(0xFF00210A), // Downloaded badge text
        tertiaryContainer = Color(0xFF0E4A20),
        onTertiaryContainer = Color(0xFFB9F5C5),
        background = Color(0xFF111113),
        onBackground = Color(0xFFF5F5F7),
        surface = Color(0xFF111113),
        onSurface = Color(0xFFF5F5F7),
        surfaceVariant = Color(0xFF202022), // Navigation bar background (ThemePrefWidget)
        onSurfaceVariant = Color(0xFFA1A1A6),
        surfaceTint = Color(0xFF4DA3FF),
        inverseSurface = Color(0xFFF5F5F7),
        inverseOnSurface = Color(0xFF1D1D1F),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        outline = Color(0xFF8E8E93),
        outlineVariant = Color(0xFF3A3A3C),
        surfaceContainerLowest = Color(0xFF0B0B0D),
        surfaceContainerLow = Color(0xFF161618),
        surfaceContainer = Color(0xFF202022), // Navigation bar background
        surfaceContainerHigh = Color(0xFF2A2A2C),
        surfaceContainerHighest = Color(0xFF3A3A3C),
    )

    override val lightScheme = lightColorScheme(
        primary = Color(0xFF0066CC),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD6E8FF),
        onPrimaryContainer = Color(0xFF001D3D),
        inversePrimary = Color(0xFF4DA3FF),
        secondary = Color(0xFF0066CC), // Unread badge
        onSecondary = Color(0xFFFFFFFF), // Unread badge text
        secondaryContainer = Color(0xFFD6E8FF), // Navigation bar selector pill & progress indicator (remaining)
        onSecondaryContainer = Color(0xFF001D3D), // Navigation bar selector icon
        tertiary = Color(0xFF1E7A34), // Downloaded badge
        onTertiary = Color(0xFFFFFFFF), // Downloaded badge text
        tertiaryContainer = Color(0xFFB9F5C5),
        onTertiaryContainer = Color(0xFF00210A),
        background = Color(0xFFF5F5F7),
        onBackground = Color(0xFF1D1D1F),
        surface = Color(0xFFF5F5F7),
        onSurface = Color(0xFF1D1D1F),
        surfaceVariant = Color(0xFFE8E8ED), // Navigation bar background (ThemePrefWidget)
        onSurfaceVariant = Color(0xFF66666B),
        surfaceTint = Color(0xFF0066CC),
        inverseSurface = Color(0xFF2A2A2C),
        inverseOnSurface = Color(0xFFF5F5F7),
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        outline = Color(0xFF86868B),
        outlineVariant = Color(0xFFD2D2D7),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF5F5F7),
        surfaceContainer = Color(0xFFFFFFFF), // Navigation bar background
        surfaceContainerHigh = Color(0xFFFFFFFF),
        surfaceContainerHighest = Color(0xFFE8E8ED),
    )
}
