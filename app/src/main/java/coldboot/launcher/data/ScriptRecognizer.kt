package coldboot.launcher.data

import coldboot.launcher.model.RecognitionMatch
import coldboot.launcher.model.ScriptGlyph
import coldboot.launcher.model.StrokePoint
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Pure-Kotlin offline multistroke handwriting recognizer inspired by the $P point-cloud
 * recognizer (Vatavu et al.), enhanced with aspect-preserving normalization, stroke-count
 * affinity, and directional continuity so multi-stroke Kana match accurately even with
 * casual thumb drawing.
 */
object ScriptRecognizer {
    private const val SAMPLE_POINTS = 48

    private data class CloudPoint(
        val x: Float,
        val y: Float,
        val dx: Float,
        val dy: Float,
        val strokeIndex: Int,
    )

    private data class NormalizedCloud(
        val points: List<CloudPoint>,
        val strokeCount: Int,
        val aspectRatio: Float,
    )

    private val templateCache: Map<String, NormalizedCloud> by lazy {
        HiraganaCatalog.all.associate { glyph ->
            glyph.char to normalizeStrokes(glyph.strokes)
        }
    }

    /**
     * Recognizes [userStrokes] against [candidates] and returns ranked matches with confidence
     * scores in [0f..1f] (higher is better).
     */
    fun recognize(
        userStrokes: List<List<StrokePoint>>,
        candidates: List<ScriptGlyph> = HiraganaCatalog.all,
        maxResults: Int = 3,
    ): List<RecognitionMatch> {
        val cleaned = userStrokes.filter { it.size >= 2 }
        if (cleaned.isEmpty() || candidates.isEmpty()) return emptyList()

        val inputCloud = normalizeStrokes(cleaned)
        if (inputCloud.points.isEmpty()) return emptyList()

        val scored = candidates.map { glyph ->
            val template = templateCache[glyph.char] ?: normalizeStrokes(glyph.strokes)
            val dist = combinedDistance(inputCloud, template)
            // Convert distance to intuitive [0..1] confidence score
            val confidence = (1f / (1f + dist * 2.2f)).coerceIn(0f, 1f)
            RecognitionMatch(glyph = glyph, score = confidence)
        }

        return scored
            .sortedByDescending { it.score }
            .take(maxResults)
    }

    private fun combinedDistance(a: NormalizedCloud, b: NormalizedCloud): Float {
        val cloudDist = min(
            greedyCloudDistance(a.points, b.points),
            greedyCloudDistance(b.points, a.points),
        )
        // Gentle stroke-count penalty (still tolerates merged or split strokes)
        val strokePenalty = abs(a.strokeCount - b.strokeCount) * 0.08f
        // Gentle aspect-ratio difference penalty (helps distinguish flat vs tall glyphs)
        val aspectPenalty = abs(a.aspectRatio - b.aspectRatio).coerceAtMost(1.2f) * 0.05f
        return cloudDist + strokePenalty + aspectPenalty
    }

    private fun greedyCloudDistance(pts1: List<CloudPoint>, pts2: List<CloudPoint>): Float {
        val n = pts1.size
        if (n == 0 || pts2.isEmpty()) return Float.MAX_VALUE
        val matched = BooleanArray(pts2.size)
        var sum = 0f

        for (i in 0 until n) {
            val p1 = pts1[i]
            var bestIdx = -1
            var bestDist = Float.MAX_VALUE
            for (j in pts2.indices) {
                if (matched[j]) continue
                val p2 = pts2[j]
                val spatial = hypot(p1.x - p2.x, p1.y - p2.y)
                // Slight tangent alignment bonus (dot product in [-1..1])
                val dirCost = (1f - (p1.dx * p2.dx + p1.dy * p2.dy)) * 0.06f
                val d = spatial + dirCost
                if (d < bestDist) {
                    bestDist = d
                    bestIdx = j
                }
            }
            if (bestIdx >= 0) {
                matched[bestIdx] = true
                sum += bestDist
            }
        }
        return sum / n.toFloat()
    }

