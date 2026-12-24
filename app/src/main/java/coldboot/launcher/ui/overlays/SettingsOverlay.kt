package coldboot.launcher.ui.overlays

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coldboot.launcher.BuildConfig
import coldboot.launcher.model.FontStyleId
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.PaletteId
import coldboot.launcher.model.TextScaleOption
import coldboot.launcher.model.ThemeId
import coldboot.launcher.ui.theme.ThemePalette
import coldboot.launcher.ui.theme.ThemePalettes

/**
 * Calm, streamlined Settings screen organized into 4 simple sections:
 * Appearance · Frequented & Symbol Trace · Apps & Folders · More
 */
@Composable
fun SettingsOverlay(
    state: HomeState,
    backupStatusMessage: String?,
    autoOrganizeStatusMessage: String?,
    onSelectTheme: (ThemeId) -> Unit,
    onSelectPalette: (PaletteId) -> Unit,
    onSelectFontStyle: (FontStyleId) -> Unit,
    onSelectTextScale: (TextScaleOption) -> Unit,
    onToggle24h: (Boolean) -> Unit,
    onToggleTraceEnabled: (Boolean) -> Unit,
    onToggleShowTraceGuide: (Boolean) -> Unit,
    onToggleAudio: (Boolean) -> Unit,
    onOpenKanaChart: () -> Unit,
    onUpdateIntention: (String) -> Unit,
    onAutoOrganize: () -> Unit,
    onRenameGroup: (String, String) -> Unit,
    onUnhideApp: (String) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = ThemePalettes.resolve(state.tokens.paletteId)
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Settings",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = "Done",
                color = palette.primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(26.dp),
        ) {
            // 1. APPEARANCE
            SettingsGroup("Appearance") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ThemeId.entries.chunked(2).forEach { rowThemes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowThemes.forEach { theme ->
                                ThemePreviewCard(
                                    theme = theme,
                                    selected = state.themeId == theme,
                                    palette = palette,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSelectTheme(theme) },
                                )
                            }
                        }
                    }

                    // Compact single-row Palette dots
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Accent", color = Color.White.copy(alpha = 0.72f), fontSize = 14.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PaletteId.entries.forEach { palId ->
                                val pal = ThemePalettes.resolve(palId)
                                val selected = state.tokens.paletteId == palId
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) Color.White else Color.White.copy(alpha = 0.2f),
                                            shape = CircleShape,
                                        )
                                        .padding(3.dp)
                                        .background(pal.primary, CircleShape)
                                        .clickable { onSelectPalette(palId) },
                                )
                            }
                        }
                    }

                    // Font & Size
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FontStyleId.entries.forEach { font ->
                            QuietChip(
                                label = font.displayName,
                                selected = state.tokens.fontStyle == font,
                                accent = palette.primary,
                                modifier = Modifier.weight(1f),
                                onClick = { onSelectFontStyle(font) },
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TextScaleOption.entries.forEach { scale ->
                            QuietChip(
                                label = scale.displayName,
                                selected = state.tokens.textScale == scale,
                                accent = palette.primary,
                                modifier = Modifier.weight(1f),
                                onClick = { onSelectTextScale(scale) },
                            )
                        }
                    }
                }
            }

            // 2. FREQUENTED & SYMBOL TRACE
            SettingsGroup("Frequented · Symbol Trace") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSwitchRow(
                        title = "Trace Symbol to Open",
                        subtitle = "Require tracing a Hiragana symbol for Frequented apps",
                        checked = state.scriptPad.enabled,
                        accent = palette.primary,
                        onCheckedChange = onToggleTraceEnabled,
                    )
                    SettingsSwitchRow(
                        title = "Show Trace Guide",
                        subtitle = "Turn off once you've memorized the stroke order",
                        checked = state.scriptPad.showHints,
                        accent = palette.primary,
                        onCheckedChange = onToggleShowTraceGuide,
                    )
                    SettingsSwitchRow(
                        title = "Spoken Pronunciation",
                        subtitle = "Hear Japanese syllable audio after tracing",
                        checked = state.scriptPad.audioEnabled,
                        accent = palette.primary,
                        onCheckedChange = onToggleAudio,
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenKanaChart)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("50音 Hiragana Chart & Practice", color = Color.White, fontSize = 14.sp)
                        Text("→", color = palette.primary, fontSize = 14.sp)
                    }
                }
            }

            // 3. APPS & FOLDERS
            SettingsGroup("Apps & Folders") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, palette.primary.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .background(palette.primaryDim, RoundedCornerShape(10.dp))
                            .clickable(onClick = onAutoOrganize)
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Auto-Organize Installed Apps",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }

                    if (!autoOrganizeStatusMessage.isNullOrBlank()) {
                        Text(
                            text = autoOrganizeStatusMessage,
                            color = palette.primary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                        )
                    }

                    state.groups.forEach { group ->
                        var draft by remember(group.id, group.name) { mutableStateOf(group.name) }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            BasicTextField(
                                value = draft,
                                onValueChange = {
                                    draft = it
                                    onRenameGroup(group.id, it)
                                },
                                singleLine = true,
                                cursorBrush = SolidColor(palette.primary),
                                textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    if (state.hiddenApps.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Hidden Apps (${state.hiddenApps.size})",
                            color = Color.White.copy(alpha = 0.45f),
                            fontSize = 12.sp,
                        )
                        state.hiddenApps.forEach { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(app.displayLabel, color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                                Text(
                                    text = "Restore",
                                    color = palette.primary,
                                    fontSize = 13.sp,
                                    modifier = Modifier.clickable { onUnhideApp(app.componentKey) },
                                )
                            }
                        }
                    }
                }
            }

            // 4. MORE
            SettingsGroup("More") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingsSwitchRow(
                        title = "24-Hour Clock",
                        subtitle = null,
                        checked = state.tokens.use24hClock,
                        accent = palette.primary,
                        onCheckedChange = onToggle24h,
                    )

                    var intentionDraft by remember(state.behavior.dailyIntention) {
                        mutableStateOf(state.behavior.dailyIntention)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        if (intentionDraft.isEmpty()) {
                            Text(
                                text = "Optional daily intention…",
                                color = Color.White.copy(alpha = 0.35f),
                                fontSize = 13.sp,
                            )
                        }
                        BasicTextField(
                            value = intentionDraft,
                            onValueChange = {
                                intentionDraft = it
                                onUpdateIntention(it)
                            },
                            singleLine = true,
                            cursorBrush = SolidColor(palette.primary),
                            textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuietChip(
                            label = "Export Backup",
                            selected = false,
                            accent = palette.primary,
                            modifier = Modifier.weight(1f),
                            onClick = onExportBackup,
                        )
                        QuietChip(
                            label = "Import Backup",
                            selected = false,
                            accent = palette.primary,
                            modifier = Modifier.weight(1f),
                            onClick = onImportBackup,
                        )
                    }

                    if (!backupStatusMessage.isNullOrBlank()) {
                        Text(
                            text = backupStatusMessage,
                            color = palette.primary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                        )
                    }

                    Text(
                        text = "${BuildConfig.APPLICATION_ID} · v${BuildConfig.VERSION_NAME}",
                        color = Color.White.copy(alpha = 0.35f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 6.dp, bottom = 16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = Color.White, fontSize = 14.sp)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, color = Color.White.copy(alpha = 0.44f), fontSize = 11.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = accent),
        )
    }
}

