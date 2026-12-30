package eu.kanade.presentation.theme

import android.content.Context
import android.graphics.Typeface
import android.os.Build
import androidx.annotation.FontRes
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.AndroidFont
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import eu.kanade.tachiyomi.R

// Declared before the typography, which would otherwise silently be created without them
private val InterText = inter(R.font.inter_text)
private val InterDisplay = inter(R.font.inter_display)

private fun inter(@FontRes resId: Int) = FontFamily(
    listOf(FontWeight.Normal, FontWeight.SemiBold, FontWeight.Bold).map { ResourceFamilyFont(resId, it) },
)

/**
 * One weight of a font family resource. Unlike with Compose's own resource fonts, Android knows the weight, so
 * the system fonts filling in for scripts the family lacks come in it too.
 */
private class ResourceFamilyFont(
    @FontRes val resId: Int,
    override val weight: FontWeight,
) : AndroidFont(FontLoadingStrategy.Blocking, Loader, FontVariation.Settings()) {
    override val style = FontStyle.Normal

    private object Loader : TypefaceLoader {
        override fun loadBlocking(context: Context, font: AndroidFont): Typeface? {
            font as ResourceFamilyFont
            val family = ResourcesCompat.getFont(context, font.resId)
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                Typeface.create(family, font.weight.weight, false)
            } else {
                Typeface.create(family, if (font.weight > FontWeight.Normal) Typeface.BOLD else Typeface.NORMAL)
            }
        }

        override suspend fun awaitLoad(context: Context, font: AndroidFont) = loadBlocking(context, font)
    }
}

/** Inter in two weights and a heavier one for emphasis, set tighter the larger it gets. */
internal val AppTypography = Typography().run {
    copy(
        displayLarge = displayLarge.heading((-1.4).sp),
        displayMedium = displayMedium.heading((-1.1).sp),
        displaySmall = displaySmall.heading((-0.9).sp),
        headlineLarge = headlineLarge.heading((-0.8).sp),
        headlineMedium = headlineMedium.heading((-0.7).sp),
        headlineSmall = headlineSmall.heading((-0.5).sp),
        titleLarge = titleLarge.heading((-0.4).sp, FontWeight.SemiBold),
        titleMedium = titleMedium.text((-0.2).sp, FontWeight.SemiBold),
        titleSmall = titleSmall.text((-0.1).sp, FontWeight.SemiBold),
        bodyLarge = bodyLarge.text((-0.2).sp),
        bodyMedium = bodyMedium.text((-0.1).sp),
        bodySmall = bodySmall.text(0.sp),
        labelLarge = labelLarge.text((-0.1).sp, FontWeight.SemiBold),
        labelMedium = labelMedium.text(0.sp, FontWeight.SemiBold),
        labelSmall = labelSmall.text(0.sp, FontWeight.SemiBold),
    )
}

private fun TextStyle.heading(letterSpacing: TextUnit, fontWeight: FontWeight = FontWeight.Bold) =
    copy(fontFamily = InterDisplay, fontWeight = fontWeight, letterSpacing = letterSpacing)

private fun TextStyle.text(letterSpacing: TextUnit, fontWeight: FontWeight = FontWeight.Normal) =
    copy(fontFamily = InterText, fontWeight = fontWeight, letterSpacing = letterSpacing)
