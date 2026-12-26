package app.trosic.ui.replay26.scenes

import app.trosic.ui.replay26.argb
import app.trosic.ui.replay26.easeInOut
import app.trosic.ui.replay26.prog
import app.trosic.ui.replay26.render.Overlay
import kotlin.math.exp

/**
 * @param id file name of the share card
 * @param start scene boundary in seconds (the scene runs until the next one starts)
 * @param bestMoment the most readable instant, used for the share card
 */
class Scene(val id: String, val title: String, val start: Double, val bestMoment: Double,
            internal val build: (Double, SceneContext) -> Frame)

/** Timeline and transitions of the 72 second film. */
object Timeline {
    const val DURATION = 72.0

    val SCENES: List<Scene> = listOf(
        Scene("01_every_single_day", "Every single day", 0.0, 5.0, ::sceneDay),
        Scene("02_minutes", "Your minutes", 6.0, 11.4, ::sceneMinutes),
        Scene("03_biggest_day", "Your biggest day", 12.35, 17.9, ::sceneCalendar),
        Scene("04_peak_hour", "Your peak hour", 18.8, 24.9, ::sceneClock),
        Scene("05_genres", "Your genres", 25.75, 30.8, ::sceneGenres),
        Scene("06_top_artist", "Your top artist", 31.95, 40.8, ::sceneArtists),
        Scene("07_top_song", "Your top song", 41.75, 47.4, ::sceneTopSong),
        Scene("08_top_five_songs", "Your top five songs", 48.65, 52.6, ::sceneChart),
        Scene("09_month_by_month", "Month by month", MONTHS_START, MONTHS_START + 7 * MONTH_LEN + .45, ::sceneMonths),
        Scene("10_your_library", "Your library", MONTHS_END, 63.4, ::sceneTotals),
        Scene("11_summary", "Your summary", 64.0, 71.0, ::sceneSummary),
    )

    fun indexAt(t: Double): Int = SCENES.indexOfLast { t >= it.start }.coerceAtLeast(0)

    private class Wipe(val cut: Double, val main: Int, val accent: Int, val bars: Boolean)

    // 6.0 has no wipe: the year bursts apart and the record drops into the same yellow.
    private val WIPES = listOf(
        Wipe(12.35, argb("#111a70"), argb("#ff2e93"), true),
        Wipe(18.8, argb("#0b0b30"), argb("#ffe14d"), false),
        Wipe(25.75, argb("#f4b8cf"), argb("#2f5bff"), true),
        Wipe(31.95, argb("#09a85b"), argb("#ffe14d"), false),
        Wipe(41.75, argb("#0d0b2b"), argb("#08a69d"), true),
        Wipe(48.65, argb("#f4efe1"), argb("#b00038"), false),
        Wipe(53.75, argb("#ae0036"), argb("#ffe14d"), true),
        Wipe(60.25, argb("#14102e"), argb("#ffd21f"), false),
        Wipe(64.0, argb("#e8372a"), argb("#fffdf7"), true),
    )

    private fun Overlay.wipe(t: Double) {
        for (w in WIPES) {
            if (!(w.cut - .24 < t && t < w.cut + .28)) continue
            for (i in 0 until 6) {
                val enter = easeInOut(prog(t, w.cut - .24 + i * .016, .16))
                val leave = easeInOut(prog(t, w.cut + i * .016, .19))
                if (enter - leave <= .001) continue          // covered fraction is [leave, enter]
                if (w.bars) {                                // rise from the bottom
                    val x0 = i * 180.0
                    val y0 = 1920 * (1 - enter)
                    rect(x0, y0, x0 + 181, 1920 * (1 - leave), w.main)
                    if (enter < 1) rect(x0, y0 - 26, x0 + 180, y0, w.accent)
                } else {                                     // sweep left to right
                    val y0 = i * 320.0
                    val x1 = 1080 * enter
                    rect(1080 * leave, y0, x1, y0 + 321, w.main)
                    if (enter < 1) rect(x1, y0, x1 + 26, y0 + 320, w.accent)
                }
            }
        }
    }

    /** Everything needed to draw time [t]. */
    fun frame(t: Double, context: SceneContext): Frame {
        val base = SCENES[indexAt(t)].build(t, context)
        for (i in 1 until SCENES.size) {
            val age = t - SCENES[i].start
            if (age >= 0 && age < .5) {
                base.look.punch += .045 * exp(-age * 10)
                base.look.aberration += .010 * exp(-age * 12)
            }
        }
        return Frame(base.tiles, base.camera, base.look) {
            base.overlay(this)
            wipe(t)
        }
    }
}
