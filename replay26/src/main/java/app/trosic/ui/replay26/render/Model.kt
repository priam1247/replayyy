package app.trosic.ui.replay26.render

import app.trosic.ui.replay26.Rgb
import kotlin.math.sqrt
import kotlin.math.tan

/** Right handed: X right, Y up, Z toward the camera. */
data class V3(val x: Double, val y: Double, val z: Double)

fun v(x: Double, y: Double, z: Double) = V3(x, y, z)

val WHITE = Rgb(1.0, 1.0, 1.0)

/** Texture layers, in upload order. */
val TEXTURE_NAMES: List<String> =
    (0 until 12).map { "album_%02d".format(java.util.Locale.US, it) } +
        listOf("juno", "aya", "ferries", "kofi", "mara").map { "artist_$it" } +
        listOf("glass", "wave", "monsoon", "ember", "velvet").map { "cover_$it" }

fun tex(name: String): Int = TEXTURE_NAMES.indexOf(name)

enum class Mesh { BOX, SPHERE, VINYL, FLOOR }

/** One instance of the small mesh library. */
class Tile(
    val p: V3,                                   // centre
    val s: V3 = V3(1.0, 1.0, .2),                // full size
    val r: V3 = V3(0.0, 0.0, 0.0),               // Euler radians, applied X then Y then Z
    val tex: Int = -1,                           // texture layer, -1 = solid colour
    val tint: Rgb = WHITE,                       // multiplies the texture, or IS the colour
    val radius: Double = .06,                    // corner rounding in world units
    val glow: Double = 0.0,                      // 0 = lit, 1 = fully emissive
    val gloss: Double = .25,
    val mesh: Mesh = Mesh.BOX,
    val uvOffsetX: Double = 0.0,
    val uvOffsetY: Double = 0.0,
    val uvScale: Double = 1.0,
)

class Camera(
    val eye: V3 = V3(0.0, 0.0, 25.0),
    val target: V3 = V3(0.0, 0.0, 0.0),
    val fov: Double = 42.0,
    val shiftX: Double = 0.0,                    // lens shift in NDC; -y moves the scene down
    val shiftY: Double = 0.0,
) {
    /** projection * view, column major (as OpenGL expects). */
    fun matrix(aspect: Double = 9.0 / 16.0, near: Double = .5, far: Double = 250.0): FloatArray {
        val f = 1 / tan(Math.toRadians(fov) / 2)
        val proj = DoubleArray(16)               // row major
        proj[0] = f / aspect
        proj[5] = f
        proj[2] = -shiftX
        proj[6] = -shiftY
        proj[10] = (far + near) / (near - far)
        proj[11] = 2 * far * near / (near - far)
        proj[14] = -1.0
        return columnMajor(multiply(proj, lookAt(eye, target)))
    }

    /** World point -> pixel position on the 1080 x 1920 layout grid. */
    fun project(point: V3, width: Double = 1080.0, height: Double = 1920.0): Pair<Double, Double> {
        val m = matrix(width / height)
        fun row(i: Int) = m[i] * point.x + m[4 + i] * point.y + m[8 + i] * point.z + m[12 + i]
        val w = row(3)
        return (row(0) / w + 1) / 2 * width to (1 - row(1) / w) / 2 * height
    }
}

class Look(
    val top: Rgb = Rgb(0.0, 0.0, 0.0),           // background gradient
    val bottom: Rgb = Rgb(0.0, 0.0, 0.0),
    val light: V3 = V3(-.45, -.8, -.55),
    val ambient: Double = .62,
    val shadowExtent: Double = 16.0,
    val shadowStrength: Double = .75,
    val fogStart: Double = 1000.0,
    val fogEnd: Double = 1001.0,
    val vignette: Double = .22,
    var punch: Double = 0.0,                     // beat zoom in post
    var aberration: Double = 0.0,                // RGB split in post
)

private fun sub(a: V3, b: V3) = V3(a.x - b.x, a.y - b.y, a.z - b.z)
private fun dot(a: V3, b: V3) = a.x * b.x + a.y * b.y + a.z * b.z
private fun cross(a: V3, b: V3) = V3(a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x)
fun normalize(a: V3): V3 {
    val n = sqrt(dot(a, a))
    return V3(a.x / n, a.y / n, a.z / n)
}

internal fun lookAt(eye: V3, target: V3): DoubleArray {
    val z = normalize(sub(eye, target))
    val x = normalize(cross(V3(0.0, 1.0, 0.0), z))
    val y = cross(z, x)
    return doubleArrayOf(
        x.x, x.y, x.z, -dot(x, eye),
        y.x, y.y, y.z, -dot(y, eye),
        z.x, z.y, z.z, -dot(z, eye),
        0.0, 0.0, 0.0, 1.0,
    )
}

internal fun multiply(a: DoubleArray, b: DoubleArray) = DoubleArray(16) { i ->
    val r = i / 4
    val c = i % 4
    a[r * 4] * b[c] + a[r * 4 + 1] * b[4 + c] + a[r * 4 + 2] * b[8 + c] + a[r * 4 + 3] * b[12 + c]
}

internal fun columnMajor(m: DoubleArray) = FloatArray(16) { m[it % 4 * 4 + it / 4].toFloat() }
