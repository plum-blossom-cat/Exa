package tachiyomi.presentation.core.components.material

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Unbroken rounded bar without a stop mark. */
@Composable
fun ProgressBar(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
) {
    LinearProgressIndicator(
        progress = progress,
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
        gapSize = 0.dp,
        drawStopIndicator = {},
    )
}
