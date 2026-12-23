package mihon.presentation.core.glass

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle

object ListRowDefaults {
    val Shape = RoundedRectangle(20.dp)

    /** Room between the row's card and the edges of the screen. */
    val OuterPadding = 8.dp

    /** Lines the content up with the 16.dp margin of headings. */
    val ContentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
}

/**
 * Row which rests directly on the page and becomes a card while [selected] or [highlighted].
 */
@Composable
fun ListRow(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    selected: Boolean = false,
    highlighted: Boolean = false,
    outerPadding: Dp = ListRowDefaults.OuterPadding,
    contentPadding: PaddingValues = ListRowDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor by animateColorAsState(
        targetValue = when {
            selected -> colorScheme.primary.copy(alpha = 0.2f)
            highlighted -> colorScheme.onSurface.copy(alpha = 0.08f)
            else -> colorScheme.onSurface.copy(alpha = 0f)
        },
        label = "listRowContainer",
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = outerPadding)
            .clip(ListRowDefaults.Shape)
            .drawBehind { drawRect(containerColor) }
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .heightIn(min = 56.dp)
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** Round button for the actions of a row or heading, quiet enough to repeat down a list. */
@Composable
fun TonalIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = 40.dp,
    containerColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    content: @Composable () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(size),
        enabled = enabled,
        shape = Capsule(),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        content = content,
    )
}

/** Small text button in a capsule for the main action of a row, solid when [prominent]. */
@Composable
fun CapsuleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    prominent: Boolean = false,
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor = if (prominent) colorScheme.primary else colorScheme.onSurface.copy(alpha = 0.08f)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(Capsule())
            .drawBehind { drawRect(containerColor) }
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 34.dp)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (prominent) colorScheme.onPrimary else colorScheme.onSurface,
            maxLines = 1,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}
