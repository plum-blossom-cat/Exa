package mihon.presentation.core.glass

import android.graphics.Bitmap
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.graphics.get
import androidx.core.view.WindowCompat
import com.kyant.backdrop.backdrops.LayerBackdrop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import mihon.presentation.glass.LocalGlassStyle
import kotlin.time.Duration.Companion.milliseconds
import android.graphics.Color as AndroidColor

/** Whether what lies behind the bars at either end of a screen is dark. Null until it has been looked at. */
@Stable
class BackdropTones internal constructor() {
    var isTopDark: Boolean? by mutableStateOf(null)
        internal set
    var isBottomDark: Boolean? by mutableStateOf(null)
        internal set
}

/**
 * Keeps looking at how dark [backdrop] is near its top and bottom while [active], less often the longer it stays the
 * same. A new [key] says that it has probably changed.
 */
@Composable
fun rememberBackdropTones(backdrop: LayerBackdrop?, active: Boolean, key: Any? = null): BackdropTones {
    val tones = remember { BackdropTones() }
    val thumbnail = rememberGraphicsLayer()
    val density = LocalDensity.current
    LaunchedEffect(backdrop, active, key) {
        if (backdrop == null || !active) return@LaunchedEffect
        var interval = ShortestSampleInterval
        while (true) {
            val before = tones.isTopDark to tones.isBottomDark
            thumbnail.rowLightness(backdrop.graphicsLayer, density)?.let { rows ->
                tones.isTopDark = isDark(rows.take(TOP_ROWS), tones.isTopDark)
                tones.isBottomDark = isDark(rows.takeLast(BOTTOM_ROWS), tones.isBottomDark)
            }
            val isSettled = before == tones.isTopDark to tones.isBottomDark
            interval = if (isSettled) minOf(interval * 2, LongestSampleInterval) else ShortestSampleInterval
            delay(interval)
        }
    }
    return tones
}

/**
 * Colours the glass in [content] to suit what lies behind it rather than the app's theme, so it can stay clear and
 * still be legible. Follows the theme while [isBackdropDark] is null, or when nothing shows through the glass.
 */
@Composable
fun AdaptiveGlassTheme(isBackdropDark: Boolean?, content: @Composable () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val isThemeDark = colorScheme.background.luminance() < 0.5f
    val canInvert = LocalGlassStyle.current.isTranslucent
    val inversion by animateFloatAsState(
        targetValue = if (canInvert && isBackdropDark == !isThemeDark) 1f else 0f,
        label = "glassInversion",
    )
    MaterialTheme(
        colorScheme = if (inversion == 0f) colorScheme else colorScheme.inverted(inversion),
        content = content,
    )
}

/** Colours the status bar's icons to suit what lies behind them, until this leaves the screen. */
@Composable
fun AdaptiveStatusBarIcons(isBackdropDark: Boolean?) {
    val view = LocalView.current
    val window = LocalActivity.current?.window ?: return
    val isThemeDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    DisposableEffect(window, view, isBackdropDark, isThemeDark) {
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !(isBackdropDark ?: isThemeDark)
        onDispose { controller.isAppearanceLightStatusBars = !isThemeDark }
    }
}

private fun ColorScheme.inverted(fraction: Float): ColorScheme {
    fun Color.toward(inverse: Color) = lerp(this, inverse, fraction)
    return copy(
        primary = primary.toward(inversePrimary),
        onPrimary = onPrimary.toward(inverseSurface),
        background = background.toward(inverseSurface),
        onBackground = onBackground.toward(inverseOnSurface),
        surface = surface.toward(inverseSurface),
        onSurface = onSurface.toward(inverseOnSurface),
        onSurfaceVariant = onSurfaceVariant.toward(inverseOnSurface),
        surfaceContainerLowest = surfaceContainerLowest.toward(inverseSurface),
        surfaceContainerHigh = surfaceContainerHigh.toward(inverseSurface),
        surfaceContainerHighest = surfaceContainerHighest.toward(inverseSurface),
    )
}

/** The average lightness of each row of [source] once shrunk to a thumbnail, or null when there is nothing in it. */
private suspend fun GraphicsLayer.rowLightness(source: GraphicsLayer, density: Density): List<Float>? {
    val sourceSize = source.size
    if (source.isReleased || sourceSize.width == 0 || sourceSize.height == 0) return null
    record(density, LayoutDirection.Ltr, IntSize(THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT)) {
        scale(
            scaleX = THUMBNAIL_WIDTH.toFloat() / sourceSize.width,
            scaleY = THUMBNAIL_HEIGHT.toFloat() / sourceSize.height,
            pivot = Offset.Zero,
        ) {
            drawLayer(source)
        }
    }
    val snapshot = toImageBitmap().asAndroidBitmap()
    return withContext(Dispatchers.Default) {
        // The snapshot lives in graphics memory, where its pixels can't be read
        val bitmap = snapshot.copy(Bitmap.Config.ARGB_8888, false)
        List(bitmap.height) { y ->
            (0..<bitmap.width).sumOf { x -> bitmap[x, y].lightness().toDouble() }.toFloat() / bitmap.width
        }
    }
}

private fun Int.lightness(): Float =
    (0.299f * AndroidColor.red(this) + 0.587f * AndroidColor.green(this) + 0.114f * AndroidColor.blue(this)) / 255f

/** Only a clear change flips the answer, so glass over a mixed page doesn't flicker. */
private fun isDark(rows: List<Float>, wasDark: Boolean?): Boolean {
    val lightness = rows.average()
    return when (wasDark) {
        null -> lightness < 0.5
        true -> lightness < 0.58
        false -> lightness < 0.42
    }
}

private val ShortestSampleInterval = 150.milliseconds
private val LongestSampleInterval = 1200.milliseconds
private const val THUMBNAIL_WIDTH = 24
private const val THUMBNAIL_HEIGHT = 40

// As much of the screen as the reader's bars cover
private const val TOP_ROWS = 5
private const val BOTTOM_ROWS = 7
