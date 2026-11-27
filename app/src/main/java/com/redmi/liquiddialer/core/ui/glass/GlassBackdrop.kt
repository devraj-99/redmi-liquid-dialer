package com.redmi.liquiddialer.core.ui.glass

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState

// One captured layer per screen (the "source"). Every glass piece samples it.
// Glass pieces must be SIBLINGS of the source, never inside it.
private val glassBackdrops = mutableMapOf<HazeState, LayerBackdrop>()

@Composable
fun rememberGlassState(): HazeState {
    val state = remember { HazeState() }
    val backdrop = rememberLayerBackdrop()
    remember(state, backdrop) { glassBackdrops[state] = backdrop }
    DisposableEffect(state, backdrop) {
        onDispose { if (glassBackdrops[state] === backdrop) glassBackdrops.remove(state) }
    }
    return state
}

internal fun glassBackdropFor(state: HazeState?): LayerBackdrop? =
    if (state == null) null else glassBackdrops[state]

fun Modifier.glassSource(state: HazeState): Modifier {
    val backdrop = glassBackdrops[state]
    return if (backdrop != null) this.layerBackdrop(backdrop) else this
}
