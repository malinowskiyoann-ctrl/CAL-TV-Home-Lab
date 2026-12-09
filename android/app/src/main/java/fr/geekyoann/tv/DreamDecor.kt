package fr.geekyoann.tv

// Décor de saison de l'économiseur (V0.8.2) : mêmes coins et scènes que l'accueil (Noël, Halloween),
// dans une couche Compose posée sur l'image de fond. L'horloge reste en Views (CalDream).
// Noël : guirlande et sapin en haut (neige des premières secondes), coins givrés ; horloge décalée vers le bas.
// Halloween : manoir en bas (lanternes qui s'allument), coins aux toiles d'araignée ; horloge décalée vers le haut.

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner

/** Cycle de vie minimal pour héberger Compose dans un DreamService (qui n'en fournit pas). */
internal class DreamLifecycle : LifecycleOwner, SavedStateRegistryOwner {
    private val registry = LifecycleRegistry(this)
    private val savedState = SavedStateRegistryController.create(this)
    override val lifecycle: Lifecycle get() = registry
    override val savedStateRegistry: SavedStateRegistry get() = savedState.savedStateRegistry

    private var started = false

    fun start() {
        if (started) return
        started = true
        savedState.performRestore(null)
        registry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        registry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    fun stop() {
        if (started) registry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    }
}

internal fun dreamDecorView(context: Context, season: Season): ComposeView =
    ComposeView(context).apply { setContent { SeasonDreamDecor(season) } }

@Composable
private fun SeasonDreamDecor(season: Season) {
    when (season) {
        Season.Noel -> Box(Modifier.fillMaxSize().christmasFrame()) {
            Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(top = 34.dp).height(170.dp).then(christmasBackdrop()))
        }
        Season.Halloween -> Box(Modifier.fillMaxSize().halloweenFrame()) {
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 30.dp).height(176.dp).then(halloweenBackdrop()))
        }
        Season.Cal -> Unit
    }
}

/** Décalage vertical de l'horloge (dp) pour laisser la place au décor. */
internal fun dreamClockOffsetDp(season: Season): Int = when (season) {
    Season.Noel -> 90
    Season.Halloween -> -80
    Season.Cal -> 0
}
