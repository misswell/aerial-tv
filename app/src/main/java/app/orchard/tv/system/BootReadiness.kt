package app.orchard.tv.system

import android.content.Context
import android.os.SystemClock
import androidx.core.content.edit

/**
 * Records that the system finished booting, so the custom cold-boot startup list can wait for
 * Aerial's Home instead of racing the firmware's own boot activities.
 */
object BootReadiness {
    private const val PREFS = "system"
    private const val KEY_COMPLETED_ELAPSED = "boot_completed_elapsed"
    private const val KEY_COMPLETED_BOOT_ID = "boot_completed_boot_id"

    @Volatile private var completedAt = 0L

    fun noteCompleted(context: Context) {
        completedAt = SystemClock.elapsedRealtime()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit(commit = true) {
            putLong(KEY_COMPLETED_ELAPSED, completedAt)
            putString(KEY_COMPLETED_BOOT_ID, BootOpen.BOOT_ID)
        }
        DiagLog.i("startup: system boot completed")
    }

    fun completedThisBoot(context: Context): Boolean {
        if (completedAt > 0) return true
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val elapsed = prefs.getLong(KEY_COMPLETED_ELAPSED, -1L)
        if (elapsed !in 0..SystemClock.elapsedRealtime()) return false
        val savedBoot = prefs.getString(KEY_COMPLETED_BOOT_ID, null)
        val currentBoot = BootOpen.BOOT_ID
        return savedBoot == null || currentBoot == null || savedBoot == currentBoot
    }
}
