package app.trosic.ui.replay26.scenes

import app.trosic.ui.replay26.*
import app.trosic.ui.replay26.render.*
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import app.trosic.ui.replay26.Replay26Content as C

// 0:32-0:54  Artist countdown, top song reveal and the top five chart.

/** Countdown #5 -> #1. */
private val ARTIST_TIMES = doubleArrayOf(32.0, 33.9, 35.25, 36.6, 38.0)

/** Portrait made of tiles that flip over to reveal the next artist. */
private fun MutableList<Tile>.splitFlap(t: Double, order: List<C.Artist>, grid: Int = 8, size: Double = 8.6) {
    val cell = size / grid
    val c = at(540.0, 910.0)
    val scatter = easeIn(prog(t, 41.3, .45))
    for (row in 0 until grid) for (col in 0 until grid) {
        val i = row * grid + col
        val delay = (col + (grid - 1 - row)).toDouble() / (2 * grid - 2) * .28
        var index = 0
        var angle = 0.0
        var lift = 0.0
        for (k in 1 until order.size) {
            val p = easeInOut(prog(t, ARTIST_TIMES[k] - .22 + delay, .36))
            if (p > 0) {
                if (p > .5) { index = k; angle = p * PI - PI } else { index = k - 1; angle = p * PI }
                lift = sin(p * PI) * 1.3
                if (p >= 1) { angle = 0.0; lift = 0.0 }
            }
        }
        val intro = prog(t, ARTIST_TIMES[0] - .15 + delay, .6)
        if (intro <= 0) continue
        val kIn = easeBack(intro)
        var x = c.x + (col - (grid - 1) / 2.0) * cell
        var y = c.y + (row - (grid - 1) / 2.0) * cell
        var z = lift + (1 - easeOut(intro)) * 9
        if (scatter > 0) {
            x += (x - c.x) * scatter * 1.6 + span(i, 41, -2.0, 2.0) * scatter
            y += (y - c.y) * scatter * 1.6 + span(i, 42, -2.0, 2.0) * scatter
            z += scatter * span(i, 43, 3.0, 14.0)
            angle += scatter * span(i, 44, -5.0, 5.0)
        }
        val gap = if (angle == 0.0) .985 else .93
        // The last chips leave the frame completely before the next scene.
        val shrink = 1 - easeIn(prog(t, 41.55, .2))
        val side = cell * gap * kIn * shrink
        add(Tile(v(x, y, z), v(side, side, .2), v(scatter * span(i, 45, -5.0, 5.0), angle, 0.0),
            tex("artist_${order[index].key}"), radius = .025, gloss = .15,
            uvOffsetX = col.toDouble() / grid, uvOffsetY = row.toDouble() / grid, uvScale = 1.0 / grid))
    }
}

internal fun sceneArtists(t: Double, ctx: SceneContext): Frame {
    val order = C.ARTISTS.reversed()             // #5 first
    val idx = ARTIST_TIMES.indices.filter { it == 0 || t >= ARTIST_TIMES[it] - .05 }.max()
    val artist = order[idx]
    val start = ARTIST_TIMES[idx]
    val winner = idx == order.lastIndex

    val previous = rgb(order[maxOf(0, idx - 1)].colour)
    val bg = blend(previous, rgb(artist.colour), prog(t, start - .15, .3))
    val tiles = ArrayList<Tile>()
    tiles.splitFlap(t, order)
    val yaw = sin((t - 32) * 1.25) * .10
    val cam = front(26.0, yaw = yaw, pitch = .02, zoom = 1 + .035 * exp(-maxOf(0.0, t - start) * 5))
    if (winner) tiles.confetti(t, 38.15, v(0.0, .8, .6), listOf("#ffe14d", "#ffffff", "#19c3ff", "#ff2e93"), 150, 5, 1.05, 3.0)
    tiles.motes(t, shade(bg, .45), 30, 33, 1.0, .05, .2, -9.0, -4.0)
    val look = backdrop(bg, ambient = .7, vignette = .24, shadowExtent = 10.0, shadowStrength = .6)

    val ink = if (luminance(rgb(artist.colour)) > .42) INK else PAPER
    val fade = 1 - smooth(prog(t, 41.3, .2))
    return Frame(tiles, cam, look) {
        brand(ink)
        if (!winner) {
            headline(listOf("Who was in your", "ears the most?"), t, 32.0, ink, 112.0, 195.0, out = 37.8)
            val rank = order.size - idx
            val out = ARTIST_TIMES[idx + 1] - .24     // gone before the tiles flip to the next one
            pop(70.0, 1385.0, "#$rank", 250.0, t, start + .08, ink, anchor = Anchor.L, out = out)
            rise(390.0, 1430.0, artist.name.uppercase(Locale.US), 84.0, t, start + .16, ink, Face.DISPLAY,
                maxWidth = 620.0, out = out)
            rise(394.0, 1545.0, "on repeat all year", 32.0, t, start + .24, ink, Face.MEDIUM, out = out)
        } else {
            headline(listOf("Your number one"), t, 38.05, ink, 124.0, 230.0, 540.0, Anchor.M, out = 41.3)
            pill(540.0, 405.0, "#1 ARTIST", 34.0, t, 38.3, PAPER, INK, Face.BLACK, alpha = fade)
            pop(540.0, 1362.0, artist.name.uppercase(Locale.US), 164.0, t, 38.2, ink, shadow = .35, out = 41.3)
            val value = (C.TOP_ARTIST_MINUTES * easeOut(prog(t, 38.5, 1.3))).toInt()
            rise(540.0, 1558.0, String.format(Locale.US, "%,d minutes together", value), 40.0, t, 38.5, ink,
                anchor = Anchor.M, out = 41.3)
            C.ARTISTS.drop(1).forEachIndexed { j, other ->
                val p = easeBack(prog(t, 39.2 + j * .12, .45))
                if (p > 0 && fade > 0) {
                    val x = 180.0 + j * 240
                    val s = 140 * p
                    image("artist_${other.key}", x - s / 2, 1710 - s / 2, x + s / 2, 1710 + s / 2, 28.0, fade)
                    text(x, 1795.0, "#${j + 2} ${other.name}", 23.0, ink, Face.BOLD, Anchor.M,
                        smooth(prog(t, 39.35 + j * .12, .2)) * fade, maxWidth = 225.0)
                }
            }
        }
    }
}

