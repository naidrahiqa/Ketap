package io.github.naidrahiqa.ketap

import android.app.AppOpsManager
import android.content.Context
import android.os.Process
import android.os.UserManager

enum class Access {
    Locked,
    Denied,
    Granted,
    Failed,
}

fun accessState(unlocked: Boolean, allowed: Boolean) =
    when {
        !unlocked -> Access.Locked
        allowed -> Access.Granted
        else -> Access.Denied
    }

@Suppress("DEPRECATION")
fun Context.access(): Access =
    try {
        val mode =
            getSystemService(AppOpsManager::class.java)
                .checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), packageName)
        accessState(
            getSystemService(UserManager::class.java).isUserUnlocked,
            mode == AppOpsManager.MODE_ALLOWED,
        )
    } catch (_: Exception) {
        Access.Failed
    }
