package coldboot.launcher.ui.overlays

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import coldboot.launcher.data.HiraganaCatalog
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.AppGroup
import coldboot.launcher.model.ScriptGlyph

/**
 * Clean, minimal bottom sheet for managing an app:
 * - Toggle Frequented (with auto-assigned or customizable Hiragana trace symbol)
 * - Assign Folder, Rename, Hide, App Info, Uninstall
 */
@Composable
fun AppActionSheet(
    app: AppEntry,
    groups: List<AppGroup>,
    resolvedGlyph: ScriptGlyph,
    onRename: (String?) -> Unit,
    onToggleFrequented: () -> Unit,
    onAssignGroup: (String?) -> Unit,
    onAssignKana: (String?) -> Unit,
    onToggleHide: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onRequestUninstall: () -> Unit,
    onDismiss: () -> Unit,
) {
    var labelDraft by remember(app.componentKey) { mutableStateOf(app.displayLabel) }
    var showSymbolPicker by remember(app.componentKey) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .clickable(onClick = onDismiss)
            .navigationBarsPadding()
            .padding(16.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141416), RoundedCornerShape(20.dp))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(20.dp))
                .clickable(enabled = false) {}
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Title Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = app.displayLabel,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "✕",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 16.sp,
                    modifier = Modifier
                        .clickable(onClick = onDismiss)
                        .padding(4.dp),
                )
            }

            // Primary Action: Add / Remove from Frequented
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (app.isPinned) Color.White else Color.White.copy(alpha = 0.08f),
                        RoundedCornerShape(12.dp),
                    )
                    .clickable {
                        onToggleFrequented()
                        onDismiss()
                    }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (app.isPinned) {
                        "In Frequented (${resolvedGlyph.char})  ·  Remove"
                    } else {
                        "Add to Frequented (${resolvedGlyph.char})"
                    },
                    color = if (app.isPinned) Color.Black else Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
            }

            // Optional Symbol Picker (only expands when user taps "Change symbol")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showSymbolPicker = !showSymbolPicker }
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Trace Symbol: ${resolvedGlyph.char} (${resolvedGlyph.romaji})",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 13.sp,
                )
                Text(
                    text = if (showSymbolPicker) "Hide" else "Change",
                    color = Color.White.copy(alpha = 0.48f),
                    fontSize = 12.sp,
                )
            }

            AnimatedVisibility(visible = showSymbolPicker) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    HiraganaCatalog.all.forEach { glyph ->
                        val isSelected = resolvedGlyph.char == glyph.char
                        Column(
                            modifier = Modifier
                                .border(
                                    1.dp,
                                    if (isSelected) Color.White else Color.White.copy(alpha = 0.14f),
                                    RoundedCornerShape(8.dp),
                                )
                                .background(
                                    if (isSelected) Color.White.copy(alpha = 0.18f) else Color.Black,
                                    RoundedCornerShape(8.dp),
                                )
                                .clickable {
                                    onAssignKana(glyph.char)
                                    showSymbolPicker = false
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(glyph.char, color = Color.White, fontSize = 16.sp)
                            Text(
                                glyph.romaji,
                                color = Color.White.copy(alpha = 0.48f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                            )
                        }
                    }
                }
            }

            // Folder Assignment
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Folder",
                    color = Color.White.copy(alpha = 0.48f),
                    fontSize = 12.sp,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SimpleChip(
                        label = "None",
                        selected = app.groupId == null,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onAssignGroup(null)
                            onDismiss()
                        },
                    )
                    groups.forEach { group ->
                        SimpleChip(
                            label = group.name,
                            selected = app.groupId == group.id,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onAssignGroup(group.id)
                                onDismiss()
                            },
                        )
                    }
                }
            }

            // Inline Rename
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
                        .background(Color.Black, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    BasicTextField(
                        value = labelDraft,
                        onValueChange = { labelDraft = it },
                        singleLine = true,
                        cursorBrush = SolidColor(Color.White),
                        textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Text(
                    text = "Rename",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable {
                            val trimmed = labelDraft.trim()
                            onRename(if (trimmed == app.defaultLabel || trimmed.isEmpty()) null else trimmed)
                            onDismiss()
                        }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                )
            }

            // Quiet Footer Links: Hide · App Info · Uninstall
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (app.isHidden) "Unhide" else "Hide",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable {
                            onToggleHide()
                            onDismiss()
                        }
                        .padding(vertical = 4.dp),
                )
                Text(
                    text = "App Info",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable {
                            onOpenAppInfo()
                            onDismiss()
                        }
                        .padding(vertical = 4.dp),
                )
                Text(
                    text = "Uninstall",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable {
                            onRequestUninstall()
                            onDismiss()
                        }
                        .padding(vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun SimpleChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .border(
                1.dp,
                if (selected) Color.White else Color.White.copy(alpha = 0.14f),
                RoundedCornerShape(8.dp),
            )
            .background(
                if (selected) Color.White.copy(alpha = 0.14f) else Color.Black,
                RoundedCornerShape(8.dp),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.6f),
            fontSize = 11.sp,
            maxLines = 1,
        )
    }
}
