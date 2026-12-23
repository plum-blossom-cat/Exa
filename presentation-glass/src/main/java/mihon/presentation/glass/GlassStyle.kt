package mihon.presentation.glass

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.isRenderEffectSupported

/**
 * How glass surfaces are drawn.
 *
 * @param blur how far what lies behind the glass is softened.
 * @param opacity how much of the surface colour covers what lies behind, from 0 to 1.
 */
@Immutable
data class GlassStyle(
    val material: Material = Material.LIQUID,
    val blur: Dp = 6.dp,
    val opacity: Float = 0.45f,
) {
    enum class Material {
        /** Blurs and bends what lies behind. */
        LIQUID,

        /** Blurs only, which costs the GPU less. */
        FROSTED,

        /** Plain surfaces, for slow devices and for legibility. */
        SOLID,
    }

    /** Whether surfaces show what lies behind them, given what this Android version can draw. */
    val isTranslucent: Boolean
        get() = material != Material.SOLID && isRenderEffectSupported()

    /** How much of its own colour a surface keeps, which is nearly all of it when nothing shows through. */
    val surfaceOpacity: Float
        get() = if (isTranslucent) opacity else 0.95f
}

val LocalGlassStyle = staticCompositionLocalOf { GlassStyle() }

/** The backdrop effects of [style], refracting along a rim as wide as [lensSize]. */
fun BackdropEffectScope.glassEffects(style: GlassStyle, lensSize: Dp) {
    if (!style.isTranslucent) return
    vibrancy()
    blur(style.blur.toPx())
    if (style.material == GlassStyle.Material.LIQUID) {
        lens(refractionHeight = lensSize.toPx(), refractionAmount = lensSize.toPx() * 1.5f)
    }
}
