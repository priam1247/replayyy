package app.trosic.ui.replay26.share

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Matrix
import android.opengl.GLES30
import androidx.core.content.FileProvider
import app.trosic.ui.replay26.Replay26Content
import app.trosic.ui.replay26.player.EglSession
import app.trosic.ui.replay26.player.FilmPainter
import app.trosic.ui.replay26.player.Replay26Assets
import app.trosic.ui.replay26.render.Anchor
import app.trosic.ui.replay26.render.Face
import app.trosic.ui.replay26.render.INK
import app.trosic.ui.replay26.render.Overlay
import app.trosic.ui.replay26.render.PAPER
import app.trosic.ui.replay26.scenes.Scene
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.Executors

/** Its own class, so it never clashes with a FileProvider the host app already declares. */
class Replay26FileProvider : FileProvider()

/** Exports a scene's best readable moment as a 1080 x 1920 PNG and opens the share sheet. */
object Replay26Exporter {
    private const val WIDTH = 1080
    private const val HEIGHT = 1920
    private val dispatcher = Executors.newSingleThreadExecutor { Thread(it, "replay26-export") }.asCoroutineDispatcher()

    /** Below every scene's content, so it never covers anything. */
    private val footer: Overlay.() -> Unit = {
        rect(330.0, 1834.0, 750.0, 1894.0, INK, 30.0)
        text(540.0, 1853.0, Replay26Content.FOOTER, 28.0, PAPER, Face.BLACK, Anchor.M, maxWidth = 380.0)
    }

    suspend fun export(context: Context, scene: Scene): File = withContext(dispatcher) {
        val assets = Replay26Assets(context)
        val egl = EglSession(null)
        val bitmap = try {
            val renderer = assets.createRenderer(WIDTH, HEIGHT, 2048)
            FilmPainter(assets, renderer).paint(scene.bestMoment, footer)
            val pixels = ByteBuffer.allocateDirect(WIDTH * HEIGHT * 4).order(ByteOrder.nativeOrder())
            GLES30.glReadPixels(0, 0, WIDTH, HEIGHT, GLES30.GL_RGBA, GLES30.GL_UNSIGNED_BYTE, pixels)
            val upsideDown = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
            upsideDown.copyPixelsFromBuffer(pixels)
            Bitmap.createBitmap(upsideDown, 0, 0, WIDTH, HEIGHT, Matrix().apply { preScale(1f, -1f) }, false)
        } finally {
            egl.release()
        }
        val dir = File(context.cacheDir, "replay26").apply { mkdirs() }
        File(dir, "${scene.id}.png").also { file ->
            file.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        }
    }

    fun share(context: Context, file: File, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.replay26", file)
        val send = Intent(Intent.ACTION_SEND)
            .setType("image/png")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .putExtra(Intent.EXTRA_TITLE, title)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        send.clipData = ClipData.newRawUri(title, uri)
        context.startActivity(Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
