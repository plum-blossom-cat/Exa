package eu.kanade.presentation.library.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.category.visualName
import mihon.presentation.core.glass.GlassChip
import tachiyomi.domain.category.model.Category
import tachiyomi.presentation.core.components.material.TabText

/** Category switcher made of glass chips, floating over the covers it scrolls. */
@Composable
internal fun LibraryTabs(
    categories: List<Category>,
    pagerState: PagerState,
    getItemCountForCategory: (Category) -> Int?,
    onTabItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentPageIndex = pagerState.targetPage.coerceAtMost(categories.lastIndex)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = currentPageIndex.coerceAtLeast(0))
    LaunchedEffect(currentPageIndex) {
        // Keeps the previous chip in view, as a hint that there is more on that side
        listState.animateScrollToItem((currentPageIndex - 1).coerceAtLeast(0))
    }
    LazyRow(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(items = categories, key = { _, category -> category.id }) { index, category ->
            GlassChip(
                selected = currentPageIndex == index,
                onClick = { onTabItemClick(index) },
                role = Role.Tab,
            ) {
                TabText(
                    text = category.visualName,
                    badgeCount = getItemCountForCategory(category),
                )
            }
        }
    }
}
