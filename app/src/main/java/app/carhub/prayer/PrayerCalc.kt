package app.carhub.prayer

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class PrayerMethod(
    val label: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaAfterMaghribMin: Int = 0
) {
    MWL("Muslim World League", 18.0, 17.0),
    EGYPT("Egyptian General Authority", 19.5, 17.5),
    KARACHI("Karachi", 18.0, 18.0),
    ISNA("ISNA (North America)", 15.0, 15.0),
    MAKKAH("Umm al-Qura (Makkah)", 18.5, 0.0, 90)
}

data class PrayerTimesResult(
    val fajr: LocalTime,
    val sunrise: LocalTime,
    val dhuhr: LocalTime,
    val asr: LocalTime,
    val maghrib: LocalTime,
    val isha: LocalTime
) {
    fun asList(): List<Pair<String, LocalTime>> = listOf(
        "Fajr" to fajr, "Sunrise" to sunrise, "Dhuhr" to dhuhr,
        "Asr" to asr, "Maghrib" to maghrib, "Isha" to isha
    )
}

/**
 * Fully offline prayer-time calculation (standard solar-position method, Shafi'i Asr).
 * Always compare against your local official timetable before relying on it.
 */
object PrayerCalc {
    private fun rad(d: Double) = Math.toRadians(d)
    private fun deg(r: Double) = Math.toDegrees(r)
    private fun sinD(d: Double) = sin(rad(d))
    private fun cosD(d: Double) = cos(rad(d))
    private fun fixAngle(a: Double) = ((a % 360.0) + 360.0) % 360.0
    private fun fixHour(h: Double) = ((h % 24.0) + 24.0) % 24.0

    private fun julian(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) { y -= 1; m += 12 }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    /** Returns (declination in degrees, equation of time in hours). */
    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinD(g) + 0.020 * sinD(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = fixHour(deg(atan2(cosD(e) * sinD(l), cosD(l))) / 15.0)
        val eqt = q / 15.0 - ra
        val decl = deg(asin(sinD(e) * sinD(l)))
        return decl to eqt
    }

    fun compute(
        date: LocalDate,
        lat: Double,
        lng: Double,
        zone: ZoneId,
        method: PrayerMethod
    ): PrayerTimesResult? {
        val jd = julian(date.year, date.monthValue, date.dayOfMonth) - lng / (15.0 * 24.0)

        fun midDay(t: Double) = fixHour(12.0 - sunPosition(jd + t).second)

        fun angleTime(angle: Double, t: Double, before: Boolean): Double {
            val decl = sunPosition(jd + t).first
            val x = (-sinD(angle) - sinD(decl) * sinD(lat)) / (cosD(decl) * cosD(lat))
            if (x < -1.0 || x > 1.0) return Double.NaN // sun never reaches this angle (high latitudes)
            val h = deg(acos(x)) / 15.0
            return midDay(t) + if (before) -h else h
        }

        fun asrTime(factor: Double, t: Double): Double {
            val decl = sunPosition(jd + t).first
            val angle = -deg(atan(1.0 / (factor + tan(rad(abs(lat - decl))))))
            return angleTime(angle, t, false)
        }

        val tz = zone.rules.getOffset(date.atTime(12, 0)).totalSeconds / 3600.0
        val adjust = tz - lng / 15.0

        val fajr = angleTime(method.fajrAngle, 5.0 / 24.0, true)
        val sunrise = angleTime(0.833, 6.0 / 24.0, true)
        val dhuhr = midDay(0.5)
        val asr = asrTime(1.0, 13.0 / 24.0)
        val maghrib = angleTime(0.833, 18.0 / 24.0, false)
        val isha = if (method.ishaAfterMaghribMin > 0)
            maghrib + method.ishaAfterMaghribMin / 60.0
        else angleTime(method.ishaAngle, 18.0 / 24.0, false)

        val all = listOf(fajr, sunrise, dhuhr, asr, maghrib, isha)
        if (all.any { it.isNaN() }) return null

        fun toTime(h: Double): LocalTime {
            val mins = Math.round(fixHour(h + adjust) * 60.0).toInt() % 1440
            return LocalTime.of(mins / 60, mins % 60)
        }
        return PrayerTimesResult(
            toTime(fajr), toTime(sunrise), toTime(dhuhr),
            toTime(asr), toTime(maghrib), toTime(isha)
        )
    }
}
