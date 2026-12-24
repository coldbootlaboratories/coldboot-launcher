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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.ThemeId

private val PaperBackground = Color(0xFFF6F4EE)
private val PaperInk = Color(0xFF141413)
private val PaperMuted = Color(0xFF6B6860)
private val PaperRule = Color(0xFFDCD7CB)

/**
 * Calm daylight / e-ink Swiss editorial theme with Frequented trace-to-open category.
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PaperBackground)
                .verticalScroll(scrollState)
                .padding(horizontal = 30.dp, vertical = 26.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = state.formattedTime,
                    color = PaperInk,
                    fontFamily = FontFamily.Serif,
                    fontSize = (44f * scale).sp,
                    letterSpacing = (-1.2).sp,
                    modifier = Modifier.clickable { actions.onOpenClock() },
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = state.formattedDate,
                        color = PaperMuted,
                        fontFamily = FontFamily.Serif,
                        fontSize = (12f * scale).sp,
                        modifier = Modifier.clickable { actions.onOpenCalendar() },
                    )
                    Text(
                        text = "${state.batteryPercent}%",
                        color = PaperMuted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = (11f * scale).sp,
                        modifier = Modifier.clickable { actions.onOpenBatterySettings() },
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp),
            ) {
                drawLine(PaperRule, Offset(0f, 0f), Offset(size.width, 0f), size.height)
                drawLine(
                    PaperInk,
                    Offset(0f, 0f),
                    Offset(size.width * (state.batteryPercent.coerceIn(0, 100) / 100f), 0f),
                    size.height,
                )
            }

            if (state.behavior.dailyIntention.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "“${state.behavior.dailyIntention}”",
                    color = PaperMuted,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    fontSize = (13f * scale).sp,
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            val frequented = state.frequentedApps
            val activeGroups = state.groups.filter { it.apps.isNotEmpty() }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (frequented.isNotEmpty()) {
                    Text(
                        text = "FREQUENTED",
                        color = PaperMuted,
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
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = app.displayLabel,
                                color = PaperInk,
                                fontFamily = FontFamily.Serif,
                                fontSize = (20f * scale).sp,
                            )
                            if (symbol != null) {
                                Text(
                                    text = symbol,
                                    color = PaperMuted.copy(alpha = 0.7f),
                                    fontSize = (16f * scale).sp,
                                )
                            }
                        }
                    }
                }

                if (frequented.isNotEmpty() && activeGroups.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                }

                activeGroups.forEach { group ->
                    val expanded = group.id in state.expandedGroupIds
                    Column(modifier = Modifier.fillMaxWidth()) {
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
                                color = PaperInk.copy(alpha = 0.78f),
                                fontFamily = FontFamily.Serif,
                                fontSize = (18f * scale).sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = if (expanded) "—" else "+",
                                color = PaperMuted,
                                fontFamily = FontFamily.Monospace,
                                fontSize = (15f * scale).sp,
                            )
                        }

                        AnimatedVisibility(visible = expanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, bottom = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                group.apps.forEach { app ->
                                    Text(
                                        text = app.displayLabel,
                                        color = PaperMuted,
                                        fontFamily = FontFamily.Serif,
                                        fontSize = (16f * scale).sp,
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

                if (frequented.isEmpty() && activeGroups.isEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, PaperInk)
                            .clickable { actions.onAutoOrganize() }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Auto-Organize Apps",
                            color = PaperInk,
                            fontFamily = FontFamily.Serif,
                            fontSize = 14.sp,
                        )
                    }
                }
            }
        }
    }
}
