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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coldboot.launcher.BuildConfig
import coldboot.launcher.model.FontStyleId
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.ListAlignment
import coldboot.launcher.model.PaletteId
import coldboot.launcher.model.TextScaleOption
import coldboot.launcher.model.ThemeId
import coldboot.launcher.ui.theme.ThemePalettes

@Composable
fun SettingsOverlay(
    state: HomeState,
    backupStatusMessage: String?,
    autoOrganizeStatusMessage: String?,
    scriptPadStatusMessage: String?,
    onSelectTheme: (ThemeId) -> Unit,
    onSelectPalette: (PaletteId) -> Unit,
    onSelectFontStyle: (FontStyleId) -> Unit,
    onSelectAlignment: (ListAlignment) -> Unit,
    onSelectTextScale: (TextScaleOption) -> Unit,
    onScanlineChange: (Float) -> Unit,
    onToggle24h: (Boolean) -> Unit,
    onToggleJpHeaders: (Boolean) -> Unit,
    onSetMindfulDelay: (Int) -> Unit,
    onToggleAutoLaunch: (Boolean) -> Unit,
    onUpdateIntention: (String) -> Unit,
    onResetSwipeLeft: () -> Unit,
    onResetSwipeRight: () -> Unit,
    onRenameGroup: (String, String) -> Unit,
    onAutoOrganizeNew: () -> Unit,
    onAutoOrganizeResetAll: () -> Unit,
    onToggleScriptPadEnabled: (Boolean) -> Unit,
    onToggleScriptPadDrawOnHome: (Boolean) -> Unit,
    onToggleScriptPadShowHints: (Boolean) -> Unit,
    onToggleScriptPadAudio: (Boolean) -> Unit,
    onToggleScriptPadQuizMode: (Boolean) -> Unit,
    onAutoBindMnemonicKana: () -> Unit,
    onClearKanaBinding: (String) -> Unit,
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
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Coldboot Settings",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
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

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Theme picker (4 visual preview cards in 2x2 grid)
            SettingsSection("Active Theme") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                }
            }

            // Daily Focus Intention
            SettingsSection("Daily Focus Intention") {
                var intentionDraft by remember(state.behavior.dailyIntention) {
                    mutableStateOf(state.behavior.dailyIntention)
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        if (intentionDraft.isEmpty()) {
                            Text(
                                text = "Optional 1-line focus motto (e.g., Ship v1 today)",
                                color = Color.White.copy(alpha = 0.38f),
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
                    if (state.focusStats.distractionsSavedToday > 0) {
                        Text(
                            text = "Distractions paused today: ${state.focusStats.distractionsSavedToday}",
                            color = palette.primary.copy(alpha = 0.85f),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                        )
                    }
                }
            }

            // Palette picker
            SettingsSection("Color Palette") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaletteId.entries.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowItems.forEach { palId ->
                                val pal = ThemePalettes.resolve(palId)
                                val selected = state.tokens.paletteId == palId
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) pal.primary else Color.White.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(10.dp),
                                        )
                                        .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(10.dp))
                                        .clickable { onSelectPalette(palId) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(pal.primary, RoundedCornerShape(50))
                                            .padding(5.dp),
                                    )
                                    Text(
                                        text = palId.displayName,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Typography & Layout
            SettingsSection("Typography & Layout") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FontStyleId.entries.forEach { font ->
                            SelectableChip(
                                label = font.displayName,
                                selected = state.tokens.fontStyle == font,
                                accent = palette.primary,
                                accentDim = palette.primaryDim,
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
                            SelectableChip(
                                label = scale.displayName,
                                selected = state.tokens.textScale == scale,
                                accent = palette.primary,
                                accentDim = palette.primaryDim,
                                modifier = Modifier.weight(1f),
                                onClick = { onSelectTextScale(scale) },
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ListAlignment.entries.forEach { align ->
                            SelectableChip(
                                label = align.displayName,
                                selected = state.tokens.listAlignment == align,
                                accent = palette.primary,
                                accentDim = palette.primaryDim,
                                modifier = Modifier.weight(1f),
                                onClick = { onSelectAlignment(align) },
                            )
                        }
                    }
                }
            }

            // Focus & Gestures
            SettingsSection("Focus & Gestures") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Mindful Launch Delay",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 13.sp,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(3, 5, 10).forEach { sec ->
                            SelectableChip(
                                label = "${sec}s",
                                selected = state.behavior.mindfulDelaySeconds == sec,
                                accent = palette.primary,
                                accentDim = palette.primaryDim,
                                modifier = Modifier.weight(1f),
                                onClick = { onSetMindfulDelay(sec) },
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-Launch Single Match", color = Color.White, fontSize = 14.sp)
                            Text(
                                text = "Launch immediately when drawer search matches 1 app",
                                color = Color.White.copy(alpha = 0.45f),
                                fontSize = 11.sp,
                            )
                        }
                        Switch(
                            checked = state.behavior.autoLaunchSingleMatch,
                            onCheckedChange = onToggleAutoLaunch,
                            colors = SwitchDefaults.colors(checkedThumbColor = palette.primary),
                        )
                    }

                    // Swipe shortcuts status
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Swipe ← : ${state.swipeLeftApp?.displayLabel ?: "Camera (Default)"}",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp,
                        )
                        if (state.swipeLeftApp != null) {
                            Text(
                                text = "Reset",
                                color = palette.primary,
                                fontSize = 12.sp,
                                modifier = Modifier.clickable(onClick = onResetSwipeLeft),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Swipe → : ${state.swipeRightApp?.displayLabel ?: "Phone (Default)"}",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp,
                        )
                        if (state.swipeRightApp != null) {
                            Text(
                                text = "Reset",
                                color = palette.primary,
                                fontSize = 12.sp,
                                modifier = Modifier.clickable(onClick = onResetSwipeRight),
                            )
                        }
                    }
                }
            }

            // Display tokens
            SettingsSection("Display & HUD") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("24-Hour Clock", color = Color.White, fontSize = 14.sp)
                        Switch(
                            checked = state.tokens.use24hClock,
                            onCheckedChange = onToggle24h,
                            colors = SwitchDefaults.colors(checkedThumbColor = palette.primary),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("HUD Japanese Headers", color = Color.White, fontSize = 14.sp)
                        Switch(
                            checked = state.tokens.jpHeaders,
                            onCheckedChange = onToggleJpHeaders,
                            colors = SwitchDefaults.colors(checkedThumbColor = palette.primary),
                        )
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("CRT Scanlines & Vignette", color = Color.White, fontSize = 14.sp)
                            Text(
                                text = "${(state.tokens.scanlineOpacity * 100).toInt()}%",
                                color = Color.White.copy(alpha = 0.7f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                            )
                        }
                        Slider(
                            value = state.tokens.scanlineOpacity,
                            onValueChange = onScanlineChange,
                            valueRange = 0f..0.7f,
                            colors = SliderDefaults.colors(
                                thumbColor = palette.primary,
                                activeTrackColor = palette.primary,
                            ),
                        )
                    }
                }
            }

            // Group Names
            SettingsSection("App Groups / HUD Cores") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.groups.forEach { group ->
                        var draft by remember(group.id, group.name) { mutableStateOf(group.name) }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = group.code,
                                color = Color.White.copy(alpha = 0.55f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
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
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SelectableChip(
                            label = "Auto-Sort Unassigned",
                            selected = true,
                            accent = palette.primary,
                            accentDim = palette.primaryDim,
                            modifier = Modifier.weight(1f),
                            onClick = onAutoOrganizeNew,
                        )
                        SelectableChip(
                            label = "Re-Sort All",
                            selected = false,
                            accent = palette.primary,
                            accentDim = palette.primaryDim,
                            modifier = Modifier.weight(1f),
                            onClick = onAutoOrganizeResetAll,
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
                }
            }

            // Script Pad (Hiragana Language-Learning Shortcuts)
            SettingsSection("Script Pad · Hiragana (${state.kanaBindings.size} bound)") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Enable Script Pad", color = Color.White, fontSize = 14.sp)
                            Text(
                                text = "Draw Hiragana shortcuts to open apps & learn stroke order",
                                color = Color.White.copy(alpha = 0.45f),
                                fontSize = 11.sp,
                            )
                        }
                        Switch(
                            checked = state.scriptPad.enabled,
                            onCheckedChange = onToggleScriptPadEnabled,
                            colors = SwitchDefaults.colors(checkedThumbColor = palette.primary),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Draw Directly on Home", color = Color.White, fontSize = 14.sp)
                            Text(
                                text = "Embed a live drawing pad on the lower Home canvas",
                                color = Color.White.copy(alpha = 0.45f),
                                fontSize = 11.sp,
                            )
                        }
                        Switch(
                            checked = state.scriptPad.drawOnHome,
                            onCheckedChange = onToggleScriptPadDrawOnHome,
                            colors = SwitchDefaults.colors(checkedThumbColor = palette.primary),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Show Kana Hint Chips", color = Color.White, fontSize = 14.sp)
                        Switch(
                            checked = state.scriptPad.showHints,
                            onCheckedChange = onToggleScriptPadShowHints,
                            colors = SwitchDefaults.colors(checkedThumbColor = palette.primary),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Spoken Japanese Audio", color = Color.White, fontSize = 14.sp)
                            Text(
                                text = "Pronounce Hiragana & example words via offline TTS",
                                color = Color.White.copy(alpha = 0.45f),
                                fontSize = 11.sp,
                            )
                        }
                        Switch(
                            checked = state.scriptPad.audioEnabled,
                            onCheckedChange = onToggleScriptPadAudio,
                            colors = SwitchDefaults.colors(checkedThumbColor = palette.primary),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Active Recall Quiz Mode", color = Color.White, fontSize = 14.sp)
                            Text(
                                text = "Hide practiced Kana shapes on hints so you recall from memory",
                                color = Color.White.copy(alpha = 0.45f),
                                fontSize = 11.sp,
                            )
                        }
                        Switch(
                            checked = state.scriptPad.quizMode,
                            onCheckedChange = onToggleScriptPadQuizMode,
                            colors = SwitchDefaults.colors(checkedThumbColor = palette.primary),
                        )
                    }

                    SelectableChip(
                        label = "Auto-Bind Mnemonic Hiragana",
                        selected = true,
                        accent = palette.primary,
                        accentDim = palette.primaryDim,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onAutoBindMnemonicKana,
                    )

                    if (!scriptPadStatusMessage.isNullOrBlank()) {
                        Text(
                            text = scriptPadStatusMessage,
                            color = palette.primary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                        )
                    }

                    if (state.kanaBindings.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            state.kanaBindings.entries.sortedBy { it.key }.forEach { (kana, app) ->
                                val glyph = coldboot.launcher.data.HiraganaCatalog.findByChar(kana)
                                val count = state.kanaPracticeCounts[kana] ?: 0
                                val mastery = coldboot.launcher.model.KanaMasteryLevel.fromCount(count)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "$kana (${glyph?.romaji.orEmpty()}) → ${app.displayLabel} · ${mastery.label}",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                    )
                                    Text(
                                        text = "Remove",
                                        color = palette.primary,
                                        fontSize = 12.sp,
                                        modifier = Modifier
                                            .clickable { onClearKanaBinding(app.componentKey) }
                                            .padding(horizontal = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Hidden apps
            SettingsSection("Hidden Apps (${state.hiddenApps.size})") {
                if (state.hiddenApps.isEmpty()) {
                    Text(
                        text = "No hidden apps.",
                        color = Color.White.copy(alpha = 0.45f),
                        fontSize = 13.sp,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.hiddenApps.forEach { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(app.displayLabel, color = Color.White, fontSize = 14.sp)
                                Text(
                                    text = "Restore",
                                    color = palette.primary,
                                    fontSize = 13.sp,
                                    modifier = Modifier
                                        .clickable { onUnhideApp(app.componentKey) }
                                        .padding(horizontal = 4.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Backup & Restore (JSON via SAF — zero storage permissions)
            SettingsSection("Backup & Restore") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SelectableChip(
                            label = "Export JSON",
                            selected = false,
                            accent = palette.primary,
                            accentDim = palette.primaryDim,
                            modifier = Modifier.weight(1f),
                            onClick = onExportBackup,
                        )
                        SelectableChip(
                            label = "Import JSON",
                            selected = false,
                            accent = palette.primary,
                            accentDim = palette.primaryDim,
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
                }
            }

            // Build metadata footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Package: ${BuildConfig.APPLICATION_ID} · v${BuildConfig.VERSION_NAME}",
                    color = Color.White.copy(alpha = 0.45f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                )
                Text(
                    text = "Local-only · Zero telemetry · Android 10+",
                    color = Color.White.copy(alpha = 0.45f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

@Composable
private fun SelectableChip(
    label: String,
    selected: Boolean,
    accent: Color,
    accentDim: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .border(
                width = 1.dp,
                color = if (selected) accent else Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(10.dp),
            )
            .background(
                color = if (selected) accentDim else Color.White.copy(alpha = 0.04f),
                shape = RoundedCornerShape(10.dp),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.75f),
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title.uppercase(),
            color = Color.White.copy(alpha = 0.55f),
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
        )
        content()
    }
}

@Composable
private fun ThemePreviewCard(
    theme: ThemeId,
    selected: Boolean,
    palette: coldboot.launcher.ui.theme.ThemePalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val borderColor = if (selected) palette.primary else Color.White.copy(alpha = 0.16f)
    val cardBg = if (selected) palette.primaryDim else Color.White.copy(alpha = 0.03f)

    Column(
        modifier = modifier
            .border(if (selected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(12.dp))
            .background(cardBg, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Miniature Theme Preview Thumbnail
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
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
                    // Minimal list lines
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
                    // Top core box
                    drawRect(
                        color = palette.primary,
                        topLeft = Offset(size.width * 0.26f, size.height * 0.18f),
                        size = Size(size.width * 0.48f, size.height * 0.28f),
                        style = Stroke(width = 1.2.dp.toPx()),
                    )
                    // Two bottom cyan cores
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
                color = if (selected) Color.White else Color.White.copy(alpha = 0.78f),
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
            )
            if (selected) {
                Text(
                    text = "●",
                    color = palette.primary,
                    fontSize = 10.sp,
                )
            }
        }
    }
}
