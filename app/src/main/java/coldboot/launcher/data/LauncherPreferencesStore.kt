package coldboot.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import coldboot.launcher.model.AppGroup
import coldboot.launcher.model.FontStyleId
import coldboot.launcher.model.LauncherBehavior
import coldboot.launcher.model.ListAlignment
import coldboot.launcher.model.PaletteId
import coldboot.launcher.model.TextScaleOption
import coldboot.launcher.model.ThemeId
import coldboot.launcher.model.ThemeTokens
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.coldbootDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "coldboot_launcher_prefs",
)

data class PersistedLauncherPrefs(
    val themeId: ThemeId = ThemeId.MINIMALIST,
    val tokens: ThemeTokens = ThemeTokens(),
    val behavior: LauncherBehavior = LauncherBehavior(),
    val pinnedKeys: Set<String> = emptySet(),
    val hiddenKeys: Set<String> = emptySet(),
    val mindfulKeys: Set<String> = emptySet(),
    val customLabels: Map<String, String> = emptyMap(),
    val groupAssignments: Map<String, String> = emptyMap(),
    val groupNames: Map<String, String> = AppGroup.DEFAULT_NAMES,
)

/**
 * Local-only DataStore persistence for theme choices, typography, mindful delay,
 * swipe shortcuts, pinned/hidden apps, custom labels, and group assignments.
 */
