package eu.kanade.presentation.manga.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.Sort
import mihon.presentation.core.glass.TonalIconButton
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun ChapterHeader(
    enabled: Boolean,
    chapterCount: Int,
    missingChapterCount: Int,
    hasFilters: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 20.dp, end = 16.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(MR.strings.chapters),
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge,
            )
            Row {
                ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                    Text(
                        text = pluralStringResource(MR.plurals.manga_num_chapters, count = chapterCount, chapterCount),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                    if (missingChapterCount > 0) {
                        DotSeparatorText()
                        Text(
                            text = pluralStringResource(
                                MR.plurals.missing_chapters,
                                count = missingChapterCount,
                                missingChapterCount,
                            ),
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        val colorScheme = MaterialTheme.colorScheme
        TonalIconButton(
            onClick = onClick,
            enabled = enabled,
            size = 44.dp,
            containerColor = if (hasFilters) colorScheme.primary else colorScheme.onSurface.copy(alpha = 0.08f),
            contentColor = if (hasFilters) colorScheme.onPrimary else colorScheme.onSurface,
        ) {
            Icon(
                imageVector = MaterialSymbols.AutoMirroredRounded.Sort,
                contentDescription = stringResource(MR.strings.action_filter),
            )
        }
    }
}
