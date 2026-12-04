/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.model

import androidx.annotation.StringRes
import com.agupta07505.smartisland.R

/**
 * What a progress card (IslandMode.DownloadUpload) is doing. Each kind has its own Home switch and wording on the
 * card; `pointsUp` picks the arrow direction of the transfer glyph. [badgeRes] / [fallbackTitleRes] are string
 * resources; the renderer resolves them.
 */
enum class TransferKind(
    val pointsUp: Boolean,
    @StringRes val badgeRes: Int,
    @StringRes val fallbackTitleRes: Int
) {
    DOWNLOAD(false, R.string.transfer_kind_downloading, R.string.transfer_title_downloading_file),
    UPLOAD(true, R.string.transfer_kind_uploading, R.string.transfer_title_uploading_file),
    BACKUP(true, R.string.transfer_kind_backing_up, R.string.transfer_title_backing_up),
    COPY_MOVE(false, R.string.transfer_kind_copying, R.string.transfer_title_copying_files),
    DELETE(false, R.string.transfer_kind_deleting, R.string.transfer_title_deleting_files),
    INSTALL(false, R.string.transfer_kind_installing, R.string.transfer_title_installing_app)
}
