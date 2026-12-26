package app.trosic.ui.replay26.scenes

import app.trosic.ui.replay26.*
import app.trosic.ui.replay26.render.*
import java.util.Locale
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import app.trosic.ui.replay26.Replay26Content as C

// 0:54-1:12  Month run, library totals and the shareable summary card.

internal const val MONTHS_START = 53.75
internal const val MONTHS_END = 60.25
internal const val MONTH_LEN = (MONTHS_END - MONTHS_START) / 12

internal fun sceneMonths(t: Double, ctx: SceneContext): Frame {
    val mi = clamp((t - MONTHS_START) / MONTH_LEN, 0.0, 11.999).toInt()
    val local = t - MONTHS_START - mi * MONTH_LEN
    val month = C.MONTHS[mi]
    val bg = rgb(month.colour)
    val ink = if (luminance(bg) > .42) INK else PAPER
    val tiles = ArrayList<Tile>()
    // Endless tunnel of square frames rushing at the viewer.
    val travel = (t - MONTHS_START) / MONTH_LEN * 3.4
    for (k in 0 until 9) {
        val z = -28 + (k * 3.4 + travel).mod(30.6)
        val halfW = 6.4
        val halfH = 10.4
        val twist = (z + 28) * .018 * (if (mi % 2 == 1) 1 else -1)
        val frame = shade(bg, if (k % 2 == 1) .28 else -.30)
        val ct = cos(twist)
        val st = sin(twist)
        val pieces = listOf(
            doubleArrayOf(0.0, halfH, 2 * halfW, .42), doubleArrayOf(0.0, -halfH, 2 * halfW, .42),
            doubleArrayOf(halfW, 0.0, .42, 2 * halfH), doubleArrayOf(-halfW, 0.0, .42, 2 * halfH))
        for ((x, y, w, h) in pieces) {
            tiles.add(Tile(v(x * ct - y * st, x * st + y * ct, z), v(w, h, .5), v(0.0, 0.0, twist),
                tint = frame, radius = .2, gloss = .35))
        }
        listOf(halfW to halfH, -halfW to halfH, halfW to -halfH, -halfW to -halfH).forEachIndexed { j, (x, y) ->
            tiles.add(Tile(v(x * ct - y * st, x * st + y * ct, z + .2), v(1.25, 1.25, .6),
                v(0.0, 0.0, twist + t * 1.5), (mi + j + k) % 12, radius = .1))
        }
    }
    val hit = exp(-local * 13)
    val k = easeBack(prog(local, 0.0, .28), 2.2)
    val named = C.SONGS.firstOrNull { it.title == month.song }
    val card = if (named != null) tex("cover_${named.cover}") else mi % 12
    val c = at(540.0, 865.0)
    tiles.add(Tile(v(c.x, c.y, 0.0), v(5.4 * k, 5.4 * k, .5),
        v(0.0, (1 - easeOut(prog(local, 0.0, .3))) * 1.1 + .1, (mi % 2 * 2 - 1) * .07), card, radius = .11, gloss = .2))
    val look = backdrop(bg, ambient = .68, vignette = .3, shadowExtent = 12.0, fogStart = 34.0, fogEnd = 58.0)
    look.punch = .05 * hit
    look.aberration = .012 * hit
    val cam = front(34.0)
    return Frame(tiles, cam, look) {
        brand(ink)
        text(540.0, 200.0, "ON REPEAT IN", 36.0, ink, Face.BLACK, Anchor.M)
        text(540.0, 265.0, month.long.uppercase(Locale.US), 190.0, ink, Face.DISPLAY, Anchor.M, scale = 1 + .22 * hit,
            maxWidth = 800.0, shadow = .3)
        rect(90.0, 1290.0, 990.0, 1440.0, INK, 75.0)
        text(540.0, 1343.0, month.song, 62.0, PAPER, Face.BLACK, Anchor.M, maxWidth = 800.0)
        for (i in 0 until 12) {
            val x = 138.0 + i * 73
            rect(x - 26, 1540.0, x + 26, 1554.0, (ink and 0x00ffffff) or ((if (i <= mi) 255 else 70) shl 24), 7.0)
            text(x, 1575.0, C.MONTHS[i].short, 19.0, ink, Face.BLACK, Anchor.M, if (i == mi) 1.0 else .5)
        }
    }
}

