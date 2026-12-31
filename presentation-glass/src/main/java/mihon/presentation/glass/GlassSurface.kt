package mihon.presentation.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.RoundedRectangularShape

/**
 * What the screen's content is recorded into, for bars floating above it to blur and refract.
 * Null where nothing is recorded. It must never be drawn from within the content it records.
 */
val LocalGlassBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/**
 * A piece of glass in [shape], tinted with [color] and showing [backdrop] through it. Without a backdrop, or
 * when the style or the device rules it out, it is a nearly opaque surface instead.
 */
@Composable
fun Modifier.glassSurface(
    shape: RoundedRectangularShape,
    color: Color,
    backdrop: Backdrop? = LocalGlassBackdrop.current,
    lensSize: Dp = 12.dp,
): Modifier {
    val style = LocalGlassStyle.current
    val dark = color.luminance() < 0.5f
    val rim = Color.White.copy(alpha = if (dark) 0.35f else 0.75f)
    if (backdrop == null || !style.isTranslucent) {
        return this
            .clip(shape)
            .background(color.copy(alpha = 0.95f))
            .border(0.5.dp, if (dark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f), shape)
    }
    val surface = color.copy(alpha = style.opacity)
    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = { glassEffects(style, lensSize, surface) },
        highlight = { Highlight(width = 0.75.dp, style = HighlightStyle.Default(color = rim)) },
        shadow = { GlassShadow },
        onDrawSurface = { drawGlassTint(style, surface) },
    )
}

/**
 * Dissolves content scrolling toward the top edge: blurred and covered with [color] at the edge, untouched at
 * the bottom of this element. Keeps titles legible without the hard line of a toolbar.
 */
@Composable
fun Modifier.glassEdgeFade(
    color: Color,
    backdrop: Backdrop? = LocalGlassBackdrop.current,
    alpha: () -> Float = { 1f },
): Modifier {
    val style = LocalGlassStyle.current
    val scrim = Brush.verticalGradient(
        0f to color.copy(alpha = 0.92f),
        0.6f to color.copy(alpha = 0.7f),
        1f to color.copy(alpha = 0f),
    )
    if (backdrop == null || !style.isTranslucent) {
        return graphicsLayer { this.alpha = alpha() }.background(scrim)
    }
    return this
        .graphicsLayer {
            this.alpha = alpha()
            compositingStrategy = CompositingStrategy.Offscreen
        }
        .drawWithContent {
            drawContent()
            drawRect(EdgeFadeMask, blendMode = BlendMode.DstIn)
        }
        .drawBackdrop(
            backdrop = backdrop,
            shape = { RectangleShape },
            effects = { blur(12.dp.toPx()) },
            highlight = null,
            shadow = null,
            onDrawSurface = { drawRect(scrim) },
        )
}

// Small enough to fit around the controls in an app bar, which clips to its bounds
private val GlassShadow = Shadow(radius = 8.dp, color = Color.Black.copy(alpha = 0.12f))

private val EdgeFadeMask = Brush.verticalGradient(
    0f to Color.Black,
    0.6f to Color.Black,
    1f to Color.Transparent,
)
