package app.trosic.ui.replay26.player

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Typeface
import app.trosic.ui.replay26.Replay26Content
import app.trosic.ui.replay26.Rgb
import app.trosic.ui.replay26.luminance
import app.trosic.ui.replay26.render.Fonts
import app.trosic.ui.replay26.render.GlRenderer
import app.trosic.ui.replay26.render.Overlay
import app.trosic.ui.replay26.render.TEXTURE_NAMES
import app.trosic.ui.replay26.scenes.SceneContext
import app.trosic.ui.replay26.scenes.Timeline
import app.trosic.ui.replay26.shade
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

/** Fonts and artwork from assets/replay26. Replace the PNGs there with real artwork. */
class Replay26Assets(context: Context) {
    private val assets = context.applicationContext.assets
    private val bitmaps: Map<String, Bitmap> = TEXTURE_NAMES.associateWith { name ->
        val raw = assets.open("replay26/tex/$name.png").use { BitmapFactory.decodeStream(it) }
        Bitmap.createScaledBitmap(raw, TEXTURE_SIZE, TEXTURE_SIZE, true).copy(Bitmap.Config.ARGB_8888, false)
    }

    val fonts = Fonts(
        display = Typeface.createFromAsset(assets, "replay26/fonts/Anton-Regular.ttf"),
        medium = montserrat(500), bold = montserrat(700), black = montserrat(800),
    )

    private val accents = Replay26Content.SONGS.associate { it.cover to sampleAccent(bitmaps.getValue("cover_${it.cover}")) }
    val context3d = SceneContext { cover -> accents.getValue(cover) }

    private fun montserrat(weight: Int): Typeface =
        Typeface.Builder(assets, "replay26/fonts/Montserrat.ttf").setFontVariationSettings("'wght' $weight").build()

    fun art(name: String): Bitmap = bitmaps.getValue(name)

    /** A saturated, dark-enough bar colour sampled from the cover art. */
    private fun sampleAccent(cover: Bitmap): Rgb {
        val small = Bitmap.createScaledBitmap(cover, 24, 24, true)
        val pixels = IntArray(24 * 24).also { small.getPixels(it, 0, 24, 0, 0, 24, 24) }
        fun channels(c: Int) = intArrayOf(c shr 16 and 255, c shr 8 and 255, c and 255)
        val best = channels(pixels.maxBy { c ->
            val v = channels(c)
            (v.max() - v.min()) * (1 - abs(v.sum() / 765.0 - .45))
        })
        var colour = Rgb(best[0] / 255.0, best[1] / 255.0, best[2] / 255.0)
        while (luminance(colour) > .33) colour = shade(colour, -.12)
        return colour
    }

    /** GL upload format: RGBA bytes, rows bottom-up. */
    private fun texturePixels(): List<ByteBuffer> {
        val flip = Matrix().apply { preScale(1f, -1f) }
        return TEXTURE_NAMES.map { name ->
            val flipped = Bitmap.createBitmap(art(name), 0, 0, TEXTURE_SIZE, TEXTURE_SIZE, flip, false)
            ByteBuffer.allocateDirect(TEXTURE_SIZE * TEXTURE_SIZE * 4).order(ByteOrder.nativeOrder())
                .also { flipped.copyPixelsToBuffer(it); it.position(0) }
        }
    }

    fun createRenderer(width: Int, height: Int, shadowSize: Int) =
        GlRenderer(width, height, shadowSize, TEXTURE_SIZE, texturePixels())

    private companion object {
        const val TEXTURE_SIZE = 512
    }
}

/** Draws the 2D layer and the 3D scene of one instant. Use on the GL thread only. */
class FilmPainter(private val assets: Replay26Assets, private val renderer: GlRenderer) {
    private val layer = Bitmap.createBitmap(renderer.width, renderer.height, Bitmap.Config.ARGB_8888)
    private val canvas = Canvas(layer)
    private val pixels = ByteBuffer.allocateDirect(renderer.width * renderer.height * 4).order(ByteOrder.nativeOrder())
    private val overlay = Overlay(canvas, assets.fonts, assets::art)

    fun paint(t: Double, extra: (Overlay.() -> Unit)? = null) {
        val frame = Timeline.frame(t, assets.context3d)
        layer.eraseColor(0)
        canvas.save()
        canvas.scale(renderer.width / 1080f, renderer.height / 1920f)
        frame.overlay(overlay)
        extra?.invoke(overlay)
        canvas.restore()
        pixels.position(0)
        layer.copyPixelsToBuffer(pixels)
        renderer.render(frame.tiles, frame.camera, frame.look, pixels)
    }
}
