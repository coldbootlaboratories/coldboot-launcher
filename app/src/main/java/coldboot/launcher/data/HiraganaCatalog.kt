package coldboot.launcher.data

import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.ScriptGlyph
import coldboot.launcher.model.StrokePoint

/**
 * Complete offline 46-character Gojūon Hiragana catalog with ideal stroke-order polylines
 * in normalized [0..1, 0..1] coordinates. Used for both offline recognition and ideal
 * stroke-order reveal animations.
 */
object HiraganaCatalog {

    private fun s(vararg coords: Pair<Float, Float>): List<StrokePoint> =
        coords.map { (x, y) -> StrokePoint(x, y) }

    val all: List<ScriptGlyph> = listOf(
        // Vowels (あ行)
        ScriptGlyph(
            char = "あ", romaji = "a", row = "A",
            strokes = listOf(
                s(0.22f to 0.28f, 0.50f to 0.26f, 0.78f to 0.24f),
                s(0.46f to 0.12f, 0.44f to 0.45f, 0.45f to 0.72f, 0.48f to 0.88f),
                s(0.65f to 0.42f, 0.52f to 0.65f, 0.34f to 0.80f, 0.22f to 0.74f, 0.26f to 0.56f, 0.50f to 0.48f, 0.75f to 0.54f, 0.80f to 0.72f, 0.62f to 0.88f),
            ),
        ),
        ScriptGlyph(
            char = "い", romaji = "i", row = "A",
            strokes = listOf(
                s(0.24f to 0.22f, 0.22f to 0.52f, 0.28f to 0.76f, 0.40f to 0.66f),
                s(0.68f to 0.26f, 0.78f to 0.48f, 0.82f to 0.72f),
            ),
        ),
        ScriptGlyph(
            char = "う", romaji = "u", row = "A",
            strokes = listOf(
                s(0.40f to 0.14f, 0.58f to 0.22f),
                s(0.28f to 0.46f, 0.56f to 0.36f, 0.72f to 0.48f, 0.68f to 0.70f, 0.42f to 0.88f),
            ),
        ),
        ScriptGlyph(
            char = "え", romaji = "e", row = "A",
            strokes = listOf(
                s(0.38f to 0.15f, 0.58f to 0.21f),
                s(0.26f to 0.40f, 0.68f to 0.34f, 0.46f to 0.58f, 0.24f to 0.80f, 0.46f to 0.62f, 0.60f to 0.68f, 0.64f to 0.82f, 0.82f to 0.82f),
            ),
        ),
        ScriptGlyph(
            char = "お", romaji = "o", row = "A",
            strokes = listOf(
                s(0.20f to 0.30f, 0.52f to 0.27f),
                s(0.38f to 0.14f, 0.38f to 0.78f, 0.24f to 0.76f, 0.24f to 0.62f, 0.52f to 0.50f, 0.76f to 0.58f, 0.78f to 0.76f, 0.58f to 0.86f),
                s(0.70f to 0.22f, 0.82f to 0.32f),
            ),
        ),

        // K-row (か行)
        ScriptGlyph(
            char = "か", romaji = "ka", row = "K",
            strokes = listOf(
                s(0.18f to 0.40f, 0.54f to 0.36f, 0.58f to 0.62f, 0.48f to 0.82f, 0.38f to 0.76f),
                s(0.42f to 0.16f, 0.34f to 0.50f, 0.22f to 0.80f),
                s(0.72f to 0.30f, 0.84f to 0.54f),
            ),
        ),
        ScriptGlyph(
            char = "き", romaji = "ki", row = "K",
            strokes = listOf(
                s(0.24f to 0.28f, 0.74f to 0.22f),
                s(0.22f to 0.48f, 0.78f to 0.42f),
                s(0.44f to 0.12f, 0.54f to 0.42f, 0.64f to 0.64f),
                s(0.28f to 0.70f, 0.40f to 0.84f, 0.66f to 0.84f),
            ),
        ),
        ScriptGlyph(
            char = "く", romaji = "ku", row = "K",
            strokes = listOf(
                s(0.64f to 0.14f, 0.32f to 0.48f, 0.66f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "け", romaji = "ke", row = "K",
            strokes = listOf(
                s(0.24f to 0.18f, 0.20f to 0.52f, 0.24f to 0.82f, 0.32f to 0.72f),
                s(0.46f to 0.36f, 0.82f to 0.32f),
                s(0.68f to 0.16f, 0.68f to 0.58f, 0.54f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "こ", romaji = "ko", row = "K",
            strokes = listOf(
                s(0.28f to 0.26f, 0.72f to 0.28f, 0.64f to 0.36f),
                s(0.24f to 0.68f, 0.36f to 0.80f, 0.76f to 0.78f),
            ),
        ),

        // S-row (さ行)
        ScriptGlyph(
            char = "さ", romaji = "sa", row = "S",
            strokes = listOf(
                s(0.22f to 0.34f, 0.78f to 0.26f),
                s(0.44f to 0.14f, 0.56f to 0.42f, 0.68f to 0.60f),
                s(0.28f to 0.68f, 0.42f to 0.84f, 0.68f to 0.84f),
            ),
        ),
        ScriptGlyph(
            char = "し", romaji = "shi", row = "S",
            strokes = listOf(
                s(0.34f to 0.14f, 0.32f to 0.62f, 0.40f to 0.82f, 0.62f to 0.80f, 0.78f to 0.64f),
            ),
        ),
        ScriptGlyph(
            char = "す", romaji = "su", row = "S",
            strokes = listOf(
                s(0.18f to 0.28f, 0.82f to 0.26f),
                s(0.58f to 0.12f, 0.58f to 0.54f, 0.44f to 0.60f, 0.38f to 0.46f, 0.50f to 0.38f, 0.62f to 0.52f, 0.58f to 0.74f, 0.42f to 0.88f),
            ),
        ),
        ScriptGlyph(
            char = "せ", romaji = "se", row = "S",
            strokes = listOf(
                s(0.16f to 0.42f, 0.84f to 0.36f),
                s(0.66f to 0.18f, 0.66f to 0.56f, 0.54f to 0.58f),
                s(0.36f to 0.20f, 0.34f to 0.72f, 0.52f to 0.82f, 0.76f to 0.80f),
            ),
        ),
        ScriptGlyph(
            char = "そ", romaji = "so", row = "S",
            strokes = listOf(
                s(0.32f to 0.18f, 0.66f to 0.16f, 0.24f to 0.46f, 0.76f to 0.42f, 0.48f to 0.62f, 0.46f to 0.80f, 0.68f to 0.86f),
            ),
        ),

        // T-row (た行)
        ScriptGlyph(
            char = "た", romaji = "ta", row = "T",
            strokes = listOf(
                s(0.18f to 0.30f, 0.52f to 0.26f),
                s(0.36f to 0.14f, 0.28f to 0.54f, 0.20f to 0.84f),
                s(0.54f to 0.44f, 0.80f to 0.42f),
                s(0.52f to 0.70f, 0.64f to 0.82f, 0.84f to 0.80f),
            ),
        ),
        ScriptGlyph(
            char = "ち", romaji = "chi", row = "T",
            strokes = listOf(
                s(0.22f to 0.28f, 0.76f to 0.24f),
                s(0.46f to 0.12f, 0.36f to 0.56f, 0.62f to 0.48f, 0.76f to 0.62f, 0.70f to 0.80f, 0.44f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "つ", romaji = "tsu", row = "T",
            strokes = listOf(
                s(0.18f to 0.40f, 0.52f to 0.28f, 0.78f to 0.40f, 0.78f to 0.64f, 0.52f to 0.80f),
            ),
        ),
        ScriptGlyph(
            char = "て", romaji = "te", row = "T",
            strokes = listOf(
                s(0.20f to 0.26f, 0.78f to 0.22f, 0.48f to 0.48f, 0.44f to 0.72f, 0.68f to 0.84f),
            ),
        ),
        ScriptGlyph(
            char = "と", romaji = "to", row = "T",
            strokes = listOf(
                s(0.36f to 0.14f, 0.42f to 0.46f),
                s(0.74f to 0.36f, 0.40f to 0.56f, 0.34f to 0.76f, 0.56f to 0.84f, 0.78f to 0.82f),
            ),
        ),

        // N-row (な行)
        ScriptGlyph(
            char = "な", romaji = "na", row = "N",
            strokes = listOf(
                s(0.18f to 0.30f, 0.52f to 0.26f),
                s(0.36f to 0.14f, 0.24f to 0.64f),
                s(0.64f to 0.30f, 0.80f to 0.38f),
                s(0.62f to 0.50f, 0.62f to 0.78f, 0.46f to 0.84f, 0.42f to 0.72f, 0.58f to 0.70f, 0.78f to 0.80f),
            ),
        ),
        ScriptGlyph(
            char = "に", romaji = "ni", row = "N",
            strokes = listOf(
                s(0.24f to 0.18f, 0.20f to 0.54f, 0.24f to 0.82f, 0.30f to 0.72f),
                s(0.48f to 0.32f, 0.78f to 0.30f),
                s(0.46f to 0.68f, 0.60f to 0.80f, 0.82f to 0.78f),
            ),
        ),
        ScriptGlyph(
            char = "ぬ", romaji = "nu", row = "N",
            strokes = listOf(
                s(0.28f to 0.20f, 0.34f to 0.56f, 0.46f to 0.78f),
                s(0.56f to 0.20f, 0.44f to 0.64f, 0.24f to 0.76f, 0.20f to 0.56f, 0.48f to 0.40f, 0.76f to 0.48f, 0.80f to 0.74f, 0.66f to 0.82f, 0.62f to 0.70f, 0.76f to 0.72f, 0.86f to 0.80f),
            ),
        ),
        ScriptGlyph(
            char = "ね", romaji = "ne", row = "N",
            strokes = listOf(
                s(0.32f to 0.14f, 0.32f to 0.86f),
                s(0.16f to 0.36f, 0.42f to 0.32f, 0.18f to 0.66f, 0.54f to 0.38f, 0.76f to 0.46f, 0.76f to 0.78f, 0.62f to 0.84f, 0.56f to 0.72f, 0.72f to 0.72f, 0.84f to 0.80f),
            ),
        ),
        ScriptGlyph(
            char = "の", romaji = "no", row = "N",
            strokes = listOf(
                s(0.52f to 0.24f, 0.46f to 0.62f, 0.28f to 0.78f, 0.18f to 0.58f, 0.30f to 0.30f, 0.58f to 0.22f, 0.80f to 0.40f, 0.78f to 0.70f, 0.54f to 0.86f),
            ),
        ),

        // H-row (は行)
        ScriptGlyph(
            char = "は", romaji = "ha", row = "H",
            strokes = listOf(
                s(0.22f to 0.18f, 0.18f to 0.56f, 0.24f to 0.82f, 0.30f to 0.72f),
                s(0.46f to 0.34f, 0.82f to 0.32f),
                s(0.68f to 0.16f, 0.68f to 0.78f, 0.50f to 0.82f, 0.46f to 0.68f, 0.64f to 0.68f, 0.84f to 0.78f),
            ),
        ),
        ScriptGlyph(
            char = "ひ", romaji = "hi", row = "H",
            strokes = listOf(
                s(0.18f to 0.28f, 0.38f to 0.22f, 0.24f to 0.58f, 0.32f to 0.82f, 0.56f to 0.80f, 0.68f to 0.56f, 0.64f to 0.28f, 0.84f to 0.58f),
            ),
        ),
        ScriptGlyph(
            char = "ふ", romaji = "fu", row = "H",
            strokes = listOf(
                s(0.44f to 0.14f, 0.56f to 0.22f),
                s(0.44f to 0.38f, 0.58f to 0.56f, 0.54f to 0.80f, 0.42f to 0.76f),
                s(0.22f to 0.58f, 0.18f to 0.78f),
                s(0.76f to 0.54f, 0.84f to 0.74f),
            ),
        ),
        ScriptGlyph(
            char = "へ", romaji = "he", row = "H",
            strokes = listOf(
                s(0.16f to 0.58f, 0.38f to 0.34f, 0.84f to 0.72f),
            ),
        ),
        ScriptGlyph(
            char = "ほ", romaji = "ho", row = "H",
            strokes = listOf(
                s(0.22f to 0.18f, 0.18f to 0.56f, 0.24f to 0.82f),
                s(0.46f to 0.24f, 0.80f to 0.22f),
                s(0.46f to 0.46f, 0.80f to 0.44f),
                s(0.64f to 0.24f, 0.64f to 0.78f, 0.48f to 0.82f, 0.46f to 0.68f, 0.64f to 0.68f, 0.84f to 0.78f),
            ),
        ),

        // M-row (ま行)
        ScriptGlyph(
            char = "ま", romaji = "ma", row = "M",
            strokes = listOf(
                s(0.24f to 0.28f, 0.76f to 0.26f),
                s(0.26f to 0.48f, 0.74f to 0.46f),
                s(0.52f to 0.12f, 0.52f to 0.78f, 0.34f to 0.82f, 0.32f to 0.68f, 0.52f to 0.68f, 0.76f to 0.78f),
            ),
        ),
        ScriptGlyph(
            char = "み", romaji = "mi", row = "M",
            strokes = listOf(
                s(0.28f to 0.22f, 0.56f to 0.20f, 0.42f to 0.66f, 0.24f to 0.78f, 0.20f to 0.62f, 0.46f to 0.54f, 0.82f to 0.62f),
                s(0.76f to 0.42f, 0.70f to 0.68f, 0.58f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "む", romaji = "mu", row = "M",
            strokes = listOf(
                s(0.20f to 0.30f, 0.54f to 0.28f),
                s(0.38f to 0.14f, 0.38f to 0.64f, 0.26f to 0.66f, 0.24f to 0.52f, 0.38f to 0.52f, 0.36f to 0.80f, 0.58f to 0.84f, 0.78f to 0.78f, 0.78f to 0.60f),
                s(0.70f to 0.24f, 0.84f to 0.36f),
            ),
        ),
        ScriptGlyph(
            char = "め", romaji = "me", row = "M",
            strokes = listOf(
                s(0.30f to 0.22f, 0.36f to 0.58f, 0.48f to 0.76f),
                s(0.60f to 0.20f, 0.46f to 0.66f, 0.24f to 0.76f, 0.20f to 0.56f, 0.48f to 0.40f, 0.78f to 0.48f, 0.80f to 0.72f, 0.56f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "も", romaji = "mo", row = "M",
            strokes = listOf(
                s(0.46f to 0.14f, 0.38f to 0.68f, 0.46f to 0.84f, 0.68f to 0.80f, 0.74f to 0.60f),
                s(0.24f to 0.34f, 0.68f to 0.32f),
                s(0.22f to 0.56f, 0.68f to 0.54f),
            ),
        ),

        // Y-row (や行)
        ScriptGlyph(
            char = "や", romaji = "ya", row = "Y",
            strokes = listOf(
                s(0.18f to 0.48f, 0.56f to 0.30f, 0.80f to 0.42f, 0.76f to 0.62f, 0.58f to 0.62f),
                s(0.50f to 0.16f, 0.60f to 0.28f),
                s(0.30f to 0.24f, 0.40f to 0.58f, 0.50f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "ゆ", romaji = "yu", row = "Y",
            strokes = listOf(
                s(0.24f to 0.24f, 0.22f to 0.72f, 0.38f to 0.44f, 0.66f to 0.34f, 0.82f to 0.50f, 0.74f to 0.74f, 0.46f to 0.74f),
                s(0.58f to 0.16f, 0.58f to 0.62f, 0.46f to 0.88f),
            ),
        ),
        ScriptGlyph(
            char = "よ", romaji = "yo", row = "Y",
            strokes = listOf(
                s(0.50f to 0.34f, 0.78f to 0.32f),
                s(0.48f to 0.14f, 0.48f to 0.78f, 0.30f to 0.82f, 0.26f to 0.68f, 0.48f to 0.66f, 0.78f to 0.78f),
            ),
        ),

        // R-row (ら行)
        ScriptGlyph(
            char = "ら", romaji = "ra", row = "R",
            strokes = listOf(
                s(0.38f to 0.14f, 0.58f to 0.22f),
                s(0.34f to 0.32f, 0.30f to 0.60f, 0.58f to 0.48f, 0.74f to 0.62f, 0.66f to 0.80f, 0.38f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "り", romaji = "ri", row = "R",
            strokes = listOf(
                s(0.30f to 0.20f, 0.28f to 0.58f, 0.36f to 0.48f),
                s(0.68f to 0.18f, 0.70f to 0.58f, 0.54f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "る", romaji = "ru", row = "R",
            strokes = listOf(
                s(0.30f to 0.18f, 0.66f to 0.16f, 0.28f to 0.50f, 0.62f to 0.46f, 0.78f to 0.62f, 0.70f to 0.82f, 0.44f to 0.84f, 0.38f to 0.72f, 0.54f to 0.72f, 0.64f to 0.82f),
            ),
        ),
        ScriptGlyph(
            char = "れ", romaji = "re", row = "R",
            strokes = listOf(
                s(0.34f to 0.14f, 0.34f to 0.86f),
                s(0.18f to 0.36f, 0.44f to 0.32f, 0.20f to 0.66f, 0.58f to 0.36f, 0.74f to 0.44f, 0.68f to 0.78f, 0.84f to 0.80f),
            ),
        ),
        ScriptGlyph(
            char = "ろ", romaji = "ro", row = "R",
            strokes = listOf(
                s(0.30f to 0.18f, 0.66f to 0.16f, 0.28f to 0.50f, 0.64f to 0.46f, 0.78f to 0.62f, 0.68f to 0.80f, 0.38f to 0.86f),
            ),
        ),

        // W-row & N (わ行)
        ScriptGlyph(
            char = "わ", romaji = "wa", row = "W",
            strokes = listOf(
                s(0.34f to 0.14f, 0.34f to 0.86f),
                s(0.18f to 0.36f, 0.44f to 0.32f, 0.20f to 0.66f, 0.58f to 0.36f, 0.78f to 0.50f, 0.76f to 0.74f, 0.54f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "を", romaji = "wo", row = "W",
            strokes = listOf(
                s(0.24f to 0.26f, 0.72f to 0.24f),
                s(0.46f to 0.12f, 0.34f to 0.48f, 0.54f to 0.44f, 0.60f to 0.68f),
                s(0.76f to 0.46f, 0.36f to 0.64f, 0.32f to 0.80f, 0.68f to 0.84f),
            ),
        ),
        ScriptGlyph(
            char = "ん", romaji = "n", row = "W",
            strokes = listOf(
                s(0.54f to 0.16f, 0.36f to 0.54f, 0.20f to 0.82f, 0.44f to 0.54f, 0.58f to 0.56f, 0.62f to 0.78f, 0.82f to 0.76f),
            ),
        ),
    )

    private val byChar: Map<String, ScriptGlyph> = all.associateBy { it.char }

    fun findByChar(char: String): ScriptGlyph? = byChar[char]

    /**
     * Suggests mnemonic Hiragana bindings for visible apps based on their starting sound
     * (e.g., Camera -> か, Messages -> め, Spotify -> す, Obsidian -> お, YouTube -> ゆ).
     * Never overwrites existing user bindings.
     */
    fun suggestMnemonicBindings(
        apps: List<AppEntry>,
        existingBindings: Map<String, String>,
        maxSuggestions: Int = 10,
    ): Map<String, String> {
        val result = existingBindings.toMutableMap()
        val usedApps = result.values.toMutableSet()
        val prioritized = apps
            .filterNot { it.isHidden }
            .sortedWith(compareByDescending<AppEntry> { it.isPinned }.thenBy { it.displayLabel.lowercase() })

        var added = 0
        for (app in prioritized) {
            if (added >= maxSuggestions) break
            if (app.componentKey in usedApps) continue

            val candidateChars = mnemonicCandidatesFor(app.displayLabel)
            val chosen = candidateChars.firstOrNull { it !in result && byChar.containsKey(it) } ?: continue
            result[chosen] = app.componentKey
            usedApps += app.componentKey
            added++
        }
        return result
    }

    internal fun mnemonicCandidatesFor(label: String): List<String> {
        val clean = label.trim().lowercase()
        if (clean.isEmpty()) return emptyList()

        // Try 2-letter syllable match first (e.g., "ca" -> か, "me" -> め, "no" -> の, "yo" -> よ)
        val prefix2 = clean.take(2)
        val exactSyllable = when (prefix2) {
            "ka", "ca" -> listOf("か")
            "ki" -> listOf("き")
            "ku", "cu" -> listOf("く")
            "ke", "ce" -> listOf("け")
            "ko", "co" -> listOf("こ")
            "sa" -> listOf("さ")
            "si", "sh" -> listOf("し")
            "su", "sp", "sn" -> listOf("す", "さ")
            "se" -> listOf("せ")
            "so" -> listOf("そ")
            "ta" -> listOf("た")
            "ti", "ch" -> listOf("ち")
            "tu", "ts" -> listOf("つ")
            "te" -> listOf("て")
            "to" -> listOf("と")
            "na" -> listOf("な")
            "ni" -> listOf("に")
            "nu" -> listOf("ぬ")
            "ne" -> listOf("ね")
            "no" -> listOf("の")
            "ha" -> listOf("は")
            "hi" -> listOf("ひ")
            "fu", "hu" -> listOf("ふ")
            "he" -> listOf("へ")
            "ho" -> listOf("ほ")
            "ma" -> listOf("ま")
            "mi" -> listOf("み")
            "mu" -> listOf("む")
            "me" -> listOf("め")
            "mo" -> listOf("も")
            "ya" -> listOf("や")
            "yu", "yo" -> if (prefix2 == "yu") listOf("ゆ") else listOf("よ", "ゆ")
            "ra" -> listOf("ら")
            "ri" -> listOf("り")
            "ru" -> listOf("る")
            "re" -> listOf("れ")
            "ro" -> listOf("ろ")
            "wa" -> listOf("わ")
            else -> emptyList()
        }

        val initialFallback = when (clean.first()) {
            'a' -> listOf("あ")
            'i' -> listOf("い")
            'u' -> listOf("う")
            'e' -> listOf("え")
            'o' -> listOf("お")
            'k', 'c', 'g', 'q' -> listOf("か", "き", "く", "け", "こ")
            's', 'z' -> listOf("さ", "し", "す", "せ", "そ")
            't', 'd' -> listOf("た", "ち", "つ", "て", "と")
            'n' -> listOf("な", "に", "ぬ", "ね", "の", "ん")
            'h', 'f', 'p', 'b' -> listOf("は", "ひ", "ふ", "へ", "ほ")
            'm' -> listOf("ま", "み", "む", "め", "も")
            'y' -> listOf("や", "ゆ", "よ")
            'r', 'l' -> listOf("ら", "り", "る", "れ", "ろ")
            'w', 'v' -> listOf("わ", "を")
            else -> emptyList()
        }

        return (exactSyllable + initialFallback).distinct()
    }
}
