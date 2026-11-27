package eu.kanade.presentation.util

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset

private val slideSpec = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
    visibilityThreshold = IntOffset.VisibilityThreshold,
)

/**
 * iOS-style push: the new screen slides in from the trailing edge over the old one, which drifts a
 * third of the way out behind it.
 */
fun pushTransition(isRtl: Boolean): ContentTransform {
    val direction = if (isRtl) -1 else 1
    return slideInHorizontally(slideSpec) { it * direction } togetherWith
        slideOutHorizontally(slideSpec) { -it * direction / 3 }
}

/** Reverse of [pushTransition]: the top screen slides off to the trailing edge, uncovering the one below. */
fun popTransition(isRtl: Boolean): ContentTransform {
    val direction = if (isRtl) -1 else 1
    return slideInHorizontally(slideSpec) { -it * direction / 3 } togetherWith
        slideOutHorizontally(slideSpec) { it * direction }
}
