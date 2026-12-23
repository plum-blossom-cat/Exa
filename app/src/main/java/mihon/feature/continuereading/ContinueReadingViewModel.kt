package mihon.feature.continuereading

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import eu.kanade.domain.ui.UiPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import logcat.LogPriority
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.history.interactor.GetHistory
import tachiyomi.domain.history.interactor.GetNextChapters
import tachiyomi.domain.manga.model.MangaCover
import kotlin.time.Duration.Companion.seconds

/** Finds the chapter to pick up from the last read entry. */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class ContinueReadingViewModel(
    getHistory: GetHistory,
    private val getNextChapters: GetNextChapters,
    uiPreferences: UiPreferences,
) : ViewModel() {

    /** Null while there is nothing to continue. */
    val state: StateFlow<State?> = uiPreferences.continueReadingBar.changes()
        .flatMapLatest { enabled ->
            if (!enabled) return@flatMapLatest flowOf(null)
            getHistory.subscribe("")
                .map { it.firstOrNull() }
                .distinctUntilChanged()
                .mapLatest { last ->
                    if (last == null) return@mapLatest null
                    val chapter = getNextChapters.await(last.mangaId, last.chapterId, onlyUnread = false)
                        .firstOrNull()
                        ?: return@mapLatest null
                    State(
                        mangaId = last.mangaId,
                        chapterId = chapter.id,
                        title = last.title,
                        chapterName = chapter.name,
                        cover = last.coverData,
                    )
                }
        }
        .catch { logcat(LogPriority.ERROR, it) }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), null)

    @Immutable
    data class State(
        val mangaId: Long,
        val chapterId: Long,
        val title: String,
        val chapterName: String,
        val cover: MangaCover,
    )
}
