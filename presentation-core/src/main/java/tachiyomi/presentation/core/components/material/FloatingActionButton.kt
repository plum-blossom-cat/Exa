package tachiyomi.presentation.core.components.material

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.kyant.shapes.Capsule
import androidx.compose.material3.SmallExtendedFloatingActionButton as MaterialSmallExtendedFloatingActionButton

@Composable
fun SmallExtendedFloatingActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
) {
    MaterialSmallExtendedFloatingActionButton(
        text = { Text(text = text) },
        // Material hides the text from screen readers, expanded or not
        icon = { Icon(imageVector = icon, contentDescription = text) },
        onClick = onClick,
        modifier = modifier,
        expanded = expanded,
        shape = Capsule(),
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    )
}
