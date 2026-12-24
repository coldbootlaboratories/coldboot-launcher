package coldboot.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import coldboot.launcher.model.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Discovers installed launchable activities across user profiles via LauncherApps
 * and emits updates automatically whenever packages are installed, removed, or changed.
 */
class InstalledAppsRepository(
    private val context: Context,
) {
    private val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
    private val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager

    fun observeInstalledApps(): Flow<List<AppEntry>> = callbackFlow {
        fun refreshAsync() {
            launch(Dispatchers.IO) {
                trySend(queryLaunchableAppsSync())
            }
        }

        val callback = object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String, user: UserHandle) = refreshAsync()

            override fun onPackageAdded(packageName: String, user: UserHandle) = refreshAsync()

            override fun onPackageChanged(packageName: String, user: UserHandle) = refreshAsync()

            override fun onPackagesAvailable(
                packageNames: Array<out String>,
                user: UserHandle,
                replacing: Boolean,
            ) = refreshAsync()

            override fun onPackagesUnavailable(
                packageNames: Array<out String>,
                user: UserHandle,
                replacing: Boolean,
            ) = refreshAsync()
        }

        // Explicitly bind callback to main Looper so registerCallback never crashes on a worker thread.
        val mainHandler = Handler(Looper.getMainLooper())
        val registered = runCatching {
            launcherApps.registerCallback(callback, mainHandler)
            true
        }.getOrDefault(false)

        trySend(queryLaunchableApps())

        awaitClose {
            if (registered) {
                runCatching { launcherApps.unregisterCallback(callback) }
            }
        }
    }

    private suspend fun queryLaunchableApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        queryLaunchableAppsSync()
    }

    private fun queryLaunchableAppsSync(): List<AppEntry> {
        val selfPackage = context.packageName
        val profiles = runCatching { userManager.userProfiles }.getOrDefault(listOf(Process.myUserHandle()))
        val entries = mutableListOf<AppEntry>()

        for (profile in profiles) {
            val activities = runCatching {
                launcherApps.getActivityList(null, profile)
            }.getOrDefault(emptyList())

            for (info in activities) {
                val component = info.componentName
                if (component.packageName == selfPackage) continue

                entries += AppEntry(
                    componentKey = AppEntry.keyFor(component.packageName, component.className),
                    packageName = component.packageName,
                    className = component.className,
                    defaultLabel = info.label?.toString()?.takeIf { it.isNotBlank() } ?: component.packageName,
                    userHandle = profile,
                )
            }
        }

        return entries
            .distinctBy { "${it.componentKey}:${it.userHandle?.hashCode() ?: 0}" }
            .sortedBy { it.defaultLabel.lowercase() }
    }

    fun launch(app: AppEntry): Boolean {
        val user = app.userHandle ?: Process.myUserHandle()
        val launchedViaApi = runCatching {
            launcherApps.startMainActivity(app.toComponentName(), user, null, null)
            true
        }.getOrDefault(false)

        if (launchedViaApi) return true

        val fallbackIntent = context.packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } ?: return false

        return runCatching {
            context.startActivity(fallbackIntent)
            true
        }.getOrDefault(false)
    }

    fun launchDefaultCamera(): Boolean {
        val intent = Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun launchDefaultDialer(): Boolean {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openClock(): Boolean {
        val alarmIntent = Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(alarmIntent); true }.getOrDefault(false)) return true

        val fallback = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR).apply {
            selector = Intent(Intent.ACTION_MAIN).addCategory("android.intent.category.APP_CLOCK")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(fallback); true }.getOrDefault(false)
    }

    fun openCalendar(): Boolean {
        val intent = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent); true }.getOrDefault(false)
    }

    fun openBatterySettings(): Boolean {
        val intent = Intent(Intent.ACTION_POWER_USAGE_SUMMARY).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent); true }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String): Boolean {
        val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = android.net.Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent); true }.getOrDefault(false)
    }

    fun requestUninstall(packageName: String): Boolean {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = android.net.Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent); true }.getOrDefault(false)
    }
}