/** Album cubes drifting around the edges, leaving the centre clear. */
private fun MutableList<Tile>.floatingLibrary(t: Double, n: Int, start: Double, seed: Int, dim: Double = 1.0) {
    val p = easeOut(prog(t, start, 1.1))
    for (i in 0 until n) {
        val side = if (i % 2 == 1) -1 else 1
        val z = span(i, seed, -16.0, 2.0)
        var x = side * span(i, seed + 1, 4.3, 7.5) * (1 - z * .035)
        var y = (span(i, seed + 2, -14.0, 14.0) + t * span(i, seed + 3, .3, 1.1) + 14).mod(28.0) - 14
        x *= .15 + .85 * p
        y *= p
        val s = span(i, seed + 4, .55, 1.25)
        add(Tile(v(x, y, z), v(s, s, s * .24),
            v(t * span(i, seed + 5, -.7, .7), t * span(i, seed + 6, -.9, .9), span(i, seed + 7, -1.0, 1.0)),
            i % 12, Rgb(dim, dim, dim), radius = .08))
    }
}

private class Stat(val value: Int, val label: String, val colour: String, val start: Double)

private val STATS = listOf(Stat(C.TOTAL_SONGS, "DIFFERENT SONGS", "#ffd21f", 60.45),
    Stat(C.TOTAL_ALBUMS, "ALBUMS", "#19d3c5", 61.25), Stat(C.TOTAL_ARTISTS, "ARTISTS", "#ff5b7f", 62.05))

internal fun sceneTotals(t: Double, ctx: SceneContext): Frame {
    val tiles = ArrayList<Tile>()
    tiles.floatingLibrary(t, 96, 60.2, 80, .85)
    val look = backdrop(rgb("#14102e"), ambient = .66, vignette = .35, fogStart = 34.0, fogEnd = 54.0,
        shadowExtent = 14.0, shadowStrength = .4)
    val cam = front(32.0, yaw = sin((t - 60) * .5) * .08)
    return Frame(tiles, cam, look) {
        brand(PAPER)
        headline(listOf("Your library got", "seriously big."), t, 60.35, PAPER, 112.0, 195.0, 540.0, Anchor.M, out = 63.75)
        STATS.forEachIndexed { i, stat ->
            val y = 590.0 + i * 350
            val p = easeBack(prog(t, stat.start - .15, .45))
            if (p > 0) {
                val gone = easeIn(prog(t, 63.7, .25))
                val half = 390 * p * (1 - gone)
                rect(540 - half, y - 45, 540 + half, y + 270, argb("#0a081c", 222.0 / 255), 52.0, argb(stat.colour), 4.0)
                val alpha = clamp((half - 300) / 85)
                odometer(540.0, y - 2, stat.value, 170.0, t, stat.start, .95, argb(stat.colour), alpha = alpha)
                text(540.0, y + 208, stat.label, 34.0, PAPER, Face.BLACK, Anchor.M, alpha)
            }
        }
    }
}

private const val CARD_X0 = 80.0
private const val CARD_Y0 = 130.0
private const val CARD_X1 = 1000.0
private const val CARD_Y1 = 1605.0

