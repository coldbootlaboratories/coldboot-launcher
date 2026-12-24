package coldboot.launcher.model

import android.content.ComponentName
import android.os.UserHandle

/**
 * Represents a launchable app activity discovered via Android's LauncherApps API.
 */
data class AppEntry(
    val componentKey: String,
    val packageName: String,
    val className: String,
    val defaultLabel: String,
    val customLabel: String? = null,
    val userHandle: UserHandle? = null,
    val isPinned: Boolean = false,
    val isHidden: Boolean = false,
    val isMindful: Boolean = false,
    val groupId: String? = null,
) {
    val displayLabel: String
        get() = customLabel?.takeIf { it.isNotBlank() } ?: defaultLabel

    fun toComponentName(): ComponentName = ComponentName(packageName, className)

    companion object {
        fun keyFor(packageName: String, className: String): String = "$packageName/$className"
    }
}
