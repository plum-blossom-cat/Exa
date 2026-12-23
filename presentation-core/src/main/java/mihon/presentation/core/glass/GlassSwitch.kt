package mihon.presentation.core.glass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * Switch whose thumb stretches like a drop while it crosses the track.
 *
 * @param onCheckedChange null when the row around the switch handles the click.
 */
@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val position by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "switchPosition",
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f)
        },
        label = "switchTrack",
    )
    // A pale accent, as in dark themes, would swallow a white thumb
    val thumbColor by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.onPrimary else Color.White,
        label = "switchThumb",
    )
    val toggle = if (onCheckedChange != null) {
        Modifier
            .minimumInteractiveComponentSize()
            .toggleable(
                value = checked,
                interactionSource = null,
                indication = null,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
    } else {
        Modifier
    }
    Canvas(
        modifier = modifier
            .then(toggle)
            .size(width = 52.dp, height = 30.dp)
            .alpha(if (enabled) 1f else 0.38f),
    ) {
        val inset = 3.dp.toPx()
        val fraction = position.coerceIn(0f, 1f)
        val thumbHeight = size.height - inset * 2
        val thumbWidth = thumbHeight * (1f + 0.35f * sin(fraction * PI).toFloat())
        val travel = (size.width - inset * 2 - thumbWidth) * fraction
        val left = if (layoutDirection == LayoutDirection.Ltr) {
            inset + travel
        } else {
            size.width - inset - travel - thumbWidth
        }
        drawRoundRect(trackColor, cornerRadius = CornerRadius(size.height / 2))
        drawRoundRect(
            color = thumbColor,
            topLeft = Offset(left, inset),
            size = Size(thumbWidth, thumbHeight),
            cornerRadius = CornerRadius(thumbHeight / 2),
        )
    }
}
