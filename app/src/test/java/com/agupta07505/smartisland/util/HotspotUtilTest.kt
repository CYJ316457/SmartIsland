/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.util

import org.junit.Assert.assertEquals
import org.junit.Test

class HotspotUtilTest {

    @Test
    fun subtitleRemovesOnlyDeviceCountsInBothLanguages() {
        listOf("已连接0个设备", "已连接1个设备", "已连接2个设备", "3台设备已连接",
            "没有设备连接", "连接设备：3", "0 devices connected", "1 device connected",
            "Active • 2 devices connected", "Connected devices: 3", "No devices connected")
            .forEach { assertEquals(it, "", HotspotUtil.cleanSubtitle(it)) }
        assertEquals("正在共享移动数据", HotspotUtil.cleanSubtitle("正在共享移动数据"))
        assertEquals("Sharing mobile data", HotspotUtil.cleanSubtitle("Sharing mobile data"))
        assertEquals("热点已开启", HotspotUtil.cleanSubtitle("热点已开启 • 已连接2个设备"))
        assertEquals("Sharing mobile data", HotspotUtil.cleanSubtitle("Sharing mobile data • 2 devices connected"))
    }

    @Test
    fun chineseDeviceCountsRemainIndependentOfDisplayLanguage() {
        assertEquals(0, HotspotUtil.parseDeviceCount("移动热点", "没有设备连接"))
        assertEquals(1, HotspotUtil.parseDeviceCount("移动热点", "1台设备已连接"))
        assertEquals(2, HotspotUtil.parseDeviceCount("热点", "已连接2个设备"))
        assertEquals(3, HotspotUtil.parseDeviceCount("热点", "连接设备：3"))
        assertEquals(0, HotspotUtil.parseDeviceCount("热点", "0台设备"))
    }

    @Test
    fun testParseDeviceCount_whenNoDevicesConnected_returnsZero() {
        assertEquals(0, HotspotUtil.parseDeviceCount("Mobile Hotspot", "Sharing mobile data"))
        assertEquals(0, HotspotUtil.parseDeviceCount("Hotspot active", null))
        assertEquals(0, HotspotUtil.parseDeviceCount("Mobile Hotspot", "No devices connected"))
        assertEquals(0, HotspotUtil.parseDeviceCount("Mobile Hotspot", "0 devices connected"))
        assertEquals(0, HotspotUtil.parseDeviceCount("Personal Hotspot", "Portable hotspot is on"))
    }

    @Test
    fun testParseDeviceCount_whenDevicesConnected_returnsCount() {
        assertEquals(1, HotspotUtil.parseDeviceCount("Mobile Hotspot", "1 device connected"))
        assertEquals(2, HotspotUtil.parseDeviceCount("Mobile Hotspot", "Active • 2 devices connected"))
        assertEquals(3, HotspotUtil.parseDeviceCount("Personal Hotspot", "Connected devices: 3"))
        assertEquals(1, HotspotUtil.parseDeviceCount("Hotspot", "1 connected"))
    }
}
