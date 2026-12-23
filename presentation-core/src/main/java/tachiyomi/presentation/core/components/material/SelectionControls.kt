package tachiyomi.presentation.core.components.material

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.kyant.shapes.Capsule
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Check
import mihon.icons.materialsymbols.rounded.Remove

/** Ring which fills with a check mark once on. */
@Composable
fun CheckMark(
    state: ToggleableState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colorScheme = MaterialTheme.colorScheme
    val fill by animateColorAsState(
        targetValue = if (state == ToggleableState.Off) colorScheme.primary.copy(alpha = 0f) else colorScheme.primary,
        label = "checkMarkFill",
    )
    Box(
        modifier = modifier
            .size(24.dp)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .then(
                if (state == ToggleableState.Off) {
                    Modifier.border(1.5.dp, colorScheme.onSurface.copy(alpha = 0.35f), Capsule())
                } else {
                    Modifier
                },
            )
            .background(fill, Capsule()),
        contentAlignment = Alignment.Center,
    ) {
        if (state != ToggleableState.Off) {
            Icon(
                imageVector = if (state == ToggleableState.On) {
                    MaterialSymbols.Rounded.Check
                } else {
                    MaterialSymbols.Rounded.Remove
                },
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = colorScheme.onPrimary,
            )
        }
    }
}

/** @param onCheckedChange null when the row around the checkbox handles the click. */
@Composable
fun Checkbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    TriStateCheckbox(
        state = ToggleableState(checked),
        onClick = onCheckedChange?.let { { it(!checked) } },
        modifier = modifier,
        enabled = enabled,
    )
}

/** @param onClick null when the row around the checkbox handles the click. */
@Composable
fun TriStateCheckbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    CheckMark(
        state = state,
        modifier = if (onClick != null) {
            modifier
                .minimumInteractiveComponentSize()
                .triStateToggleable(
                    state = state,
                    interactionSource = null,
                    indication = null,
                    enabled = enabled,
                    role = Role.Checkbox,
                    onClick = onClick,
                )
        } else {
            modifier.padding(4.dp)
        },
        enabled = enabled,
    )
}

/** Choice of a row of options: a tinted capsule, solid once [selected]. */
@Composable
fun FilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor by animateColorAsState(
        targetValue = if (selected) colorScheme.onSurface else colorScheme.onSurface.copy(alpha = 0.08f),
        label = "chipContainer",
    )
    Box(
        modifier = modifier
            .padding(vertical = 4.dp)
            .clip(Capsule())
            .drawBehind { drawRect(containerColor) }
            .selectable(selected = selected, role = Role.Checkbox, onClick = onClick)
            .height(40.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides if (selected) colorScheme.surface else colorScheme.onSurface,
        ) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge, label)
        }
    }
}

/** @param onClick null when the row around the button handles the click. */
@Composable
fun RadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    CheckMark(
        state = ToggleableState(selected),
        modifier = if (onClick != null) {
            modifier
                .minimumInteractiveComponentSize()
                .selectable(
                    selected = selected,
                    interactionSource = null,
                    indication = null,
                    enabled = enabled,
                    role = Role.RadioButton,
                    onClick = onClick,
                )
        } else {
            modifier.padding(4.dp)
        },
        enabled = enabled,
    )
}
