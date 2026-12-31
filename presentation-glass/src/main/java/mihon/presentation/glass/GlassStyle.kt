package mihon.presentation.glass

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.cornerRadii
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.runtimeShaderEffect
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.internal.RoundedRectSDF
import com.kyant.backdrop.isRenderEffectSupported
import com.kyant.backdrop.isRuntimeShaderSupported
import org.intellij.lang.annotations.Language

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

/**
 * The backdrop effects of [style] under a layer of [tint]. Liquid glass bends and splits the light along a rim as
 * wide as [lensSize], where the tint thins out so the bending shows. The middle keeps all of it, for legibility.
 */
fun BackdropEffectScope.glassEffects(style: GlassStyle, lensSize: Dp, tint: Color) {
    if (!style.isTranslucent) return
    vibrancy()
    blur(style.blur.toPx())
    if (style.hasClearRim) {
        lens(
            refractionHeight = lensSize.toPx(),
            refractionAmount = lensSize.toPx() * 2f,
            chromaticAberration = true,
        )
        rimmedTint(tint, rimWidth = lensSize.toPx())
    }
}

/** Covers with [tint] what [glassEffects] could not tint itself. */
fun DrawScope.drawGlassTint(style: GlassStyle, tint: Color) {
    if (!style.isTranslucent || !style.hasClearRim) drawRect(tint)
}

private val GlassStyle.hasClearRim: Boolean
    get() = material == GlassStyle.Material.LIQUID && isRuntimeShaderSupported()

private fun BackdropEffectScope.rimmedTint(tint: Color, rimWidth: Float) {
    val radii = cornerRadii ?: return
    if (rimWidth <= 0f) return
    runtimeShaderEffect("RimmedTint", RIMMED_TINT_SHADER, "content") {
        setFloatUniform("size", size.width, size.height)
        setFloatUniform("offset", -padding, -padding)
        setFloatUniform("cornerRadii", radii)
        setFloatUniform("rimWidth", rimWidth)
        setColorUniform("tint", tint)
    }
}

@Language("AGSL")
private const val RIMMED_TINT_SHADER = """
uniform shader content;

uniform float2 size;
uniform float2 offset;
uniform float4 cornerRadii;
uniform float rimWidth;
layout(color) uniform half4 tint;

$RoundedRectSDF

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 centeredCoord = (coord + offset) - halfSize;
    float sd = sdRoundedRect(centeredCoord, halfSize, radiusAt(centeredCoord, cornerRadii));
    half cover = tint.a * mix(0.15, 1.0, smoothstep(0.0, rimWidth, -sd));
    return content.eval(coord) * (1.0 - cover) + half4(tint.rgb * cover, cover);
}"""