@Composable
private fun QuietChip(
    label: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .border(
                1.dp,
                if (selected) accent else Color.White.copy(alpha = 0.14f),
                RoundedCornerShape(10.dp),
            )
            .background(
                if (selected) accent.copy(alpha = 0.16f) else Color.Transparent,
                RoundedCornerShape(10.dp),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.68f),
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1,
        )
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title.uppercase(),
            color = Color.White.copy(alpha = 0.42f),
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            letterSpacing = 1.6.sp,
        )
        content()
    }
}

@Composable
private fun ThemePreviewCard(
    theme: ThemeId,
    selected: Boolean,
    palette: ThemePalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val borderColor = if (selected) palette.primary else Color.White.copy(alpha = 0.14f)
    val cardBg = if (selected) palette.primaryDim else Color.White.copy(alpha = 0.02f)

    Column(
        modifier = modifier
            .border(if (selected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(12.dp))
            .background(cardBg, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .border(0.75.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
                .background(
                    if (theme == ThemeId.PAPER) Color(0xFFF6F4EE) else Color.Black,
                    RoundedCornerShape(6.dp),
                ),
        ) {
            when (theme) {
                ThemeId.MINIMALIST -> {
                    val r = size.height * 0.22f
                    val center = Offset(size.width * 0.5f, size.height * 0.34f)
                    drawArc(
                        color = palette.ring,
                        startAngle = -90f,
                        sweepAngle = 285f,
                        useCenter = false,
                        topLeft = Offset(center.x - r, center.y - r),
                        size = Size(r * 2f, r * 2f),
                        style = Stroke(width = 1.8.dp.toPx()),
                    )
                    listOf(0.68f, 0.80f, 0.90f).forEachIndexed { i, yFrac ->
                        drawLine(
                            color = Color.White.copy(alpha = 0.72f - i * 0.15f),
                            start = Offset(size.width * 0.2f, size.height * yFrac),
                            end = Offset(size.width * (0.62f - i * 0.08f), size.height * yFrac),
                            strokeWidth = 2.dp.toPx(),
                        )
                    }
                }
                ThemeId.TACTICAL_HUD -> {
                    drawRect(
                        color = palette.primary,
                        topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                        size = Size(size.width - 8.dp.toPx(), size.height - 8.dp.toPx()),
                        style = Stroke(width = 1.2.dp.toPx()),
                    )
                    drawRect(
                        color = palette.primary,
                        topLeft = Offset(size.width * 0.26f, size.height * 0.18f),
                        size = Size(size.width * 0.48f, size.height * 0.28f),
                        style = Stroke(width = 1.2.dp.toPx()),
                    )
                    drawRect(
                        color = palette.secondary,
                        topLeft = Offset(size.width * 0.14f, size.height * 0.54f),
                        size = Size(size.width * 0.30f, size.height * 0.28f),
                    )
                    drawRect(
                        color = palette.secondary,
                        topLeft = Offset(size.width * 0.56f, size.height * 0.54f),
                        size = Size(size.width * 0.30f, size.height * 0.28f),
                    )
                }
                ThemeId.TERMINAL -> {
                    val ys = listOf(0.22f, 0.38f, 0.56f, 0.72f, 0.86f)
                    ys.forEachIndexed { idx, yFrac ->
                        val c = when (idx) {
                            0 -> palette.primary
                            2 -> palette.secondary
                            else -> Color.White.copy(alpha = 0.65f)
                        }
                        drawLine(
                            color = c,
                            start = Offset(size.width * 0.12f, size.height * yFrac),
                            end = Offset(size.width * (0.55f + (idx % 3) * 0.12f), size.height * yFrac),
                            strokeWidth = 2.dp.toPx(),
                        )
                    }
                }
                ThemeId.PAPER -> {
                    val ink = Color(0xFF141413)
                    drawLine(
                        color = ink,
                        start = Offset(size.width * 0.14f, size.height * 0.28f),
                        end = Offset(size.width * 0.44f, size.height * 0.28f),
                        strokeWidth = 4.dp.toPx(),
                    )
                    drawLine(
                        color = ink.copy(alpha = 0.4f),
                        start = Offset(size.width * 0.14f, size.height * 0.44f),
                        end = Offset(size.width * 0.86f, size.height * 0.44f),
                        strokeWidth = 1.dp.toPx(),
                    )
                    listOf(0.62f, 0.76f, 0.88f).forEach { yFrac ->
                        drawLine(
                            color = ink.copy(alpha = 0.75f),
                            start = Offset(size.width * 0.14f, size.height * yFrac),
                            end = Offset(size.width * 0.60f, size.height * yFrac),
                            strokeWidth = 1.8.dp.toPx(),
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = theme.displayName,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.75f),
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                maxLines = 1,
            )
            if (selected) {
                Text("●", color = palette.primary, fontSize = 10.sp)
            }
        }
    }
}
