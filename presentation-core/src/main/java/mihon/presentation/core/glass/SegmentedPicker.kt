package mihon.presentation.core.glass

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyant.shapes.Capsule

/** [SegmentedPicker] whose pill springs to [selectedIndex]. */
@Composable
fun SegmentedPicker(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val position by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "segmentPosition",
    )
    SegmentedPicker(
        options = options,
        selectedIndex = selectedIndex,
        onSelect = onSelect,
        position = { position },
        modifier = modifier,
        role = Role.RadioButton,
    )
}

/**
 * Few options side by side in one capsule, with a pill behind the selected one.
 *
 * @param position index the pill is at, fractional while it moves, for example along with a pager.
 */
@Composable
fun SegmentedPicker(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    position: () -> Float,
    modifier: Modifier = Modifier,
    role: Role = Role.Tab,
) {
    val colorScheme = MaterialTheme.colorScheme
    val pillColor = colorScheme.onSurface
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(colorScheme.onSurface.copy(alpha = 0.08f), Capsule())
            .padding(4.dp)
            .drawBehind {
                val pill = Size(size.width / options.size, size.height)
                val travelled = pill.width * position().coerceIn(0f, options.lastIndex.toFloat())
                drawRoundRect(
                    color = pillColor,
                    topLeft = Offset(
                        x = if (layoutDirection == LayoutDirection.Ltr) {
                            travelled
                        } else {
                            size.width - pill.width - travelled
                        },
                        y = 0f,
                    ),
                    size = pill,
                    cornerRadius = CornerRadius(pill.height / 2),
                )
            }
            .selectableGroup(),
    ) {
        options.forEachIndexed { index, option ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(Capsule())
                    .selectable(
                        selected = selected,
                        interactionSource = null,
                        indication = null,
                        role = role,
                        onClick = { onSelect(index) },
                    )
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option,
                    color = if (selected) colorScheme.surface else colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
