package coldboot.launcher.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
        val rowArrangement = when (state.tokens.listAlignment) {
            ListAlignment.START -> Arrangement.SpaceBetween
            ListAlignment.CENTER -> Arrangement.Center
            ListAlignment.END -> Arrangement.End
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .verticalScroll(scrollState)
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Circular Battery + Clock Ring
            Box(
                modifier = Modifier.size(168.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 2.5.dp.toPx()
                    val inset = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val topLeft = Offset(inset, inset)

                    drawArc(
                        color = Color.White.copy(alpha = 0.14f),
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
                        color = Color.White.copy(alpha = 0.62f),
                        fontFamily = fontFamily,
                        fontSize = (12f * scale).sp,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier.clickable { actions.onOpenCalendar() },
                    )
                }
            }

            if (state.behavior.dailyIntention.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = state.behavior.dailyIntention,
                    color = Color.White.copy(alpha = 0.62f),
                    fontFamily = fontFamily,
                    fontSize = (13f * scale).sp,
                    textAlign = TextAlign.Center,
                )
            }

            if (state.focusStats.distractionsSavedToday > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${state.focusStats.distractionsSavedToday} distractions paused today",
                    color = palette.primary.copy(alpha = 0.72f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            // Collapsible App Groups
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val activeGroups = state.groups.filter { it.apps.isNotEmpty() }
                activeGroups.forEach { group ->
                    val expanded = group.id in state.expandedGroupIds
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { actions.onToggleGroup(group.id) }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = rowArrangement,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = group.name,
                                color = Color.White.copy(alpha = 0.95f),
                                fontFamily = fontFamily,
                                fontSize = (20f * scale).sp,
                                fontWeight = FontWeight.Normal,
                            )
                            Text(
                                text = if (expanded) " ⌃" else " ⌄",
                                color = Color.White.copy(alpha = 0.55f),
                                fontSize = (18f * scale).sp,
                            )
                        }

                        AnimatedVisibility(visible = expanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        start = if (state.tokens.listAlignment == ListAlignment.START) 12.dp else 0.dp,
                                        bottom = 6.dp,
                                    )
                                    .drawBehind {
                                        if (state.tokens.listAlignment == ListAlignment.START) {
                                            drawLine(
                                                color = Color.White.copy(alpha = 0.16f),
                                                start = Offset(0f, 0f),
                                                end = Offset(0f, size.height),
                                                strokeWidth = 1.dp.toPx(),
                                            )
                                        }
                                    }
                                    .padding(start = if (state.tokens.listAlignment == ListAlignment.START) 14.dp else 0.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                group.apps.forEach { app ->
                                    val label = if (app.isMindful) "${app.displayLabel} ◷" else app.displayLabel
                                    Text(
                                        text = label,
                                        color = Color.White.copy(alpha = 0.78f),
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

                // Pinned Favorite Apps
                state.pinnedApps.forEach { app ->
                    val label = if (app.isMindful) "${app.displayLabel} ◷" else app.displayLabel
                    Text(
                        text = label,
                        color = Color.White.copy(alpha = 0.92f),
                        fontFamily = fontFamily,
                        fontSize = (20f * scale).sp,
                        fontWeight = FontWeight.Normal,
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
                            .padding(vertical = 8.dp),
                    )
                }

                // First-run empty state hint + one-tap Auto-Organize
                if (activeGroups.isEmpty() && state.pinnedApps.isEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { actions.onAutoOrganize() }
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(vertical = 12.dp, horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Auto-Organize Installed Apps",
                            color = Color.White,
                            fontFamily = fontFamily,
                            fontSize = (14f * scale).sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Or swipe up to pin favorites and assign groups manually.\nSwipe ← for ${state.swipeLeftApp?.displayLabel ?: "Camera"} · Swipe → for ${state.swipeRightApp?.displayLabel ?: "Phone"}",
                        color = Color.White.copy(alpha = 0.45f),
                        fontFamily = fontFamily,
                        fontSize = (13f * scale).sp,
                        lineHeight = (19f * scale).sp,
                        textAlign = textAlign,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { actions.onOpenDrawer() }
                            .padding(vertical = 8.dp),
                    )
                }
            }
        }
    }
}
