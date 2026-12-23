package mihon.presentation.core.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.kyant.shapes.Rectangle
import com.kyant.shapes.RoundedRectangle
import com.kyant.shapes.UnevenRoundedRectangle

private val GroupCornerRadius = 24.dp

private val SingleShape = RoundedRectangle(GroupCornerRadius)
private val FirstShape = UnevenRoundedRectangle(topStart = GroupCornerRadius, topEnd = GroupCornerRadius)
private val LastShape = UnevenRoundedRectangle(bottomStart = GroupCornerRadius, bottomEnd = GroupCornerRadius)

/**
 * One row of an inset group. Rows are drawn apart so that a lazy list can hold them, and join into a single
 * card with hairlines in between.
 *
 * @param showDivider whether a hairline follows, which a hidden row must turn off.
 */
@Composable
fun GroupedItem(
    isFirst: Boolean,
    isLast: Boolean,
    modifier: Modifier = Modifier,
    showDivider: Boolean = !isLast,
    content: @Composable () -> Unit,
) {
    val shape: Shape = when {
        isFirst && isLast -> SingleShape
        isFirst -> FirstShape
        isLast -> LastShape
        else -> Rectangle
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer),
    ) {
        content()
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 16.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
            )
        }
    }
}

/** Card around all the rows of a group which isn't lazy, such as a page of a sheet. */
@Composable
fun GroupedCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(SingleShape)
            .background(color),
        content = content,
    )
}
