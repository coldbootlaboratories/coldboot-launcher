package coldboot.launcher.model

/**
 * Single source of truth consumed by every ThemeRenderer and overlay.
 */
data class HomeState(
    val themeId: ThemeId = ThemeId.MINIMALIST,
    val tokens: ThemeTokens = ThemeTokens(),
    val behavior: LauncherBehavior = LauncherBehavior(),
    val formattedTime: String = "00:00",
    val formattedDate: String = "",
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val groups: List<AppGroup> = emptyList(),
    val expandedGroupIds: Set<String> = emptySet(),
    val pinnedApps: List<AppEntry> = emptyList(),
    val allApps: List<AppEntry> = emptyList(),
    val hiddenApps: List<AppEntry> = emptyList(),
    val swipeLeftApp: AppEntry? = null,
    val swipeRightApp: AppEntry? = null,
)

/**
 * Pure state-derivation helpers so filtering, grouping, and search logic
 * are deterministic and directly unit-testable.
 */
object HomeStateBuilder {
    fun buildGroups(
        allApps: List<AppEntry>,
        groupNames: Map<String, String>,
    ): List<AppGroup> {
        val visibleApps = allApps.filterNot { it.isHidden }
        return AppGroup.ORDERED_IDS.mapIndexed { index, groupId ->
            val name = groupNames[groupId]?.takeIf { it.isNotBlank() }
                ?: AppGroup.DEFAULT_NAMES.getValue(groupId)
            AppGroup(
                id = groupId,
                name = name,
                code = "CORE · ${index + 1}",
                apps = visibleApps
                    .filter { it.groupId == groupId }
                    .sortedBy { it.displayLabel.lowercase() },
            )
        }
    }

    fun filterDrawerApps(
        allApps: List<AppEntry>,
        query: String,
    ): List<AppEntry> {
        val trimmed = query.trim().lowercase()
        return allApps
            .filterNot { it.isHidden }
            .filter { app ->
                trimmed.isEmpty() ||
                    app.displayLabel.lowercase().contains(trimmed) ||
                    app.defaultLabel.lowercase().contains(trimmed)
            }
            .sortedBy { it.displayLabel.lowercase() }
    }

    /**
     * Returns the single matching app when auto-launch is enabled and the user has typed
     * a non-empty search query that narrows down to exactly one app.
     */
    fun resolveAutoLaunchTarget(
        filteredApps: List<AppEntry>,
        query: String,
        autoLaunchEnabled: Boolean,
    ): AppEntry? {
        if (!autoLaunchEnabled) return null
        if (query.trim().length < 2) return null
        return filteredApps.singleOrNull()
    }
}