private const val REVEAL = 44.0

internal fun sceneTopSong(t: Double, ctx: SceneContext): Frame {
    val song = C.SONGS[0]
    val tiles = ArrayList<Tile>()
    val cover = tex("cover_${song.cover}")
    val lift = easeBack(prog(t, 41.75, .8))
    val exit = easeIn(prog(t, 48.2, .45))
    val cy = at(540.0, 790.0).y
    // Mystery sleeve: one continuous spin that accelerates, then eases onto the cover.
    val spin = PI + PI * 7 * easeInOut(prog(t, 42.0, REVEAL + .25 - 42.0))
    val sway = sin((t - REVEAL - .25) * 1.4) * .22 * smooth(prog(t, REVEAL + .25, .5))
    val angle = spin + sway
    val facing = cos(angle) > 0
    val slide = easeBack(prog(t, REVEAL + .35, .9), 1.1)
    val pulse = if (t > REVEAL + .2) .12 * exp(-maxOf(0.0, t - REVEAL - .2) * 6) else 0.0
    val size = 5.6 * lift * (1 + pulse)
    val x = -1.15 * slide
    val y = cy + sin(t * 1.7) * .12 + exit * 16
    tiles.add(Tile(v(x, y, 0.0), v(size, size, .34), v(0.0, if (facing) angle else angle - PI, 0.0),
        if (facing) cover else -1, if (facing) WHITE else rgb("#3d3a86"), radius = .1, gloss = .2))
    if (slide > 0) {
        tiles.add(Tile(v(x + 3.05 * slide, y, -.35), v(5.15, 5.15, .12), v(0.0, 0.0, -(t - REVEAL) * 3.1), cover,
            Rgb(.05, .05, .065), mesh = Mesh.VINYL, gloss = .6))
    }
    val orbitP = easeOut(prog(t, REVEAL + .2, 1.2))
    if (orbitP > 0) {
        for (ring in 0 until 2) for (i in 0 until 26) {
            val a = i / 26.0 * TAU + t * (if (ring == 0) .55 else -.38)
            val r = (4.0 + ring * .85) * orbitP * (1 + exit * 2)      // stays inside the frame
            val s = (if (ring == 0) .40 else .27) * orbitP * (1 - exit)
            tiles.add(Tile(v(cos(a) * r, cy + sin(a) * r * .34 + cos(a) * r * .1 + exit * 16, sin(a) * r * .85),
                v(s, s, .1), v(a * .5, -a, a), tex("cover_${C.SONGS[(i + ring) % 5].cover}"), radius = .04))
        }
    }
    tiles.confetti(t, REVEAL + .22, v(0.0, cy, .5), listOf("#ffe14d", "#ff2e93", "#ffffff", "#19c3ff"), 140, 61, 1.0)
    val fallColours = listOf("#ffe14d", "#ff2e93", "#f2eddf", "#0b4f6c").map { rgb(it) }
    for (i in 0 until 90) {                      // steady confetti fall
        val fall = (span(i, 70, -11.0, 11.0) - maxOf(0.0, t - 42) * span(i, 71, .8, 2.4) + 11).mod(22.0) - 11
        val s = span(i, 72, .1, .2) * smooth(prog(t, REVEAL, .6)) * (1 - exit)
        tiles.add(Tile(v(span(i, 73, -7.0, 7.0), fall, span(i, 74, -7.0, -2.0)), v(s, s * 1.8, .04),
            v(t * span(i, 75, -4.0, 4.0), t * span(i, 76, -4.0, 4.0), 0.0), tint = fallColours[i % 4], radius = .02))
    }

    val reveal = smooth(prog(t, REVEAL - .05, .35))
    val look = backdrop(blend(rgb("#0d0b2b"), rgb("#08a69d"), reveal), ambient = .68, vignette = .3,
        shadowExtent = 10.0, shadowStrength = .55)
    val cam = front(30.0, yaw = sin(t * .7) * .12, zoom = mix(1.0, 1.04, prog(t, 44.0, 4.0)))
    val ink = if (t > REVEAL + .1) INK else PAPER
    return Frame(tiles, cam, look) {
        brand(ink)
        if (t < REVEAL) {
            headline(listOf("And the song", "you wore out?"), t, 41.9, PAPER, 124.0, 195.0, out = 43.75)
            val beat = 1 + .08 * sin(t * 11)
            text(540.0, 1340.0, "?", 300.0, argb("#ffe14d"), Face.DISPLAY, Anchor.M,
                smooth(prog(t, 42.3, .3)) * (1 - smooth(prog(t, 43.8, .18))), beat)
        } else {
            headline(listOf("You wore out", "this one."), t, 44.05, INK, 124.0, 195.0, out = 48.25)
            pop(540.0, 1270.0, song.title.uppercase(Locale.US), 196.0, t, 44.3, PAPER, shadow = .5, out = 48.2)
            rise(540.0, 1500.0, song.artist, 50.0, t, 44.55, INK, anchor = Anchor.M, out = 48.2)
            val n = (song.plays * easeOut(prog(t, 44.8, 1.4))).toInt()
            pill(540.0, 1630.0, "$n PLAYS", 40.0, t, 44.8, INK, PAPER, Face.BLACK,
                alpha = 1 - smooth(prog(t, 48.2, .2)))
        }
    }
}

