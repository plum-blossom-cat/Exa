package mihon.presentation.core.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import mihon.presentation.core.util.pressScale
import mihon.presentation.glass.InteractiveHighlight
import mihon.presentation.glass.LocalGlassBackdrop
import mihon.presentation.glass.glassSurface

/** Height shared by the glass buttons and capsules of a screen's chrome. */
val GlassControlHeight = 48.dp

object GlassDefaults {
    /** Lifts off a dark page and stays paper white on a light one. */
    val color: Color
        @Composable
        get() {
            val colorScheme = MaterialTheme.colorScheme
            return if (colorScheme.background.luminance() < 0.5f) {
                colorScheme.surfaceContainerHighest
            } else {
                colorScheme.surfaceContainerLowest
            }
        }
}

/**
 * Glass capsule around a row of controls. Takes no space and draws nothing while [content] is empty.
 */
@Composable
fun GlassCapsule(
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = LocalGlassBackdrop.current,
    color: Color = GlassDefaults.color,
    minHeight: Dp = GlassControlHeight,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                if (placeable.width == 0) {
                    layout(0, 0) {}
                } else {
                    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                }
            }
            .glassSurface(shape = Capsule(), color = color, backdrop = backdrop)
            .touchGlow()
            .heightIn(min = minHeight),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            content()
        }
    }
}

/** Upright glass capsule around a stack of controls. */
@Composable
fun GlassColumn(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .glassSurface(shape = Capsule(), color = GlassDefaults.color)
            .touchGlow()
            .widthIn(min = GlassControlHeight)
            .padding(contentPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            content()
        }
    }
}

/** Round glass button which swells toward the finger while pressed. */
@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    size: Dp = GlassControlHeight,
    backdrop: Backdrop? = LocalGlassBackdrop.current,
    color: Color = GlassDefaults.color,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .pressScale(interactionSource, pressedScale = 1.1f)
            .size(size)
            .glassSurface(shape = Capsule(), color = color, backdrop = backdrop)
            .clip(Capsule())
            .then(if (enabled) Modifier.touchGlow() else Modifier)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onLongClick = onLongClick,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides if (enabled) contentColor else contentColor.copy(alpha = 0.38f),
            content = content,
        )
    }
}

/** The one solid button of a screen, in the accent colour so it stands out among the glass. */
@Composable
fun ProminentButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .pressScale(interactionSource)
            .clip(Capsule())
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .background(colorScheme.primary)
            .border(1.dp, ProminentRim, Capsule())
            .heightIn(min = 52.dp)
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides colorScheme.onPrimary) {
            content()
        }
    }
}

/** Light that follows the finger across a pressed piece of glass. */
@Composable
private fun Modifier.touchGlow(): Modifier {
    val scope = rememberCoroutineScope()
    val highlight = remember(scope) { InteractiveHighlight(scope) }
    return this then highlight.modifier then highlight.gestureModifier
}

private val ProminentRim = Brush.verticalGradient(
    0f to Color.White.copy(alpha = 0.4f),
    0.5f to Color.White.copy(alpha = 0.05f),
    1f to Color.White.copy(alpha = 0.15f),
)
