package app.trosic.ui.replay26.scenes

import app.trosic.ui.replay26.*
import app.trosic.ui.replay26.render.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import app.trosic.ui.replay26.Replay26Content as C

// 0:00-0:12  "You pressed play" and the minutes record.

private val GLYPHS = mapOf(
    '0' to listOf("01110", "11011", "11011", "11011", "11011", "11011", "01110"),
    '1' to listOf("00110", "01110", "00110", "00110", "00110", "00110", "01111"),
    '2' to listOf("01110", "11011", "00011", "00110", "01100", "11000", "11111"),
    '3' to listOf("11110", "00011", "00011", "01110", "00011", "00011", "11110"),
    '4' to listOf("00111", "01111", "11011", "11011", "11111", "00011", "00011"),
    '5' to listOf("11111", "11000", "11110", "00011", "00011", "11011", "01110"),
    '6' to listOf("01110", "11000", "11000", "11110", "11011", "11011", "01110"),
    '7' to listOf("11111", "00011", "00110", "00110", "01100", "01100", "01100"),
    '8' to listOf("01110", "11011", "11011", "01110", "11011", "11011", "01110"),
    '9' to listOf("01110", "11011", "11011", "01111", "00011", "00011", "01110"),
)

private class Cell(val x: Double, val y: Double, val glyph: Int)

/** Tile positions spelling the year as two rows of two big digits, between headline and day pill. */
private val yearCells: List<Cell> by lazy {
    val cells = ArrayList<Cell>()
    val step = .345                              // each glyph cell is 2 x 2 tiles
    C.YEAR.toString().take(4).forEachIndexed { g, digit ->
        val cx = if (g % 2 == 0) -2.15 else 2.15
        val cy = if (g < 2) 2.18 else -3.18
        GLYPHS.getValue(digit).forEachIndexed { row, line ->
            line.forEachIndexed { col, bit ->
                if (bit == '1') for (dy in 0..1) for (dx in 0..1) {
                    cells.add(Cell(cx + (col * 2 + dx - 4.5) * step, cy + (6.5 - row * 2 - dy) * step, g))
                }
            }
        }
    }
    cells.sortedBy { it.x * .55 - it.y }         // diagonal build order
}

internal fun sceneDay(t: Double, ctx: SceneContext): Frame {
    val cells = yearCells
    val tiles = ArrayList<Tile>()
    val n = cells.size
    val burst = easeIn(prog(t, 5.3, .7))
    cells.forEachIndexed { i, cell ->
        val order = i.toDouble() / n
        val p = prog(t, -1.05 + order * 3.8, .75)
        if (p > 0) {
            val k = easeOut(p)
            val swirl = (1 - k) * 4.5
            var sx = cell.x * k + cos(order * 14 + swirl) * 7 * (1 - k)
            var sy = cell.y * k + sin(order * 14 + swirl) * 9 * (1 - k)
            var sz = (1 - k) * span(i, 1, 5.0, 16.0)
            val ripple = sin(t * 3.6 - (cell.x + cell.y) * .55) * .16 * smooth(prog(t, 3.4, .6))
            sz += ripple + burst * span(i, 2, 4.0, 30.0)
            sx += burst * cell.x * span(i, 3, .6, 2.2)
            sy += burst * cell.y * span(i, 4, .4, 1.6)
            val rx = (1 - k) * span(i, 5, -4.0, 4.0) + burst * span(i, 6, -5.0, 5.0)
            val ry = (1 - k) * span(i, 7, -4.0, 4.0) + burst * span(i, 8, -5.0, 5.0)
            val size = .32 * easeBack(minOf(1.0, p * 1.6))
            tiles.add(Tile(v(sx, sy, sz), v(size, size, .25), v(rx, ry, 0.0), (cell.glyph * 3 + i / 3 % 3) % 12, radius = .04))
        }
    }
    tiles.motes(t, rgb("#f0a202"), 26, 2, 0.0, .08, .24, -7.0, -3.0)

    val warm = smooth(prog(t, 4.7, .9))
    val look = backdrop(blend(rgb("#f4efe1"), rgb("#ffc61a"), warm), ambient = .72, vignette = .14, shadowExtent = 13.0)
    val cam = front(30.0, yaw = mix(-.30, .10, easeInOut(prog(t, 0.0, 5.4))), pitch = .04,
        zoom = mix(1.06, .98, easeOut(prog(t, 0.0, 4.0))))

    return Frame(tiles, cam, look) {
        brand(INK)
        headline(listOf("Every single day", "you pressed play."), t, -1.2, INK, 112.0, 195.0,
            accent = Accent("play", argb("#ff3d2e"), PAPER), out = 5.55)
        val day = 1 + (364 * clamp(t / 3.4)).toInt()
        val drop = easeIn(prog(t, 5.55, .4)) * 420   // leaves before the record arrives
        rect(300.0, 1560 + drop, 780.0, 1690 + drop, INK, 65.0)
        text(540.0, 1596 + drop, "DAY $day", 66.0, PAPER, Face.DISPLAY, Anchor.M)
    }
}

