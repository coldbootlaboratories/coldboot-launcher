package coldboot.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import coldboot.launcher.model.AppGroup
import coldboot.launcher.model.DailyFocusStats
import coldboot.launcher.model.FontStyleId
import coldboot.launcher.model.HomeStateBuilder
import coldboot.launcher.model.LauncherBehavior
import coldboot.launcher.model.ListAlignment
import coldboot.launcher.model.PaletteId
import coldboot.launcher.model.ScriptPadConfig
import coldboot.launcher.model.TextScaleOption
import coldboot.launcher.model.ThemeId
import coldboot.launcher.model.ThemeTokens
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.LocalDate

private val Context.coldbootDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "coldboot_launcher_prefs",
)

data class PersistedLauncherPrefs(
    val themeId: ThemeId = ThemeId.MINIMALIST,
    val tokens: ThemeTokens = ThemeTokens(),
    val behavior: LauncherBehavior = LauncherBehavior(),
    val scriptPad: ScriptPadConfig = ScriptPadConfig(),
    val focusStats: DailyFocusStats = DailyFocusStats(),
    val recentKeys: List<String> = emptyList(),
    val pinnedKeys: Set<String> = emptySet(),
    val hiddenKeys: Set<String> = emptySet(),
    val mindfulKeys: Set<String> = emptySet(),
    val customLabels: Map<String, String> = emptyMap(),
    val groupAssignments: Map<String, String> = emptyMap(),
    val groupNames: Map<String, String> = AppGroup.DEFAULT_NAMES,
    val kanaBindings: Map<String, String> = emptyMap(),
    val kanaPracticeCounts: Map<String, Int> = emptyMap(),
)

