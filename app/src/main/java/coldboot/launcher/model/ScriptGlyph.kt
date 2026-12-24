package coldboot.launcher.model

/**
 * Normalized 2D coordinate in [0f..1f] space for stroke templates and captured ink.
 */
data class StrokePoint(
    val x: Float,
    val y: Float,
)

/**
 * A learnable character glyph with its ideal multi-stroke polylines (in stroke order)
 * and romaji reading.
 */
data class ScriptGlyph(
    val char: String,
    val romaji: String,
    val row: String,
    val strokes: List<List<StrokePoint>>,
) {
    val strokeCount: Int get() = strokes.size
}

data class RecognitionMatch(
    val glyph: ScriptGlyph,
    val score: Float,
)

data class ScriptPadConfig(
    val enabled: Boolean = true,
    val drawOnHome: Boolean = false,
    val showHints: Boolean = true,
)
