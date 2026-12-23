package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import eu.kanade.domain.ui.model.ThemeMode
import mihon.presentation.core.glass.SegmentedPicker
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

private val options = mapOf(
    ThemeMode.SYSTEM to MR.strings.theme_system,
    ThemeMode.LIGHT to MR.strings.theme_light,
    ThemeMode.DARK to MR.strings.theme_dark,
)

@Composable
internal fun AppThemeModePreferenceWidget(
    value: ThemeMode,
    onItemClick: (ThemeMode) -> Unit,
) {
    BasePreferenceWidget(
        subcomponent = {
            SegmentedPicker(
                options = options.values.map { stringResource(it) },
                selectedIndex = options.keys.indexOf(value),
                onSelect = { onItemClick(options.keys.elementAt(it)) },
                modifier = Modifier.padding(horizontal = PrefsHorizontalPadding),
            )
        },
    )
}
