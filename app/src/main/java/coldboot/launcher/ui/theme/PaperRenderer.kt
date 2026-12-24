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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.ListAlignment
import coldboot.launcher.model.ThemeId

private val PaperBackground = Color(0xFFF6F4EE)
private val PaperInk = Color(0xFF141413)
private val PaperMuted = Color(0xFF5D5B55)
private val PaperRule = Color(0xFFD9D4C7)

/**
 * 4th built-in theme: high-contrast daylight / e-ink Swiss editorial theme.
 * Optimized for outdoor legibility and calm, book-like reading ergonomics.
 */
object PaperRenderer : ThemeRenderer {
    override val id: ThemeId = ThemeId.PAPER

    @OptIn(ExperimentalFoundationApi::class)
    @Composable
    override fun RenderHome(
        state: HomeState,
        actions: ThemeActions,
    ) {
        val scrollState = rememberScrollState()
        val haptics = LocalHapticFeedback.current
        val scale = state.tokens.textScale.factor
        val textAlign = when (state.tokens.listAlignment) {
            ListAlignment.START -> TextAlign.Start
            ListAlignment.CENTER -> TextAlign.Center
            ListAlignment.END -> TextAlign.End
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PaperBackground)
                .verticalScroll(scrollState)
                .padding(horizontal = 28.dp, vertical = 22.dp),
        ) {
            // Editorial Masthead: Time + Date + Battery rule
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = state.formattedTime,
                    color = PaperInk,
                    fontFamily = FontFamily.Serif,
                    fontSize = (46f * scale).sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = (-1.2).sp,
                    modifier = Modifier.clickable { actions.onOpenClock() },
                )

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = state.formattedDate,
                        color = PaperMuted,
                        fontFamily = FontFamily.Serif,
                        fontSize = (12f * scale).sp,
                        modifier = Modifier.clickable { actions.onOpenCalendar() },
                    )
                    Text(
                        text = "${state.batteryPercent}%${if (state.isCharging) " · CHG" else ""}",
                        color = PaperInk,
                        fontFamily = FontFamily.Monospace,
                        fontSize = (11f * scale).sp,
                        modifier = Modifier.clickable { actions.onOpenBatterySettings() },
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Hairline Battery Progress Rule
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
            ) {
                drawLine(
                    color = PaperRule,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = size.height,
                )
                drawLine(
                    color = PaperInk,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width * (state.batteryPercent.coerceIn(0, 100) / 100f), size.height / 2f),
                    strokeWidth = size.height,
                )
            }

            // Daily Intention & Focus Counter
            val intention = state.behavior.dailyIntention
            if (intention.isNotBlank() || state.focusStats.distractionsSavedToday > 0) {
                Spacer(modifier = Modifier.height(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (intention.isNotBlank()) {
                        Text(
                            text = "“$intention”",
                            color = PaperInk.copy(alpha = 0.85f),
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontSize = (14f * scale).sp,
                        )
                    }
                    if (state.focusStats.distractionsSavedToday > 0) {
                        Text(
                            text = "${state.focusStats.distractionsSavedToday} mindful pauses honored today",
                            color = PaperMuted,
                            fontFamily = FontFamily.Monospace,
                            fontSize = (11f * scale).sp,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Collapsible Groups
            val activeGroups = state.groups.filter { it.apps.isNotEmpty() }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                activeGroups.forEach { group ->
                    val expanded = group.id in state.expandedGroupIds
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.dp, Color.Transparent),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { actions.onToggleGroup(group.id) }
                                .padding(vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = group.name,
                                color = PaperInk,
                                fontFamily = FontFamily.Serif,
                                fontSize = (20f * scale).sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = if (expanded) "—" else "+",
                                color = PaperMuted,
                                fontFamily = FontFamily.Monospace,
                                fontSize = (16f * scale).sp,
                            )
                        }

                        AnimatedVisibility(visible = expanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, bottom = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                group.apps.forEach { app ->
                                    val label = if (app.isMindful) "${app.displayLabel} ◷" else app.displayLabel
                                    Text(
                                        text = label,
                                        color = PaperMuted,
                                        fontFamily = FontFamily.Serif,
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
                                            .padding(vertical = 5.dp),
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(0.75.dp)
                                .background(PaperRule),
                        )
                    }
                }

                // Pinned Favorite Apps
                if (state.pinnedApps.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    state.pinnedApps.forEach { app ->
                        val label = if (app.isMindful) "${app.displayLabel} ◷" else app.displayLabel
                        Text(
                            text = label,
                            color = PaperInk,
                            fontFamily = FontFamily.Serif,
                            fontSize = (20f * scale).sp,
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
                }

                if (activeGroups.isEmpty() && state.pinnedApps.isEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, PaperInk)
                            .clickable { actions.onAutoOrganize() }
                            .padding(vertical = 11.dp, horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Auto-Organize Installed Apps",
                            color = PaperInk,
                            fontFamily = FontFamily.Serif,
                            fontSize = (14f * scale).sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Or open Apps below (or swipe up) to pin your essential tools.",
                        color = PaperMuted,
                        fontFamily = FontFamily.Serif,
                        fontSize = (14f * scale).sp,
                        lineHeight = (21f * scale).sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { actions.onOpenDrawer() }
                            .padding(vertical = 6.dp),
                    )
                }
            }
        }
    }
}
