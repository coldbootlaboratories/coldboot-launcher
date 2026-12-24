package coldboot.launcher.model

/**
 * Single source of truth consumed by every ThemeRenderer and overlay.
 */
data class HomeState(
    val themeId: ThemeId = ThemeId.MINIMALIST,
    val tokens: ThemeTokens = ThemeTokens(),
    val behavior: LauncherBehavior = LauncherBehavior(),
    val scriptPad: ScriptPadConfig = ScriptPadConfig(),
    val focusStats: DailyFocusStats = DailyFocusStats(),
    val formattedTime: String = "00:00",
    val formattedDate: String = "",
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val groups: List<AppGroup> = emptyList(),
    val expandedGroupIds: Set<String> = emptySet(),
    val pinnedApps: List<AppEntry> = emptyList(),
    val recentApps: List<AppEntry> = emptyList(),
    val allApps: List<AppEntry> = emptyList(),
    val hiddenApps: List<AppEntry> = emptyList(),
    val swipeLeftApp: AppEntry? = null,
    val swipeRightApp: AppEntry? = null,
    val kanaBindings: Map<String, AppEntry> = emptyMap(),
    val kanaPracticeCounts: Map<String, Int> = emptyMap(),
) {
    /** Apps in the Frequented category (stored in pinnedApps for seamless backward compatibility). */
    val frequentedApps: List<AppEntry>
        get() = pinnedApps

    fun kanaForApp(componentKey: String): String? =
        kanaBindings.entries.firstOrNull { it.value.componentKey == componentKey }?.key

    fun resolvedGlyphFor(app: AppEntry): ScriptGlyph {
        val byKey = kanaBindings.entries.associate { (kana, entry) -> entry.componentKey to kana }
        return coldboot.launcher.data.HiraganaCatalog.resolveGlyphForApp(app, byKey)
    }
}

/**
 * Pure state-derivation helpers so filtering, grouping, alphabet indexing,
 * and search logic are deterministic and directly unit-testable.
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

    /**
     * Maps each present starting letter ('A'..'Z' or '#') to the first index in a sorted app list.
     */
    fun buildAlphabetIndex(sortedApps: List<AppEntry>): Map<Char, Int> {
        val index = linkedMapOf<Char, Int>()
        sortedApps.forEachIndexed { i, app ->
            val ch = app.displayLabel.trim().firstOrNull()?.uppercaseChar()
            val bucket = if (ch != null && ch in 'A'..'Z') ch else '#'
            if (bucket !in index) {
                index[bucket] = i
            }
        }
        return index
    }

    /**
     * Prepends a launched app key to the recent list, keeping at most [maxItems] unique entries.
     */
    fun recordRecentKey(
        currentKeys: List<String>,
        launchedKey: String,
        maxItems: Int = 4,
    ): List<String> {
        return (listOf(launchedKey) + currentKeys.filterNot { it == launchedKey }).take(maxItems)
    }
}
