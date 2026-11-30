/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 */

package com.agupta07505.smartisland.ui

import androidx.annotation.StringRes
import com.agupta07505.smartisland.R
import com.agupta07505.smartisland.model.IslandEvent

/** Translatable names for the event switches; [IslandEvent.id] and [IslandEvent.group] stay as keys. */
@StringRes
internal fun IslandEvent.labelRes(): Int = when (this) {
    IslandEvent.PLUGGED_IN -> R.string.ev_battery_plugged_in_label
    IslandEvent.PLUGGED_OUT -> R.string.ev_battery_plugged_out_label
    IslandEvent.FULLY_CHARGED -> R.string.ev_battery_full_label
    IslandEvent.LOW_BATTERY -> R.string.ev_battery_low_label
    IslandEvent.BATTERY_SAVER -> R.string.ev_battery_saver_label
    IslandEvent.WIFI -> R.string.ev_wifi_label
    IslandEvent.VPN -> R.string.ev_vpn_label
    IslandEvent.WIFI_DISCONNECTED -> R.string.ev_wifi_disconnected_label
    IslandEvent.VPN_DISCONNECTED -> R.string.ev_vpn_disconnected_label
    IslandEvent.BLUETOOTH -> R.string.ev_bluetooth_label
    IslandEvent.USB_CONNECTED -> R.string.ev_usb_connected_label
    IslandEvent.USB_DISCONNECTED -> R.string.ev_usb_disconnected_label
    IslandEvent.HEADPHONES_CONNECTED -> R.string.ev_headphones_connected_label
    IslandEvent.HEADPHONES_DISCONNECTED -> R.string.ev_headphones_disconnected_label
    IslandEvent.HOTSPOT -> R.string.ev_hotspot_label
    IslandEvent.CALL -> R.string.ev_call_label
    IslandEvent.MUSIC -> R.string.ev_music_label
    IslandEvent.NOTIFICATION -> R.string.ev_notification_label
    IslandEvent.NAVIGATION -> R.string.ev_navigation_label
    IslandEvent.LIVE_ACTIVITY -> R.string.ev_live_activity_label
    IslandEvent.DOWNLOAD -> R.string.ev_download_label
    IslandEvent.UPLOAD -> R.string.ev_upload_label
    IslandEvent.BACKUP -> R.string.ev_backup_label
    IslandEvent.FILE_COPY_MOVE -> R.string.ev_file_copy_move_label
    IslandEvent.FILE_DELETE -> R.string.ev_file_delete_label
    IslandEvent.APP_INSTALL -> R.string.ev_app_install_label
    IslandEvent.FLASHLIGHT -> R.string.ev_flashlight_label
    IslandEvent.SCREEN_RECORDING -> R.string.ev_screen_recording_label
    IslandEvent.AUDIO_RECORDING -> R.string.ev_audio_recording_label
    IslandEvent.TIMER -> R.string.ev_timer_label
    IslandEvent.STOPWATCH -> R.string.ev_stopwatch_label
    IslandEvent.FACE_UNLOCK -> R.string.ev_face_unlock_label
}

@StringRes
internal fun IslandEvent.shortLabelRes(): Int = when (this) {
    IslandEvent.PLUGGED_IN -> R.string.ev_battery_plugged_in_short
    IslandEvent.PLUGGED_OUT -> R.string.ev_battery_plugged_out_short
    IslandEvent.FULLY_CHARGED -> R.string.ev_battery_full_short
    IslandEvent.LOW_BATTERY -> R.string.ev_battery_low_short
    IslandEvent.BATTERY_SAVER -> R.string.ev_battery_saver_short
    IslandEvent.WIFI -> R.string.ev_wifi_short
    IslandEvent.VPN -> R.string.ev_vpn_short
    IslandEvent.WIFI_DISCONNECTED -> R.string.ev_wifi_disconnected_short
    IslandEvent.VPN_DISCONNECTED -> R.string.ev_vpn_disconnected_short
    IslandEvent.BLUETOOTH -> R.string.ev_bluetooth_short
    IslandEvent.USB_CONNECTED -> R.string.ev_usb_connected_short
    IslandEvent.USB_DISCONNECTED -> R.string.ev_usb_disconnected_short
    IslandEvent.HEADPHONES_CONNECTED -> R.string.ev_headphones_connected_short
    IslandEvent.HEADPHONES_DISCONNECTED -> R.string.ev_headphones_disconnected_short
    IslandEvent.HOTSPOT -> R.string.ev_hotspot_short
    IslandEvent.CALL -> R.string.ev_call_short
    IslandEvent.MUSIC -> R.string.ev_music_short
    IslandEvent.NOTIFICATION -> R.string.ev_notification_short
    IslandEvent.NAVIGATION -> R.string.ev_navigation_short
    IslandEvent.LIVE_ACTIVITY -> R.string.ev_live_activity_short
    IslandEvent.DOWNLOAD -> R.string.ev_download_short
    IslandEvent.UPLOAD -> R.string.ev_upload_short
    IslandEvent.BACKUP -> R.string.ev_backup_short
    IslandEvent.FILE_COPY_MOVE -> R.string.ev_file_copy_move_short
    IslandEvent.FILE_DELETE -> R.string.ev_file_delete_short
    IslandEvent.APP_INSTALL -> R.string.ev_app_install_short
    IslandEvent.FLASHLIGHT -> R.string.ev_flashlight_short
    IslandEvent.SCREEN_RECORDING -> R.string.ev_screen_recording_short
    IslandEvent.AUDIO_RECORDING -> R.string.ev_audio_recording_short
    IslandEvent.TIMER -> R.string.ev_timer_short
    IslandEvent.STOPWATCH -> R.string.ev_stopwatch_short
    IslandEvent.FACE_UNLOCK -> R.string.ev_face_unlock_short
}

@StringRes
internal fun eventGroupRes(group: String): Int = when (group) {
    "Power" -> R.string.ev_group_power
    "Connectivity" -> R.string.ev_group_connectivity
    "Activities" -> R.string.ev_group_activities
    else -> R.string.ev_group_activities
}
