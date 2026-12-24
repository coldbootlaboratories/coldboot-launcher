package coldboot.launcher.ui.theme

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coldboot.launcher.model.AppGroup
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.ThemeId

private val CoreTopShape: Shape = GenericShape { size, _ ->
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height * 0.78f)
    lineTo(size.width * 0.82f, size.height)
    lineTo(size.width * 0.18f, size.height)
    lineTo(0f, size.height * 0.78f)
    close()
}

private val CoreLeftShape: Shape = GenericShape { size, _ ->
    moveTo(0f, 0f)
    lineTo(size.width * 0.62f, 0f)
    lineTo(size.width, size.height * 0.34f)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    close()
}

private val CoreRightShape: Shape = GenericShape { size, _ ->
    moveTo(size.width * 0.38f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    lineTo(0f, size.height * 0.34f)
    close()
}

object TacticalHudRenderer : ThemeRenderer {
    override val id: ThemeId = ThemeId.TACTICAL_HUD

    @OptIn(ExperimentalFoundationApi::class)
    @Composable
    override fun RenderHome(
        state: HomeState,
        actions: ThemeActions,
    ) {
        val palette = ThemePalettes.resolve(state.tokens.paletteId)
        val haptics = LocalHapticFeedback.current
        val groups = state.groups
        val g1 = groups.getOrElse(0) { AppGroup(AppGroup.GROUP_1_ID, "Productivity", "CORE · 1") }
        val g2 = groups.getOrElse(1) { AppGroup(AppGroup.GROUP_2_ID, "Comms", "CORE · 2") }
        val g3 = groups.getOrElse(2) { AppGroup(AppGroup.GROUP_3_ID, "Media", "CORE · 3") }

        val leftHeader = if (state.tokens.jpHeaders) "起 動" else "BOOT"
        val rightHeader = if (state.tokens.jpHeaders) "待 機" else "READY"
        val statusBadge = if (state.tokens.jpHeaders) "稼働中" else "ACTIVE"
        val footerBar = if (state.tokens.jpHeaders) "全アプリ  //  検索待機" else "ALL APPS  //  SEARCH"

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(10.dp),
        ) {
            // Outer double frame with subtle diagonal hazard hatching
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
                    .drawBehind {
                        val step = 12.dp.toPx()
                        val hatchColor = palette.primary.copy(alpha = 0.22f)
                        var x = -size.height
                        while (x < size.width + size.height) {
                            drawLine(
                                color = hatchColor,
                                start = Offset(x, 0f),
                                end = Offset(x + size.height, size.height),
                                strokeWidth = 4.dp.toPx(),
                            )
                            x += step
                        }
                    }
                    .border(2.dp, palette.primary)
                    .padding(6.dp)
                    .border(1.dp, palette.primary)
                    .background(Color.Black)
                    .padding(12.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    // Top Header & Telemetry
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            HudBannerTitle(leftHeader, palette)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "TIME:${state.formattedTime}",
                                color = palette.primary,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                letterSpacing = 1.sp,
                                modifier = Modifier.clickable { actions.onOpenClock() },
                            )
                            Text(
                                text = "PKG:COLDBOOT",
                                color = palette.primary.copy(alpha = 0.85f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                modifier = Modifier.clickable { actions.onOpenCalendar() },
                            )
                            Text(
                                text = "BATT:${state.batteryPercent}%${if (state.isCharging) " CHG" else ""}",
                                color = palette.primary.copy(alpha = 0.85f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                modifier = Modifier.clickable { actions.onOpenBatterySettings() },
                            )
                            Text(
                                text = if (state.focusStats.distractionsSavedToday > 0) {
                                    "SAVED:${state.focusStats.distractionsSavedToday}_FOCUS"
                                } else {
                                    "SDK:API_29+"
                                },
                                color = palette.primary.copy(alpha = 0.85f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HudBannerTitle(rightHeader, palette)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(2.dp, palette.primary)
                                    .padding(3.dp)
                                    .border(1.dp, palette.primary)
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = statusBadge,
                                    color = palette.primary,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    letterSpacing = 2.sp,
                                )
                            }
                        }
                    }

                    // Tri-Core Spatial Diagram
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // CORE 1 (Top Wide Chamfered Node)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.88f)
                                .clip(CoreTopShape)
                                .background(palette.primary)
                                .padding(2.dp)
                                .clip(CoreTopShape)
                                .background(Color.Black)
                                .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 18.dp),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "${g1.name.uppercase()} · 1",
                                    color = palette.primary,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    letterSpacing = 1.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { actions.onOpenGroupModal(g1) }
                                        .padding(vertical = 2.dp),
                                    textAlign = TextAlign.Center,
                                )

                                val quickSlots = state.frequentedApps.take(2).ifEmpty { g1.apps.take(2) }
                                val isFrequentedSlots = state.frequentedApps.isNotEmpty()
                                if (quickSlots.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, palette.primary)
                                            .background(palette.primaryDim)
                                            .clickable { actions.onAutoOrganize() }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "AUTO-SORT APPS",
                                            color = palette.primary,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                        )
                                    }
                                } else {
                                    quickSlots.forEachIndexed { idx, app ->
                                        val isHighlighted = idx == 1
                                        val kanaSuffix = if (isFrequentedSlots && state.scriptPad.enabled) {
                                            "  [${state.resolvedGlyphFor(app).char}]"
                                        } else {
                                            ""
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .border(1.dp, palette.primary)
                                                .background(if (isHighlighted) palette.secondary else Color.Black)
                                                .drawStripes(enabled = isHighlighted)
                                                .combinedClickable(
                                                    onClick = {
                                                        if (isFrequentedSlots) {
                                                            actions.onLaunchFrequentedApp(app)
                                                        } else {
                                                            actions.onLaunchApp(app)
                                                        }
                                                    },
                                                    onLongClick = {
                                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        actions.onEditApp(app)
                                                    },
                                                )
                                                .padding(vertical = 8.dp, horizontal = 8.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = "${app.displayLabel.uppercase()}$kanaSuffix",
                                                color = if (isHighlighted) palette.secondaryText else palette.primary,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                letterSpacing = 1.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Connector Bus Lines + Center Label
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 3.dp.toPx()
                                drawLine(
                                    color = palette.primary,
                                    start = Offset(size.width * 0.34f, 0f),
                                    end = Offset(size.width * 0.27f, size.height),
                                    strokeWidth = stroke,
                                )
                                drawLine(
                                    color = palette.primary,
                                    start = Offset(size.width * 0.66f, 0f),
                                    end = Offset(size.width * 0.73f, size.height),
                                    strokeWidth = stroke,
                                )
                            }
                            Text(
                                text = "CB-OS",
                                color = palette.primary,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                letterSpacing = 2.5.sp,
                                modifier = Modifier
                                    .background(Color.Black)
                                    .padding(horizontal = 8.dp),
                            )
                        }

                        // CORE 2 & CORE 3 (Bottom Split Chamfered Nodes)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(114.dp),
                        ) {
                            // Horizontal bus bar behind lower cores
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 18.dp)
                                    .fillMaxWidth(0.5f)
                                    .height(3.dp)
                                    .background(palette.primary),
                            )

                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                CoreNodeCard(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    shape = CoreLeftShape,
                                    title = "${g2.name.uppercase()} · 2",
                                    subtitle = "${g2.apps.size} APPS",
                                    palette = palette,
                                    onClick = { actions.onOpenGroupModal(g2) },
                                )
                                CoreNodeCard(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    shape = CoreRightShape,
                                    title = "${g3.name.uppercase()} · 3",
                                    subtitle = "${g3.apps.size} APPS",
                                    palette = palette,
                                    onClick = { actions.onOpenGroupModal(g3) },
                                )
                            }
                        }
                    }

                    // Bottom Command Bar & Battery Gauge
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, palette.primary)
                                .background(palette.primaryDim)
                                .clickable { actions.onOpenDrawer() }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = footerBar,
                                color = palette.primary,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 1.5.sp,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .border(1.dp, palette.primary)
                                .padding(1.5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((state.batteryPercent.coerceIn(0, 100) / 100f))
                                    .fillMaxHeight()
                                    .background(palette.primary),
                            )
                        }

                        Text(
                            text = state.behavior.dailyIntention.takeIf { it.isNotBlank() }?.uppercase()
                                ?: "COLDBOOT // LAUNCHER",
                            color = palette.primary.copy(alpha = 0.85f),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            letterSpacing = 2.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Hardware-accelerated AGSL CRT Shader on API 33+, Canvas fallback on API 29-32
            CrtEffectOverlay(
                scanlineOpacity = state.tokens.scanlineOpacity,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun HudBannerTitle(
    title: String,
    palette: ThemePalette,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(palette.accentLine),
        )
        Text(
            text = title,
            color = palette.primary,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            letterSpacing = 4.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(palette.accentLine),
        )
    }
}

@Composable
private fun CoreNodeCard(
    modifier: Modifier,
    shape: Shape,
    title: String,
    subtitle: String,
    palette: ThemePalette,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(palette.primary)
            .padding(2.dp)
            .clip(shape)
            .background(palette.secondary)
            .drawStripes(enabled = true)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                color = palette.secondaryText,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                letterSpacing = 0.8.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = palette.secondaryText.copy(alpha = 0.75f),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
            )
        }
    }
}

private fun Modifier.drawStripes(enabled: Boolean): Modifier =
    if (!enabled) {
        this
    } else {
        drawBehind {
            val step = 3.5.dp.toPx()
            var y = 0f
            val stripeColor = Color.Black.copy(alpha = 0.2f)
            while (y < size.height) {
                drawLine(
                    color = stripeColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.2.dp.toPx(),
                )
                y += step
            }
        }
    }
