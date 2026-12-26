package app.trosic.ui.replay26.scenes

import app.trosic.ui.replay26.*
import app.trosic.ui.replay26.render.*
import java.time.YearMonth
import java.util.Locale
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import app.trosic.ui.replay26.Replay26Content as C

// 0:12-0:32  The year as a city, the 24 h clock and the genre bubbles.

private val HEAT = listOf("#2b4cff", "#19c3ff", "#2ee6a6", "#ffd23f", "#ff6b4a", "#ff2e93").map { rgb(it) }
private val GOLD = rgb("#ffe14d")

private fun heat(value: Double): Rgb {
    val x = clamp(value) * (HEAT.size - 1)
    val i = minOf(x.toInt(), HEAT.size - 2)
    return blend(HEAT[i], HEAT[i + 1], x - i)
}

private fun dayHeight(month: Int, day: Int): Double {
    val n = month * 31 + day
    val season = .5 + .5 * sin(n / 365.0 * TAU * 2.2 + .8)
    val weekend = if (n % 7 >= 5) .55 else 0.0
    return .2 + 2.3 * (.45 * rnd(n, 4).pow(1.5) + .35 * season) + weekend * rnd(n, 5)
}

internal fun sceneCalendar(t: Double, ctx: SceneContext): Frame {
    val tiles = ArrayList<Tile>()
    val peakMonth = C.BIGGEST_DAY_MONTH - 1
    val peakDay = C.BIGGEST_DAY_NUMBER - 1
    val exit = easeIn(prog(t, 18.35, .45))
    val focus = easeInOut(prog(t, 15.3, 1.3))
    val px = peakMonth - 5.5
    val pz = (peakDay - 15) * .66
    for (month in 0 until 12) {
        for (day in 0 until YearMonth.of(C.YEAR, month + 1).lengthOfMonth()) {
            val x = month - 5.5
            val z = (day - 15) * .66
            val p = prog(t, 12.3 + month * .07 + day * .022, .7)
            if (p <= 0) continue
            val isPeak = month == peakMonth && day == peakDay
            var h = dayHeight(month, day)
            var colour = heat((h - .2) / 2.6)
            var glow = 0.0
            var width = .76
            if (isPeak) {
                h += 7.4 * spring(prog(t, 14.3, 1.1))
                colour = blend(colour, GOLD, smooth(prog(t, 14.3, .4)))
                glow = .45 * smooth(prog(t, 14.3, .5))
                width = .86
            } else {
                colour = blend(colour, rgb("#17206b"), focus * .55)
            }
            h = maxOf(.06, h * easeBack(p) * (1 - exit))
            tiles.add(Tile(v(x, h / 2, z), v(width, h, if (isPeak) .7 else .54), tint = colour, radius = .09,
                glow = glow, gloss = .4))
        }
    }
    tiles.add(Tile(v(0.0, -.02, 0.0), v(80.0, 1.0, 80.0), mesh = Mesh.FLOOR))

    val look = backdrop(rgb("#111a70"), ambient = .55, vignette = .3, shadowExtent = 14.0, shadowStrength = .8)
    val yaw = mix(-.62, -.30, easeOut(prog(t, 12.3, 3.2))) + focus * .62
    val target = v(mix(0.0, px, focus), mix(.5, 4.2, focus), mix(0.0, pz, focus))
    // The focus lens shift keeps the foot of the record day above the stats card.
    val cam = orbit(target, mix(mix(84.0, 72.0, prog(t, 12.3, 3.0)), 44.0, focus), yaw, mix(.82, .36, focus), 28.0,
        shiftY = mix(-.08, -.03, focus))

    return Frame(tiles, cam, look) {
        brand(PAPER)
        if (t < 15.55) {
            headline(listOf("And one day got", "completely out of hand."), t, 12.75, PAPER, 100.0, 195.0,
                shadow = .7, out = 15.4)
            val fade = smooth(prog(t, 13.2, .4)) * (1 - focus)
            val initials = "JFMAMJJASOND"
            for (month in 0 until 12) {
                val (x, y) = cam.project(v(month - 5.5, 0.0, 16 * .66 + .3))
                text(x, y + 8, initials[month].toString(), 30.0, PAPER, Face.BLACK, Anchor.M, fade)
            }
        } else {
            headline(listOf(C.BIGGEST_DAY), t, 15.6, PAPER, 210.0, 205.0, shadow = .7, out = 18.45)
            val (gx, gy) = cam.project(v(px, (7.4 + dayHeight(peakMonth, peakDay)) * (1 - exit), pz))
            glow(gx, gy, 110.0, argb("#ffe14d"), .45 * smooth(prog(t, 16.0, .5)) * (1 - exit))
            val out = 1 - smooth(prog(t, 18.35, .25))
            if (t > 16.1 && out > 0) {
                val y = 1430.0
                val alpha = 225.0 / 255 * out * smooth(prog(t, 16.1, .3))
                rect(110.0, y - 40, 970.0, y + 230, argb("#080a2c", alpha), 48.0)
                odometer(540.0, y, C.BIGGEST_DAY_MINUTES, 130.0, t, 16.2, 1.0, argb("#ffe14d"), alpha = out)
                val times = C.BIGGEST_DAY_MINUTES.toDouble() / C.DAILY_AVERAGE
                if (out > .9) rise(540.0, y + 160, String.format(Locale.US, "minutes  •  %.1f× your daily average", times),
                    33.0, t, 16.7, PAPER, anchor = Anchor.M, maxWidth = 780.0)
            }
        }
    }
}

