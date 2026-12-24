package coldboot.launcher.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coldboot.launcher.model.FontStyleId
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.ListAlignment
import coldboot.launcher.model.ThemeId

object MinimalistRenderer : ThemeRenderer {
    override val id: ThemeId = ThemeId.MINIMALIST

    @OptIn(ExperimentalFoundationApi::class)
    @Composable
    override fun RenderHome(
        state: HomeState,
        actions: ThemeActions,
    ) {
        val palette = ThemePalettes.resolve(state.tokens.paletteId)
        val scrollState = rememberScrollState()
        val haptics = LocalHapticFeedback.current
        val fontFamily = when (state.tokens.fontStyle) {
            FontStyleId.SANS -> FontFamily.SansSerif
            FontStyleId.MONO -> FontFamily.Monospace
            FontStyleId.SERIF -> FontFamily.Serif
        }
        val scale = state.tokens.textScale.factor
        val textAlign = when (state.tokens.listAlignment) {
            ListAlignment.START -> TextAlign.Start
            ListAlignment.CENTER -> TextAlign.Center
            ListAlignment.END -> TextAlign.End
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .verticalScroll(scrollState)
                .padding(horizontal = 34.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Circular Battery + Clock Ring
            Box(
                modifier = Modifier.size(164.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 2.dp.toPx()
                    val inset = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val topLeft = Offset(inset, inset)

                    drawArc(
                        color = Color.White.copy(alpha = 0.12f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth),
                    )
                    drawArc(
                        color = palette.ring,
                        startAngle = -90f,
                        sweepAngle = (state.batteryPercent.coerceIn(0, 100) / 100f) * 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = state.formattedTime,
                        color = Color.White,
                        fontFamily = fontFamily,
                        fontSize = (36f * scale).sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-0.5).sp,
                        modifier = Modifier.clickable { actions.onOpenClock() },
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = state.formattedDate,
                        color = Color.White.copy(alpha = 0.55f),
                        fontFamily = fontFamily,
                        fontSize = (12f * scale).sp,
                        modifier = Modifier.clickable { actions.onOpenCalendar() },
                    )
                }
            }

            if (state.behavior.dailyIntention.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = state.behavior.dailyIntention,
                    color = Color.White.copy(alpha = 0.48f),
                    fontFamily = fontFamily,
                    fontSize = (12f * scale).sp,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(44.dp))

            val frequented = state.frequentedApps
            val activeGroups = state.groups.filter { it.apps.isNotEmpty() }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Frequented Category (trace a symbol to open)
                if (frequented.isNotEmpty()) {
                    Text(
                        text = "FREQUENTED",
                        color = Color.White.copy(alpha = 0.36f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        letterSpacing = 1.8.sp,
                    )

                    frequented.forEach { app ->
                        val symbol = if (state.scriptPad.enabled) state.resolvedGlyphFor(app).char else null
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = { actions.onLaunchFrequentedApp(app) },
                                    onLongClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        actions.onEditApp(app)
                                    },
                                )
                                .padding(vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = app.displayLabel,
                                color = Color.White.copy(alpha = 0.94f),
                                fontFamily = fontFamily,
                                fontSize = (20f * scale).sp,
                                fontWeight = FontWeight.Normal,
                            )
                            if (symbol != null) {
                                Text(
                                    text = symbol,
                                    color = Color.White.copy(alpha = 0.36f),
                                    fontSize = (16f * scale).sp,
                                )
                            }
                        }
                    }
                }

                // Subtle divider between Frequented and collapsible folders
                if (frequented.isNotEmpty() && activeGroups.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Clean Collapsible Folders
                activeGroups.forEach { group ->
                    val expanded = group.id in state.expandedGroupIds
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { actions.onToggleGroup(group.id) }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = group.name,
                                color = Color.White.copy(alpha = 0.72f),
                                fontFamily = fontFamily,
                                fontSize = (18f * scale).sp,
                                fontWeight = FontWeight.Normal,
                            )
                            Text(
                                text = if (expanded) "⌃" else "⌄",
                                color = Color.White.copy(alpha = 0.38f),
                                fontSize = (16f * scale).sp,
                            )
                        }

                        AnimatedVisibility(visible = expanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 10.dp, bottom = 6.dp)
                                    .drawBehind {
                                        drawLine(
                                            color = Color.White.copy(alpha = 0.14f),
                                            start = Offset(0f, 0f),
                                            end = Offset(0f, size.height),
                                            strokeWidth = 1.dp.toPx(),
                                        )
                                    }
                                    .padding(start = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                group.apps.forEach { app ->
                                    Text(
                                        text = app.displayLabel,
                                        color = Color.White.copy(alpha = 0.72f),
                                        fontFamily = fontFamily,
                                        fontSize = (16f * scale).sp,
                                        textAlign = textAlign,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .combinedClickable(
                                                onClick = { actions.onLaunchApp(app) },
                                                onLongClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    actions.onEditApp(app)
                                                },
                                            )
                                            .padding(vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Single quiet setup CTA if Home is completely empty
                if (frequented.isEmpty() && activeGroups.isEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(10.dp))
                            .clickable { actions.onAutoOrganize() }
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Auto-Organize Apps",
                            color = Color.White.copy(alpha = 0.88f),
                            fontFamily = fontFamily,
                            fontSize = 14.sp,
                        )
                    }
                }
            }
        }
    }
}
