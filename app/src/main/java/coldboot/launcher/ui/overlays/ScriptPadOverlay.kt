package coldboot.launcher.ui.overlays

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coldboot.launcher.data.HiraganaCatalog
import coldboot.launcher.data.ScriptRecognizer
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.RecognitionMatch
import coldboot.launcher.model.ScriptGlyph
import coldboot.launcher.model.StrokePoint
import coldboot.launcher.model.ThemeId
import coldboot.launcher.ui.theme.ThemePalettes
import kotlinx.coroutines.delay

/**
 * Full-screen Hiragana drawing pad overlay.
 * Users draw a multi-stroke Hiragana character; after a 750ms pause (or tapping Go),
 * Coldboot recognizes it and launches the bound app via IdealKanaRevealOverlay.
 */
@Composable
fun ScriptPadOverlay(
    state: HomeState,
    onMatchBoundApp: (ScriptGlyph, AppEntry) -> Unit,
    onAutoBindMnemonic: () -> Unit,
    onToggleShowHints: (Boolean) -> Unit,
    onToggleDrawOnHome: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val isLight = state.themeId.isLightSurface
    val isTechTheme = state.themeId == ThemeId.TACTICAL_HUD || state.themeId == ThemeId.TERMINAL
    val palette = ThemePalettes.resolve(state.tokens.paletteId)

    val bgColor = if (isLight) Color(0xFFF6F4EE) else Color.Black
    val fgColor = if (isLight) Color(0xFF141413) else Color.White
    val accent = when {
        isLight -> Color(0xFF141413)
        isTechTheme -> palette.primary
        else -> Color.White
    }
    val fontFamily = when {
        state.themeId == ThemeId.PAPER -> FontFamily.Serif
        isTechTheme -> FontFamily.Monospace
        else -> FontFamily.Default
    }
    val corner = RoundedCornerShape(if (isTechTheme) 2.dp else 12.dp)

    val completedStrokes = remember { mutableStateListOf<List<StrokePoint>>() }
    var activeStroke by remember { mutableStateOf<List<StrokePoint>>(emptyList()) }
    var strokeRevision by remember { mutableIntStateOf(0) }
    var isDrawing by remember { mutableStateOf(false) }
    var lastMatches by remember { mutableStateOf<List<RecognitionMatch>>(emptyList()) }
    var statusText by remember { mutableStateOf("Draw a Hiragana character") }

    val boundGlyphs = remember(state.kanaBindings) {
        state.kanaBindings.keys.mapNotNull { HiraganaCatalog.findByChar(it) }
    }

    fun evaluateDrawing(autoTrigger: Boolean) {
        if (completedStrokes.isEmpty()) return
        // Prefer matching against bound glyphs first for ultra-high shortcut accuracy;
        // fall back to full 46-Hiragana catalog when nothing is bound (practice mode).
        val pool = if (boundGlyphs.isNotEmpty()) boundGlyphs else HiraganaCatalog.all
        val matches = ScriptRecognizer.recognize(
            userStrokes = completedStrokes.toList(),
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
            onMatchBoundApp(top.glyph, targetApp)
        } else if (targetApp != null) {
            statusText = "${top.glyph.char} (${top.glyph.romaji}) → ${targetApp.displayLabel} · tap below to launch"
        } else {
            statusText = "Recognized ${top.glyph.char} (${top.glyph.romaji}) — not bound to an app yet"
        }
    }

    // 750ms post-stroke debounce for natural multi-stroke Kana writing
    LaunchedEffect(strokeRevision, isDrawing) {
        if (isDrawing || completedStrokes.isEmpty()) return@LaunchedEffect
        delay(750L)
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
                    text = "${state.kanaBindings.size} bound shortcuts · 46 Kana offline",
                    color = fgColor.copy(alpha = 0.55f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                )
            }
            Text(
                text = "Close ✕",
                color = fgColor.copy(alpha = 0.7f),
                fontFamily = fontFamily,
                fontSize = 13.sp,
                modifier = Modifier
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Toggles Row (Hints + Home Pad Mode)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                text = if (state.scriptPad.drawOnHome) "Home Pad: ON" else "Home Pad: OFF",
                active = state.scriptPad.drawOnHome,
                accent = accent,
                fg = fgColor,
                corner = corner,
                modifier = Modifier.weight(1f),
                onClick = { onToggleDrawOnHome(!state.scriptPad.drawOnHome) },
            )
        }

        // Bound Kana Hint Strip (or Auto-Bind prompt if empty)
        Spacer(modifier = Modifier.height(10.dp))
        if (state.kanaBindings.isEmpty()) {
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
                    Row(
                        modifier = Modifier
                            .border(1.dp, fgColor.copy(alpha = 0.18f), corner)
                            .background(fgColor.copy(alpha = 0.04f), corner)
                            .clickable {
                                if (glyph != null) onMatchBoundApp(glyph, app)
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = kana,
                            color = accent,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${glyph?.romaji.orEmpty()} · ${app.displayLabel}",
                            color = fgColor.copy(alpha = 0.75f),
                            fontFamily = fontFamily,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Main Drawing Canvas Surface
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

                val allToDraw = completedStrokes.toList() + if (activeStroke.size >= 2) listOf(activeStroke) else emptyList()
                allToDraw.forEach { stroke ->
                    drawInkStroke(stroke = stroke, color = accent, widthPx = 7.dp.toPx())
                }
            }

            if (completedStrokes.isEmpty() && activeStroke.isEmpty()) {
                Text(
                    text = "あ",
                    color = fgColor.copy(alpha = 0.08f),
                    fontSize = 140.sp,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Recognition Status & Candidate Chips
        Text(
            text = statusText,
            color = fgColor.copy(alpha = 0.72f),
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
                                    completedStrokes.clear()
                                    onMatchBoundApp(match.glyph, boundApp)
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

        Spacer(modifier = Modifier.height(10.dp))

        // Bottom Controls: Undo / Clear / Recognize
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
                    statusText = "Draw a Hiragana character"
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

/**
 * Compact embedded drawing surface rendered directly on the lower Home canvas when
 * `scriptPad.drawOnHome == true`. Lets users draw Hiragana shortcuts straight on Home!
 */
@Composable
fun HomeEmbeddedScriptPad(
    state: HomeState,
    onMatchBoundApp: (ScriptGlyph, AppEntry) -> Unit,
    onOpenFullPad: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLight = state.themeId.isLightSurface
    val isTechTheme = state.themeId == ThemeId.TACTICAL_HUD || state.themeId == ThemeId.TERMINAL
    val palette = ThemePalettes.resolve(state.tokens.paletteId)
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

    LaunchedEffect(strokeRevision, isDrawing) {
        if (isDrawing || completedStrokes.isEmpty()) return@LaunchedEffect
        delay(750L)
        if (boundGlyphs.isEmpty()) {
            completedStrokes.clear()
            onOpenFullPad()
            return@LaunchedEffect
        }
        val top = ScriptRecognizer.recognize(completedStrokes.toList(), boundGlyphs, maxResults = 1).firstOrNull()
        completedStrokes.clear()
        if (top != null && top.score >= 0.40f) {
            val app = state.kanaBindings[top.glyph.char]
            if (app != null) {
                feedback = null
                onMatchBoundApp(top.glyph, app)
            }
        } else {
            feedback = "Try again"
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
                drawInkStroke(stroke = stroke, color = accent, widthPx = 5.5.dp.toPx())
            }
        }

        if (completedStrokes.isEmpty() && activeStroke.isEmpty()) {
            Text(
                text = feedback ?: if (state.kanaBindings.isEmpty()) {
                    "あ  Draw pad active · tap あ below to auto-bind apps"
                } else {
                    "あ  Draw a Hiragana shortcut here"
                },
                color = fg.copy(alpha = 0.32f),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawInkStroke(
    stroke: List<StrokePoint>,
    color: Color,
    widthPx: Float,
) {
    if (stroke.size < 2) return
    val path = Path()
    path.moveTo(stroke[0].x, stroke[0].y)
    for (i in 1 until stroke.size) {
        val prev = stroke[i - 1]
        val curr = stroke[i]
        val midX = (prev.x + curr.x) / 2f
        val midY = (prev.y + curr.y) / 2f
        path.quadraticTo(prev.x, prev.y, midX, midY)
    }
    path.lineTo(stroke.last().x, stroke.last().y)
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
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