class LauncherPreferencesStore(
    private val context: Context,
) {
    private object Keys {
        val THEME_ID = stringPreferencesKey("theme_id")
        val PALETTE_ID = stringPreferencesKey("palette_id")
        val SCANLINE_OPACITY = floatPreferencesKey("scanline_opacity")
        val USE_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
        val JP_HEADERS = booleanPreferencesKey("jp_headers")
        val FONT_STYLE = stringPreferencesKey("font_style")
        val LIST_ALIGNMENT = stringPreferencesKey("list_alignment")
        val TEXT_SCALE = stringPreferencesKey("text_scale")

        val MINDFUL_DELAY_SECONDS = intPreferencesKey("mindful_delay_seconds")
        val AUTO_LAUNCH_SINGLE = booleanPreferencesKey("auto_launch_single")
        val SWIPE_LEFT_KEY = stringPreferencesKey("swipe_left_key")
        val SWIPE_RIGHT_KEY = stringPreferencesKey("swipe_right_key")

        val PINNED_KEYS = stringSetPreferencesKey("pinned_keys")
        val HIDDEN_KEYS = stringSetPreferencesKey("hidden_keys")
        val MINDFUL_KEYS = stringSetPreferencesKey("mindful_keys")
        val CUSTOM_LABELS = stringSetPreferencesKey("custom_labels")
        val GROUP_ASSIGNMENTS = stringSetPreferencesKey("group_assignments")
        val GROUP_NAMES = stringSetPreferencesKey("group_names")
    }

    val prefsFlow: Flow<PersistedLauncherPrefs> = context.coldbootDataStore.data.map { prefs ->
        val storedGroupNames = decodeMap(prefs[Keys.GROUP_NAMES].orEmpty())
        PersistedLauncherPrefs(
            themeId = ThemeId.fromKey(prefs[Keys.THEME_ID]),
            tokens = ThemeTokens(
                paletteId = PaletteId.fromKey(prefs[Keys.PALETTE_ID]),
                scanlineOpacity = (prefs[Keys.SCANLINE_OPACITY] ?: 0.35f).coerceIn(0f, 0.7f),
                use24hClock = prefs[Keys.USE_24H_CLOCK] ?: true,
                jpHeaders = prefs[Keys.JP_HEADERS] ?: true,
                fontStyle = FontStyleId.fromKey(prefs[Keys.FONT_STYLE]),
                listAlignment = ListAlignment.fromKey(prefs[Keys.LIST_ALIGNMENT]),
                textScale = TextScaleOption.fromKey(prefs[Keys.TEXT_SCALE]),
            ),
            behavior = LauncherBehavior(
                mindfulDelaySeconds = (prefs[Keys.MINDFUL_DELAY_SECONDS] ?: 5).coerceIn(3, 15),
                autoLaunchSingleMatch = prefs[Keys.AUTO_LAUNCH_SINGLE] ?: true,
                swipeLeftAppKey = prefs[Keys.SWIPE_LEFT_KEY]?.takeIf { it.isNotBlank() },
                swipeRightAppKey = prefs[Keys.SWIPE_RIGHT_KEY]?.takeIf { it.isNotBlank() },
            ),
            pinnedKeys = prefs[Keys.PINNED_KEYS].orEmpty(),
            hiddenKeys = prefs[Keys.HIDDEN_KEYS].orEmpty(),
            mindfulKeys = prefs[Keys.MINDFUL_KEYS].orEmpty(),
            customLabels = decodeMap(prefs[Keys.CUSTOM_LABELS].orEmpty()),
            groupAssignments = decodeMap(prefs[Keys.GROUP_ASSIGNMENTS].orEmpty()),
            groupNames = AppGroup.DEFAULT_NAMES + storedGroupNames,
        )
    }

    suspend fun setTheme(themeId: ThemeId) {
        context.coldbootDataStore.edit { it[Keys.THEME_ID] = themeId.storageKey }
    }

    suspend fun setPalette(paletteId: PaletteId) {
        context.coldbootDataStore.edit { it[Keys.PALETTE_ID] = paletteId.storageKey }
    }

    suspend fun setScanlineOpacity(opacity: Float) {
        context.coldbootDataStore.edit { it[Keys.SCANLINE_OPACITY] = opacity.coerceIn(0f, 0.7f) }
    }

    suspend fun setUse24hClock(use24h: Boolean) {
        context.coldbootDataStore.edit { it[Keys.USE_24H_CLOCK] = use24h }
    }

    suspend fun setJpHeaders(enabled: Boolean) {
        context.coldbootDataStore.edit { it[Keys.JP_HEADERS] = enabled }
    }

    suspend fun setFontStyle(fontStyle: FontStyleId) {
        context.coldbootDataStore.edit { it[Keys.FONT_STYLE] = fontStyle.storageKey }
    }

    suspend fun setListAlignment(alignment: ListAlignment) {
        context.coldbootDataStore.edit { it[Keys.LIST_ALIGNMENT] = alignment.storageKey }
    }

    suspend fun setTextScale(scale: TextScaleOption) {
        context.coldbootDataStore.edit { it[Keys.TEXT_SCALE] = scale.storageKey }
    }

    suspend fun setMindfulDelaySeconds(seconds: Int) {
        context.coldbootDataStore.edit { it[Keys.MINDFUL_DELAY_SECONDS] = seconds.coerceIn(3, 15) }
    }

    suspend fun setAutoLaunchSingleMatch(enabled: Boolean) {
        context.coldbootDataStore.edit { it[Keys.AUTO_LAUNCH_SINGLE] = enabled }
    }

    suspend fun setSwipeLeftApp(componentKey: String?) {
        context.coldbootDataStore.edit { prefs ->
            if (componentKey.isNullOrBlank()) prefs.remove(Keys.SWIPE_LEFT_KEY)
            else prefs[Keys.SWIPE_LEFT_KEY] = componentKey
        }
    }

    suspend fun setSwipeRightApp(componentKey: String?) {
        context.coldbootDataStore.edit { prefs ->
            if (componentKey.isNullOrBlank()) prefs.remove(Keys.SWIPE_RIGHT_KEY)
            else prefs[Keys.SWIPE_RIGHT_KEY] = componentKey
        }
    }

    suspend fun togglePinned(componentKey: String) {
        context.coldbootDataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_KEYS].orEmpty().toMutableSet()
            if (!current.add(componentKey)) current.remove(componentKey)
            prefs[Keys.PINNED_KEYS] = current
        }
    }

    suspend fun toggleHidden(componentKey: String) {
        context.coldbootDataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_KEYS].orEmpty().toMutableSet()
            if (!current.add(componentKey)) current.remove(componentKey)
            prefs[Keys.HIDDEN_KEYS] = current
        }
    }

    suspend fun toggleMindful(componentKey: String) {
        context.coldbootDataStore.edit { prefs ->
            val current = prefs[Keys.MINDFUL_KEYS].orEmpty().toMutableSet()
            if (!current.add(componentKey)) current.remove(componentKey)
            prefs[Keys.MINDFUL_KEYS] = current
        }
    }

    suspend fun setCustomLabel(componentKey: String, label: String?) {
        context.coldbootDataStore.edit { prefs ->
            val map = decodeMap(prefs[Keys.CUSTOM_LABELS].orEmpty()).toMutableMap()
            val cleaned = label?.trim().orEmpty()
            if (cleaned.isEmpty()) map.remove(componentKey) else map[componentKey] = cleaned
            prefs[Keys.CUSTOM_LABELS] = encodeMap(map)
        }
    }

    suspend fun assignAppToGroup(componentKey: String, groupId: String?) {
        context.coldbootDataStore.edit { prefs ->
            val map = decodeMap(prefs[Keys.GROUP_ASSIGNMENTS].orEmpty()).toMutableMap()
            if (groupId.isNullOrBlank()) map.remove(componentKey) else map[componentKey] = groupId
            prefs[Keys.GROUP_ASSIGNMENTS] = encodeMap(map)
        }
    }

    suspend fun renameGroup(groupId: String, name: String) {
        context.coldbootDataStore.edit { prefs ->
            val map = decodeMap(prefs[Keys.GROUP_NAMES].orEmpty()).toMutableMap()
            val cleaned = name.trim()
            if (cleaned.isEmpty()) map.remove(groupId) else map[groupId] = cleaned
            prefs[Keys.GROUP_NAMES] = encodeMap(map)
        }
    }

    companion object {
        private const val DELIMITER = "\u001F"

        internal fun encodeMap(map: Map<String, String>): Set<String> =
            map.entries.map { (k, v) -> "$k$DELIMITER$v" }.toSet()

        internal fun decodeMap(encoded: Set<String>): Map<String, String> =
            encoded.mapNotNull { item ->
                val idx = item.indexOf(DELIMITER)
                if (idx <= 0) null else item.substring(0, idx) to item.substring(idx + 1)
            }.toMap()
    }
}
