package com.cartapostres.ar.ar

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import com.google.ar.core.ArCoreApk

enum class ArSupportStatus {
    SUPPORTED_INSTALLED,
    SUPPORTED_NEEDS_INSTALL,
    UNSUPPORTED
}

object ArAvailabilityHelper {

    fun checkArCoreAvailability(context: Context): ArSupportStatus {
        return try {
            when (ArCoreApk.getInstance().checkAvailability(context)) {
                ArCoreApk.Availability.SUPPORTED_INSTALLED -> ArSupportStatus.SUPPORTED_INSTALLED
                ArCoreApk.Availability.SUPPORTED_APK_TOO_OLD,
                ArCoreApk.Availability.SUPPORTED_NOT_INSTALLED -> ArSupportStatus.SUPPORTED_NEEDS_INSTALL
                else -> ArSupportStatus.UNSUPPORTED
            }
        } catch (_: Throwable) {
            ArSupportStatus.UNSUPPORTED
        }
    }

    fun assetExists(context: Context, assetPath: String): Boolean {
        return try {
            context.assets.open(assetPath).use { true }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Feedback háptico táctil al anclar o reposicionar el plato sobre la mesa real.
     */
    fun triggerPlacementHaptic(context: Context, view: View? = null) {
        view?.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator?.vibrate(
                VibrationEffect.createOneShot(32L, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } catch (_: Throwable) {
            // Ignorar si el dispositivo carece de motor háptico
        }
    }
}