/**
 * Local-only DataStore persistence for theme choices, typography, mindful delay,
 * Script Pad Kana bindings & practice stats, local focus stats, recent apps,
 * swipe shortcuts, pinned/hidden apps, custom labels, group assignments, and JSON backup/restore.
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
        val DAILY_INTENTION = stringPreferencesKey("daily_intention")

        val SCRIPT_PAD_ENABLED = booleanPreferencesKey("script_pad_enabled")
        val SCRIPT_PAD_DRAW_ON_HOME = booleanPreferencesKey("script_pad_draw_on_home")
        val SCRIPT_PAD_SHOW_HINTS = booleanPreferencesKey("script_pad_show_hints")
        val SCRIPT_PAD_AUDIO = booleanPreferencesKey("script_pad_audio")
        val SCRIPT_PAD_QUIZ_MODE = booleanPreferencesKey("script_pad_quiz_mode")
        val KANA_BINDINGS = stringSetPreferencesKey("kana_bindings")
        val KANA_PRACTICE_COUNTS = stringSetPreferencesKey("kana_practice_counts")

        val STATS_DATE_ISO = stringPreferencesKey("stats_date_iso")
        val DISTRACTIONS_SAVED = intPreferencesKey("distractions_saved")
        val LAUNCHES_BY_APP = stringSetPreferencesKey("launches_by_app")
        val RECENT_KEYS = stringPreferencesKey("recent_keys")

        val PINNED_KEYS = stringSetPreferencesKey("pinned_keys")
        val HIDDEN_KEYS = stringSetPreferencesKey("hidden_keys")
        val MINDFUL_KEYS = stringSetPreferencesKey("mindful_keys")
        val CUSTOM_LABELS = stringSetPreferencesKey("custom_labels")
        val GROUP_ASSIGNMENTS = stringSetPreferencesKey("group_assignments")
        val GROUP_NAMES = stringSetPreferencesKey("group_names")
    }

    val prefsFlow: Flow<PersistedLauncherPrefs> = context.coldbootDataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs ->
        val todayIso = LocalDate.now().toString()
        val storedDate = prefs[Keys.STATS_DATE_ISO]
        val isToday = storedDate == todayIso

        val storedGroupNames = decodeMap(prefs[Keys.GROUP_NAMES].orEmpty())
        val rawLaunches = if (isToday) {
            decodeMap(prefs[Keys.LAUNCHES_BY_APP].orEmpty())
                .mapNotNull { (k, v) -> v.toIntOrNull()?.let { k to it } }
                .toMap()
        } else {
            emptyMap()
        }
        val practiceCounts = decodeMap(prefs[Keys.KANA_PRACTICE_COUNTS].orEmpty())
            .mapNotNull { (k, v) -> v.toIntOrNull()?.let { k to it } }
            .toMap()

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
                dailyIntention = prefs[Keys.DAILY_INTENTION].orEmpty(),
            ),
            scriptPad = ScriptPadConfig(
                enabled = prefs[Keys.SCRIPT_PAD_ENABLED] ?: true,
                drawOnHome = prefs[Keys.SCRIPT_PAD_DRAW_ON_HOME] ?: false,
                showHints = prefs[Keys.SCRIPT_PAD_SHOW_HINTS] ?: true,
                audioEnabled = prefs[Keys.SCRIPT_PAD_AUDIO] ?: true,
                quizMode = prefs[Keys.SCRIPT_PAD_QUIZ_MODE] ?: false,
            ),
            focusStats = DailyFocusStats(
                dateIso = todayIso,
                distractionsSavedToday = if (isToday) (prefs[Keys.DISTRACTIONS_SAVED] ?: 0) else 0,
                launchesByAppKey = rawLaunches,
            ),
            recentKeys = prefs[Keys.RECENT_KEYS]
                ?.split(DELIMITER)
                ?.filter { it.isNotBlank() }
                .orEmpty(),
            pinnedKeys = prefs[Keys.PINNED_KEYS].orEmpty(),
            hiddenKeys = prefs[Keys.HIDDEN_KEYS].orEmpty(),
            mindfulKeys = prefs[Keys.MINDFUL_KEYS].orEmpty(),
            customLabels = decodeMap(prefs[Keys.CUSTOM_LABELS].orEmpty()),
            groupAssignments = decodeMap(prefs[Keys.GROUP_ASSIGNMENTS].orEmpty()),
            groupNames = AppGroup.DEFAULT_NAMES + storedGroupNames,
            kanaBindings = decodeMap(prefs[Keys.KANA_BINDINGS].orEmpty()),
            kanaPracticeCounts = practiceCounts,
        )
    }

    suspend fun exportBackupJson(): String {
        val current = prefsFlow.first()
        return LauncherBackupCodec.encode(current)
    }

    suspend fun importBackupJson(json: String): Result<Unit> {
        val decoded = LauncherBackupCodec.decode(json)
        val restored = decoded.getOrElse { return Result.failure(it) }
        context.coldbootDataStore.edit { prefs ->
            prefs[Keys.THEME_ID] = restored.themeId.storageKey
            prefs[Keys.PALETTE_ID] = restored.tokens.paletteId.storageKey
            prefs[Keys.SCANLINE_OPACITY] = restored.tokens.scanlineOpacity
            prefs[Keys.USE_24H_CLOCK] = restored.tokens.use24hClock
            prefs[Keys.JP_HEADERS] = restored.tokens.jpHeaders
            prefs[Keys.FONT_STYLE] = restored.tokens.fontStyle.storageKey
            prefs[Keys.LIST_ALIGNMENT] = restored.tokens.listAlignment.storageKey
            prefs[Keys.TEXT_SCALE] = restored.tokens.textScale.storageKey

            prefs[Keys.MINDFUL_DELAY_SECONDS] = restored.behavior.mindfulDelaySeconds
            prefs[Keys.AUTO_LAUNCH_SINGLE] = restored.behavior.autoLaunchSingleMatch
            if (restored.behavior.swipeLeftAppKey.isNullOrBlank()) prefs.remove(Keys.SWIPE_LEFT_KEY)
            else prefs[Keys.SWIPE_LEFT_KEY] = restored.behavior.swipeLeftAppKey
            if (restored.behavior.swipeRightAppKey.isNullOrBlank()) prefs.remove(Keys.SWIPE_RIGHT_KEY)
            else prefs[Keys.SWIPE_RIGHT_KEY] = restored.behavior.swipeRightAppKey
            prefs[Keys.DAILY_INTENTION] = restored.behavior.dailyIntention

            prefs[Keys.PINNED_KEYS] = restored.pinnedKeys
            prefs[Keys.HIDDEN_KEYS] = restored.hiddenKeys
            prefs[Keys.MINDFUL_KEYS] = restored.mindfulKeys
            prefs[Keys.CUSTOM_LABELS] = encodeMap(restored.customLabels)
            prefs[Keys.GROUP_ASSIGNMENTS] = encodeMap(restored.groupAssignments)
            prefs[Keys.GROUP_NAMES] = encodeMap(restored.groupNames)

            prefs[Keys.SCRIPT_PAD_ENABLED] = restored.scriptPad.enabled
            prefs[Keys.SCRIPT_PAD_DRAW_ON_HOME] = restored.scriptPad.drawOnHome
            prefs[Keys.SCRIPT_PAD_SHOW_HINTS] = restored.scriptPad.showHints
            prefs[Keys.SCRIPT_PAD_AUDIO] = restored.scriptPad.audioEnabled
            prefs[Keys.SCRIPT_PAD_QUIZ_MODE] = restored.scriptPad.quizMode
            prefs[Keys.KANA_BINDINGS] = encodeMap(restored.kanaBindings)
        }
        return Result.success(Unit)
    }

    suspend fun recordAppLaunch(componentKey: String) {
        val todayIso = LocalDate.now().toString()
        context.coldbootDataStore.edit { prefs ->
            // Update recents
            val existingRecent = prefs[Keys.RECENT_KEYS]
                ?.split(DELIMITER)
                ?.filter { it.isNotBlank() }
                .orEmpty()
            val updatedRecent = HomeStateBuilder.recordRecentKey(existingRecent, componentKey)
            prefs[Keys.RECENT_KEYS] = updatedRecent.joinToString(DELIMITER)

            // Update per-day launch counter
            val isToday = prefs[Keys.STATS_DATE_ISO] == todayIso
            val map = if (isToday) {
                decodeMap(prefs[Keys.LAUNCHES_BY_APP].orEmpty()).toMutableMap()
            } else {
                prefs[Keys.STATS_DATE_ISO] = todayIso
                prefs[Keys.DISTRACTIONS_SAVED] = 0
                mutableMapOf()
            }
            val nextCount = (map[componentKey]?.toIntOrNull() ?: 0) + 1
            map[componentKey] = nextCount.toString()
            prefs[Keys.LAUNCHES_BY_APP] = encodeMap(map)
        }
    }

    suspend fun recordDistractionSaved() {
        val todayIso = LocalDate.now().toString()
        context.coldbootDataStore.edit { prefs ->
            val isToday = prefs[Keys.STATS_DATE_ISO] == todayIso
            if (!isToday) {
                prefs[Keys.STATS_DATE_ISO] = todayIso
                prefs[Keys.LAUNCHES_BY_APP] = emptySet()
                prefs[Keys.DISTRACTIONS_SAVED] = 1
            } else {
                prefs[Keys.DISTRACTIONS_SAVED] = (prefs[Keys.DISTRACTIONS_SAVED] ?: 0) + 1
            }
        }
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

    suspend fun setDailyIntention(intention: String) {
        context.coldbootDataStore.edit { it[Keys.DAILY_INTENTION] = intention.trim().take(80) }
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

    suspend fun seedPinnedIfEmpty(keys: Set<String>) {
        if (keys.isEmpty()) return
        context.coldbootDataStore.edit { prefs ->
            if (prefs[Keys.PINNED_KEYS].orEmpty().isEmpty()) {
                prefs[Keys.PINNED_KEYS] = keys
            }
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

    suspend fun replaceGroupAssignments(assignments: Map<String, String>) {
        context.coldbootDataStore.edit { prefs ->
            prefs[Keys.GROUP_ASSIGNMENTS] = encodeMap(assignments)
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

    suspend fun setScriptPadEnabled(enabled: Boolean) {
        context.coldbootDataStore.edit { it[Keys.SCRIPT_PAD_ENABLED] = enabled }
    }

    suspend fun setScriptPadDrawOnHome(enabled: Boolean) {
        context.coldbootDataStore.edit { it[Keys.SCRIPT_PAD_DRAW_ON_HOME] = enabled }
    }

    suspend fun setScriptPadShowHints(enabled: Boolean) {
        context.coldbootDataStore.edit { it[Keys.SCRIPT_PAD_SHOW_HINTS] = enabled }
    }

    suspend fun setScriptPadAudioEnabled(enabled: Boolean) {
        context.coldbootDataStore.edit { it[Keys.SCRIPT_PAD_AUDIO] = enabled }
    }

    suspend fun setScriptPadQuizMode(enabled: Boolean) {
        context.coldbootDataStore.edit { it[Keys.SCRIPT_PAD_QUIZ_MODE] = enabled }
    }

    suspend fun setKanaBinding(kanaChar: String?, componentKey: String) {
        context.coldbootDataStore.edit { prefs ->
            val map = decodeMap(prefs[Keys.KANA_BINDINGS].orEmpty()).toMutableMap()
            // Remove any prior character pointing to this app so 1 app <-> 1 character stays clean
            map.entries.removeAll { it.value == componentKey }
            if (!kanaChar.isNullOrBlank()) {
                map[kanaChar] = componentKey
            }
            prefs[Keys.KANA_BINDINGS] = encodeMap(map)
        }
    }

    suspend fun replaceKanaBindings(bindings: Map<String, String>) {
        context.coldbootDataStore.edit { prefs ->
            prefs[Keys.KANA_BINDINGS] = encodeMap(bindings)
        }
    }

    suspend fun recordKanaPractice(kanaChar: String) {
        context.coldbootDataStore.edit { prefs ->
            val map = decodeMap(prefs[Keys.KANA_PRACTICE_COUNTS].orEmpty()).toMutableMap()
            val next = (map[kanaChar]?.toIntOrNull() ?: 0) + 1
            map[kanaChar] = next.toString()
            prefs[Keys.KANA_PRACTICE_COUNTS] = encodeMap(map)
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
