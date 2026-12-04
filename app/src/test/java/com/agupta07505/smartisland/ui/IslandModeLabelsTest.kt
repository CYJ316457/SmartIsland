/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */
package com.agupta07505.smartisland.ui

import com.agupta07505.smartisland.R
import com.agupta07505.smartisland.model.IslandMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class IslandModeLabelsTest {
    @Test
    fun storedModesUseLocalizedLabelsWithoutChangingTheirKeys() {
        IslandMode.entries.filter { it != IslandMode.Empty }.forEach {
            assertNotEquals(it.name, R.string.l10n_unknown, historyModeLabelRes(it.name))
        }
        assertEquals(R.string.mode_incoming_call, historyModeLabelRes("IncomingCall"))
        assertEquals(R.string.mode_file_transfer, historyModeLabelRes("DownloadUpload"))
        assertEquals(R.string.ev_audio_recording_short, historyModeLabelRes("AudioRecording"))
        assertEquals(R.string.l10n_unknown, historyModeLabelRes("future_mode"))
    }
}
