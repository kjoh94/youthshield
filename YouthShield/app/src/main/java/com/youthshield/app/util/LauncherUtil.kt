package com.youthshield.app.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

object LauncherUtil {
    fun setIconVisible(context: Context, visible: Boolean) {
        val componentName = ComponentName(
            context.packageName,
            "com.youthshield.app.LauncherAlias"
        )
        val newState = if (visible) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        context.packageManager.setComponentEnabledSetting(
            componentName,
            newState,
            PackageManager.DONT_KILL_APP
        )
    }
}