internal fun sceneMinutes(t: Double, ctx: SceneContext): Frame {
    val tiles = ArrayList<Tile>()
    val drop = easeBack(prog(t, 6.0, .9), 1.2)
    val leave = easeIn(prog(t, 11.85, .5))
    val reveal = easeInOut(prog(t, 6.1, 2.6))
    val spin = -t * 2.3
    // The record lies flat (facing +Y) and fills the frame before pulling back.
    tiles.add(Tile(v(0.0, .25 + (1 - drop) * 9 + leave * 9, 0.0), v(8.2, 8.2, .22), v(-PI / 2, spin, 0.0),
        tex("album_00"), Rgb(.055, .05, .07), mesh = Mesh.VINYL, gloss = .55))
    tiles.add(Tile(v(0.0, .40 + (1 - drop) * 9 + leave * 9, 0.0), v(.16, .34, .16), tint = Rgb(.86, .86, .9),
        radius = .08, gloss = 1.0))
    // Halo of equaliser bars.
    val n = 72
    for (i in 0 until n) {
        val a = i.toDouble() / n * TAU
        val arrive = easeBack(prog(t, 6.45 + i * .011, .5))
        if (arrive <= 0) continue
        val wave = (.55 + .45 * sin(i * .7 + t * 9.0)) * (.55 + .45 * sin(i * .23 - t * 4.1))
        val beat = exp(-((t * 1.846).mod(1.0)) * 4)
        val h = (.25 + 2.0 * wave * wave * (.55 + .45 * beat)) * arrive * (1 - leave)
        val r = 4.75 + leave * 6
        val colour = blend(rgb("#ff2e63"), rgb("#2439ed"), .5 + .5 * sin(a + t * .6))
        tiles.add(Tile(v(sin(a) * r, h / 2, cos(a) * r), v(.25, maxOf(.05, h), .25), v(0.0, a, 0.0),
            tint = colour, radius = .10, gloss = .55))
    }
    tiles.add(Tile(v(0.0, -.05, 0.0), v(60.0, 1.0, 60.0), mesh = Mesh.FLOOR))

    val look = backdrop(rgb("#ffc61a"), ambient = .62, vignette = .18, shadowExtent = 10.0, shadowStrength = .85)
    // Lens shift keeps the close-up record and its bars below the headline.
    val cam = orbit(v(0.0, 0.0, mix(2.6, 0.0, reveal)), mix(24.0, 39.0, reveal),
        mix(-.9, .12, reveal) + (t - 8) * .025, mix(.62, .92, reveal), 32.0, shiftY = mix(-.34, -.03, reveal))

    return Frame(tiles, cam, look) {
        brand(INK)
        if (t < 10.2) {
            headline(listOf("One minute", "led to another."), t, 6.25, INK, 118.0, 195.0, out = 10.02)
        } else {
            headline(listOf("That's ${days()} days", "without a pause."), t, 10.2, INK, 118.0, 195.0,
                accent = Accent("days", INK, PAPER), out = 12.05)
        }
        if (t >= 8.2) {
            val rise = easeBack(prog(t, 8.2, .5))
            val y = mix(2000.0, 1420.0, rise) + easeIn(prog(t, 11.85, .35)) * 620
            rect(100.0, y - 45, 980.0, y + 285, INK, 56.0)
            odometer(540.0, y + 2, C.MINUTES, 172.0, t, 8.3, 1.7, PAPER)
            text(540.0, y + 205, "MINUTES OF MUSIC", 34.0, argb("#ffc61a"), Face.BLACK, Anchor.M)
        }
    }
}

private fun days(): String {
    val whole = floor(C.DAYS_NONSTOP)
    val frac = C.DAYS_NONSTOP - whole
    if (frac >= .25 && frac < .75) return if (whole > 0) "${whole.toInt()}½" else "½"
    return C.DAYS_NONSTOP.roundToInt().toString()
}