private class Row(val i: Int, val song: C.Song, val py: Double, val grow: Double, val width: Double,
                  val start: Double, val push: Double)

internal fun sceneChart(t: Double, ctx: SceneContext): Frame {
    val tiles = ArrayList<Tile>()
    val top = C.SONGS.maxOf { it.plays }
    val exit = easeIn(prog(t, 53.3, .45))
    val cam = front(24.0, yaw = mix(.07, -.02, smooth(prog(t, 48.65, 4.0))), pitch = .03)
    val rows = ArrayList<Row>()
    C.SONGS.forEachIndexed { i, song ->
        val start = 48.85 + i * .34
        val py = 580.0 + i * 236                 // first rank dot sits clear of the headline
        val p = prog(t, start, .7)
        if (p <= 0) return@forEachIndexed
        val push = exit * (14 + i * 2) * (if (i % 2 == 1) 1 else -1)
        val grow = easeOut(prog(t, start + .15, 1.1))
        val width = (290.0 + 310.0 * song.plays / top) * grow
        val x0 = 292.0
        if (width > 20) {
            val b = at(x0 + width / 2, py)
            tiles.add(Tile(v(b.x + push, b.y, -.35), v(width / 100, 1.86, .7), tint = ctx.accent(song.cover),
                radius = .3, gloss = .45))
        }
        val c = at(160.0, py)
        val k = easeBack(p)
        tiles.add(Tile(v(c.x + push, c.y, .1), v(2.0 * k, 2.0 * k, .45),
            v(0.0, (1 - easeOut(p)) * TAU + sin(t * 2 + i) * .13, 0.0), tex("cover_${song.cover}"), radius = .09))
        rows.add(Row(i, song, py, grow, width, start, push * 100))
    }
    tiles.motes(t, rgb("#ff5d8f"), 26, 51, .6, .06, .2, -9.0, -5.0)
    val look = backdrop(rgb("#f4efe1"), ambient = .74, vignette = .12, shadowExtent = 12.0, shadowStrength = .5)
    return Frame(tiles, cam, look) {
        brand(INK)
        headline(listOf("The songs you", "kept closest."), t, 48.75, INK, 116.0, 195.0,
            accent = Accent("closest", argb("#b00038"), PAPER), out = 53.35)
        for (r in rows) {
            val a = smooth(prog(t, r.start + .3, .25))
            text(322 + r.push, r.py - 46, r.song.title, 46.0, PAPER, Face.BLACK, alpha = a,
                maxWidth = maxOf(120.0, r.width - 50), shadow = .6)
            text(322 + r.push, r.py + 20, r.song.artist, 29.0, PAPER, Face.MEDIUM, alpha = a,
                maxWidth = maxOf(120.0, r.width - 50), shadow = .6)
            text(292 + r.width + 20 + r.push, r.py - 27, (r.song.plays * r.grow).toInt().toString(), 72.0, INK,
                Face.DISPLAY, alpha = a)
            if (a > .5) {
                dot(66 + r.push, r.py - 92, 30.0, INK)
                text(66 + r.push, r.py - 105, (r.i + 1).toString(), 34.0, PAPER, Face.BLACK, Anchor.M)
            }
        }
    }
}
