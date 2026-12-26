package app.trosic.ui.replay26

/** Everything the film says. Edit this file (or load it from your stats) to personalise it. */
object Replay26Content {
    const val BRAND = "Trosic"
    const val TITLE = "Replay 26"
    const val YEAR = 2026
    const val FOOTER = "TROSIC • REPLAY 26"

    const val MINUTES = 48_213
    const val BIGGEST_DAY = "14 August"
    const val BIGGEST_DAY_MONTH = 8          // 1-12
    const val BIGGEST_DAY_NUMBER = 14
    const val BIGGEST_DAY_MINUTES = 612
    const val PEAK_HOUR = 23                 // 0-23

    /** Relative listening for each hour of the day (midnight first). */
    val HOURS = intArrayOf(78, 56, 36, 20, 12, 10, 18, 40, 52, 46, 40, 42,
        55, 50, 44, 46, 55, 66, 70, 72, 78, 86, 94, 100)

    data class Genre(val name: String, val percent: Int, val colour: String)
    data class Artist(val key: String, val name: String, val colour: String)
    data class Song(val title: String, val artist: String, val plays: Int, val cover: String)
    data class Month(val short: String, val long: String, val song: String, val colour: String)

    /** Largest first. */
    val GENRES = listOf(Genre("Indie Pop", 34, "#ff4d6d"), Genre("Afrobeats", 24, "#2f5bff"),
        Genre("Electronic", 18, "#ffc400"), Genre("R&B", 14, "#00b978"), Genre("Amapiano", 10, "#1c1b2e"))

    /** Number one first. "key" picks assets/replay26/tex/artist_<key>.png. */
    val ARTISTS = listOf(Artist("mara", "Mara Vale", "#ed2c1b"), Artist("kofi", "Kofi Lumen", "#08a69d"),
        Artist("ferries", "The Night Ferries", "#2852df"), Artist("aya", "Aya Sol", "#f5c400"),
        Artist("juno", "Juno Park", "#09a85b"))
    const val TOP_ARTIST_MINUTES = 6904

    /** Number one first. "cover" picks assets/replay26/tex/cover_<key>.png. */
    val SONGS = listOf(Song("Glass Hours", "Kofi Lumen", 212, "glass"), Song("Neon Tide", "Mara Vale", 188, "wave"),
        Song("Monsoon", "Aya Sol", 171, "monsoon"), Song("Ember", "The Night Ferries", 154, "ember"),
        Song("Velvet", "Juno Park", 139, "velvet"))

    val MONTHS = listOf(
        Month("JAN", "January", "Neon Tide", "#ae0036"), Month("FEB", "February", "Glass Hours", "#08a69d"),
        Month("MAR", "March", "Ember", "#ed6508"), Month("APR", "April", "Low Orbit", "#2a1a63"),
        Month("MAY", "May", "Salt & Sun", "#f5c400"), Month("JUN", "June", "Velvet", "#710044"),
        Month("JUL", "July", "Monsoon", "#329bd4"), Month("AUG", "August", "Paper Moon", "#eee9dc"),
        Month("SEP", "September", "Wildfire", "#e82916"), Month("OCT", "October", "Jade", "#54b900"),
        Month("NOV", "November", "Afterglow", "#df5e91"), Month("DEC", "December", "Static", "#12131c"),
    )

    const val TOTAL_SONGS = 1284
    const val TOTAL_ALBUMS = 476
    const val TOTAL_ARTISTS = 312
    const val TOP_ALBUM = "Low Orbit"
    const val LISTENER_TYPE = "Night owl"
    const val CALL_TO_ACTION = "Drop your #1 artist below"

    val DAYS_NONSTOP get() = MINUTES / 1440.0
    val DAILY_AVERAGE get() = Math.round(MINUTES / 365.0).toInt()
}
