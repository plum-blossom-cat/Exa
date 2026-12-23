package eu.kanade.presentation.more.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.more.stats.components.StatsRow
import eu.kanade.presentation.more.stats.components.StatsTile
import eu.kanade.presentation.more.stats.data.StatsData
import eu.kanade.presentation.util.toDurationString
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.CollectionsBookmark
import mihon.icons.materialsymbols.rounded.LocalLibrary
import mihon.icons.materialsymbols.rounded.Schedule
import mihon.presentation.core.glass.GroupedCard
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.ListGroupHeader
import tachiyomi.presentation.core.components.material.ProgressBar
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import java.util.Locale
import kotlin.time.DurationUnit
import kotlin.time.toDuration

@Composable
fun StatsScreenContent(
    state: StatsScreenState.Success,
    paddingValues: PaddingValues,
) {
    LazyColumn(contentPadding = paddingValues) {
        item {
            OverviewSection(state.overview)
        }
        item {
            ChapterStats(state.chapters)
        }
        item {
            TitlesStats(state.titles)
        }
        item {
            TrackerStats(state.trackers)
        }
    }
}

@Composable
private fun OverviewSection(
    data: StatsData.Overview,
) {
    val none = stringResource(MR.strings.none)
    val context = LocalContext.current
    val readDurationString = remember(data.totalReadDuration) {
        data.totalReadDuration
            .toDuration(DurationUnit.MILLISECONDS)
            .toDurationString(context, fallback = none)
    }
    Column(
        modifier = Modifier.padding(horizontal = MaterialTheme.padding.medium, vertical = MaterialTheme.padding.small),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StatsTile(
            title = readDurationString,
            subtitle = stringResource(MR.strings.label_read_duration),
            icon = MaterialSymbols.Rounded.Schedule,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatsTile(
                title = data.libraryMangaCount.toString(),
                subtitle = stringResource(MR.strings.in_library),
                icon = MaterialSymbols.Rounded.CollectionsBookmark,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            StatsTile(
                title = data.completedMangaCount.toString(),
                subtitle = stringResource(MR.strings.label_completed_titles),
                icon = MaterialSymbols.Rounded.LocalLibrary,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun TitlesStats(
    data: StatsData.Titles,
) {
    ListGroupHeader(text = stringResource(MR.strings.label_titles_section))
    GroupedCard {
        StatsRow(
            label = stringResource(MR.strings.label_titles_in_global_update),
            value = data.globalUpdateItemCount.toString(),
        )
        StatsRow(
            label = stringResource(MR.strings.label_started),
            value = data.startedMangaCount.toString(),
        )
        StatsRow(
            label = stringResource(MR.strings.label_local),
            value = data.localMangaCount.toString(),
        )
    }
}

@Composable
private fun ChapterStats(
    data: StatsData.Chapters,
) {
    ListGroupHeader(text = stringResource(MR.strings.chapters))
    GroupedCard {
        StatsRow(
            label = stringResource(MR.strings.label_read_chapters),
            value = data.readChapterCount.toString(),
        )
        ProgressBar(
            progress = {
                if (data.totalChapterCount == 0) 0f else data.readChapterCount.toFloat() / data.totalChapterCount
            },
            modifier = Modifier.padding(horizontal = MaterialTheme.padding.medium),
        )
        StatsRow(
            label = stringResource(MR.strings.label_total_chapters),
            value = data.totalChapterCount.toString(),
        )
        StatsRow(
            label = stringResource(MR.strings.label_downloaded),
            value = data.downloadCount.toString(),
        )
    }
}

@Composable
private fun TrackerStats(
    data: StatsData.Trackers,
) {
    val notApplicable = stringResource(MR.strings.not_applicable)
    val meanScoreStr = remember(data.trackedTitleCount, data.meanScore) {
        if (data.trackedTitleCount > 0 && !data.meanScore.isNaN()) {
            // All other numbers are localized in English
            "%.2f ★".format(Locale.ENGLISH, data.meanScore)
        } else {
            notApplicable
        }
    }
    ListGroupHeader(text = stringResource(MR.strings.label_tracker_section))
    GroupedCard(modifier = Modifier.padding(bottom = MaterialTheme.padding.medium)) {
        StatsRow(
            label = stringResource(MR.strings.label_tracked_titles),
            value = data.trackedTitleCount.toString(),
        )
        StatsRow(
            label = stringResource(MR.strings.label_mean_score),
            value = meanScoreStr,
        )
        StatsRow(
            label = stringResource(MR.strings.label_used),
            value = data.trackerCount.toString(),
        )
    }
}
