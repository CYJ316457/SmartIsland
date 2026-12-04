/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */
package com.agupta07505.smartisland.util

import android.content.Context
import com.agupta07505.smartisland.R
import com.agupta07505.smartisland.data.SmartIslandNotificationRepository
import com.agupta07505.smartisland.data.SmartIslandSettings
import com.agupta07505.smartisland.model.IslandMode
import com.agupta07505.smartisland.model.IslandNotification
import com.agupta07505.smartisland.model.IslandNotificationAction
import com.agupta07505.smartisland.service.SystemEventReceiver
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GeneratedCardLocalizationTest {
    @Test
    fun refreshingOnlyReplacesOwnedTextAndNeverRestoresDismissedCards() {
        val context = mockk<Context>(relaxed = true)
        every { context.getString(any()) } answers { "译文${firstArg<Int>()}" }
        every { context.getSystemService(any<String>()) } returns null
        val repository = SmartIslandNotificationRepository()
        val scope = CoroutineScope(Dispatchers.Unconfined)
        val receiver = SystemEventReceiver(repository)
        val connectivity = ConnectivityEventMonitor(context, scope, repository) { SmartIslandSettings.Default }
        val wired = WiredDeviceEventMonitor(context, scope, repository) { SmartIslandSettings.Default }
        val transfer = TransferSpeedMonitor(context, scope, repository) { true }
        val actions = listOf(IslandNotificationAction("原始外部动作", mockk()))
        val original = IslandNotification(packageName = "com.android.systemui", appName = "System",
            title = "真实设备名", text = "Old status", timeMillis = 123456L, progress = 42,
            actionIntents = actions, mode = IslandMode.Bluetooth)
        val cards = listOf(
            original.copy(key = "system_battery", category = "battery_low", mode = IslandMode.Battery),
            original.copy(key = "system_bluetooth"), original.copy(key = "system_wifi"),
            original.copy(key = "system_usb", category = "usb_connected"),
            original.copy(key = "system_net_download", mode = IslandMode.DownloadUpload, isEstimatedTransfer = true),
            original.copy(key = "external", packageName = "third.party")
        )
        cards.forEach { repository.postNotification(it) }
        fun refresh() {
            receiver.refreshLabels(context)
            connectivity.refreshLabels()
            wired.refreshLabels()
            transfer.refreshLabels()
        }
        refresh()
        val refreshed = repository.notifications.value.associateBy { it.key }
        assertEquals(cards.size, refreshed.size)
        cards.forEach { before ->
            val after = refreshed.getValue(before.key)
            assertEquals(before.timeMillis, after.timeMillis)
            assertEquals(before.progress, after.progress)
            assertSame(before.actionIntents, after.actionIntents)
            if (before.key !in listOf("system_battery", "system_net_download")) assertEquals(before.title, after.title)
        }
        assertEquals("译文${R.string.expanded_battery_low}", refreshed.getValue("system_battery").title)
        assertSame(cards.last(), refreshed.getValue("external"))
        repository.removeAllNotifications()
        refresh()
        assertTrue(repository.notifications.value.isEmpty())
    }
}
