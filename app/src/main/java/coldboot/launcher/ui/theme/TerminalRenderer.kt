package coldboot.launcher.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.ThemeId

/**
 * Clean retro Unix/CLI theme centered on ~/frequented (trace-to-open) and ~/groups.
 */
object TerminalRenderer : ThemeRenderer {
    override val id: ThemeId = ThemeId.TERMINAL

    @OptIn(ExperimentalFoundationApi::class)
    @Composable
    override fun RenderHome(
        state: HomeState,
        actions: ThemeActions,
    ) {
        val palette = ThemePalettes.resolve(state.tokens.paletteId)
        val scrollState = rememberScrollState()
        val haptics = LocalHapticFeedback.current
        val scale = state.tokens.textScale.factor

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "${state.formattedTime}  ·  ${state.formattedDate}",
                    color = palette.primary,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = (14f * scale).sp,
                    modifier = Modifier.clickable { actions.onOpenClock() },
                )
                Text(
                    text = "BATT ${state.batteryPercent}%",
                    color = Color.White.copy(alpha = 0.55f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = (11f * scale).sp,
                    modifier = Modifier.clickable { actions.onOpenBatterySettings() },
                )
                if (state.behavior.dailyIntention.isNotBlank()) {
                    Text(
                        text = "# ${state.behavior.dailyIntention}",
                        color = Color.White.copy(alpha = 0.48f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = (12f * scale).sp,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.primary.copy(alpha = 0.22f)),
            )

            val frequented = state.frequentedApps
            val activeGroups = state.groups.filter { it.apps.isNotEmpty() }

            if (frequented.isNotEmpty()) {
                Text(
                    text = "$ ls ~/frequented",
                    color = palette.primary.copy(alpha = 0.78f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = (12f * scale).sp,
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "./${app.displayLabel.lowercase().replace(' ', '-')}",
                                color = Color.White.copy(alpha = 0.92f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = (15f * scale).sp,
                            )
                            if (symbol != null) {
                                Text(
                                    text = "[$symbol]",
                                    color = palette.secondary.copy(alpha = 0.75f),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = (13f * scale).sp,
                                )
                            }
                        }
                    }
                }
            }

            if (activeGroups.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    activeGroups.forEach { group ->
                        val expanded = group.id in state.expandedGroupIds
                        Column {
                            Text(
                                text = "${if (expanded) "[-]" else "[+]"} ${group.name.lowercase().replace(' ', '_')}/",
                                color = palette.secondary.copy(alpha = 0.85f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = (14f * scale).sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { actions.onToggleGroup(group.id) }
                                    .padding(vertical = 5.dp),
                            )
                            AnimatedVisibility(visible = expanded) {
                                Column(
                                    modifier = Modifier.padding(start = 18.dp, bottom = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    group.apps.forEach { app ->
                                        Text(
                                            text = "├─ ${app.displayLabel}",
                                            color = Color.White.copy(alpha = 0.76f),
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = (14f * scale).sp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .combinedClickable(
                                                    onClick = { actions.onLaunchApp(app) },
                                                    onLongClick = {
                                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        actions.onEditApp(app)
                                                    },
                                                )
                                                .padding(vertical = 4.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (frequented.isEmpty() && activeGroups.isEmpty()) {
                Text(
                    text = "$ auto-organize --apps",
                    color = palette.secondary,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (14f * scale).sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { actions.onAutoOrganize() }
                        .padding(vertical = 8.dp),
                )
            }
        }
    }
}
