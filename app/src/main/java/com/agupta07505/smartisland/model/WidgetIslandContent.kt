/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.model

import androidx.annotation.StringRes
import com.agupta07505.smartisland.R
import java.util.Locale

/**
 * What the semi-expanded widget island says per widget (pure rules: when to show, the texts, the unit maths). The
 * clock has no island: its job is the hourly tick.
 */
object WidgetIslandContent {
    /** Kept for [alarmInWindow]; the alarm's island does not wait for this window (see [hasContent]). */
    const val ALARM_WINDOW_MS = 12 * 60 * 60 * 1000L

    /** Battery island line: watts or volts, chosen in settings. */
    const val BATTERY_WATT = "WATT"
    const val BATTERY_VOLT = "VOLT"
    val VALID_BATTERY_METRICS = setOf(BATTERY_WATT, BATTERY_VOLT)

    /**
     * Whether [kind] has anything to show in its island now. A glyph tap on a widget without content does nothing,
     * and an open island whose content goes away (charger unplugged, alarm rang) closes.
     */
    fun hasContent(
        kind: IdleWidgetKind,
        charging: Boolean,
        nextAlarmMs: Long,
        nowMs: Long,
        hasWeather: Boolean,
        notificationCount: Int = 0,
        modeActive: Boolean = false
    ): Boolean = when (kind) {
        IdleWidgetKind.Clock, IdleWidgetKind.DayMoments -> false
        IdleWidgetKind.Date, IdleWidgetKind.NetSpeed, IdleWidgetKind.LiveClock -> true
        IdleWidgetKind.Weather, IdleWidgetKind.Wind -> hasWeather
        // Not charging, the battery island says when it will run out; charging, how long to full.
        IdleWidgetKind.Battery -> true
        IdleWidgetKind.NextAlarm -> nextAlarmMs > nowMs
        IdleWidgetKind.Notifications -> notificationCount > 0
        IdleWidgetKind.Modes -> modeActive
    }

    fun alarmInWindow(nextAlarmMs: Long, nowMs: Long): Boolean =
        nextAlarmMs > nowMs && nextAlarmMs - nowMs <= ALARM_WINDOW_MS

    /** "st", "nd", "rd" or "th" for a day of the month (11th, 12th, 13th are "th"). */
    fun ordinalSuffix(day: Int): String {
        val d = Math.floorMod(day, 100)
        if (d in 11..13) return "th"
        return when (d % 10) {
            1 -> "st"
            2 -> "nd"
            3 -> "rd"
            else -> "th"
        }
    }

    fun englishLongDate(weekdayName: String, day: Int, monthName: String, year: Int): String =
        "$weekdayName $day${ordinalSuffix(day)} of $monthName $year"

    fun usesEnglishOrdinalDate(language: String): Boolean = language.equals("en", ignoreCase = true)

    /** Time left as "5h 12m", "42m", "1d 2h" or "<1m", rounded down to the minute. */
    fun durationText(
        ms: Long,
        dayUnit: String = "d",
        hourUnit: String = "h",
        minuteUnit: String = "m",
        lessThanMinute: String = "<1m"
    ): String {
        val totalMinutes = (ms.coerceAtLeast(0L) / 60_000L)
        val days = totalMinutes / (24 * 60)
        val hours = (totalMinutes / 60) % 24
        val minutes = totalMinutes % 60
        return when {
            totalMinutes < 1 -> lessThanMinute
            days > 0 -> if (hours > 0) "$days$dayUnit $hours$hourUnit" else "$days$dayUnit"
            hours > 0 -> if (minutes > 0) "$hours$hourUnit $minutes$minuteUnit" else "$hours$hourUnit"
            else -> "$minutes$minuteUnit"
        }
    }