private val SKY = listOf(18.8 to "#0b0b30", 20.0 to "#2b1c55", 20.8 to "#f29a7a", 21.6 to "#ffe9bd",
    22.3 to "#ffc56b", 22.9 to "#e8653f", 23.35 to "#7d1650", 23.85 to "#0a0826", 99.0 to "#0a0826")

private fun sky(t: Double): Rgb {
    for (i in 0 until SKY.size - 1) {
        val (a, ca) = SKY[i]
        val (b, cb) = SKY[i + 1]
        if (t <= b) return blend(rgb(ca), rgb(cb), (t - a) / (b - a))
    }
    return rgb(SKY.last().second)
}

private fun hourLabel(h: Int) = "${if (h % 12 == 0) 12 else h % 12} ${if (h < 12) "AM" else "PM"}"

internal fun sceneClock(t: Double, ctx: SceneContext): Frame {
    val tiles = ArrayList<Tile>()
    val sweep = clamp((t - 19.55) / 3.9)
    val hourF = sweep * 24
    val settled = easeInOut(prog(t, 23.45, .4))
    val hour = if (t >= 23.55) C.PEAK_HOUR else minOf(23, hourF.toInt())
    val radius = 4.25
    val exit = easeIn(prog(t, 25.3, .45))
    val busiest = C.HOURS.max()
    for (i in 0 until 24) {
        val a = i / 24.0 * TAU
        val p = easeBack(prog(t, 18.8 + i * .028, .6))
        if (p <= 0) continue
        val active = i == hour
        val level = C.HOURS[i].toDouble() / busiest
        val seen = clamp(hourF - i + 1)
        var h = (.3 + 2.7 * level.pow(1.6) * seen) * p * (1 - exit)
        var colour = blend(rgb("#7a78b8"), heat(level), seen)
        if (active) {
            h += .7 * (1 - exit)
            colour = GOLD
        }
        val r = radius * (1 + exit * .9)
        tiles.add(Tile(v(sin(a) * r, h / 2, -cos(a) * r), v(.82, maxOf(.05, h), .82), v(0.0, -a, 0.0),
            tint = colour, radius = .2, glow = if (active) .5 else 0.0, gloss = .5))
    }
    // Hand pointing at the current hour (kept clear of the hour names), plus a sun or moon.
    val a = mix(hourF, C.PEAK_HOUR.toDouble(), settled) / 24 * TAU
    val gone = 1 - exit
    tiles.add(Tile(v(sin(a) * 3.35, .12, -cos(a) * 3.35), v(.13 * gone, .16 * gone, .72 * gone), v(0.0, -a, 0.0),
        tint = GOLD, radius = .06, glow = .6))
    val dayTime = (a / TAU * 24).mod(24.0).let { it >= 6 && it < 19 }
    val orbAt = v(sin(a) * 5.4, .65 + .25 * sin(t * 3), -cos(a) * 5.4)
    tiles.add(Tile(orbAt, v(.85 * gone, .85 * gone, .85 * gone), tint = rgb(if (dayTime) "#ffcf33" else "#dfe6ff"),
        mesh = Mesh.SPHERE, glow = .75, gloss = .8))
    tiles.add(Tile(v(0.0, -.02, 0.0), v(60.0, 1.0, 60.0), mesh = Mesh.FLOOR))

    val sky = sky(t)
    val darkBg = luminance(sky) < .5
    if (darkBg) tiles.motes(t, Rgb(1.0, .95, .8), 60, 12, 1.0, .02, .08, -9.0, -6.0, 9.0, 15.0)
    val look = backdrop(sky, ambient = if (darkBg) .6 else .66, vignette = .22, shadowExtent = 10.0)
    val cam = orbit(v(0.0, 0.0, 0.0), mix(46.0, 43.0, smooth(prog(t, 18.8, 6.0))),
        mix(-.35, .2, smooth(prog(t, 18.8, 6.8))), mix(1.15, .92, easeInOut(prog(t, 18.8, 2.0))), 29.0, shiftY = -.14)

    val ink = if (darkBg) PAPER else INK
    return Frame(tiles, cam, look) {
        brand(ink)
        if (t < 23.75) {
            headline(listOf("Follow the sun", "around your day."), t, 19.0, ink, 112.0, 195.0, out = 23.6)
        } else {
            val owl = C.LISTENER_TYPE
            headline(listOf("You are a", "$owl."), t, 23.8, PAPER, 138.0, 195.0,
                accent = Accent(owl, argb("#ffe14d"), INK), out = 25.45)
        }
        val (cx, cy) = cam.project(v(0.0, .4, 0.0))
        val shown = 1 - smooth(prog(t, 25.3, .25))
        val scale = 1 + if (t >= 23.55) .18 * exp(-maxOf(0.0, t - 23.55) * 7) else 0.0
        text(cx, cy - 75, hourLabel(hour), 140.0, if (t < 23.55) ink else argb("#ffe14d"), Face.DISPLAY, Anchor.M,
            smooth(prog(t, 19.3, .3)) * shown, scale)
        text(cx, cy + 75, if (t >= 23.55) "PEAK HOUR" else "NOW PLAYING", 26.0, ink, Face.BLACK, Anchor.M,
            smooth(prog(t, 19.5, .3)) * shown)
        for ((label, h) in listOf("MIDNIGHT" to 0, "6 AM" to 6, "NOON" to 12, "6 PM" to 18)) {
            val la = h / 24.0 * TAU
            val (x, y) = cam.project(v(sin(la) * 2.45, 0.0, -cos(la) * 2.45))
            text(x, y - 10, label, 21.0, ink, Face.BOLD, Anchor.M, .75 * smooth(prog(t, 19.4, .4)) * shown)
        }
    }
}

