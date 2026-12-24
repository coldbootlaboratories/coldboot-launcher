package coldboot.launcher.ui.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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

@Composable
fun AppActionSheet(
    app: AppEntry,
    groups: List<AppGroup>,
    isSwipeLeft: Boolean,
    isSwipeRight: Boolean,
    assignedKana: String?,
    launchesToday: Int,
    onRename: (String?) -> Unit,
    onTogglePin: () -> Unit,
    onToggleMindful: () -> Unit,
    onAssignGroup: (String?) -> Unit,
    onAssignKana: (String?) -> Unit,
    onSetSwipeLeft: () -> Unit,
    onSetSwipeRight: () -> Unit,
    onToggleHide: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onRequestUninstall: () -> Unit,
    onDismiss: () -> Unit,
) {
    var labelDraft by remember(app.componentKey) { mutableStateOf(app.displayLabel) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.82f))
            .clickable(onClick = onDismiss)
            .navigationBarsPadding()
            .padding(16.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF151518), RoundedCornerShape(18.dp))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
                .clickable(enabled = false) {}
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.displayLabel,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = buildString {
                            append(app.packageName)
                            if (launchesToday > 0) append(" · Opened ${launchesToday}× today")
                        },
                        color = Color.White.copy(alpha = 0.48f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                    )
                }
                Text(
                    text = "✕",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 16.sp,
                    modifier = Modifier
                        .clickable(onClick = onDismiss)
                        .padding(4.dp),
                )
            }

            // Custom display label
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Custom Label",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .background(Color.Black, RoundedCornerShape(8.dp))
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
                    Box(
                        modifier = Modifier
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .clickable {
                                val trimmed = labelDraft.trim()
                                onRename(if (trimmed == app.defaultLabel || trimmed.isEmpty()) null else trimmed)
                                onDismiss()
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = "Save",
                            color = Color.Black,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            // Group assignment
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Assign to Group / Core",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GroupChip(
                        label = "None",
                        selected = app.groupId == null,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onAssignGroup(null)
                            onDismiss()
                        },
                    )
                    groups.forEach { group ->
                        GroupChip(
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

            // Hiragana drawing shortcut picker
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (assignedKana != null) "Hiragana Shortcut ($assignedKana)" else "Hiragana Drawing Shortcut",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (assignedKana == null) Color.White else Color.White.copy(alpha = 0.16f),
                                RoundedCornerShape(8.dp),
                            )
                            .background(
                                if (assignedKana == null) Color.White.copy(alpha = 0.16f) else Color.Black,
                                RoundedCornerShape(8.dp),
                            )
                            .clickable {
                                onAssignKana(null)
                                onDismiss()
                            }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                    ) {
                        Text("None", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                    HiraganaCatalog.all.forEach { glyph ->
                        val isSelected = assignedKana == glyph.char
                        Box(
                            modifier = Modifier
                                .border(
                                    1.dp,
                                    if (isSelected) Color.White else Color.White.copy(alpha = 0.16f),
                                    RoundedCornerShape(8.dp),
                                )
                                .background(
                                    if (isSelected) Color.White.copy(alpha = 0.2f) else Color.Black,
                                    RoundedCornerShape(8.dp),
                                )
                                .clickable {
                                    onAssignKana(glyph.char)
                                    onDismiss()
                                }
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(glyph.char, color = Color.White, fontSize = 15.sp)
                                Text(
                                    glyph.romaji,
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                )
                            }
                        }
                    }
                }
            }

            // Primary toggles: Pin & Mindful Delay
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ActionPillButton(
                    text = if (app.isPinned) "Unpin" else "Pin to Home",
                    highlighted = app.isPinned,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onTogglePin()
                        onDismiss()
                    },
                )
                ActionPillButton(
                    text = if (app.isMindful) "◷ Mindful: ON" else "◷ Mindful Delay",
                    highlighted = app.isMindful,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onToggleMindful()
                        onDismiss()
                    },
                )
            }

            // Swipe shortcuts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ActionPillButton(
                    text = if (isSwipeLeft) "Swipe ← ✓" else "Set Swipe ←",
                    highlighted = isSwipeLeft,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onSetSwipeLeft()
                        onDismiss()
                    },
                )
                ActionPillButton(
                    text = if (isSwipeRight) "Swipe → ✓" else "Set Swipe →",
                    highlighted = isSwipeRight,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onSetSwipeRight()
                        onDismiss()
                    },
                )
            }

            // System actions: Hide, App Info, Uninstall
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ActionPillButton(
                    text = if (app.isHidden) "Unhide" else "Hide",
                    highlighted = false,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onToggleHide()
                        onDismiss()
                    },
                )
                ActionPillButton(
                    text = "App Info",
                    highlighted = false,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onOpenAppInfo()
                        onDismiss()
                    },
                )
                ActionPillButton(
                    text = "Uninstall",
                    highlighted = false,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onRequestUninstall()
                        onDismiss()
                    },
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}

@Composable
private fun GroupChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .border(
                width = 1.dp,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(8.dp),
            )
            .background(
                color = if (selected) Color.White.copy(alpha = 0.16f) else Color.Black,
                shape = RoundedCornerShape(8.dp),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.65f),
            fontSize = 11.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun ActionPillButton(
    text: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .border(
                width = 1.dp,
                color = if (highlighted) Color.White else Color.White.copy(alpha = 0.18f),
                shape = RoundedCornerShape(10.dp),
            )
            .background(
                color = if (highlighted) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f),
                shape = RoundedCornerShape(10.dp),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
