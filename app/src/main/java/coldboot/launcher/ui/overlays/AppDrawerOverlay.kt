package coldboot.launcher.ui.overlays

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.HomeStateBuilder
import coldboot.launcher.model.ThemeId
import coldboot.launcher.ui.theme.ThemePalettes

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppDrawerOverlay(
    state: HomeState,
    onLaunchApp: (AppEntry) -> Unit,
    onEditApp: (AppEntry) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val isTechTheme = state.themeId != ThemeId.MINIMALIST
    val palette = ThemePalettes.resolve(state.tokens.paletteId)
    val accent = if (isTechTheme) palette.primary else Color.White
    val fontFamily = if (isTechTheme) FontFamily.Monospace else FontFamily.Default

    val filteredApps = remember(state.allApps, query) {
        HomeStateBuilder.filterDrawerApps(state.allApps, query)
    }

    // Power-user auto-launch when search narrows down to a single app
    val autoLaunchTarget = remember(filteredApps, query, state.behavior.autoLaunchSingleMatch) {
        HomeStateBuilder.resolveAutoLaunchTarget(
            filteredApps = filteredApps,
            query = query,
            autoLaunchEnabled = state.behavior.autoLaunchSingleMatch,
        )
    }
    LaunchedEffect(autoLaunchTarget?.componentKey) {
        if (autoLaunchTarget != null) {
            onLaunchApp(autoLaunchTarget)
        }
    }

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
                text = if (isTechTheme) "SYS // ALL INSTALLED APPS" else "All Apps",
                color = accent.copy(alpha = 0.8f),
                fontFamily = fontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = if (isTechTheme) 1.5.sp else 0.sp,
            )
            Text(
                text = "Close ✕",
                color = Color.White.copy(alpha = 0.7f),
                fontFamily = fontFamily,
                fontSize = 13.sp,
                modifier = Modifier
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search input
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = accent.copy(alpha = if (isTechTheme) 0.7f else 0.25f),
                    shape = RoundedCornerShape(if (isTechTheme) 2.dp else 10.dp),
                )
                .background(
                    Color.White.copy(alpha = 0.05f),
                    RoundedCornerShape(if (isTechTheme) 2.dp else 10.dp),
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            if (query.isEmpty()) {
                Text(
                    text = if (isTechTheme) "FILTER_QUERY..." else "Search apps...",
                    color = Color.White.copy(alpha = 0.4f),
                    fontFamily = fontFamily,
                    fontSize = 15.sp,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                cursorBrush = SolidColor(accent),
                textStyle = TextStyle(
                    color = Color.White,
                    fontFamily = fontFamily,
                    fontSize = 15.sp,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No matching apps",
                    color = Color.White.copy(alpha = 0.45f),
                    fontFamily = fontFamily,
                    fontSize = 14.sp,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                items(filteredApps, key = { it.componentKey }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = { onLaunchApp(app) },
                                onLongClick = { onEditApp(app) },
                            )
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = if (isTechTheme) app.displayLabel.uppercase() else app.displayLabel,
                                color = Color.White.copy(alpha = 0.92f),
                                fontFamily = fontFamily,
                                fontSize = 17.sp,
                            )
                            if (app.isPinned) {
                                BadgePill("PIN", accent)
                            }
                            if (app.isMindful) {
                                BadgePill("◷", palette.secondary)
                            }
                        }
                        Text(
                            text = "⋯",
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 18.sp,
                            modifier = Modifier
                                .clickable { onEditApp(app) }
                                .padding(horizontal = 10.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgePill(text: String, color: Color) {
    Text(
        text = text,
        color = color,
        fontFamily = FontFamily.Monospace,
        fontSize = 10.sp,
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp),
    )
}
