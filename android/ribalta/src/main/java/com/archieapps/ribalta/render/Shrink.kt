package com.archieapps.ribalta.render

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

private const val SEARCH_STEPS = 10
private const val FINAL_SLOT = "final"
private const val TOLERANCE = 1
private const val MIN_ZOOM = 0.25f

data class PageFit(val shrink: Float = 1f, val zoom: Float = 1f)

class OverflowProbe {
    var overflowed = false
        private set

    fun check(content: Int, available: Int) {
        if (content > available + TOLERANCE) overflowed = true
    }
}

val LocalOverflowProbe = staticCompositionLocalOf<OverflowProbe?> { null }

fun searchShrink(fits: (Float) -> Boolean, steps: Int = SEARCH_STEPS): Float {
    if (fits(1f)) return 1f
    if (!fits(0f)) return 0f
    var fitting = 0f
    var tooBig = 1f
    repeat(steps) {
        val middle = (fitting + tooBig) / 2f
        if (fits(middle)) fitting = middle else tooBig = middle
    }
    return fitting
}

fun searchPageFit(shrinks: Boolean, fits: (PageFit) -> Boolean): PageFit {
    val shrink = if (shrinks) searchShrink({ fits(PageFit(shrink = it)) }) else 1f
    if (fits(PageFit(shrink))) return PageFit(shrink)
    fun zoom(factor: Float) = MIN_ZOOM + (1f - MIN_ZOOM) * factor
    return PageFit(shrink, zoom(searchShrink({ fits(PageFit(shrink, zoom(it))) })))
}

@Composable
fun Zoomed(zoom: Float, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density * zoom, density.fontScale), content = content)
}

@Composable
fun ShrinkToFit(enabled: Boolean, shrinks: Boolean, modifier: Modifier = Modifier, content: @Composable (PageFit) -> Unit) {
    SubcomposeLayout(modifier) { constraints ->
        val fit = if (enabled && constraints.hasBoundedHeight && constraints.hasBoundedWidth) {
            var slot = 0
            searchPageFit(shrinks) { candidate ->
                val probe = OverflowProbe()
                subcompose(slot++) { CompositionLocalProvider(LocalAnchors provides null, LocalOverflowProbe provides probe) { content(candidate) } }.forEach { it.measure(constraints) }
                !probe.overflowed
            }
        } else {
            PageFit()
        }
        val placeables = subcompose(FINAL_SLOT) { content(fit) }.map { it.measure(constraints) }
        val width = placeables.maxOfOrNull { it.width }?.coerceIn(constraints.minWidth, constraints.maxWidth) ?: constraints.minWidth
        val height = placeables.maxOfOrNull { it.height }?.coerceIn(constraints.minHeight, constraints.maxHeight) ?: constraints.minHeight
        layout(width, height) { placeables.forEach { it.place(0, 0) } }
    }
}
