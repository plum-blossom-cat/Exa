package eu.kanade.presentation.theme

import android.content.Context
import androidx.collection.LruCache
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import com.materialkolor.ktx.themeColorOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mihon.app.di.appGraph
import tachiyomi.domain.manga.model.Manga
import tachiyomi.presentation.core.util.collectAsState

/** Colors [content] after the cover of [manga], or leaves the app's theme alone if the user prefers that. */
@Composable
fun CoverTheme(
    manga: Manga,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val uiPreferences = remember { context.appGraph.uiPreferences }
    val enabled by uiPreferences.coverTheme.collectAsState()
    val isAmoled by uiPreferences.themeDarkAmoled.collectAsState()
    val isDark = isSystemInDarkTheme()

    val key = CoverKey(manga.id, manga.thumbnailUrl, manga.coverLastModified.toString())
    val seed by produceState(seedColors[key], key, enabled) {
        value = seedColors[key]
        if (!enabled || value != null) return@produceState
        value = loadSeedColor(context, manga)?.also { seedColors.put(key, it) }
    }

    val appColorScheme = MaterialTheme.colorScheme
    val colorScheme = remember(appColorScheme, seed, enabled, isDark, isAmoled) {
        seed?.takeIf { enabled }?.let {
            dynamicColorScheme(
                seedColor = it,
                isDark = isDark,
                isAmoled = isAmoled,
                style = PaletteStyle.Vibrant,
            )
        } ?: appColorScheme
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}

private data class CoverKey(val mangaId: Long, val url: String?, val lastModified: String)

private val seedColors = LruCache<CoverKey, Color>(100)

private suspend fun loadSeedColor(context: Context, manga: Manga): Color? = withContext(Dispatchers.Default) {
    val request = ImageRequest.Builder(context)
        .data(manga)
        .size(SAMPLE_SIZE)
        // Pixels of hardware bitmaps can't be read
        .allowHardware(false)
        .build()
    context.imageLoader.execute(request).image
        ?.toBitmap()
        ?.asImageBitmap()
        ?.themeColorOrNull()
}

private const val SAMPLE_SIZE = 128
