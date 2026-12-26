package app.trosic.ui.replay26.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import app.trosic.ui.replay26.scenes.Timeline

/** Playback position of the film, in seconds. */
class Replay26State(initial: Double = 0.0) {
    var position by mutableDoubleStateOf(initial)
        internal set
    var playing by mutableStateOf(true)
    /** Finger held down: freezes the film without changing [playing]. */
    var held by mutableStateOf(false)
    /** False while the app is in the background. */
    var visible by mutableStateOf(false)
        internal set
    /** True once the first frame is on screen. */
    var ready by mutableStateOf(false)
        internal set
    internal var seeks by mutableIntStateOf(0)

    val running get() = playing && !held && visible && ready
    val sceneIndex get() = Timeline.indexAt(position)

    fun seekTo(seconds: Double) {
        position = seconds.coerceIn(0.0, Timeline.DURATION - .01)
        seeks++
    }

    fun next() {
        val i = sceneIndex + 1
        if (i < Timeline.SCENES.size) seekTo(Timeline.SCENES[i].start)
        else if (position >= Timeline.DURATION - .05) { seekTo(0.0); playing = true }
    }

    fun previous() {
        val i = sceneIndex
        val restart = position - Timeline.SCENES[i].start > 1.5 || i == 0
        seekTo(Timeline.SCENES[if (restart) i else i - 1].start)
        playing = true
    }

    internal fun advance(seconds: Double) {
        if (!running) return
        val next = position + seconds
        if (next >= Timeline.DURATION - .01) {
            position = Timeline.DURATION - .01
            playing = false
        } else {
            position = next
        }
    }
}

@Composable
fun rememberReplay26State(): Replay26State = rememberSaveable(
    saver = Saver(save = { it.position }, restore = { Replay26State(it) }),
) { Replay26State() }
