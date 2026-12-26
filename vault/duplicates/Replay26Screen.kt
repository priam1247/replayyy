package app.trosic.ui.replay26

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleStartEffect
import app.trosic.ui.replay26.audio.SoundtrackEffect
import app.trosic.ui.replay26.player.FilmView
import app.trosic.ui.replay26.player.Replay26State
import app.trosic.ui.replay26.player.rememberReplay26State
import app.trosic.ui.replay26.scenes.Timeline
import app.trosic.ui.replay26.share.Replay26Exporter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val SIDE = 22.dp
private val TOP = 102.dp          // 96.dp Trosic chrome + 6.dp
private val BOTTOM = 72.dp        // progress and share button live here

/**
 * Trosic Replay 26. Draws inside the Trosic content box on a 1080 x 1920 design canvas scaled
 * uniformly. Tap the right side for the next scene, the left side to go back, hold to pause.
 * After sharing, the film stays paused until you tap its middle.
 */
@Composable
fun Replay26Screen(
    modifier: Modifier = Modifier,
    state: Replay26State = rememberReplay26State(),
    soundEnabled: Boolean = true,
) {
    LifecycleStartEffect(state) {
        state.visible = true
        onStopOrDispose {
            state.visible = false
            state.held = false
        }
    }
    if (soundEnabled) SoundtrackEffect(state)

    Box(modifier.fillMaxSize().background(Color(0xFF0E0D14))) {
        BoxWithConstraints(
            Modifier.fillMaxSize().padding(start = SIDE, end = SIDE, top = TOP, bottom = BOTTOM),
            contentAlignment = Alignment.Center,
        ) {
            val scale = minOf(maxWidth / 1080.dp, maxHeight / 1920.dp)
            Box(
                Modifier
                    .size(1080.dp * scale, 1920.dp * scale)
                    .clip(RoundedCornerShape(16.dp))
                    .pointerInput(state) {
                        detectTapGestures(
                            onPress = {
                                state.held = true
                                tryAwaitRelease()
                                state.held = false
                            },
                            onLongPress = {},
                            onTap = {
                                val x = it.x / size.width
                                if (!state.playing && x in .33f..<.67f && state.position < Timeline.DURATION - .05) {
                                    state.playing = true
                                } else if (x < .33f) {
                                    state.previous()
                                } else {
                                    state.next()
                                }
                            },
                        )
                    }
                    .semantics { contentDescription = "Trosic Replay 26, ${Timeline.SCENES[state.sceneIndex].title}" },
            ) {
                AndroidView(factory = { FilmView(it, state) }, modifier = Modifier.fillMaxSize())
            }
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(BOTTOM).padding(horizontal = SIDE),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SceneProgress(state)
            ShareButton(state)
        }
    }
}

/** One segment per scene. */
@Composable
private fun SceneProgress(state: Replay26State) {
    Canvas(Modifier.fillMaxWidth().height(3.dp)) {
        val scenes = Timeline.SCENES
        val gap = 4.dp.toPx()
        val width = (size.width - gap * (scenes.size - 1)) / scenes.size
        val radius = CornerRadius(size.height / 2)
        val t = state.position
        scenes.forEachIndexed { i, scene ->
            val end = scenes.getOrNull(i + 1)?.start ?: Timeline.DURATION
            val done = ((t - scene.start) / (end - .01 - scene.start)).coerceIn(0.0, 1.0).toFloat()
            val at = Offset(i * (width + gap), 0f)
            drawRoundRect(Color.White.copy(alpha = .25f), at, Size(width, size.height), radius)
            drawRoundRect(Color.White, at, Size(width * done, size.height), radius)
        }
    }
}

@Composable
private fun ShareButton(state: Replay26State) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    Box(
        Modifier
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFFFFFDF7))
            .clickable(enabled = !busy, role = Role.Button) {
                val scene = Timeline.SCENES[state.sceneIndex]
                busy = true
                failed = false
                state.playing = false
                scope.launch {
                    try {
                        val file = Replay26Exporter.export(context.applicationContext, scene)
                        Replay26Exporter.share(context, file, "Trosic Replay 26")
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        android.util.Log.e("Replay26", "Share failed", e)
                        failed = true
                    } finally {
                        busy = false
                    }
                }
            }
            .padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            if (busy) "Preparing…" else if (failed) "Couldn't share. Retry" else "Share this scene",
            style = TextStyle(color = Color(0xFF0E0D14), fontSize = 14.sp, fontWeight = FontWeight.Bold),
        )
    }
}
