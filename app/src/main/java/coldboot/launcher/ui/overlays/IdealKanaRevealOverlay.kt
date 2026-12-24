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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.ScriptGlyph
import coldboot.launcher.model.ThemeId
import coldboot.launcher.ui.theme.ThemePalettes
import kotlinx.coroutines.delay

/**
 * Displays the ideal animated stroke-order drawing, crisp native Hiragana character,
 * and romaji reading for ~1.1s before launching the bound app.
 */
@Composable
fun IdealKanaRevealOverlay(
    glyph: ScriptGlyph,
    targetApp: AppEntry,
    practiceCount: Int,
    state: HomeState,
    onLaunchNow: () -> Unit,
    onCancel: () -> Unit,
) {
    val isTechTheme = state.themeId == ThemeId.TACTICAL_HUD || state.themeId == ThemeId.TERMINAL
    val isLight = state.themeId.isLightSurface
    val palette = ThemePalettes.resolve(state.tokens.paletteId)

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

    // Animate ideal stroke progression from 0f .. glyph.strokes.size.toFloat()
    val strokeProgress = remember(glyph.char) { Animatable(0f) }

    LaunchedEffect(glyph.char, targetApp.componentKey) {
        val totalStrokes = glyph.strokes.size.coerceAtLeast(1)
        strokeProgress.snapTo(0f)
        strokeProgress.animateTo(
            targetValue = totalStrokes.toFloat(),
            animationSpec = tween(
                durationMillis = (totalStrokes * 280).coerceIn(650, 1150),
                easing = LinearEasing,
            ),
        )
        delay(220L)
        onLaunchNow()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .clickable(onClick = onLaunchNow)
            .padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, accent.copy(alpha = if (isTechTheme) 0.85f else 0.25f), corner)
                .background(if (isLight) Color(0xFFF6F4EE) else Color.Black, corner)
                .clickable(enabled = false) {}
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (isTechTheme) "KANA_MATCH // IDEAL_STROKE" else "Hiragana Shortcut",
                color = accent.copy(alpha = 0.78f),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                letterSpacing = 1.5.sp,
            )

            // Side-by-side: Ideal Animated Stroke Guide + Crisp Native Glyph & Romaji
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
                    modifier = Modifier.size(136.dp),
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = glyph.char,
                        color = fgColor,
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Light,
                    )
                    Text(
                        text = glyph.romaji.uppercase(),
                        color = accent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                    )
                    Text(
                        text = "${glyph.strokeCount} ${if (glyph.strokeCount == 1) "stroke" else "strokes"}",
                        color = fgColor.copy(alpha = 0.5f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isTechTheme) {
                        "LAUNCHING ${targetApp.displayLabel.uppercase()}"
                    } else {
                        "Opening ${targetApp.displayLabel}…"
                    },
                    color = fgColor,
                    fontFamily = fontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                )
                if (practiceCount > 0) {
                    Text(
                        text = "Practiced ${practiceCount + 1}×",
                        color = secondaryAccent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, fgColor.copy(alpha = 0.25f), corner)
                        .clickable(onClick = onCancel)
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Cancel",
                        color = fgColor.copy(alpha = 0.78f),
                        fontFamily = fontFamily,
                        fontSize = 13.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(accent, corner)
                        .clickable(onClick = onLaunchNow)
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Open Now",
                        color = if (isLight) Color(0xFFF6F4EE) else Color.Black,
                        fontFamily = fontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

/**
 * Draws the canonical calligraphy stroke-order animation for a [ScriptGlyph].
 * [progress] ranges from 0f to glyph.strokes.size.toFloat().
 */
@Composable
fun IdealGlyphStrokeCanvas(
    glyph: ScriptGlyph,
    progress: Float,
    strokeColor: Color,
    guideColor: Color,
    dotColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .border(1.dp, guideColor, RoundedCornerShape(10.dp))
            .padding(10.dp),
    ) {
        val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
        // Calligraphy quadrant crosshairs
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

        // Animated active strokes in order
        glyph.strokes.forEachIndexed { idx, stroke ->
            if (stroke.size < 2) return@forEachIndexed
            val strokeFrac = (progress - idx).coerceIn(0f, 1f)
            if (strokeFrac <= 0f) return@forEachIndexed

            val path = buildSmoothPath(stroke, size.width, size.height, strokeFrac)
            drawPath(
                path = path,
                color = strokeColor,
                style = Stroke(
                    width = 5.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )

            // Start-of-stroke indicator dot
            val start = stroke.first()
            drawCircle(
                color = dotColor,
                radius = 3.dp.toPx(),
                center = Offset(start.x * size.width, start.y * size.height),
            )
        }
    }
}

private fun buildSmoothPath(
    stroke: List<coldboot.launcher.model.StrokePoint>,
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
