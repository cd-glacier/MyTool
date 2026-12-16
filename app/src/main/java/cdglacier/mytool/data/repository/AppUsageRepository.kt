package cdglacier.mytool.data.repository

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

interface AppUsageRepository {
    fun hasUsageAccess(): Boolean
    suspend fun getLastUsedTimes(): Map<String, Long>
}

@Singleton
class AppUsageRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : AppUsageRepository {

    override fun hasUsageAccess(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName,
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    override suspend fun getLastUsedTimes(): Map<String, Long> = withContext(Dispatchers.IO) {
        if (!hasUsageAccess()) return@withContext emptyMap()
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val start = now - TimeUnit.DAYS.toMillis(30)
        usm.queryUsageStats(UsageStatsManager.INTERVAL_BEST, start, now)
            .orEmpty()
            .filter { it.lastTimeUsed > 0 }
            .groupBy { it.packageName }
            .mapValues { (_, stats) -> stats.maxOf { it.lastTimeUsed } }
    }
}
