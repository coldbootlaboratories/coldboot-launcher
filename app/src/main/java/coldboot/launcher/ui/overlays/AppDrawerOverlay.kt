package coldboot.launcher.ui.overlays

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
    val isTech = state.themeId == ThemeId.TACTICAL_HUD || state.themeId == ThemeId.TERMINAL
    val palette = ThemePalettes.resolve(state.tokens.paletteId)
    val haptics = LocalHapticFeedback.current

    val bgColor = if (isLight) Color(0xFFF6F4EE) else Color.Black
    val fgColor = if (isLight) Color(0xFF141413) else Color.White
    val accent = when {
        isLight -> Color(0xFF141413)
        isTech -> palette.primary
        else -> Color.White
    }
    val fontFamily = when {
        state.themeId == ThemeId.PAPER -> FontFamily.Serif
        isTech -> FontFamily.Monospace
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
            .navigationBarsPadding()
            .padding(start = 26.dp, end = 12.dp, top = 18.dp, bottom = 14.dp),
    ) {
        // Minimal search bar + close icon in a single quiet row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search apps…",
                        color = fgColor.copy(alpha = 0.36f),
                        fontFamily = fontFamily,
                        fontSize = 18.sp,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    cursorBrush = SolidColor(accent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(
                        onGo = { filteredApps.firstOrNull()?.let { onLaunchApp(it) } },
                    ),
                    textStyle = TextStyle(
                        color = fgColor,
                        fontFamily = fontFamily,
                        fontSize = 18.sp,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Text(
                text = if (query.isNotEmpty()) "Clear" else "✕",
                color = fgColor.copy(alpha = 0.55f),
                fontFamily = fontFamily,
                fontSize = if (query.isNotEmpty()) 13.sp else 18.sp,
                modifier = Modifier
                    .clickable {
                        if (query.isNotEmpty()) query = "" else onDismiss()
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 10.dp)
                .height(0.75.dp)
                .background(fgColor.copy(alpha = 0.12f)),
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (filteredApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No matching apps",
                    color = fgColor.copy(alpha = 0.4f),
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
                        val frequentedSymbol = if (app.isPinned && state.scriptPad.enabled) {
                            state.resolvedGlyphFor(app).char
                        } else {
                            null
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = { onLaunchApp(app) },
                                    onLongClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onEditApp(app)
                                    },
                                )
                                .padding(vertical = 11.dp, horizontal = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (isTech) app.displayLabel.uppercase() else app.displayLabel,
                                color = fgColor.copy(alpha = 0.9f),
                                fontFamily = fontFamily,
                                fontSize = 18.sp,
                                modifier = Modifier.weight(1f),
                            )
                            if (frequentedSymbol != null) {
                                Text(
                                    text = frequentedSymbol,
                                    color = accent.copy(alpha = 0.45f),
                                    fontSize = 15.sp,
                                    modifier = Modifier.padding(end = 10.dp),
                                )
                            }
                        }
                    }
                }

                // Quiet right-edge A-Z jump scrubber
                if (alphabetIndex.size >= 5) {
                    Column(
                        modifier = Modifier
                            .width(22.dp)
                            .fillMaxHeight()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        alphabetIndex.forEach { (letter, targetIdx) ->
                            Text(
                                text = letter.toString(),
                                color = fgColor.copy(alpha = 0.34f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .clickable {
                                        coroutineScope.launch {
                                            listState.animateScrollToItem(targetIdx)
                                        }
                                    }
                                    .padding(horizontal = 3.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
