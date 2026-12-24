package coldboot.launcher.ui.overlays

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coldboot.launcher.data.ScriptRecognizer
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.ScriptGlyph
import coldboot.launcher.model.StrokePoint
import coldboot.launcher.model.ThemeId
import coldboot.launcher.ui.theme.ThemePalettes
import kotlinx.coroutines.delay
import kotlin.math.hypot

/**
 * Calm, clutter-free full-screen trace gate shown when tapping any app in Frequented.
 * Trace the assigned Hiragana symbol -> brief ideal character + romaji + audio confirmation -> app opens.
 */
@Composable
fun SymbolTraceGateOverlay(
    app: AppEntry,
    glyph: ScriptGlyph,
    state: HomeState,
    onSpeak: (String) -> Unit,
    onTraceComplete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isLight = state.themeId.isLightSurface
    val isTech = state.themeId == ThemeId.TACTICAL_HUD || state.themeId == ThemeId.TERMINAL
    val palette = ThemePalettes.resolve(state.tokens.paletteId)
    val haptics = LocalHapticFeedback.current

    val bgColor = if (isLight) Color(0xFFF6F4EE) else Color.Black
    val fgColor = if (isLight) Color(0xFF141413) else Color.White
    val accent = when {
        isLight -> Color(0xFF141413)
        isTech -> palette.primary
        else -> Color.White
    }
    val guideAccent = if (isLight) Color(0xFF5D5B55) else palette.secondary
    val fontFamily = when {
        state.themeId == ThemeId.PAPER -> FontFamily.Serif
        isTech -> FontFamily.Monospace
        else -> FontFamily.Default
    }
    val corner = RoundedCornerShape(if (isTech) 2.dp else 18.dp)

    val completedStrokes = remember(app.componentKey, glyph.char) { mutableStateListOf<List<StrokePoint>>() }
    var activeStroke by remember { mutableStateOf<List<StrokePoint>>(emptyList()) }
    var strokeRevision by remember { mutableIntStateOf(0) }
    var isDrawing by remember { mutableStateOf(false) }
    var peekGuide by remember(app.componentKey) { mutableStateOf(false) }
    var retryHint by remember { mutableStateOf<String?>(null) }
    var unlocked by remember(app.componentKey, glyph.char) { mutableStateOf(false) }

    val showGhostGuide = state.scriptPad.showHints || peekGuide || retryHint != null
    val checkProgress = remember { Animatable(0f) }

    // Evaluate once strokes are drawn (snappy 360ms when stroke count matches, 750ms otherwise)
    LaunchedEffect(strokeRevision, isDrawing, unlocked) {
        if (unlocked || isDrawing || completedStrokes.isEmpty()) {
            checkProgress.snapTo(0f)
            return@LaunchedEffect
        }
        val waitMs = if (completedStrokes.size >= glyph.strokeCount) 360 else 780
        checkProgress.snapTo(0f)
        checkProgress.animateTo(1f, animationSpec = tween(waitMs, easing = LinearEasing))
        checkProgress.snapTo(0f)

        val match = ScriptRecognizer.recognize(
            userStrokes = completedStrokes.toList(),
            candidates = listOf(glyph),
            maxResults = 1,
        ).firstOrNull()

        if (match != null && match.score >= 0.34f) {
            unlocked = true
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onSpeak(glyph.char)
            delay(580L)
            onTraceComplete()
        } else {
            completedStrokes.clear()
            retryHint = "Trace the guide once more"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Quiet Top Bar: App Name + Close
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (isTech) app.displayLabel.uppercase() else app.displayLabel,
                color = fgColor.copy(alpha = 0.72f),
                fontFamily = fontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
            )
            Text(
                text = "✕",
                color = fgColor.copy(alpha = 0.55f),
                fontSize = 18.sp,
                modifier = Modifier
                    .clickable(onClick = onDismiss)
                    .padding(6.dp),
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        if (unlocked) {
            // Brief serene confirmation: ideal glyph + romaji before app opens
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = glyph.char,
                    color = accent,
                    fontSize = 104.sp,
                    fontWeight = FontWeight.Light,
                )
                Text(
                    text = glyph.romaji.uppercase(),
                    color = fgColor.copy(alpha = 0.78f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 20.sp,
                    letterSpacing = 4.sp,
                )
            }
        } else {
            // Calm Square Tracing Surface
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .border(1.dp, fgColor.copy(alpha = if (isTech) 0.35f else 0.14f), corner)
                    .background(fgColor.copy(alpha = 0.02f), corner),
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(glyph.char) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isDrawing = true
                                    retryHint = null
                                    activeStroke = listOf(StrokePoint(offset.x, offset.y))
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    activeStroke = activeStroke + StrokePoint(change.position.x, change.position.y)
                                },
                                onDragEnd = {
                                    if (activeStroke.size >= 2) {
                                        completedStrokes.add(activeStroke)
                                    }
                                    activeStroke = emptyList()
                                    isDrawing = false
                                    strokeRevision++
                                },
                                onDragCancel = {
                                    activeStroke = emptyList()
                                    isDrawing = false
                                },
                            )
                        },
                ) {
                    val crosshair = fgColor.copy(alpha = 0.07f)
                    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    drawLine(
                        color = crosshair,
                        start = Offset(size.width / 2f, 0f),
                        end = Offset(size.width / 2f, size.height),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash,
                    )
                    drawLine(
                        color = crosshair,
                        start = Offset(0f, size.height / 2f),
                        end = Offset(size.width, size.height / 2f),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash,
                    )

                    // Ghost stroke guide
                    if (showGhostGuide) {
                        val inset = size.width * 0.11f
                        val span = size.width - inset * 2f
                        val nextIdx = completedStrokes.size.coerceAtMost(glyph.strokes.lastIndex)

                        glyph.strokes.forEachIndexed { idx, stroke ->
                            if (stroke.size < 2) return@forEachIndexed
                            val isNext = idx == nextIdx
                            val isDone = idx < completedStrokes.size
                            val strokeCol = when {
                                isDone -> fgColor.copy(alpha = 0.07f)
                                isNext -> guideAccent.copy(alpha = 0.34f)
                                else -> fgColor.copy(alpha = 0.12f)
                            }
                            for (i in 1 until stroke.size) {
                                val a = stroke[i - 1]
                                val b = stroke[i]
                                drawLine(
                                    color = strokeCol,
                                    start = Offset(inset + a.x * span, inset + a.y * span),
                                    end = Offset(inset + b.x * span, inset + b.y * span),
                                    strokeWidth = (if (isNext) 9.dp else 6.dp).toPx(),
                                    cap = StrokeCap.Round,
                                )
                            }
                            if (isNext) {
                                val start = stroke.first()
                                drawCircle(
                                    color = guideAccent.copy(alpha = 0.85f),
                                    radius = 6.dp.toPx(),
                                    center = Offset(inset + start.x * span, inset + start.y * span),
                                )
                            }
                        }
                    }

                    // Calligraphic ink strokes
                    val all = completedStrokes.toList() + if (activeStroke.size >= 2) listOf(activeStroke) else emptyList()
                    all.forEach { stroke ->
                        drawMinimalCalligraphicStroke(
                            stroke = stroke,
                            color = accent,
                            minWidthPx = 4.dp.toPx(),
                            maxWidthPx = 10.dp.toPx(),
                        )
                    }
                }

                if (checkProgress.value > 0.01f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth(checkProgress.value)
                            .height(2.5.dp)
                            .background(accent),
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Clean Romaji + Audio tap
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clickable { onSpeak(glyph.char) }
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text(
                    text = glyph.romaji,
                    color = accent,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.sp,
                )
                if (state.scriptPad.audioEnabled) {
                    Text(
                        text = "🔊",
                        fontSize = 14.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = retryHint ?: "Stroke ${(completedStrokes.size + 1).coerceAtMost(glyph.strokeCount)} of ${glyph.strokeCount}",
                color = fgColor.copy(alpha = 0.48f),
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = glyph.mnemonic,
                color = fgColor.copy(alpha = 0.36f),
                fontFamily = fontFamily,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Ultra-minimal bottom links (only Clear or Peek when needed)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!unlocked && completedStrokes.isNotEmpty()) {
                Text(
                    text = "Clear",
                    color = fgColor.copy(alpha = 0.55f),
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable {
                            completedStrokes.clear()
                            activeStroke = emptyList()
                            retryHint = null
                        }
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                )
            } else if (!unlocked && !showGhostGuide) {
                Text(
                    text = "Show guide",
                    color = fgColor.copy(alpha = 0.45f),
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable { peekGuide = true }
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
        }
    }
}

private fun DrawScope.drawMinimalCalligraphicStroke(
    stroke: List<StrokePoint>,
    color: Color,
    minWidthPx: Float,
    maxWidthPx: Float,
) {
    if (stroke.size < 2) return
    var smoothed = (minWidthPx + maxWidthPx) * 0.55f
    val lastIdx = stroke.lastIndex
    for (i in 1..lastIdx) {
        val prev = stroke[i - 1]
        val curr = stroke[i]
        val speedNorm = (hypot(curr.x - prev.x, curr.y - prev.y) / 42f).coerceIn(0f, 1f)
        val tail = if (i >= lastIdx - 2) 0.72f else 1f
        val target = (maxWidthPx - (maxWidthPx - minWidthPx) * speedNorm) * tail
        smoothed = smoothed * 0.65f + target * 0.35f
        drawLine(
            color = color,
            start = Offset(prev.x, prev.y),
            end = Offset(curr.x, curr.y),
            strokeWidth = smoothed,
            cap = StrokeCap.Round,
        )
    }
}
