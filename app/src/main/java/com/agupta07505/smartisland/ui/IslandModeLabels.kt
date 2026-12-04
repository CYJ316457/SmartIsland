/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.ui

import androidx.annotation.StringRes
import com.agupta07505.smartisland.R
import com.agupta07505.smartisland.model.IslandMode

/** 历史库保存稳定的模式标识，展示时才解析当前语言。 */
@StringRes
internal fun historyModeLabelRes(value: String): Int = when (IslandMode.entries.firstOrNull { it.name == value }) {
    IslandMode.Notification -> R.string.mode_notification
    IslandMode.IncomingCall -> R.string.mode_incoming_call
    IslandMode.Music -> R.string.mode_music_player
    IslandMode.Battery -> R.string.mode_battery_charge
    IslandMode.LiveActivity -> R.string.mode_live_activity
    IslandMode.Navigation -> R.string.mode_turn_navigation
    IslandMode.DownloadUpload -> R.string.mode_file_transfer
    IslandMode.Hotspot -> R.string.mode_hotspot_share
    IslandMode.Bluetooth -> R.string.mode_bluetooth
    IslandMode.Flashlight -> R.string.mode_flashlight
    IslandMode.ScreenRecording -> R.string.mode_screen_recording
    IslandMode.AudioRecording -> R.string.ev_audio_recording_short
    IslandMode.Timer -> R.string.mode_timer
    IslandMode.Stopwatch -> R.string.mode_stopwatch
    IslandMode.Empty, null -> R.string.l10n_unknown
}
