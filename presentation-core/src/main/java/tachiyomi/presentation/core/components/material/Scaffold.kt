package tachiyomi.presentation.core.components.material

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import mihon.presentation.glass.LocalGlassBackdrop

private val NoFloatingBottomBar: () -> Dp = { 0.dp }

/**
 * Height of a bar floating over the bottom of the content, which the content, FAB and snackbars
 * must clear. Read lazily so the bar can animate without recomposing every screen.
 */
val LocalFloatingBottomBarHeight = compositionLocalOf { NoFloatingBottomBar }

@Composable
fun Scaffold(
    modifier: Modifier = Modifier,
    topBarScrollBehavior: TopAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(
        rememberTopAppBarState(),
    ),
    topBar: @Composable (TopAppBarScrollBehavior) -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    containerColor: Color = MaterialTheme.colorScheme.background,
    contentColor: Color = contentColorFor(containerColor),
    contentWindowInsets: WindowInsets = ScaffoldDefaults.contentWindowInsets,
    content: @Composable (PaddingValues) -> Unit,
) {
    var fabHeight by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val floatingBottomBarHeight = LocalFloatingBottomBarHeight.current
    val liftAboveFloatingBar = Modifier.offset { IntOffset(0, -floatingBottomBarHeight().roundToPx()) }
    val recordContent = remember<ContentDrawScope.() -> Unit>(containerColor) {
        {
            drawRect(containerColor)
            drawContent()
        }
    }
    val backdrop = rememberLayerBackdrop(onDraw = recordContent)

    androidx.compose.material3.Scaffold(
        modifier = modifier.nestedScroll(topBarScrollBehavior.nestedScrollConnection),
        topBar = {
            CompositionLocalProvider(LocalGlassBackdrop provides backdrop) {
                topBar(topBarScrollBehavior)
            }
        },
        bottomBar = {
            CompositionLocalProvider(LocalGlassBackdrop provides backdrop) {
                bottomBar()
            }
        },
        snackbarHost = {
            Box(liftAboveFloatingBar) {
                snackbarHost()
            }
        },
        floatingActionButton = {
            Box(
                Modifier
                    .then(liftAboveFloatingBar)
                    .onSizeChanged { fabHeight = it.height },
            ) {
                CompositionLocalProvider(LocalGlassBackdrop provides backdrop) {
                    floatingActionButton()
                }
            }
        },
        floatingActionButtonPosition = floatingActionButtonPosition,
        containerColor = containerColor,
        contentColor = contentColor,
        contentWindowInsets = contentWindowInsets,
    ) { contentPadding ->
        val paddingValues = remember(contentPadding, floatingBottomBarHeight) {
            FabAwarePaddingValues(contentPadding) {
                val fab = if (fabHeight == 0) 0.dp else with(density) { fabHeight.toDp() } + FabSpacing
                fab + floatingBottomBarHeight()
            }
        }
        Box(Modifier.layerBackdrop(backdrop)) {
            CompositionLocalProvider(LocalFloatingBottomBarHeight provides NoFloatingBottomBar) {
                content(paddingValues)
            }
        }
    }
}

private class FabAwarePaddingValues(
    private val base: PaddingValues,
    private val extraBottom: () -> Dp,
) : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp =
        base.calculateLeftPadding(layoutDirection)

    override fun calculateTopPadding(): Dp = base.calculateTopPadding()

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp =
        base.calculateRightPadding(layoutDirection)

    override fun calculateBottomPadding(): Dp = base.calculateBottomPadding() + extraBottom()
}
private val FabSpacing = 16.dp
