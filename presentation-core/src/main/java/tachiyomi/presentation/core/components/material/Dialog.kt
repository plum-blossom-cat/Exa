package tachiyomi.presentation.core.components.material

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle

/**
 * Dialog with full-width capsule buttons. Takes the same slots as Material's, whose buttons should be
 * [DialogButton]s: the one in [confirmButton] is solid and the one in [dismissButton] tinted.
 */
@Composable
fun AlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    properties: DialogProperties = DialogProperties(),
) {
    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier.widthIn(max = DialogMaxWidth),
        properties = properties,
    ) {
        val colorScheme = MaterialTheme.colorScheme
        Surface(
            shape = DialogShape,
            color = colorScheme.surfaceContainerHigh,
            contentColor = colorScheme.onSurface,
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                if (title != null) {
                    ProvideTextStyle(MaterialTheme.typography.titleLarge) {
                        Box(modifier = Modifier.padding(horizontal = 4.dp)) { title() }
                    }
                }
                if (text != null) {
                    CompositionLocalProvider(LocalContentColor provides colorScheme.onSurfaceVariant) {
                        ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                            Box(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .padding(start = 4.dp, top = if (title != null) 12.dp else 4.dp, end = 4.dp),
                            ) {
                                text()
                            }
                        }
                    }
                }
                DialogActions(modifier = Modifier.padding(top = 20.dp)) {
                    if (dismissButton != null) {
                        CompositionLocalProvider(LocalDialogButtonProminent provides false, content = dismissButton)
                    }
                    CompositionLocalProvider(LocalDialogButtonProminent provides true, content = confirmButton)
                }
            }
        }
    }
}

/**
 * Lays two buttons out side by side while their labels fit, and otherwise stacks them all with the last, the
 * confirming one, on top.
 */
@Composable
fun DialogActions(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        if (measurables.isEmpty()) return@Layout layout(0, 0) {}
        val spacing = 8.dp.roundToPx()
        val width = constraints.maxWidth
        val half = (width - spacing) / 2
        if (measurables.size == 2 && measurables.all { it.maxIntrinsicWidth(Constraints.Infinity) <= half }) {
            val placeables = measurables.map { it.measure(Constraints.fixedWidth(half)) }
            layout(width, placeables.maxOf { it.height }) {
                placeables.forEachIndexed { index, placeable -> placeable.placeRelative(index * (half + spacing), 0) }
            }
        } else {
            val placeables = measurables.asReversed().map { it.measure(Constraints.fixedWidth(width)) }
            layout(width, placeables.sumOf { it.height } + spacing * (placeables.size - 1)) {
                var y = 0
                placeables.forEach {
                    it.placeRelative(0, y)
                    y += it.height + spacing
                }
            }
        }
    }
}

private val LocalDialogButtonProminent = compositionLocalOf { false }

/** @param prominent whether this is the solid button of the dialog, by default the one confirming it. */
@Composable
fun DialogButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    prominent: Boolean = LocalDialogButtonProminent.current,
    content: @Composable RowScope.() -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor = if (prominent) colorScheme.onSurface else colorScheme.onSurface.copy(alpha = 0.08f)
    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .clip(Capsule())
            .drawBehind { drawRect(containerColor) }
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides if (prominent) colorScheme.surface else colorScheme.onSurface,
        ) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge) { content() }
        }
    }
}

private val DialogMaxWidth = 400.dp
private val DialogShape = RoundedRectangle(32.dp)