    /** Charging watts from battery current and voltage. */
    fun batteryWatts(currentRaw: Long, voltageMv: Int): Double? {
        if (voltageMv <= 0 || currentRaw == Long.MIN_VALUE) return null
        val magnitude = Math.abs(currentRaw)
        if (magnitude == 0L) return null
        val amps = if (magnitude < MILLIAMP_CEILING) magnitude / 1_000.0 else magnitude / 1_000_000.0
        return amps * voltageMv / 1_000.0
    }

    private const val MILLIAMP_CEILING = 20_000L

    private const val MAX_DISCHARGE_MS = 14L * 24L * 60L * 60L * 1000L

    /**
     * Rough time until empty from the charge left ([chargeCounterUah]) and the draw ([currentRaw], read like in
     * [batteryWatts]); -1 when missing or not sensible.
     */
    fun dischargeRemainingMs(chargeCounterUah: Long, currentRaw: Long): Long {
        if (chargeCounterUah <= 0L || currentRaw == Long.MIN_VALUE) return -1L
        val magnitude = Math.abs(currentRaw)
        if (magnitude == 0L) return -1L
        val microAmps = if (magnitude < MILLIAMP_CEILING) magnitude * 1_000L else magnitude
        val ms = chargeCounterUah.toDouble() / microAmps * 3_600_000.0
        return if (ms <= 0.0 || ms > MAX_DISCHARGE_MS) -1L else ms.toLong()
    }

    fun wattsText(watts: Double): String = String.format(Locale.US, "%.1f W", watts)

    fun voltsText(voltageMv: Int): String = String.format(Locale.US, "%.2f V", voltageMv / 1_000.0)

    /**
     * Battery temperature (tenths of a degree Celsius, as the system reports it) in the chosen unit, one decimal:
     * "36.2°C".
     */
    fun batteryTempText(tenthsC: Int, fahrenheit: Boolean): String {
        val c = tenthsC / 10.0
        return if (fahrenheit) String.format(Locale.US, "%.1f°F", c * 9.0 / 5.0 + 32.0)
        else String.format(Locale.US, "%.1f°C", c)
    }

    /** Island speed ("0 KB/s", "320 KB/s", "4.2 MB/s") from bytes per second. */
    fun speedText(bytesPerSecond: Long): String {
        val b = bytesPerSecond.coerceAtLeast(0L).toDouble()
        return when {
            b < 1_000.0 -> "0 KB/s"
            b < 1_000_000.0 -> "${Math.round(b / 1_000.0)} KB/s"
            b < 10_000_000.0 -> String.format(Locale.US, "%.1f MB/s", b / 1_000_000.0)
            else -> "${Math.round(b / 1_000_000.0)} MB/s"
        }
    }

    /** Name of a WMO weather code. Open-Meteo reports only the code, so these are the standard WMO names. */
    @StringRes
    fun weatherNameRes(code: Int, isDay: Boolean): Int = when (code) {
        0 -> if (isDay) R.string.weather_name_sunny else R.string.weather_name_mostly_clear
        1 -> if (isDay) R.string.weather_name_mostly_sunny else R.string.weather_name_mostly_clear
        2 -> R.string.weather_name_partly_cloudy
        3 -> R.string.weather_name_overcast
        45, 48 -> R.string.weather_name_foggy
        51, 53, 55 -> R.string.weather_name_drizzle
        56, 57 -> R.string.weather_name_freezing_drizzle
        61 -> R.string.weather_name_light_rain
        63 -> R.string.weather_name_rainy
        65 -> R.string.weather_name_heavy_rain
        66, 67 -> R.string.weather_name_freezing_rain
        71 -> R.string.weather_name_light_snow
        73 -> R.string.weather_name_snowy
        75 -> R.string.weather_name_heavy_snow
        77 -> R.string.weather_name_snow_grains
        80 -> R.string.weather_name_light_showers
        81 -> R.string.weather_name_showers
        82 -> R.string.weather_name_heavy_showers
        85, 86 -> R.string.weather_name_snow_showers
        95 -> R.string.weather_name_thunderstorm
        96, 99 -> R.string.weather_name_thunderstorm_hail
        else -> R.string.weather_name_cloudy
    }
}
