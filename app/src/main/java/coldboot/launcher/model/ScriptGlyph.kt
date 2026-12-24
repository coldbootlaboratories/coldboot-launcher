package coldboot.launcher.model

/**
 * Normalized 2D coordinate in [0f..1f] space (or pixel space during capture).
 */
data class StrokePoint(
    val x: Float,
    val y: Float,
)

/**
 * A learnable character glyph with its ideal multi-stroke polylines (in stroke order),
 * romaji reading, visual mnemonic, and real example vocabulary word.
 */
data class ScriptGlyph(
    val char: String,
    val romaji: String,
    val row: String,
    val mnemonic: String,
    val exampleWord: String,
    val strokes: List<List<StrokePoint>>,
) {
    val strokeCount: Int get() = strokes.size
}

data class RecognitionMatch(
    val glyph: ScriptGlyph,
    val score: Float,
)

enum class KanaMasteryLevel(val label: String, val minPractices: Int) {
    NEW("New", 0),
    NOVICE("Novice", 1),
    FAMILIAR("Familiar", 3),
    PROFICIENT("Proficient", 7),
    MASTERED("Mastered ★", 15);

    companion object {
        fun fromCount(count: Int): KanaMasteryLevel = when {
            count >= MASTERED.minPractices -> MASTERED
            count >= PROFICIENT.minPractices -> PROFICIENT
            count >= FAMILIAR.minPractices -> FAMILIAR
            count >= NOVICE.minPractices -> NOVICE
            else -> NEW
        }
    }
}

data class StrokeGrade(
    val letter: String,
    val percent: Int,
    val caption: String,
) {
    companion object {
        fun fromScore(score: Float): StrokeGrade {
            val pct = (score.coerceIn(0f, 1f) * 100f).toInt()
            return when {
                pct >= 84 -> StrokeGrade("S", pct, "Masterful stroke!")
                pct >= 72 -> StrokeGrade("A+", pct, "Crisp & balanced")
                pct >= 60 -> StrokeGrade("A", pct, "Clean form")
                pct >= 48 -> StrokeGrade("B", pct, "Recognizable — check guide")
                else -> StrokeGrade("C", pct, "Try tracing once")
            }
        }
    }
}

data class ScriptPadConfig(
    val enabled: Boolean = true,
    val drawOnHome: Boolean = false,
    val showHints: Boolean = true,
    val audioEnabled: Boolean = true,
    val quizMode: Boolean = false,
)
