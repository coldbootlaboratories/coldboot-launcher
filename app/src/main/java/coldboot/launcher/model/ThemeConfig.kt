package coldboot.launcher.model

enum class ThemeId(val storageKey: String, val displayName: String, val isLightSurface: Boolean = false) {
    MINIMALIST("minimalist", "Minimalist"),
    TACTICAL_HUD("tactical-hud", "Tactical HUD"),
    TERMINAL("terminal", "Terminal"),
    PAPER("paper", "Paper", isLightSurface = true);

    companion object {
        fun fromKey(key: String?): ThemeId =
            entries.firstOrNull { it.storageKey == key } ?: MINIMALIST
    }
}

enum class PaletteId(val storageKey: String, val displayName: String) {
    AMBER_CYAN("amber-cyan", "Amber / Cyan"),
    PHOSPHOR("phosphor", "Phosphor Green"),
    CRIMSON("crimson", "Red Alert"),
    MONO("mono", "Mono Ice");

    companion object {
        fun fromKey(key: String?): PaletteId =
            entries.firstOrNull { it.storageKey == key } ?: AMBER_CYAN
    }
}

enum class FontStyleId(val storageKey: String, val displayName: String) {
    SANS("sans", "Sans"),
    MONO("mono", "Mono"),
    SERIF("serif", "Serif");

    companion object {
        fun fromKey(key: String?): FontStyleId =
            entries.firstOrNull { it.storageKey == key } ?: SANS
    }
}

enum class ListAlignment(val storageKey: String, val displayName: String) {
    START("start", "Left"),
    CENTER("center", "Center"),
    END("end", "Right");

    companion object {
        fun fromKey(key: String?): ListAlignment =
            entries.firstOrNull { it.storageKey == key } ?: START
    }
}

enum class TextScaleOption(val storageKey: String, val displayName: String, val factor: Float) {
    COMPACT("compact", "Compact", 0.88f),
    NORMAL("normal", "Normal", 1.0f),
    LARGE("large", "Large", 1.15f);

    companion object {
        fun fromKey(key: String?): TextScaleOption =
            entries.firstOrNull { it.storageKey == key } ?: NORMAL
    }
}

data class ThemeTokens(
    val paletteId: PaletteId = PaletteId.AMBER_CYAN,
    val scanlineOpacity: Float = 0.35f,
    val use24hClock: Boolean = true,
    val jpHeaders: Boolean = true,
    val fontStyle: FontStyleId = FontStyleId.SANS,
    val listAlignment: ListAlignment = ListAlignment.START,
    val textScale: TextScaleOption = TextScaleOption.NORMAL,
)

data class LauncherBehavior(
    val mindfulDelaySeconds: Int = 5,
    val autoLaunchSingleMatch: Boolean = true,
    val swipeLeftAppKey: String? = null,
    val swipeRightAppKey: String? = null,
    val dailyIntention: String = "",
)

data class DailyFocusStats(
    val dateIso: String = "",
    val distractionsSavedToday: Int = 0,
    val launchesByAppKey: Map<String, Int> = emptyMap(),
) {
    fun launchesFor(componentKey: String): Int = launchesByAppKey[componentKey] ?: 0
}