    private fun normalizeStrokes(strokes: List<List<StrokePoint>>): NormalizedCloud {
        val resampled = resampleMultiStroke(strokes, SAMPLE_POINTS)
        if (resampled.isEmpty()) {
            return NormalizedCloud(emptyList(), strokes.size, 1f)
        }

        var minX = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        for (p in resampled) {
            minX = min(minX, p.x)
            maxX = max(maxX, p.x)
            minY = min(minY, p.y)
            maxY = max(maxY, p.y)
        }

        val width = max(maxX - minX, 0.001f)
        val height = max(maxY - minY, 0.001f)
        val scale = max(width, height)
        val cx = (minX + maxX) / 2f
        val cy = (minY + maxY) / 2f

        val normalized = resampled.map { p ->
            CloudPoint(
                x = (p.x - cx) / scale,
                y = (p.y - cy) / scale,
                dx = p.dx,
                dy = p.dy,
                strokeIndex = p.strokeIndex,
            )
        }

        return NormalizedCloud(
            points = normalized,
            strokeCount = strokes.size,
            aspectRatio = (width / height).coerceIn(0.25f, 4f),
        )
    }

    private fun resampleMultiStroke(
        strokes: List<List<StrokePoint>>,
        totalPoints: Int,
    ): List<CloudPoint> {
        val strokeLengths = strokes.map { pathLength(it) }
        val totalLen = strokeLengths.sum()
        if (totalLen <= 0.0001f) return emptyList()

        // Allocate sample counts proportionally across strokes (at least 2 per stroke)
        val counts = IntArray(strokes.size) { idx ->
            max(2, ((strokeLengths[idx] / totalLen) * totalPoints).toInt())
        }
        var sumCounts = counts.sum()
        while (sumCounts < totalPoints) {
            val longestIdx = strokeLengths.indices.maxByOrNull { strokeLengths[it] } ?: 0
            counts[longestIdx]++
            sumCounts++
        }
        while (sumCounts > totalPoints) {
            val reducible = counts.indices.filter { counts[it] > 2 }.maxByOrNull { counts[it] } ?: break
            counts[reducible]--
            sumCounts--
        }

        val out = ArrayList<CloudPoint>(totalPoints)
        strokes.forEachIndexed { sIdx, stroke ->
            val pts = resampleSingleStroke(stroke, counts[sIdx])
            for (i in pts.indices) {
                val prev = pts[max(0, i - 1)]
                val next = pts[min(pts.lastIndex, i + 1)]
                val vx = next.x - prev.x
                val vy = next.y - prev.y
                val vLen = hypot(vx, vy)
                val dx = if (vLen > 0.0001f) vx / vLen else 0f
                val dy = if (vLen > 0.0001f) vy / vLen else 0f
                out += CloudPoint(pts[i].x, pts[i].y, dx, dy, sIdx)
            }
        }
        return out
    }

    private fun resampleSingleStroke(stroke: List<StrokePoint>, n: Int): List<StrokePoint> {
        if (stroke.size < 2 || n < 2) return stroke
        val totalLen = pathLength(stroke)
        if (totalLen <= 0.0001f) return List(n) { stroke.first() }

        val interval = totalLen / (n - 1)
        val result = ArrayList<StrokePoint>(n)
        result += stroke.first()

        var accum = 0f
        var i = 1
        var prev = stroke.first()
        while (i < stroke.size && result.size < n) {
            val curr = stroke[i]
            val seg = hypot(curr.x - prev.x, curr.y - prev.y)
            if (accum + seg >= interval && seg > 0.0001f) {
                val t = (interval - accum) / seg
                val nx = prev.x + t * (curr.x - prev.x)
                val ny = prev.y + t * (curr.y - prev.y)
                val interp = StrokePoint(nx, ny)
                result += interp
                prev = interp
                accum = 0f
            } else {
                accum += seg
                prev = curr
                i++
            }
        }
        while (result.size < n) {
            result += stroke.last()
        }
        return result
    }

    private fun pathLength(stroke: List<StrokePoint>): Float {
        var total = 0f
        for (i in 1 until stroke.size) {
            total += hypot(stroke[i].x - stroke[i - 1].x, stroke[i].y - stroke[i - 1].y)
        }
        return total
    }
}
