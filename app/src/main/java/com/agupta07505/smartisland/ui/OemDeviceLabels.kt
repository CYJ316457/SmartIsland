/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 */

package com.agupta07505.smartisland.ui

import androidx.annotation.StringRes
import com.agupta07505.smartisland.R
import com.agupta07505.smartisland.util.OemDeviceType

/** 展示标签与保存到设置中的枚举名分离。 */
@StringRes
internal fun OemDeviceType.displayNameRes(): Int = when (this) {
    OemDeviceType.AUTO -> R.string.l10n_oem_auto
    OemDeviceType.SAMSUNG -> R.string.l10n_oem_samsung
    OemDeviceType.XIAOMI_REDMI_POCO -> R.string.l10n_oem_xiaomi_redmi_poco
    OemDeviceType.VIVO_IQOO -> R.string.l10n_oem_vivo_iqoo
    OemDeviceType.REALME_OPPO_ONEPLUS -> R.string.l10n_oem_realme_oppo_oneplus
    OemDeviceType.GOOGLE_PIXEL -> R.string.l10n_oem_google_pixel
    OemDeviceType.HUAWEI_HONOR -> R.string.l10n_oem_huawei_honor
    OemDeviceType.MOTOROLA -> R.string.l10n_oem_motorola
    OemDeviceType.TRANSSION -> R.string.l10n_oem_transsion
    OemDeviceType.NUBIA -> R.string.l10n_oem_nubia
    OemDeviceType.GENERIC -> R.string.l10n_oem_generic
}
