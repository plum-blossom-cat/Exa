package mihon.presentation.glass

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.isRenderEffectSupported

/**
 * What the screen's content is recorded into, for bars floating above it to blur and refract.
 * Null where nothing is recorded.
 */
val LocalGlassBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/**
 * Frosted glass for bars that sit over scrolling content: blurred, saturated content under a
 * translucent [tint]. Without blur support the tint is drawn nearly opaque so text stays legible.
 */
fun Modifier.glassChrome(
    backdrop: Backdrop,
    tint: Color,
    shape: Shape = RectangleShape,
): Modifier {
    val surface = if (isRenderEffectSupported()) tint.copy(alpha = tint.alpha * 0.72f) else tint.copy(alpha = 0.96f)
    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            vibrancy()
            blur(24.dp.toPx())
        },
        highlight = null,
        shadow = null,
        onDrawSurface = { drawRect(surface) },
    )
}
