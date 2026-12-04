/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */
package com.agupta07505.smartisland.util

import android.app.Notification
import android.app.PendingIntent
import android.os.Bundle
import com.agupta07505.smartisland.model.IslandNotificationAction
import com.agupta07505.smartisland.R
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class CallStyleLabelsTest {
    @Suppress("DEPRECATION")
    private fun notification(intents: Map<String, PendingIntent>): Notification {
        val extras = mockk<Bundle>()
        every { extras.getParcelable<PendingIntent>(any()) } answers { intents[firstArg<String>()] }
        return mockk<Notification>().also { it.extras = extras }
    }

    @Test
    fun missingCallButtonsUseInjectedLabelsAndKeepIntentIdentity() {
        val answer = mockk<PendingIntent>()
        val decline = mockk<PendingIntent>()
        val n = notification(mapOf("android.answerIntent" to answer, "android.declineIntent" to decline))
        val result = CallStyleExtras.withCallIntents(n, emptyList(), "接听", "拒接", "挂断")
        assertEquals(listOf("接听", "拒接"), result.map { it.title })
        assertEquals(listOf(CallActionRole.Answer, CallActionRole.HangUp), result.map { VoipCallDetector.classifyCallAction(it.title) })
        assertSame(answer, result[0].pendingIntent)
        assertSame(decline, result[1].pendingIntent)
        assertEquals(R.string.demo_answer, result[0].generatedTitleRes)
        assertEquals(R.string.demo_decline, result[1].generatedTitleRes)
    }

    @Test
    fun existingExternalActionsStayUntouchedAndHangupFallbackUsesCurrentLanguage() {
        val answer = IslandNotificationAction("Answer the call", mockk())
        val hangUp = mockk<PendingIntent>()
        val n = notification(mapOf("android.hangUpIntent" to hangUp))
        val result = CallStyleExtras.withCallIntents(n, listOf(answer), "接听", "拒接", "挂断")
        assertSame(answer, result[0])
        assertEquals(0, result[0].generatedTitleRes)
        assertEquals("挂断", result[1].title)
        assertSame(hangUp, result[1].pendingIntent)
    }
}
