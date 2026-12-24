package coldboot.launcher.ui.overlays

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.HomeStateBuilder
import coldboot.launcher.model.ThemeId
import coldboot.launcher.ui.theme.ThemePalettes
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppDrawerOverlay(
    state: HomeState,
    onLaunchApp: (AppEntry) -> Unit,
    onEditApp: (AppEntry) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val isLight = state.themeId.isLightSurface
    val isTechTheme = state.themeId == ThemeId.TACTICAL_HUD || state.themeId == ThemeId.TERMINAL
    val palette = ThemePalettes.resolve(state.tokens.paletteId)

    val bgColor = if (isLight) Color(0xFFF6F4EE) else Color.Black
    val fgColor = if (isLight) Color(0xFF141413) else Color.White
    val accent = when {
        isLight -> Color(0xFF141413)
        isTechTheme -> palette.primary
        else -> Color.White
    }
    val fontFamily = when {
        state.themeId == ThemeId.PAPER -> FontFamily.Serif
        isTechTheme -> FontFamily.Monospace
        else -> FontFamily.Default
    }

    val filteredApps = remember(state.allApps, query) {
        HomeStateBuilder.filterDrawerApps(state.allApps, query)
    }
    val alphabetIndex = remember(filteredApps) {
        HomeStateBuilder.buildAlphabetIndex(filteredApps)
    }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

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
            .background(bgColor)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 14.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 8.dp),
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
                color = fgColor.copy(alpha = 0.7f),
                fontFamily = fontFamily,
                fontSize = 13.sp,
                modifier = Modifier
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search input with IME Go to launch first result
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 8.dp)
                .border(
                    width = 1.dp,
                    color = accent.copy(alpha = if (isTechTheme) 0.7f else 0.25f),
                    shape = RoundedCornerShape(if (isTechTheme) 2.dp else 10.dp),
                )
                .background(
                    fgColor.copy(alpha = 0.05f),
                    RoundedCornerShape(if (isTechTheme) 2.dp else 10.dp),
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            if (query.isEmpty()) {
                Text(
                    text = if (isTechTheme) "FILTER_QUERY..." else "Search apps...",
                    color = fgColor.copy(alpha = 0.4f),
                    fontFamily = fontFamily,
                    fontSize = 15.sp,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                cursorBrush = SolidColor(accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(
                    onGo = {
                        filteredApps.firstOrNull()?.let { onLaunchApp(it) }
                    },
                ),
                textStyle = TextStyle(
                    color = fgColor,
                    fontFamily = fontFamily,
                    fontSize = 15.sp,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Recently Launched quick strip (shown when search is empty)
        if (query.isBlank() && state.recentApps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.recentApps.forEach { app ->
                    Box(
                        modifier = Modifier
                            .border(
                                width = 1.dp,
                                color = accent.copy(alpha = 0.28f),
                                shape = RoundedCornerShape(if (isTechTheme) 2.dp else 16.dp),
                            )
                            .background(
                                color = fgColor.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(if (isTechTheme) 2.dp else 16.dp),
                            )
                            .clickable { onLaunchApp(app) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = if (isTechTheme) app.displayLabel.uppercase() else app.displayLabel,
                            color = fgColor.copy(alpha = 0.85f),
                            fontFamily = fontFamily,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No matching apps",
                    color = fgColor.copy(alpha = 0.45f),
                    fontFamily = fontFamily,
                    fontSize = 14.sp,
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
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
                            val boundKana = state.kanaForApp(app.componentKey)
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = if (isTechTheme) app.displayLabel.uppercase() else app.displayLabel,
                                    color = fgColor.copy(alpha = 0.92f),
                                    fontFamily = fontFamily,
                                    fontSize = 17.sp,
                                )
                                if (app.isPinned) {
                                    BadgePill("PIN", accent, fgColor)
                                }
                                if (boundKana != null) {
                                    BadgePill(boundKana, accent, fgColor)
                                }
                                if (app.isMindful) {
                                    BadgePill("◷", if (isLight) fgColor else palette.secondary, fgColor)
                                }
                            }
                            Text(
                                text = "⋯",
                                color = fgColor.copy(alpha = 0.55f),
                                fontSize = 18.sp,
                                modifier = Modifier
                                    .clickable { onEditApp(app) }
                                    .padding(horizontal = 10.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                // A-Z Fast Jump Scrubber (shown when not filtering tightly)
                if (alphabetIndex.size >= 4) {
                    Column(
                        modifier = Modifier
                            .width(24.dp)
                            .fillMaxHeight()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        alphabetIndex.forEach { (letter, targetIdx) ->
                            Text(
                                text = letter.toString(),
                                color = accent.copy(alpha = 0.65f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable {
                                        coroutineScope.launch {
                                            listState.animateScrollToItem(targetIdx)
                                        }
                                    }
                                    .padding(horizontal = 4.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgePill(text: String, color: Color, surfaceInk: Color) {
    Text(
        text = text,
        color = color,
        fontFamily = FontFamily.Monospace,
        fontSize = 10.sp,
        modifier = Modifier
            .background(surfaceInk.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp),
    )
}
