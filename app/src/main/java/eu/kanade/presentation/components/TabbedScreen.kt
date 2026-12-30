package eu.kanade.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.icerock.moko.resources.StringResource
import kotlinx.coroutines.launch
import mihon.presentation.core.glass.GlassDefaults
import mihon.presentation.glass.LiquidBottomTab
import mihon.presentation.glass.LiquidBottomTabs
import mihon.presentation.glass.LocalGlassStyle
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.material.TabText
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun TabbedScreen(
    titleRes: StringResource,
    tabs: List<TabContent>,
    state: PagerState = rememberPagerState { tabs.size },
    searchQuery: String? = null,
    onChangeSearchQuery: (String?) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            val tab = tabs[state.currentPage]
            val searchEnabled = tab.searchEnabled

            SearchToolbar(
                titleContent = { AppBarTitle(stringResource(titleRes)) },
                searchEnabled = searchEnabled,
                searchQuery = if (searchEnabled) searchQuery else null,
                onChangeSearchQuery = onChangeSearchQuery,
                actions = { AppBarActions(tab.actions) },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { contentPadding ->
        val layoutDirection = LocalLayoutDirection.current
        val backdrop = rememberLayerBackdrop()
        val colorScheme = MaterialTheme.colorScheme
        Box(
            modifier = Modifier.padding(
                start = contentPadding.calculateStartPadding(layoutDirection),
                end = contentPadding.calculateEndPadding(layoutDirection),
            ),
        ) {
            HorizontalPager(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
                    .background(colorScheme.background),
                state = state,
                verticalAlignment = Alignment.Top,
            ) { page ->
                tabs[page].content(
                    PaddingValues(
                        top = contentPadding.calculateTopPadding() + TabRowHeight + TabRowSpacing,
                        bottom = contentPadding.calculateBottomPadding(),
                    ),
                    snackbarHostState,
                )
            }

            LiquidBottomTabs(
                selectedTabIndex = { state.targetPage },
                onTabSelected = { scope.launch { state.animateScrollToPage(it) } },
                backdrop = backdrop,
                tabsCount = tabs.size,
                containerColor = GlassDefaults.color.copy(alpha = LocalGlassStyle.current.surfaceOpacity),
                indicatorColor = colorScheme.onSurface.copy(alpha = 0.1f),
                height = TabRowHeight,
                modifier = Modifier
                    .padding(top = contentPadding.calculateTopPadding())
                    .padding(horizontal = 16.dp),
            ) { highlighted ->
                val contentColor = if (highlighted) colorScheme.primary else colorScheme.onSurface
                tabs.forEachIndexed { index, tab ->
                    LiquidBottomTab(
                        selected = state.targetPage == index,
                        onClick = { scope.launch { state.animateScrollToPage(index) } },
                    ) {
                        CompositionLocalProvider(LocalContentColor provides contentColor) {
                            ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                                TabText(text = stringResource(tab.titleRes), badgeCount = tab.badgeNumber)
                            }
                        }
                    }
                }
            }
        }
    }
}

private val TabRowHeight = 44.dp
private val TabRowSpacing = 8.dp

data class TabContent(
    val titleRes: StringResource,
    val badgeNumber: Int? = null,
    val searchEnabled: Boolean = false,
    val actions: List<AppBar.AppBarAction> = listOf(),
    val content: @Composable (contentPadding: PaddingValues, snackbarHostState: SnackbarHostState) -> Unit,
)
