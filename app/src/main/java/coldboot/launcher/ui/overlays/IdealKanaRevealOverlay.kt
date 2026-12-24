package coldboot.launcher.ui.overlays

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.KanaMasteryLevel
import coldboot.launcher.model.ScriptGlyph
import coldboot.launcher.model.StrokeGrade
import coldboot.launcher.model.StrokePoint
import coldboot.launcher.model.ThemeId
import coldboot.launcher.ui.theme.ThemePalettes
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min

/**
 * Inspired by Skritter, Write It! Japanese, and Dr. Moku:
 * - Overlays the user's normalized strokes softly under the animated ideal stroke-order guide
 * - Shows a stroke accuracy grade (S / A+ / A / B / C), SRS Mastery Tier, visual mnemonic,
 *   and Japanese example word with tap-to-hear offline TTS pronunciation.
 */
@Composable
fun IdealKanaRevealOverlay(
    glyph: ScriptGlyph,
    targetApp: AppEntry,
    userStrokes: List<List<StrokePoint>>,
    matchScore: Float?,
    practiceCount: Int,
    state: HomeState,
    onSpeak: (String) -> Unit,
    onTraceAgain: () -> Unit,
    onLaunchNow: () -> Unit,
    onCancel: () -> Unit,
) {
    val isTechTheme = state.themeId == ThemeId.TACTICAL_HUD || state.themeId == ThemeId.TERMINAL
    val isLight = state.themeId.isLightSurface
    val palette = ThemePalettes.resolve(state.tokens.paletteId)
    val haptics = LocalHapticFeedback.current

    val bgColor = if (isLight) Color(0xFFF6F4EE).copy(alpha = 0.97f) else Color.Black.copy(alpha = 0.96f)
    val fgColor = if (isLight) Color(0xFF141413) else Color.White
    val accent = when {
        isLight -> Color(0xFF141413)
        isTechTheme -> palette.primary
        else -> Color.White
    }
    val secondaryAccent = if (isLight) Color(0xFF5D5B55) else palette.secondary
    val fontFamily = when {
        state.themeId == ThemeId.PAPER -> FontFamily.Serif
        isTechTheme -> FontFamily.Monospace
        else -> FontFamily.Default
    }
    val corner = RoundedCornerShape(if (isTechTheme) 2.dp else 18.dp)

    val grade = remember(matchScore) { matchScore?.let { StrokeGrade.fromScore(it) } }
    val nextCount = practiceCount + 1
    val mastery = remember(nextCount) { KanaMasteryLevel.fromCount(nextCount) }
    val normalizedUserStrokes = remember(userStrokes) { normalizeToUnitBox(userStrokes) }

    val strokeProgress = remember(glyph.char) { Animatable(0f) }

    LaunchedEffect(glyph.char, targetApp.componentKey) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        onSpeak(glyph.char)

        val totalStrokes = glyph.strokes.size.coerceAtLeast(1)
        strokeProgress.snapTo(0f)
        strokeProgress.animateTo(
            targetValue = totalStrokes.toFloat(),
            animationSpec = tween(
                durationMillis = (totalStrokes * 300).coerceIn(700, 1250),
                easing = LinearEasing,
            ),
        )
        delay(550L)
        onLaunchNow()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .clickable(onClick = onLaunchNow)
            .padding(22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, accent.copy(alpha = if (isTechTheme) 0.85f else 0.25f), corner)
                .background(if (isLight) Color(0xFFF6F4EE) else Color.Black, corner)
                .clickable(enabled = false) {}
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Status Row: Mastery Pill + Accuracy Grade
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${mastery.label.uppercase()} · ${nextCount}×",
                    color = secondaryAccent,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (grade != null) {
                    Text(
                        text = "${grade.letter} · ${grade.percent}%",
                        color = accent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }

            // Side-by-side: Ideal Animated Stroke Guide (with user strokes underneath) + Native Glyph & Audio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IdealGlyphStrokeCanvas(
                    glyph = glyph,
                    progress = strokeProgress.value,
                    strokeColor = accent,
                    guideColor = fgColor.copy(alpha = 0.14f),
                    dotColor = secondaryAccent,
                    userOverlayStrokes = normalizedUserStrokes,
                    userOverlayColor = secondaryAccent.copy(alpha = 0.38f),
                    modifier = Modifier.size(140.dp),
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = glyph.char,
                        color = fgColor,
                        fontSize = 62.sp,
                        fontWeight = FontWeight.Light,
                        modifier = Modifier.clickable { onSpeak(glyph.char) },
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clickable { onSpeak(glyph.char) }
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = glyph.romaji.uppercase(),
                            color = accent,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                        )
                        Text(
                            text = "🔊",
                            fontSize = 14.sp,
                        )
                    }
                    Text(
                        text = grade?.caption ?: "${glyph.strokeCount} strokes",
                        color = fgColor.copy(alpha = 0.55f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                    )
                }
            }

            // Visual Mnemonic + Example Vocab Card (Dr. Moku / Kanji Study style)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(fgColor.copy(alpha = 0.05f), RoundedCornerShape(10.dp))
                    .clickable {
                        val kanaWord = glyph.exampleWord.substringBefore(" ")
                        onSpeak(kanaWord)
                    }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = glyph.mnemonic,
                    color = fgColor.copy(alpha = 0.85f),
                    fontFamily = fontFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "🔊 ${glyph.exampleWord}",
                    color = secondaryAccent,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                )
            }

            Text(
                text = if (isTechTheme) {
                    "LAUNCHING ${targetApp.displayLabel.uppercase()}"
                } else {
                    "Opening ${targetApp.displayLabel}…"
                },
                color = fgColor,
                fontFamily = fontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )

            // Action Row: Cancel · Trace Again · Open Now
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, fgColor.copy(alpha = 0.22f), corner)
                        .clickable(onClick = onCancel)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Cancel",
                        color = fgColor.copy(alpha = 0.78f),
                        fontFamily = fontFamily,
                        fontSize = 12.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, accent.copy(alpha = 0.45f), corner)
                        .clickable(onClick = onTraceAgain)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Trace",
                        color = accent,
                        fontFamily = fontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1.2f)
                        .background(accent, corner)
                        .clickable(onClick = onLaunchNow)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Open Now",
                        color = if (isLight) Color(0xFFF6F4EE) else Color.Black,
                        fontFamily = fontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

