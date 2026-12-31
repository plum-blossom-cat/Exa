package eu.kanade.presentation.manga.components

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.core.graphics.scale
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.request.transformations
import coil3.size.Size
import coil3.transform.Transformation
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.shapes.Capsule
import eu.kanade.tachiyomi.source.Source
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Check
import mihon.icons.materialsymbols.rounded.Favorite
import mihon.icons.materialsymbols.rounded.HourglassEmpty
import mihon.icons.materialsymbols.rounded.Public
import mihon.icons.materialsymbols.rounded.Sync
import mihon.icons.materialsymbols.roundedfilled.Favorite
import mihon.icons.materialsymbols.roundedfilled.PlayArrow
import mihon.presentation.core.glass.GlassCapsule
import mihon.presentation.core.glass.GlassIconButton
import mihon.presentation.core.glass.ProminentButton
import mihon.presentation.glass.LocalGlassBackdrop
import tachiyomi.domain.manga.model.Manga
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.clickableNoIndication
import kotlin.math.roundToInt
import kotlin.time.Instant

/**
 * Opens the details page with the cover from edge to edge, dissolving into the page under the title and the
 * main actions.
 */
@Composable
fun MangaHero(
    manga: Manga,
    source: Source,
    sourceName: String,
    isStubSource: Boolean,
    hasUnreadChapters: Boolean,
    hasReadChapters: Boolean,
    trackingCount: Int,
    nextUpdate: Instant?,
    onCoverClick: () -> Unit,
    doSearch: (query: String, global: Boolean) -> Unit,
    onContinueReading: () -> Unit,
    onAddToLibraryClicked: () -> Unit,
    onEditCategory: (() -> Unit)?,
    onTrackingClicked: () -> Unit,
    onEditIntervalClicked: (() -> Unit)?,
    onWebViewClicked: (() -> Unit)?,
    onWebViewLongClicked: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val windowSize = LocalWindowInfo.current.containerSize
    val coverHeight = with(LocalDensity.current) {
        min(windowSize.width.toDp() * 1.25f, windowSize.height.toDp() * 0.56f)
    }
    val background = MaterialTheme.colorScheme.background
    val backdrop = rememberLayerBackdrop()

    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .layerBackdrop(backdrop)
                .background(background),
        ) {
            val cover = ImageRequest.Builder(LocalContext.current)
                .data(manga)
                .crossfade(true)
                .build()
            // The artwork carries on, out of focus, below the cover, which gives the glass there something to bend
            AsyncImage(
                model = cover.newBuilder()
                    .transformations(SoftFocusTransformation)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            Brush.verticalGradient(
                                0f to background.copy(alpha = 0.6f),
                                0.75f to background.copy(alpha = 0.72f),
                                1f to background,
                            ),
                        )
                    },
            )
            AsyncImage(
                model = cover,
                contentDescription = stringResource(MR.strings.manga_cover),
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(coverHeight)
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        drawRect(CoverFade, blendMode = BlendMode.DstIn)
                    }
                    .clickableNoIndication(onClick = onCoverClick),
            )
        }

        CompositionLocalProvider(
            LocalGlassBackdrop provides backdrop,
            LocalContentColor provides MaterialTheme.colorScheme.onBackground,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = coverHeight - TitleOverlap, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                MangaContentInfo(
                    title = manga.title,
                    author = manga.author,
                    artist = manga.artist,
                    status = manga.status,
                    source = source,
                    sourceName = sourceName,
                    isStubSource = isStubSource,
                    doSearch = doSearch,
                    titleStyle = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LibraryButton(
                        favorite = manga.favorite,
                        onClick = onAddToLibraryClicked,
                        onLongClick = onEditCategory,
                    )
                    if (hasUnreadChapters) {
                        ProminentButton(
                            onClick = onContinueReading,
                            modifier = Modifier.widthIn(min = 148.dp),
                        ) {
                            Icon(
                                imageVector = MaterialSymbols.RoundedFilled.PlayArrow,
                                contentDescription = null,
                            )
                            Text(
                                text = stringResource(
                                    if (hasReadChapters) MR.strings.action_resume else MR.strings.action_start,
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    val trackingLabel = trackingLabel(trackingCount)
                    GlassIconButton(
                        onClick = onTrackingClicked,
                        size = SideButtonSize,
                        contentColor = if (trackingCount == 0) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                    ) {
                        Icon(
                            imageVector = if (trackingCount == 0) {
                                MaterialSymbols.Rounded.Sync
                            } else {
                                MaterialSymbols.Rounded.Check
                            },
                            contentDescription = trackingLabel,
                        )
                    }
                }

                FlowRow(
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (onEditIntervalClicked != null) {
                        HeroChip(
                            text = nextUpdateLabel(nextUpdate),
                            icon = MaterialSymbols.Rounded.HourglassEmpty,
                            highlighted = manga.fetchInterval < 0,
                            onClick = onEditIntervalClicked,
                        )
                    }
                    if (onWebViewClicked != null) {
                        HeroChip(
                            text = stringResource(MR.strings.action_web_view),
                            icon = MaterialSymbols.Rounded.Public,
                            onClick = onWebViewClicked,
                            onLongClick = onWebViewLongClicked,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryButton(
    favorite: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
) {
    GlassIconButton(
        onClick = onClick,
        onLongClick = onLongClick,
        size = SideButtonSize,
        contentColor = if (favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
    ) {
        Icon(
            imageVector = if (favorite) {
                MaterialSymbols.RoundedFilled.Favorite
            } else {
                MaterialSymbols.Rounded.Favorite
            },
            contentDescription = stringResource(
                if (favorite) MR.strings.in_library else MR.strings.add_to_library,
            ),
        )
    }
}

@Composable
private fun HeroChip(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    highlighted: Boolean = false,
) {
    GlassCapsule(
        modifier = Modifier
            .clip(Capsule())
            .clickableNoIndication(onLongClick = onLongClick, onClick = onClick),
        minHeight = 36.dp,
    ) {
        val color = if (highlighted) MaterialTheme.colorScheme.primary else LocalContentColor.current
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier
                .padding(start = 14.dp, end = 6.dp)
                .size(16.dp),
        )
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(end = 14.dp),
        )
    }
}

private val TitleOverlap = 104.dp
private val SideButtonSize = 52.dp

private val CoverFade = Brush.verticalGradient(
    0.45f to Color.Black,
    0.78f to Color.Transparent,
)

/** Blurs once, on loading, what would cost the GPU a blur of the whole header in every frame. */
private object SoftFocusTransformation : Transformation() {
    override val cacheKey = "soft_focus"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        val aspectRatio = input.height.toFloat() / input.width
        // Smoothed again at each step up, as a single one would show the few pixels left as squares
        return intArrayOf(12, 24, 48, 96, 192).fold(input) { bitmap, width ->
            bitmap.scale(width, (width * aspectRatio).roundToInt().coerceAtLeast(1))
        }
    }
}
