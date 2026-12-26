package app.trosic.ui.replay26.scenes

import app.trosic.ui.replay26.Rgb
import app.trosic.ui.replay26.clamp
import app.trosic.ui.replay26.mix
import app.trosic.ui.replay26.render.Camera
import app.trosic.ui.replay26.render.Look
import app.trosic.ui.replay26.render.Mesh
import app.trosic.ui.replay26.render.Overlay
import app.trosic.ui.replay26.render.Tile
import app.trosic.ui.replay26.render.V3
import app.trosic.ui.replay26.render.v
import app.trosic.ui.replay26.rgb
import app.trosic.ui.replay26.shade
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

internal const val TAU = 2 * PI

/** Everything needed to draw one instant: 3D tiles, camera, look and the 2D overlay. */
class Frame(val tiles: List<Tile>, val camera: Camera, val look: Look, val overlay: Overlay.() -> Unit)

/** Per-song chart bar colours, sampled from the cover art when assets load. */
class SceneContext(val accent: (String) -> Rgb)

/** Layout pixel -> world position: 100 px of the 1080 x 1920 frame is one world unit. */
internal fun at(px: Double, py: Double, z: Double = 0.0) = v((px - 540) / 100, (960 - py) / 100, z)

internal fun front(fov: Double = 30.0, yaw: Double = 0.0, pitch: Double = 0.0, zoom: Double = 1.0): Camera {
    val d = 9.6 / tan(Math.toRadians(fov) / 2) / zoom
    return Camera(eye = v(d * sin(yaw) * cos(pitch), d * sin(pitch), d * cos(yaw) * cos(pitch)), fov = fov)
}

internal fun orbit(target: V3, distance: Double, yaw: Double, pitch: Double, fov: Double = 30.0, shiftY: Double = 0.0) =
    Camera(
        eye = v(target.x + distance * sin(yaw) * cos(pitch), target.y + distance * sin(pitch),
            target.z + distance * cos(yaw) * cos(pitch)),
        target = target, fov = fov, shiftY = shiftY,
    )

/** A gentle vertical gradient built from one colour. */
internal fun backdrop(
    colour: Rgb, ambient: Double = .62, vignette: Double = .22, shadowExtent: Double = 16.0,
    shadowStrength: Double = .75, fogStart: Double = 1000.0, fogEnd: Double = 1001.0,
    light: V3 = v(-.45, -.8, -.55),
) = Look(top = shade(colour, .08), bottom = shade(colour, -.14), light = light, ambient = ambient,
    shadowExtent = shadowExtent, shadowStrength = shadowStrength, fogStart = fogStart, fogEnd = fogEnd,
    vignette = vignette)

/** Stable 0..1 noise. Independent of time and of draw order. */
internal fun rnd(index: Int, salt: Int = 0): Double {
    val x = sin(index * 12.9898 + salt * 78.233 + .5) * 43758.5453
    return x - floor(x)
}

internal fun span(index: Int, salt: Int, low: Double, high: Double) = mix(low, high, rnd(index, salt))

/** A ballistic burst of small glossy chips. */
internal fun MutableList<Tile>.confetti(
    t: Double, start: Double, origin: V3, colours: List<String>, n: Int = 120, seed: Int = 3,
    power: Double = 1.0, life: Double = 2.6,
) {
    val age = t - start
    if (age <= 0 || age > life) return
    val drag = (1 - exp(-2.2 * age)) / 2.2
    val fade = clamp((life - age) / .5)
    val palette = colours.map { rgb(it) }
    for (i in 0 until n) {
        val a = span(i, seed, 0.0, TAU)
        val lift = span(i, seed + 1, -.2, 1.0)
        val speed = span(i, seed + 2, 7.0, 19.0) * power
        val x = origin.x + cos(a) * speed * drag
        val y = origin.y + (sin(a) * .6 + lift) * speed * drag - 2.4 * age * age
        val z = origin.z + span(i, seed + 3, -.4, .9) * speed * drag
        val s = span(i, seed + 4, .13, .27) * fade
        add(Tile(v(x, y, z), v(s, s * 1.7, .045),
            v(age * span(i, seed + 5, -9.0, 9.0), age * span(i, seed + 6, -9.0, 9.0), a),
            tint = palette[i % palette.size], radius = .02, gloss = .6))
    }
}

/** Slowly rising bokeh / stars behind the action. */
internal fun MutableList<Tile>.motes(
    t: Double, colour: Rgb, n: Int = 40, seed: Int = 9, glow: Double = 1.0,
    sizeLow: Double = .03, sizeHigh: Double = .09, depthLow: Double = -8.0, depthHigh: Double = -2.0,
    areaX: Double = 8.0, areaY: Double = 12.0,
) {
    for (i in 0 until n) {
        val x = span(i, seed, -areaX, areaX) + sin(t * .4 + i) * .25
        val y = (span(i, seed + 1, -areaY, areaY) + t * span(i, seed + 2, .15, .6) + areaY).mod(2 * areaY) - areaY
        val s = span(i, seed + 3, sizeLow, sizeHigh) * (.75 + .25 * sin(t * 3 + i * 1.7))
        add(Tile(v(x, y, span(i, seed + 4, depthLow, depthHigh)), v(s, s, s), tint = colour,
            mesh = Mesh.SPHERE, glow = glow))
    }
}