/**
 * Draws the canonical calligraphy stroke-order animation for a [ScriptGlyph], optionally
 * showing the user's normalized strokes softly underneath for instant self-correction.
 */
@Composable
fun IdealGlyphStrokeCanvas(
    glyph: ScriptGlyph,
    progress: Float,
    strokeColor: Color,
    guideColor: Color,
    dotColor: Color,
    modifier: Modifier = Modifier,
    userOverlayStrokes: List<List<StrokePoint>> = emptyList(),
    userOverlayColor: Color = Color.Transparent,
) {
    Canvas(
        modifier = modifier
            .border(1.dp, guideColor, RoundedCornerShape(10.dp))
            .padding(10.dp),
    ) {
        val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
        drawLine(
            color = guideColor,
            start = Offset(size.width / 2f, 0f),
            end = Offset(size.width / 2f, size.height),
            strokeWidth = 1.dp.toPx(),
            pathEffect = dash,
        )
        drawLine(
            color = guideColor,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 1.dp.toPx(),
            pathEffect = dash,
        )

        // Optional user stroke overlay for direct visual comparison
        if (userOverlayStrokes.isNotEmpty() && userOverlayColor.alpha > 0f) {
            userOverlayStrokes.forEach { stroke ->
                if (stroke.size < 2) return@forEach
                val uPath = buildSmoothPath(stroke, size.width, size.height, 1f)
                drawPath(
                    path = uPath,
                    color = userOverlayColor,
                    style = Stroke(
                        width = 6.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }

        // Ghost ideal strokes behind animation
        glyph.strokes.forEach { stroke ->
            if (stroke.size < 2) return@forEach
            val ghostPath = buildSmoothPath(stroke, size.width, size.height, 1f)
            drawPath(
                path = ghostPath,
                color = guideColor.copy(alpha = 0.45f),
                style = Stroke(
                    width = 4.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }

        // Animated active ideal strokes in order
        glyph.strokes.forEachIndexed { idx, stroke ->
            if (stroke.size < 2) return@forEachIndexed
            val strokeFrac = (progress - idx).coerceIn(0f, 1f)
            if (strokeFrac <= 0f) return@forEachIndexed

            val path = buildSmoothPath(stroke, size.width, size.height, strokeFrac)
            drawPath(
                path = path,
                color = strokeColor,
                style = Stroke(
                    width = 4.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )

            // Start-of-stroke indicator ring
            val start = stroke.first()
            drawCircle(
                color = dotColor,
                radius = 3.2.dp.toPx(),
                center = Offset(start.x * size.width, start.y * size.height),
            )
        }
    }
}

internal fun normalizeToUnitBox(strokes: List<List<StrokePoint>>): List<List<StrokePoint>> {
    val allPts = strokes.flatten()
    if (allPts.size < 2) return emptyList()
    var minX = Float.MAX_VALUE
    var maxX = -Float.MAX_VALUE
    var minY = Float.MAX_VALUE
    var maxY = -Float.MAX_VALUE
    for (p in allPts) {
        minX = min(minX, p.x)
        maxX = max(maxX, p.x)
        minY = min(minY, p.y)
        maxY = max(maxY, p.y)
    }
    val span = max(max(maxX - minX, maxY - minY), 1f)
    val padX = (span - (maxX - minX)) / 2f
    val padY = (span - (maxY - minY)) / 2f
    // Map into [0.14..0.86] to align visually with HiraganaCatalog templates
    return strokes.map { stroke ->
        stroke.map { p ->
            StrokePoint(
                x = 0.14f + ((p.x - minX + padX) / span) * 0.72f,
                y = 0.14f + ((p.y - minY + padY) / span) * 0.72f,
            )
        }
    }
}

private fun buildSmoothPath(
    stroke: List<StrokePoint>,
    width: Float,
    height: Float,
    fraction: Float,
): Path {
    val path = Path()
    if (stroke.isEmpty()) return path

    val maxSegment = (stroke.size - 1).coerceAtLeast(1)
    val scaled = fraction.coerceIn(0f, 1f) * maxSegment
    val fullSegs = scaled.toInt().coerceAtMost(maxSegment)
    val remainder = scaled - fullSegs

    path.moveTo(stroke[0].x * width, stroke[0].y * height)
    for (i in 1..fullSegs) {
        val prev = stroke[i - 1]
        val curr = stroke[i]
        val midX = ((prev.x + curr.x) / 2f) * width
        val midY = ((prev.y + curr.y) / 2f) * height
        if (i == 1) {
            path.lineTo(midX, midY)
        } else {
            path.quadraticTo(prev.x * width, prev.y * height, midX, midY)
        }
        if (i == fullSegs && remainder <= 0.001f) {
            path.lineTo(curr.x * width, curr.y * height)
        }
    }

    if (fullSegs < maxSegment && remainder > 0.001f) {
        val a = stroke[fullSegs]
        val b = stroke[fullSegs + 1]
        val ex = (a.x + (b.x - a.x) * remainder) * width
        val ey = (a.y + (b.y - a.y) * remainder) * height
        path.lineTo(ex, ey)
    }
    return path
}
