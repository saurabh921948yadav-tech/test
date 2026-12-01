package com.example.system

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.provider.Settings
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppScreenUsageItem(
    val packageName: String,
    val appLabel: String,
    val minutesUsed: Int
)

data class DeviceUsageSnapshot(
    val permissionGranted: Boolean,
    val totalMinutesToday: Int,
    val topApps: List<AppScreenUsageItem>
)

class ScreenTimeStatsProvider(private val context: Context) {

    fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun createUsageAccessSettingsIntent(): Intent {
        return Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    suspend fun queryTodayUsage(): DeviceUsageSnapshot = withContext(Dispatchers.IO) {
        val granted = hasUsageStatsPermission()
        if (!granted) {
            return@withContext DeviceUsageSnapshot(
                permissionGranted = false,
                totalMinutesToday = 0,
                topApps = emptyList()
            )
        }

        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return@withContext DeviceUsageSnapshot(true, 0, emptyList())

        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val now = System.currentTimeMillis()

        val statsMap = runCatching {
            usm.queryAndAggregateUsageStats(startOfDay, now)
        }.getOrDefault(emptyMap())

        val pm = context.packageManager
        val items = statsMap.values
            .filter { it.totalTimeInForeground >= 60_000L && it.packageName != context.packageName }
            .map { stat ->
                val label = runCatching {
                    val info = pm.getApplicationInfo(stat.packageName, 0)
                    pm.getApplicationLabel(info).toString()
                }.getOrElse {
                    stat.packageName.substringAfterLast('.').replaceFirstChar { c -> c.uppercase() }
                }
                AppScreenUsageItem(
                    packageName = stat.packageName,
                    appLabel = label,
                    minutesUsed = (stat.totalTimeInForeground / 60_000L).toInt()
                )
            }
            .sortedByDescending { it.minutesUsed }
            .take(10)

        val totalMin = items.sumOf { it.minutesUsed }
        DeviceUsageSnapshot(
            permissionGranted = true,
            totalMinutesToday = totalMin,
            topApps = items
        )
    }
}