/** Layout centre (px), radius (px) and arrival time, largest genre first. None of them touch. */
private class Bubble(val x: Double, val y: Double, val radius: Double, val start: Double)

private val BUBBLES = listOf(Bubble(540.0, 765.0, 252.0, 28.7), Bubble(290.0, 1185.0, 205.0, 28.0),
    Bubble(800.0, 1170.0, 185.0, 27.3), Bubble(362.0, 1575.0, 150.0, 26.65), Bubble(750.0, 1525.0, 135.0, 26.15))

private class Label(val name: String, val pct: Int, val colour: Rgb, val x: Double, val y: Double,
                    val radius: Double, val start: Double)

internal fun sceneGenres(t: Double, ctx: SceneContext): Frame {
    val tiles = ArrayList<Tile>()
    val burst = easeIn(prog(t, 31.45, .48))
    val cam = front(24.0)
    val labels = ArrayList<Label>()
    C.GENRES.zip(BUBBLES).forEachIndexed { i, (genre, b) ->
        val p = prog(t, b.start, .9)
        if (p <= 0) return@forEachIndexed
        val k = spring(p)
        val bobX = sin(t * 1.9 + i * 2.1) * 10
        val bobY = cos(t * 1.6 + i * 1.3) * 12
        val px = b.x + bobX + (b.x - 540) * burst * 4.0
        val py = b.y + bobY + (b.y - 1100) * burst * 3.0 - (1 - easeOut(p)) * 200
        val d = b.radius * 2 / 100 * k * (1 - burst)
        val pos = at(px, py)
        val colour = rgb(genre.colour)
        tiles.add(Tile(pos, v(d, d, d), tint = colour, mesh = Mesh.SPHERE, gloss = .75))
        for (j in 0 until 7) {                   // little satellites
            val a = t * (.9 + .15 * i) * (if (i % 2 == 0) 1 else -1) + j / 7.0 * TAU
            val r = d / 2 * 1.16
            val s = .17 * k * (1 - burst)
            tiles.add(Tile(v(pos.x + cos(a) * r, pos.y + sin(a) * r * .32, sin(a) * r), v(s, s, s),
                v(a, a * 1.3, 0.0), (i * 2 + j) % 12, radius = .03))
        }
        labels.add(Label(genre.name, genre.percent, colour, px, py, b.radius * k, b.start))
    }
    tiles.motes(t, Rgb(1.0, 1.0, 1.0), 34, 21, 1.0, .04, .14, -9.0, -5.0)
    val look = backdrop(rgb("#f4b8cf"), ambient = .56, vignette = .16, shadowExtent = 12.0, shadowStrength = .5,
        light = v(-.5, -.75, -.65))

    return Frame(tiles, cam, look) {
        brand(INK)
        headline(listOf("Turns out you", "have a type."), t, 25.95, INK, 122.0, 195.0,
            accent = Accent("type", INK, PAPER), out = 31.45)
        for (l in labels) {
            val alpha = smooth(prog(t, l.start + .22, .25)) * (1 - smooth(prog(t, 31.4, .15)))
            val ink = if (luminance(l.colour) > .55) INK else PAPER
            val value = (l.pct * easeOut(prog(t, l.start + .2, .9))).roundToInt()
            text(l.x, l.y - l.radius * .34, "$value%", l.radius * .55, ink, Face.DISPLAY, Anchor.M, alpha, shadow = .3)
            text(l.x, l.y + l.radius * .24, l.name.uppercase(Locale.US), l.radius * .15, ink, Face.BLACK, Anchor.M, alpha,
                maxWidth = l.radius * 1.65, shadow = .3)
        }
    }
}
