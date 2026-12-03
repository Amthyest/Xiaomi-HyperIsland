package com.aakash.Xiaomihyperisland.util

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import java.lang.reflect.Method
import androidx.core.net.toUri

object XiaomiNotificationHelper {

    private const val FOCUS_PROVIDER_AUTHORITY = "miui.statusbar.notification.public"

    /**
     * Checks if the device's OS supports the Xiaomi Island feature.
     */
    fun isSupportIsland(): Boolean {
        return getSystemPropertyBoolean("persist.sys.feature.island", false)
    }

    /**
     * Returns the focus protocol version:
     * 1: OS1 (OS1 focus notification templates)
     * 2: OS2 (OS2 focus notification templates)
     * 3: OS3 (OS3 Hyper Island notification templates)
     * 0: Not supported or unknown
     */
    fun getFocusProtocolVersion(context: Context): Int {
        return try {
            Settings.System.getInt(
                context.contentResolver,
                "notification_focus_protocol", 0
            )
        } catch (e: Exception) {
            0
        }
    }

    private fun hasFocusProvider(context: Context): Boolean {
        return try {
            val pm = context.packageManager
            val providerInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.resolveContentProvider(
                    FOCUS_PROVIDER_AUTHORITY,
                    PackageManager.ComponentInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                pm.resolveContentProvider(FOCUS_PROVIDER_AUTHORITY, 0)
            }
            providerInfo != null
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Checks if the app has the "Focus Notification" permission enabled.
     * Note: This is an expensive operation and calls a ContentProvider.
     *
     * Returns false on OS versions prior to OS1 or non-Xiaomi devices without the provider.
     * On OS1, OS2, OS3 returns true if permission is granted, false if not.
     */
    fun hasFocusPermission(context: Context): Boolean {
        if (!hasFocusProvider(context)) return false
        var canShowFocus = false
        try {
            val uri = "content://$FOCUS_PROVIDER_AUTHORITY".toUri()
            val extras = Bundle()
            extras.putString("package", context.packageName)
            val bundle = context.contentResolver.call(uri, "canShowFocus", null, extras)
            if (bundle != null) {
                canShowFocus = bundle.getBoolean("canShowFocus", false)
            }
        } catch (_: Exception) {
            // Permission provider not found or failed
            canShowFocus = false
        }
        return canShowFocus
    }

    @SuppressLint("PrivateApi")
    private fun getSystemPropertyBoolean(key: String, defaultValue: Boolean): Boolean {
        return try {
            val clazz = Class.forName("android.os.SystemProperties")
            val method: Method = clazz.getDeclaredMethod("getBoolean", String::class.java, Boolean::class.javaPrimitiveType)
            val result = method.invoke(null, key, false)
            result as? Boolean ?: defaultValue
        } catch (_: Exception) {
            defaultValue
        }
    }
}