/** The full share card. [t] staggers the entrance of each block. */
private fun Overlay.summaryCard(t: Double) {
    val red = argb("#e02d1e")
    val grey = argb("#6c675c")
    rect(CARD_X0 + 10, CARD_Y0 + 22, CARD_X1 + 10, CARD_Y1 + 22, 90 shl 24, 56.0)
    rect(CARD_X0, CARD_Y0, CARD_X1, CARD_Y1, argb("#f7f3e8"), 56.0)

    fun row(n: Double) = 64.55 + n * .14

    rise(140.0, 185.0, "My ${C.YEAR}", 150.0, t, row(0.0), INK, Face.DISPLAY)
    rise(143.0, 362.0, "in sound", 66.0, t, row(1.0), red, Face.BLACK)
    val p = easeBack(prog(t, row(1.0), .5))
    if (p > 0) {
        val s = 250 * p
        image("artist_${C.ARTISTS[0].key}", 815 - s / 2, 312 - s / 2, 815 + s / 2, 312 + s / 2, 36.0)
    }
    rect(140.0, 468.0, 940.0, 472.0, INK)
    rise(143.0, 500.0, "Minutes listened", 27.0, t, row(2.0), grey)
    odometer(140.0, 548.0, C.MINUTES, 140.0, t, row(2.0), 1.2, INK, Anchor.L)
    pill(810.0, 612.0, String.format(Locale.US, "%.1f days", C.DAYS_NONSTOP), 27.0, t, row(4.0), INK, PAPER, Face.BLACK)
    rect(140.0, 725.0, 940.0, 729.0, INK)
    val columns = listOf(
        Triple("Top artists", C.ARTISTS.map { it.name.replace("The ", "") }, C.ARTISTS.map { "artist_${it.key}" }),
        Triple("Top songs", C.SONGS.map { it.title }, C.SONGS.map { "cover_${it.cover}" }))
    columns.forEachIndexed { col, (head, names, keys) ->
        val x = 143.0 + col * 420
        rise(x, 757.0, head, 27.0, t, row(3.0), grey)
        for (i in 0 until 5) {
            val y = 808.0 + i * 70
            val a = prog(t, row(4 + i * .5), .35)
            if (a <= 0) continue
            val dx = (1 - easeOut(a)) * 60
            image(keys[i], x + dx, y, x + 54 + dx, y + 54, 12.0, easeOut(a))
            text(x + 70 + dx, y + 17, "${i + 1}", 27.0, red, Face.BLACK, alpha = easeOut(a))
            text(x + 106 + dx, y + 17, names[i], 29.0, INK, Face.BOLD, alpha = easeOut(a), maxWidth = 270.0)
        }
    }
    rect(140.0, 1177.0, 940.0, 1181.0, INK)
    val hour = C.PEAK_HOUR % 12
    val facts = listOf("Top genre" to C.GENRES[0].name, "Biggest day" to C.BIGGEST_DAY,
        "Peak hour" to "${if (hour == 0) 12 else hour} ${if (C.PEAK_HOUR < 12) "AM" else "PM"}",
        "Top album" to C.TOP_ALBUM)
    facts.forEachIndexed { i, (head, value) ->
        val x = 143.0 + (i % 2) * 420
        val y = 1210.0 + (i / 2) * 105
        rise(x, y, head, 25.0, t, row(7 + i * .5), grey)
        rise(x, y + 38, value, 43.0, t, row(7 + i * .5) + .06, INK, Face.BLACK, maxWidth = 380.0)
    }
    val rng = java.util.Random(365)
    for (i in 0 until 100) {
        var h = (10 + rng.nextInt(49) + (22 * sin(i * .31).pow(2)).toInt()).toDouble()
        val isPeak = i == 61
        if (isPeak) h = 100.0
        h *= easeOut(prog(t, row(9.0) + i * .006, .4))
        val x = 143 + i * 7.97
        rect(x, 1520 - h, x + 5, 1520.0, if (isPeak) red else grey, 2.0)
    }
    rise(143.0, 1548.0, C.LISTENER_TYPE, 30.0, t, row(11.0), INK, Face.BLACK)
    rise(937.0, 1548.0, "${C.BRAND} ${C.TITLE}", 27.0, t, row(11.0), grey, anchor = Anchor.R)
}

internal fun sceneSummary(t: Double, ctx: SceneContext): Frame {
    val tiles = ArrayList<Tile>()
    tiles.floatingLibrary(t, 110, 64.0, 140, 1.0)
    tiles.confetti(t, 65.0, v(0.0, 5.5, 1.0), listOf("#ffe14d", "#ff2e93", "#19c3ff", "#ffffff"), 160, 90, 1.1, 3.2)
    val look = backdrop(rgb("#e8372a"), ambient = .68, vignette = .3, fogStart = 36.0, fogEnd = 60.0,
        shadowExtent = 14.0, shadowStrength = .4)
    val cam = front(32.0, yaw = sin((t - 64) * .45) * .07)
    return Frame(tiles, cam, look) {
        val p = easeBack(prog(t, 64.1, .75), 1.1)
        if (p > 0) {
            val breathe = 1 + .006 * sin((t - 66) * 2.1) * smooth(prog(t, 67.0, 1.0))
            layer(mix(.86, 1.0, p) * breathe, 0.0, (1 - p) * 1500 - 35, 540.0, (CARD_Y0 + CARD_Y1) / 2) { summaryCard(t) }
        }
        val pulse = 1 + .035 * sin(t * 6.2)
        if (t > 68.0) {
            val a = easeBack(prog(t, 68.0, .5))
            rect(540 - 420 * a * pulse, 1645 - 55 * pulse, 540 + 420 * a * pulse, 1645 + 55 * pulse, INK, 60.0)
            text(540.0, 1631.0, C.CALL_TO_ACTION.uppercase(Locale.US), 37.0, PAPER, Face.BLACK, Anchor.M, clamp(a),
                maxWidth = 770.0)
        }
    }
}
