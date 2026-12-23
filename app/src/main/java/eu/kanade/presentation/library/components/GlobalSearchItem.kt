package eu.kanade.presentation.library.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.DialogButton
import tachiyomi.presentation.core.i18n.stringResource

@Composable
internal fun GlobalSearchItem(
    searchQuery: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DialogButton(
        onClick = onClick,
        modifier = modifier.padding(8.dp),
    ) {
        Text(text = stringResource(MR.strings.action_global_search_query, searchQuery))
    }
}
