package mihon.feature.continuereading

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import eu.kanade.presentation.manga.components.MangaCover
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.roundedfilled.PlayArrow
import mihon.presentation.core.glass.GlassDefaults
import mihon.presentation.core.util.pressScale
import mihon.presentation.glass.glassSurface
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.secondaryItemAlpha

/** Grows with the user's font size to keep fitting both lines of text. */
val ContinueReadingBarHeight: Dp
    @Composable
    get() = with(LocalDensity.current) { max(56.dp, 20.sp.toDp() + 16.sp.toDp() + 16.dp) }

/** The last read entry on a strip of glass, one tap away from its next page. */
@Composable
fun ContinueReadingBar(
    state: ContinueReadingViewModel.State,
    backdrop: Backdrop,
    onClick: () -> Unit,
    onClickCover: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .pressScale(interactionSource, pressedScale = 0.97f)
            .fillMaxWidth()
            .height(ContinueReadingBarHeight)
            .glassSurface(shape = Capsule(), color = GlassDefaults.color, backdrop = backdrop, lensSize = 18.dp)
            .clip(Capsule())
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClickLabel = stringResource(MR.strings.action_resume),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(start = 10.dp, end = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MangaCover.Square(
            data = state.cover,
            modifier = Modifier.height(40.dp),
            contentDescription = stringResource(MR.strings.manga_cover),
            shape = ThumbnailShape,
            onClick = onClickCover,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
        ) {
            Text(
                text = state.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = state.chapterName,
                modifier = Modifier.secondaryItemAlpha(),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = MaterialSymbols.RoundedFilled.PlayArrow,
            contentDescription = null,
        )
    }
}

// Rounder than other covers to follow the end of the capsule around it
private val ThumbnailShape = RoundedRectangle(14.dp)
