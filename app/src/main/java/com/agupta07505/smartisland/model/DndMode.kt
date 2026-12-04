/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.model

import android.content.Context
import androidx.annotation.StringRes
import com.agupta07505.smartisland.R

/**
 * Do Not Disturb / mode idle widget: the pill's left slot shows the active mode's glyph, the island its glyph and
 * name. Pure rules; reading the system is util/DndModeReader.kt.
 */
enum class ModeKind { Dnd, TotalSilence, AlarmsOnly, Bedtime, Driving, Theater, Gaming, Work, Schedule, Custom }

/**
 * Active mode: [name] is the system's own (else [DndModes.defaultName]); [iconRes] / [iconPackage] point at its icon,
 * else the widget falls back to a glyph per [kind].
 */
data class ModeStatus(
    val active: Boolean,
    val kind: ModeKind = ModeKind.Dnd,
    val name: String = "",
    val fromRule: Boolean = false,
    /** Plain interruption filter in effect ([DndModes.FILTER_*]); 0 otherwise. */
    val filter: Int = 0,
    val iconRes: Int = 0,
    val iconPackage: String = ""
) {
    companion object {
        val Off = ModeStatus(active = false)
    }
}

object DndModes {
    /** Platform values of NotificationManager.INTERRUPTION_FILTER_*. */
    const val FILTER_UNKNOWN = 0
    const val FILTER_ALL = 1
    const val FILTER_PRIORITY = 2
    const val FILTER_NONE = 3
    const val FILTER_ALARMS = 4

    fun filterActive(filter: Int): Boolean = filter == FILTER_PRIORITY || filter == FILTER_NONE || filter == FILTER_ALARMS

    /** Plain Do Not Disturb as [filter] describes it, for phones that cannot tell which mode is on. */
    fun fromFilter(context: Context, filter: Int): ModeStatus = when (filter) {
        FILTER_PRIORITY -> ModeStatus(true, ModeKind.Dnd, defaultName(context, ModeKind.Dnd), filter = filter)
        FILTER_NONE -> ModeStatus(true, ModeKind.TotalSilence, defaultName(context, ModeKind.TotalSilence), filter = filter)
        FILTER_ALARMS -> ModeStatus(true, ModeKind.AlarmsOnly, defaultName(context, ModeKind.AlarmsOnly), filter = filter)
        else -> ModeStatus.Off
    }

    /** The default name of [kind], localized; the system's own name comes through [withName] when it has one. */
    fun defaultName(context: Context, kind: ModeKind): String = context.getString(defaultNameRes(kind))

    /** The default name's string resource for [kind]; the renderer resolves it. */
    @StringRes
    fun defaultNameRes(kind: ModeKind): Int = when (kind) {
        ModeKind.Dnd -> R.string.dnd_mode_dnd
        ModeKind.TotalSilence -> R.string.dnd_mode_total_silence
        ModeKind.AlarmsOnly -> R.string.dnd_mode_alarms_only
        ModeKind.Bedtime -> R.string.dnd_mode_bedtime
        ModeKind.Driving -> R.string.dnd_mode_driving
        ModeKind.Theater -> R.string.dnd_mode_theater
        ModeKind.Gaming -> R.string.dnd_mode_gaming
        ModeKind.Work -> R.string.dnd_mode_work
        ModeKind.Schedule -> R.string.dnd_mode_schedule
        ModeKind.Custom -> R.string.dnd_mode_custom
    }

    /**
     * Mode kind from its name, for phones without mode types (before Android 14) and maker-specific names ("Sleep",
     * "Drive", "Game mode", ...). Unknown is [ModeKind.Custom].
     */
    fun kindFromName(name: String): ModeKind {
        val n = name.lowercase()
        return when {
            n.contains("bedtime") || n.contains("sleep") || n.contains("night") -> ModeKind.Bedtime
            n.contains("driv") || n.contains("car mode") || n.contains("vehicle") -> ModeKind.Driving
            n.contains("theat") || n.contains("cinema") || n.contains("movie") -> ModeKind.Theater
            n.contains("game") || n.contains("gaming") || n.contains("immers") -> ModeKind.Gaming
            n.contains("work") || n.contains("office") || n.contains("meeting") || n.contains("focus") -> ModeKind.Work
            n.contains("schedul") || n.contains("calendar") || n.contains("event") -> ModeKind.Schedule
            n.contains("disturb") || n.contains("dnd") || n.contains("silent") -> ModeKind.Dnd
            else -> ModeKind.Custom
        }
    }

    /** Most specific mode wins: driving, then bedtime, then the rest; schedule and custom last. */
    fun rank(kind: ModeKind): Int = when (kind) {
        ModeKind.Driving -> 0
        ModeKind.Bedtime -> 1
        ModeKind.Theater -> 2
        ModeKind.Gaming -> 3
        ModeKind.Work -> 4
        ModeKind.Schedule -> 5
        ModeKind.Custom -> 6
        ModeKind.Dnd -> 7
        ModeKind.TotalSilence -> 8
        ModeKind.AlarmsOnly -> 9
    }

    fun pick(active: List<ModeStatus>): ModeStatus? = active.minByOrNull { rank(it.kind) }

    fun withName(context: Context, kind: ModeKind, name: String?): String =
        name?.trim().takeUnless { it.isNullOrEmpty() } ?: defaultName(context, kind)

    /** The detail line's string resource for [status]; the renderer resolves it. */
    @StringRes
    fun detailRes(status: ModeStatus): Int = when {
        status.fromRule -> R.string.dnd_detail_rule_on
        status.filter == FILTER_NONE -> R.string.dnd_detail_nothing
        status.filter == FILTER_ALARMS -> R.string.dnd_detail_alarms
        else -> R.string.dnd_detail_priority
    }
}
