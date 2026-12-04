/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.model

import androidx.annotation.StringRes
import com.agupta07505.smartisland.R

/** Where a transfer card is in its life; shown as the badge on the expanded card. [badgeRes] 0 = no badge. */
enum class TransferState(@StringRes val badgeRes: Int) {
    ACTIVE(0),
    PAUSED(R.string.transfer_state_paused),
    WAITING(R.string.transfer_state_waiting),
    FAILED(R.string.transfer_state_failed),
    COMPLETE(R.string.transfer_state_done)
}
