package coldboot.launcher.ui.theme

import androidx.compose.animation.AnimatedVisibility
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
 * 3rd built-in theme: retro Unix/CLI terminal aesthetic driven by the exact same HomeState.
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
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Shell Header Banner
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "coldboot@android:~$ status",
                    color = palette.primary,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = (13f * scale).sp,
                )
                Text(
                    text = "TIME=${state.formattedTime}  DATE=\"${state.formattedDate}\"",
                    color = Color.White.copy(alpha = 0.88f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = (12f * scale).sp,
                    modifier = Modifier.clickable { actions.onOpenClock() },
                )
                Text(
                    text = "BATT=${state.batteryPercent}%${if (state.isCharging) " [CHG]" else ""}  APPS=${state.allApps.count { !it.isHidden }}  SAVED=${state.focusStats.distractionsSavedToday}",
                    color = palette.secondary.copy(alpha = 0.9f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = (12f * scale).sp,
                    modifier = Modifier.clickable { actions.onOpenBatterySettings() },
                )
                if (state.behavior.dailyIntention.isNotBlank()) {
                    Text(
                        text = "# ${state.behavior.dailyIntention}",
                        color = Color.White.copy(alpha = 0.6f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = (12f * scale).sp,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.primary.copy(alpha = 0.3f)),
            )

            // Groups as expandable directories
            val activeGroups = state.groups.filter { it.apps.isNotEmpty() }
            if (activeGroups.isNotEmpty()) {
                Text(
                    text = "coldboot@android:~$ ls -d ~/groups/*",
                    color = palette.primary.copy(alpha = 0.85f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = (12f * scale).sp,
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    activeGroups.forEach { group ->
                        val expanded = group.id in state.expandedGroupIds
                        Column {
                            Text(
                                text = "${if (expanded) "[-]" else "[+]"} ${group.name.lowercase().replace(' ', '_')}/ (${group.apps.size})",
                                color = palette.secondary,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = (15f * scale).sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { actions.onToggleGroup(group.id) }
                                    .padding(vertical = 4.dp),
                            )
                            AnimatedVisibility(visible = expanded) {
                                Column(
                                    modifier = Modifier.padding(start = 18.dp, bottom = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    group.apps.forEach { app ->
                                        val suffix = if (app.isMindful) " --mindful" else ""
                                        Text(
                                            text = "├─ ${app.displayLabel}$suffix",
                                            color = Color.White.copy(alpha = 0.85f),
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

            if (activeGroups.isEmpty()) {
                Text(
                    text = "$ auto-sort --groups",
                    color = palette.secondary,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (14f * scale).sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { actions.onAutoOrganize() }
                        .padding(vertical = 4.dp),
                )
            }

            // Pinned executables
            Text(
                text = "coldboot@android:~$ ls ~/bin",
                color = palette.primary.copy(alpha = 0.85f),
                fontFamily = FontFamily.Monospace,
                fontSize = (12f * scale).sp,
            )

            if (state.pinnedApps.isEmpty()) {
                Text(
                    text = "(empty — run ./apps to pin favorites)",
                    color = Color.White.copy(alpha = 0.45f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = (13f * scale).sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { actions.onOpenDrawer() }
                        .padding(vertical = 4.dp),
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    state.pinnedApps.forEach { app ->
                        Row(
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "./${app.displayLabel.lowercase().replace(' ', '-')}",
                                color = Color.White.copy(alpha = 0.92f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = (15f * scale).sp,
                            )
                            if (app.isMindful) {
                                Text(
                                    text = "[DELAY]",
                                    color = palette.primary,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = (11f * scale).sp,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick interactive prompt bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, palette.primary.copy(alpha = 0.6f))
                    .background(palette.primaryDim)
                    .clickable { actions.onOpenDrawer() }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "$ search --all-apps _",
                    color = palette.primary,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = (13f * scale).sp,
                )
            }
        }
    }
}
