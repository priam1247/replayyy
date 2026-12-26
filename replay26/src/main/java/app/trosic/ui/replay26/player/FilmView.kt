package app.trosic.ui.replay26.player

import android.content.Context
import android.graphics.SurfaceTexture
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.view.Choreographer
import android.view.Surface
import android.view.TextureView

private const val MAX_RENDER_WIDTH = 900

/** TextureView that renders the film on its own GL thread. */
internal class FilmView(context: Context, private val state: Replay26State) :
    TextureView(context), TextureView.SurfaceTextureListener {

    private var loop: RenderLoop? = null

    init {
        surfaceTextureListener = this
    }

    override fun onSurfaceTextureAvailable(texture: SurfaceTexture, width: Int, height: Int) {
        val w = minOf(width, MAX_RENDER_WIDTH).coerceAtLeast(2)
        val h = (w * 16 / 9).coerceAtLeast(2)
        texture.setDefaultBufferSize(w, h)
        loop = RenderLoop(context.applicationContext, Surface(texture), w, h, state).also { it.start() }
    }

    override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, width: Int, height: Int) {
        onSurfaceTextureDestroyed(texture)
        onSurfaceTextureAvailable(texture, width, height)
    }

    override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
        loop?.shutdown()
        loop = null
        return true
    }

    override fun onSurfaceTextureUpdated(texture: SurfaceTexture) = Unit
}

private class RenderLoop(
    private val context: Context, private val surface: Surface, private val width: Int, private val height: Int,
    private val state: Replay26State,
) : Choreographer.FrameCallback {
    private val thread = HandlerThread("replay26-gl")
    private lateinit var handler: Handler
    private var egl: EglSession? = null
    private var painter: FilmPainter? = null
    private var lastNanos = 0L
    private var drawn = -1.0

    fun start() {
        thread.start()
        handler = Handler(thread.looper)
        handler.post {
            try {
                val assets = Replay26Assets(context)
                egl = EglSession(surface)
                painter = FilmPainter(assets, assets.createRenderer(width, height, 1024))
                Choreographer.getInstance().postFrameCallback(this)
            } catch (e: Exception) {
                Log.e("Replay26", "Cannot start the renderer", e)
            }
        }
    }

    override fun doFrame(frameTimeNanos: Long) {
        val painter = painter ?: return
        val delta = if (lastNanos == 0L) 0.0 else (frameTimeNanos - lastNanos) / 1e9
        lastNanos = frameTimeNanos
        state.advance(delta.coerceAtMost(.1))
        val t = state.position
        if (t != drawn) {
            painter.paint(t)
            egl?.swap()
            drawn = t
            state.ready = true
        }
        Choreographer.getInstance().postFrameCallback(this)
    }

    fun shutdown() {
        handler.post {
            Choreographer.getInstance().removeFrameCallback(this)
            painter = null
            egl?.release()
            egl = null
            surface.release()
        }
        thread.quitSafely()
        thread.join(2000)
        state.ready = false
    }
}
