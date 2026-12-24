package coldboot.launcher.ui.overlays

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coldboot.launcher.data.HiraganaCatalog
import coldboot.launcher.data.ScriptRecognizer
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.KanaMasteryLevel
import coldboot.launcher.model.RecognitionMatch
import coldboot.launcher.model.ScriptGlyph
import coldboot.launcher.model.StrokeGrade
import coldboot.launcher.model.StrokePoint
import coldboot.launcher.model.ThemeId
import coldboot.launcher.ui.theme.ThemePalettes
import kotlinx.coroutines.delay
import kotlin.math.hypot

private enum class ScriptPadTab {
    DRAW,
    CHART,
}

/**
 * Full-featured Hiragana learning & shortcut pad inspired by Write It! Japanese, Skritter,
 * Ringotan, and Dr. Moku:
 * - Calligraphic velocity-sensitive brush + tactile haptic feedback
 * - Optional Ghost Trace Guide with step-by-step active stroke indicator
 * - Quiz Mode (hides Kana glyph on hints so you recall from romaji/app name)
 * - Built-in 50音 Gojūon Chart color-coded by Mastery Tier with TTS audio & mnemonics
 */
@Composable
fun ScriptPadOverlay(
    state: HomeState,
    initialTraceGlyph: ScriptGlyph? = null,
    onMatchBoundApp: (ScriptGlyph, AppEntry, List<List<StrokePoint>>, Float) -> Unit,
    onSpeak: (String) -> Unit,
    onRecordPractice: (String) -> Unit,
    onAutoBindMnemonic: () -> Unit,
    onToggleShowHints: (Boolean) -> Unit,
    onToggleDrawOnHome: (Boolean) -> Unit,
    onToggleAudio: (Boolean) -> Unit,
    onToggleQuizMode: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val isLight = state.themeId.isLightSurface
    val isTechTheme = state.themeId == ThemeId.TACTICAL_HUD || state.themeId == ThemeId.TERMINAL
    val palette = ThemePalettes.resolve(state.tokens.paletteId)
    val haptics = LocalHapticFeedback.current

    val bgColor = if (isLight) Color(0xFFF6F4EE) else Color.Black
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
    val corner = RoundedCornerShape(if (isTechTheme) 2.dp else 12.dp)

    var activeTab by remember { mutableStateOf(ScriptPadTab.DRAW) }
    var traceGlyph by remember(initialTraceGlyph?.char) { mutableStateOf(initialTraceGlyph) }
    var inspectedChartGlyph by remember { mutableStateOf<ScriptGlyph?>(null) }

    val completedStrokes = remember { mutableStateListOf<List<StrokePoint>>() }
    var activeStroke by remember { mutableStateOf<List<StrokePoint>>(emptyList()) }
    var strokeRevision by remember { mutableIntStateOf(0) }
    var isDrawing by remember { mutableStateOf(false) }
    var lastMatches by remember { mutableStateOf<List<RecognitionMatch>>(emptyList()) }
    var statusText by remember(initialTraceGlyph?.char) {
        mutableStateOf(
            if (initialTraceGlyph != null) {
                "Trace ${initialTraceGlyph.char} (${initialTraceGlyph.romaji}) — ${initialTraceGlyph.strokeCount} strokes"
            } else {
                "Draw a Hiragana character"
            },
        )
    }

    val boundGlyphs = remember(state.kanaBindings) {
        state.kanaBindings.keys.mapNotNull { HiraganaCatalog.findByChar(it) }
    }
    val masteredCount = remember(state.kanaPracticeCounts) {
        HiraganaCatalog.all.count {
            KanaMasteryLevel.fromCount(state.kanaPracticeCounts[it.char] ?: 0) == KanaMasteryLevel.MASTERED
        }
    }

    fun evaluateDrawing(autoTrigger: Boolean) {
        if (completedStrokes.isEmpty()) return
        val strokesSnapshot = completedStrokes.toList()

        // If tracing a specific glyph, grade directly against that glyph!
        val tracing = traceGlyph
        if (tracing != null) {
            val match = ScriptRecognizer.recognize(strokesSnapshot, listOf(tracing), maxResults = 1).firstOrNull()
            if (match != null) {
                val grade = StrokeGrade.fromScore(match.score)
                onSpeak(tracing.char)
                onRecordPractice(tracing.char)
                val boundApp = state.kanaBindings[tracing.char]
                if (boundApp != null && autoTrigger && match.score >= 0.40f) {
                    completedStrokes.clear()
                    traceGlyph = null
                    onMatchBoundApp(tracing, boundApp, strokesSnapshot, match.score)
                } else {
                    statusText = "${tracing.char} (${tracing.romaji}) · ${grade.letter} (${grade.percent}%) — ${grade.caption}"
                    completedStrokes.clear()
                }
            }
            return
        }

        val pool = if (boundGlyphs.isNotEmpty()) boundGlyphs else HiraganaCatalog.all
        val matches = ScriptRecognizer.recognize(
            userStrokes = strokesSnapshot,
            candidates = pool,
            maxResults = 3,
        )
        lastMatches = matches
        val top = matches.firstOrNull()
        if (top == null) {
            statusText = "Could not recognize — try again"
            return
        }
        val targetApp = state.kanaBindings[top.glyph.char]
        if (targetApp != null && autoTrigger && top.score >= 0.42f) {
            completedStrokes.clear()
            onMatchBoundApp(top.glyph, targetApp, strokesSnapshot, top.score)
        } else if (targetApp != null) {
            statusText = "${top.glyph.char} (${top.glyph.romaji}) → ${targetApp.displayLabel} · tap below"
        } else {
            val grade = StrokeGrade.fromScore(top.score)
            onSpeak(top.glyph.char)
            onRecordPractice(top.glyph.char)
            statusText = "Practice: ${top.glyph.char} (${top.glyph.romaji}) · ${grade.letter} (${grade.percent}%)"
            completedStrokes.clear()
        }
    }

    // 750ms post-stroke debounce with live visual progress bar for natural multi-stroke Kana writing
    val debounceProgress = remember { Animatable(0f) }
    LaunchedEffect(strokeRevision, isDrawing) {
        if (isDrawing || completedStrokes.isEmpty()) {
            debounceProgress.snapTo(0f)
            return@LaunchedEffect
        }
        debounceProgress.snapTo(0f)
        debounceProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 750, easing = LinearEasing),
        )
        debounceProgress.snapTo(0f)
        evaluateDrawing(autoTrigger = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp),
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = if (isTechTheme) "SCRIPT_PAD // HIRAGANA" else "Hiragana Script Pad",
                    color = accent,
                    fontFamily = fontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${state.kanaBindings.size} bound · $masteredCount/46 mastered",
                    color = fgColor.copy(alpha = 0.55f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (state.scriptPad.audioEnabled) "🔊" else "🔇",
                    fontSize = 16.sp,
                    modifier = Modifier
                        .clickable { onToggleAudio(!state.scriptPad.audioEnabled) }
                        .padding(4.dp),
                )
                Text(
                    text = "Close ✕",
                    color = fgColor.copy(alpha = 0.7f),
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Primary Mode Switcher: Draw Pad vs 50音 Reference Chart
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MiniToggleChip(
                text = "Draw Pad",
                active = activeTab == ScriptPadTab.DRAW,
                accent = accent,
                fg = fgColor,
                corner = corner,
                modifier = Modifier.weight(1f),
                onClick = { activeTab = ScriptPadTab.DRAW },
            )
            MiniToggleChip(
                text = "50音 Chart & Mastery",
                active = activeTab == ScriptPadTab.CHART,
                accent = accent,
                fg = fgColor,
                corner = corner,
                modifier = Modifier.weight(1f),
                onClick = { activeTab = ScriptPadTab.CHART },
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (activeTab == ScriptPadTab.CHART) {
            // 50音 GOJŪON INTERACTIVE CHART TAB
            GojuonChartView(
                state = state,
                inspectedGlyph = inspectedChartGlyph,
                accent = accent,
                secondaryAccent = secondaryAccent,
                fgColor = fgColor,
                bgColor = bgColor,
                fontFamily = fontFamily,
                corner = corner,
                onSelectGlyph = { glyph ->
                    inspectedChartGlyph = glyph
                    onSpeak(glyph.char)
                },
                onSpeak = onSpeak,
                onStartTracing = { glyph ->
                    traceGlyph = glyph
                    completedStrokes.clear()
                    statusText = "Trace ${glyph.char} (${glyph.romaji}) — ${glyph.strokeCount} strokes"
                    activeTab = ScriptPadTab.DRAW
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        } else {
            // DRAW PAD TAB
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MiniToggleChip(
                    text = if (state.scriptPad.showHints) "Hints: ON" else "Hints: OFF",
                    active = state.scriptPad.showHints,
                    accent = accent,
                    fg = fgColor,
                    corner = corner,
                    modifier = Modifier.weight(1f),
                    onClick = { onToggleShowHints(!state.scriptPad.showHints) },
                )
                MiniToggleChip(
                    text = if (state.scriptPad.quizMode) "Quiz: ON" else "Quiz: OFF",
                    active = state.scriptPad.quizMode,
                    accent = accent,
                    fg = fgColor,
                    corner = corner,
                    modifier = Modifier.weight(1f),
                    onClick = { onToggleQuizMode(!state.scriptPad.quizMode) },
                )
                MiniToggleChip(
                    text = if (state.scriptPad.drawOnHome) "Home: ON" else "Home: OFF",
                    active = state.scriptPad.drawOnHome,
                    accent = accent,
                    fg = fgColor,
                    corner = corner,
                    modifier = Modifier.weight(1f),
                    onClick = { onToggleDrawOnHome(!state.scriptPad.drawOnHome) },
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Active Trace Banner OR Bound Kana Hint Strip
            val activeTrace = traceGlyph
            if (activeTrace != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, secondaryAccent.copy(alpha = 0.6f), corner)
                        .background(secondaryAccent.copy(alpha = 0.1f), corner)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tracing ${activeTrace.char} (${activeTrace.romaji}) · Stroke ${(completedStrokes.size + 1).coerceAtMost(activeTrace.strokeCount)}/${activeTrace.strokeCount}",
                            color = fgColor,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = activeTrace.mnemonic,
                            color = fgColor.copy(alpha = 0.7f),
                            fontStyle = FontStyle.Italic,
                            fontSize = 11.sp,
                        )
                    }
                    Text(
                        text = "Exit Trace",
                        color = accent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clickable {
                                traceGlyph = null
                                completedStrokes.clear()
                                statusText = "Draw a Hiragana character"
                            }
                            .padding(start = 8.dp, top = 4.dp, bottom = 4.dp),
                    )
                }
            } else if (state.kanaBindings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, accent.copy(alpha = 0.55f), corner)
                        .background(accent.copy(alpha = 0.1f), corner)
                        .clickable(onClick = onAutoBindMnemonic)
                        .padding(vertical = 10.dp, horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Auto-Bind Apps to Matching Hiragana (e.g. か→Camera)",
                        color = accent,
                        fontFamily = fontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            } else if (state.scriptPad.showHints) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.kanaBindings.entries.sortedBy { it.key }.forEach { (kana, app) ->
                        val glyph = HiraganaCatalog.findByChar(kana)
                        val count = state.kanaPracticeCounts[kana] ?: 0
                        val hideGlyphForRecall = state.scriptPad.quizMode && count >= 1
                        Row(
                            modifier = Modifier
                                .border(1.dp, fgColor.copy(alpha = 0.18f), corner)
                                .background(fgColor.copy(alpha = 0.04f), corner)
                                .clickable {
                                    if (glyph != null) {
                                        traceGlyph = glyph
                                        completedStrokes.clear()
                                        onSpeak(glyph.char)
                                        statusText = "Trace ${glyph.char} (${glyph.romaji}) → ${app.displayLabel}"
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = if (hideGlyphForRecall) "?" else kana,
                                color = accent,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${glyph?.romaji.orEmpty()} · ${app.displayLabel}",
                                color = fgColor.copy(alpha = 0.78f),
                                fontFamily = fontFamily,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Calligraphic Drawing Canvas Surface
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(1.dp, accent.copy(alpha = if (isTechTheme) 0.6f else 0.2f), corner)
                    .background(if (isLight) Color(0xFFFAF8F3) else Color(0xFF070709), corner),
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isDrawing = true
                                    lastMatches = emptyList()
                                    statusText = "Writing…"
                                    activeStroke = listOf(StrokePoint(offset.x, offset.y))
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val pos = change.position
                                    activeStroke = activeStroke + StrokePoint(pos.x, pos.y)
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
                    val guideColor = fgColor.copy(alpha = 0.1f)
                    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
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

                    // Ghost Trace Overlay when a traceGlyph is active
                    val ghost = traceGlyph
                    if (ghost != null) {
                        val squareSize = minOf(size.width, size.height) * 0.78f
                        val ox = (size.width - squareSize) / 2f
                        val oy = (size.height - squareSize) / 2f
                        val nextStrokeIdx = completedStrokes.size.coerceAtMost(ghost.strokes.lastIndex)

                        ghost.strokes.forEachIndexed { idx, stroke ->
                            if (stroke.size < 2) return@forEachIndexed
                            val isNext = idx == nextStrokeIdx
                            val isDone = idx < completedStrokes.size
                            val color = when {
                                isDone -> fgColor.copy(alpha = 0.08f)
                                isNext -> secondaryAccent.copy(alpha = 0.42f)
                                else -> fgColor.copy(alpha = 0.14f)
                            }
                            for (i in 1 until stroke.size) {
                                val a = stroke[i - 1]
                                val b = stroke[i]
                                drawLine(
                                    color = color,
                                    start = Offset(ox + a.x * squareSize, oy + a.y * squareSize),
                                    end = Offset(ox + b.x * squareSize, oy + b.y * squareSize),
                                    strokeWidth = (if (isNext) 10.dp else 7.dp).toPx(),
                                    cap = StrokeCap.Round,
                                )
                            }
                            if (isNext) {
                                val start = stroke.first()
                                drawCircle(
                                    color = secondaryAccent,
                                    radius = 8.dp.toPx(),
                                    center = Offset(ox + start.x * squareSize, oy + start.y * squareSize),
                                )
                            }
                        }
                    }

                    // Render user's calligraphic velocity-sensitive brush strokes
                    val allToDraw = completedStrokes.toList() + if (activeStroke.size >= 2) listOf(activeStroke) else emptyList()
                    allToDraw.forEach { stroke ->
                        drawCalligraphicStroke(
                            stroke = stroke,
                            color = accent,
                            minWidthPx = 4.dp.toPx(),
                            maxWidthPx = 11.dp.toPx(),
                        )
                    }
                }

                if (completedStrokes.isEmpty() && activeStroke.isEmpty() && traceGlyph == null) {
                    Text(
                        text = "あ",
                        color = fgColor.copy(alpha = 0.07f),
                        fontSize = 140.sp,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                // Live 750ms multi-stroke recognition timer bar
                if (debounceProgress.value > 0.01f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth(debounceProgress.value)
                            .height(3.dp)
                            .background(accent),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = statusText,
                color = fgColor.copy(alpha = 0.75f),
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
            )

            if (lastMatches.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    lastMatches.forEach { match ->
                        val boundApp = state.kanaBindings[match.glyph.char]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, accent.copy(alpha = 0.45f), corner)
                                .clickable(enabled = boundApp != null) {
                                    if (boundApp != null) {
                                        val snap = completedStrokes.toList()
                                        completedStrokes.clear()
                                        onMatchBoundApp(match.glyph, boundApp, snap, match.score)
                                    }
                                }
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${match.glyph.char} (${match.glyph.romaji})" +
                                    if (boundApp != null) " → ${boundApp.displayLabel}" else "",
                                color = fgColor,
                                fontFamily = fontFamily,
                                fontSize = 12.sp,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom Controls: Undo / Clear / Match Now
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MiniToggleChip(
                    text = "Undo",
                    active = false,
                    accent = accent,
                    fg = fgColor,
                    corner = corner,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (completedStrokes.isNotEmpty()) {
                            completedStrokes.removeAt(completedStrokes.lastIndex)
                            lastMatches = emptyList()
                        }
                    },
                )
                MiniToggleChip(
                    text = "Clear",
                    active = false,
                    accent = accent,
                    fg = fgColor,
                    corner = corner,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        completedStrokes.clear()
                        activeStroke = emptyList()
                        lastMatches = emptyList()
                        statusText = if (traceGlyph != null) {
                            "Trace ${traceGlyph!!.char} (${traceGlyph!!.romaji})"
                        } else {
                            "Draw a Hiragana character"
                        }
                    },
                )
                MiniToggleChip(
                    text = "Match Now",
                    active = completedStrokes.isNotEmpty(),
                    accent = accent,
                    fg = fgColor,
                    corner = corner,
                    modifier = Modifier.weight(1f),
                    onClick = { evaluateDrawing(autoTrigger = true) },
                )
            }
        }
    }
}

@Composable
private fun GojuonChartView(
    state: HomeState,
    inspectedGlyph: ScriptGlyph?,
    accent: Color,
    secondaryAccent: Color,
    fgColor: Color,
    bgColor: Color,
    fontFamily: FontFamily,
    corner: RoundedCornerShape,
    onSelectGlyph: (ScriptGlyph) -> Unit,
    onSpeak: (String) -> Unit,
    onStartTracing: (ScriptGlyph) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Selected Kana Study Card (animated stroke order + mnemonic + audio + Trace CTA)
        if (inspectedGlyph != null) {
            val practiceCount = state.kanaPracticeCounts[inspectedGlyph.char] ?: 0
            val mastery = KanaMasteryLevel.fromCount(practiceCount)
            val boundApp = state.kanaBindings[inspectedGlyph.char]
            val animProgress = remember(inspectedGlyph.char) { Animatable(0f) }

            LaunchedEffect(inspectedGlyph.char) {
                val n = inspectedGlyph.strokes.size.coerceAtLeast(1)
                animProgress.snapTo(0f)
                animProgress.animateTo(
                    targetValue = n.toFloat(),
                    animationSpec = tween(durationMillis = n * 350, easing = LinearEasing),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accent.copy(alpha = 0.55f), corner)
                    .background(fgColor.copy(alpha = 0.04f), corner)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IdealGlyphStrokeCanvas(
                    glyph = inspectedGlyph,
                    progress = animProgress.value,
                    strokeColor = accent,
                    guideColor = fgColor.copy(alpha = 0.14f),
                    dotColor = secondaryAccent,
                    modifier = Modifier.size(92.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "${inspectedGlyph.char} (${inspectedGlyph.romaji})",
                            color = accent,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                        )
                        Text(
                            text = "🔊",
                            fontSize = 15.sp,
                            modifier = Modifier.clickable { onSpeak(inspectedGlyph.char) },
                        )
                        Text(
                            text = mastery.label,
                            color = secondaryAccent,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                        )
                    }
                    Text(
                        text = inspectedGlyph.mnemonic,
                        color = fgColor.copy(alpha = 0.85f),
                        fontStyle = FontStyle.Italic,
                        fontSize = 11.sp,
                    )
                    Text(
                        text = "🔊 ${inspectedGlyph.exampleWord}",
                        color = secondaryAccent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        modifier = Modifier.clickable {
                            onSpeak(inspectedGlyph.exampleWord.substringBefore(" "))
                        },
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .background(accent, RoundedCornerShape(6.dp))
                                .clickable { onStartTracing(inspectedGlyph) }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "Trace It",
                                color = bgColor,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        if (boundApp != null) {
                            Text(
                                text = "→ ${boundApp.displayLabel}",
                                color = fgColor.copy(alpha = 0.7f),
                                fontFamily = fontFamily,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
            }
        } else {
            Text(
                text = "Tap any Kana to hear pronunciation, inspect stroke order, or trace it.",
                color = fgColor.copy(alpha = 0.55f),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
            )
        }

        // Classic 5-Column Gojūon Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            HiraganaCatalog.gojuonRows.forEach { (_, cells) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    cells.forEach { glyph ->
                        if (glyph == null) {
                            Spacer(modifier = Modifier.weight(1f))
                        } else {
                            val count = state.kanaPracticeCounts[glyph.char] ?: 0
                            val mastery = KanaMasteryLevel.fromCount(count)
                            val isBound = glyph.char in state.kanaBindings
                            val isSelected = inspectedGlyph?.char == glyph.char
                            val borderColor = when {
                                isSelected -> accent
                                mastery == KanaMasteryLevel.MASTERED -> accent.copy(alpha = 0.8f)
                                isBound -> secondaryAccent.copy(alpha = 0.6f)
                                else -> fgColor.copy(alpha = 0.14f)
                            }
                            val fillAlpha = when (mastery) {
                                KanaMasteryLevel.MASTERED -> 0.22f
                                KanaMasteryLevel.PROFICIENT -> 0.14f
                                KanaMasteryLevel.FAMILIAR -> 0.08f
                                KanaMasteryLevel.NOVICE -> 0.04f
                                KanaMasteryLevel.NEW -> 0.01f
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                                    .background(accent.copy(alpha = fillAlpha), RoundedCornerShape(8.dp))
                                    .clickable { onSelectGlyph(glyph) }
                                    .padding(vertical = 7.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = glyph.char,
                                    color = fgColor,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Normal,
                                )
                                Text(
                                    text = glyph.romaji + if (isBound) " •" else "",
                                    color = if (isBound) secondaryAccent else fgColor.copy(alpha = 0.55f),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact embedded drawing surface rendered directly on the lower Home canvas when
 * `scriptPad.drawOnHome == true`. Lets users draw Hiragana shortcuts straight on Home!
 */
@Composable
fun HomeEmbeddedScriptPad(
    state: HomeState,
    onMatchBoundApp: (ScriptGlyph, AppEntry, List<List<StrokePoint>>, Float) -> Unit,
    onOpenFullPad: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLight = state.themeId.isLightSurface
    val isTechTheme = state.themeId == ThemeId.TACTICAL_HUD || state.themeId == ThemeId.TERMINAL
    val palette = ThemePalettes.resolve(state.tokens.paletteId)
    val haptics = LocalHapticFeedback.current
    val fg = if (isLight) Color(0xFF141413) else Color.White
    val accent = when {
        isLight -> Color(0xFF141413)
        isTechTheme -> palette.primary
        else -> Color.White
    }
    val corner = RoundedCornerShape(if (isTechTheme) 2.dp else 14.dp)

    val completedStrokes = remember { mutableStateListOf<List<StrokePoint>>() }
    var activeStroke by remember { mutableStateOf<List<StrokePoint>>(emptyList()) }
    var strokeRevision by remember { mutableIntStateOf(0) }
    var isDrawing by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    val boundGlyphs = remember(state.kanaBindings) {
        state.kanaBindings.keys.mapNotNull { HiraganaCatalog.findByChar(it) }
    }

    val homeDebounce = remember { Animatable(0f) }
    LaunchedEffect(strokeRevision, isDrawing) {
        if (isDrawing || completedStrokes.isEmpty()) {
            homeDebounce.snapTo(0f)
            return@LaunchedEffect
        }
        homeDebounce.snapTo(0f)
        homeDebounce.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 750, easing = LinearEasing),
        )
        homeDebounce.snapTo(0f)
        if (boundGlyphs.isEmpty()) {
            completedStrokes.clear()
            onOpenFullPad()
            return@LaunchedEffect
        }
        val snapshot = completedStrokes.toList()
        val top = ScriptRecognizer.recognize(snapshot, boundGlyphs, maxResults = 1).firstOrNull()
        completedStrokes.clear()
        if (top != null && top.score >= 0.40f) {
            val app = state.kanaBindings[top.glyph.char]
            if (app != null) {
                feedback = null
                onMatchBoundApp(top.glyph, app, snapshot, top.score)
            }
        } else {
            feedback = "Try again · tap あ for chart"
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp)
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .border(1.dp, accent.copy(alpha = 0.25f), corner)
            .background(fg.copy(alpha = 0.03f), corner),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isDrawing = true
                            feedback = null
                            activeStroke = listOf(StrokePoint(offset.x, offset.y))
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            activeStroke = activeStroke + StrokePoint(change.position.x, change.position.y)
                        },
                        onDragEnd = {
                            if (activeStroke.size >= 2) completedStrokes.add(activeStroke)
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
            val all = completedStrokes.toList() + if (activeStroke.size >= 2) listOf(activeStroke) else emptyList()
            all.forEach { stroke ->
                drawCalligraphicStroke(
                    stroke = stroke,
                    color = accent,
                    minWidthPx = 3.5.dp.toPx(),
                    maxWidthPx = 8.5.dp.toPx(),
                )
            }
        }

        if (completedStrokes.isEmpty() && activeStroke.isEmpty()) {
            Text(
                text = feedback ?: if (state.kanaBindings.isEmpty()) {
                    "あ  Draw pad active · tap あ below to auto-bind apps"
                } else {
                    "あ  Draw a Hiragana shortcut here"
                },
                color = fg.copy(alpha = 0.34f),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        if (homeDebounce.value > 0.01f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(homeDebounce.value)
                    .height(2.5.dp)
                    .background(accent),
            )
        }
    }
}

/**
 * Velocity-sensitive calligraphic ink renderer: slower segments draw richer brush strokes
 * while fast flicks taper crisply, mimicking Skritter & Kanji Study's brush feel.
 */
private fun DrawScope.drawCalligraphicStroke(
    stroke: List<StrokePoint>,
    color: Color,
    minWidthPx: Float,
    maxWidthPx: Float,
) {
    if (stroke.size < 2) return
    var smoothedWidth = (minWidthPx + maxWidthPx) * 0.55f
    val lastIdx = stroke.lastIndex
    for (i in 1..lastIdx) {
        val prev = stroke[i - 1]
        val curr = stroke[i]
        val dist = hypot(curr.x - prev.x, curr.y - prev.y)
        val speedNorm = (dist / 42f).coerceIn(0f, 1f)
        // Taper the very end of the stroke slightly like a real brush lift (harai)
        val tailFactor = if (i >= lastIdx - 2) 0.72f else 1f
        val targetWidth = (maxWidthPx - (maxWidthPx - minWidthPx) * speedNorm) * tailFactor
        smoothedWidth = smoothedWidth * 0.65f + targetWidth * 0.35f

        drawLine(
            color = color,
            start = Offset(prev.x, prev.y),
            end = Offset(curr.x, curr.y),
            strokeWidth = smoothedWidth,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun MiniToggleChip(
    text: String,
    active: Boolean,
    accent: Color,
    fg: Color,
    corner: RoundedCornerShape,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .border(1.dp, if (active) accent else fg.copy(alpha = 0.2f), corner)
            .background(if (active) accent.copy(alpha = 0.14f) else Color.Transparent, corner)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (active) accent else fg.copy(alpha = 0.72f),
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
        )
    }
}
