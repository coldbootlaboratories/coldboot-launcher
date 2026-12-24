package coldboot.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.ThemeId
import coldboot.launcher.ui.overlays.AppActionSheet
import coldboot.launcher.ui.overlays.AppDrawerOverlay
import coldboot.launcher.ui.overlays.GroupModalOverlay
import coldboot.launcher.ui.overlays.MindfulPauseOverlay
import coldboot.launcher.ui.overlays.SettingsOverlay
import coldboot.launcher.ui.theme.ThemeActions
import coldboot.launcher.ui.theme.ThemeRegistry
import kotlin.math.abs

private enum class ActiveOverlay {
    NONE,
    DRAWER,
    SETTINGS,
    GROUP_MODAL,
}

@Composable
fun ColdbootRoot(
    viewModel: LauncherViewModel,
) {
    val state by viewModel.homeState.collectAsStateWithLifecycle()
    var activeOverlay by remember { mutableStateOf(ActiveOverlay.NONE) }
    var activeGroupId by remember { mutableStateOf<String?>(null) }
    var editingApp by remember { mutableStateOf<AppEntry?>(null) }
    var pendingMindfulApp by remember { mutableStateOf<AppEntry?>(null) }

    fun requestLaunch(app: AppEntry) {
        if (app.isMindful) {
            pendingMindfulApp = app
        } else {
            activeOverlay = ActiveOverlay.NONE
            activeGroupId = null
            viewModel.launchApp(app)
        }
    }

    // Home screen should never finish on Back press; instead close any open overlay.
    BackHandler(enabled = true) {
        when {
            pendingMindfulApp != null -> pendingMindfulApp = null
            editingApp != null -> editingApp = null
            activeOverlay != ActiveOverlay.NONE -> {
                activeOverlay = ActiveOverlay.NONE
                activeGroupId = null
            }
        }
    }

    val actions = remember(viewModel) {
        ThemeActions(
            onLaunchApp = { requestLaunch(it) },
            onToggleGroup = { viewModel.toggleGroupExpanded(it) },
            onOpenGroupModal = { group ->
                activeGroupId = group.id
                activeOverlay = ActiveOverlay.GROUP_MODAL
            },
            onOpenDrawer = { activeOverlay = ActiveOverlay.DRAWER },
            onOpenSettings = { activeOverlay = ActiveOverlay.SETTINGS },
        )
    }

    val renderer = ThemeRegistry.rendererFor(state.themeId)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // Primary Home Surface + Gesture Layer + Bottom Quick Bar
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .pointerInput(Unit) {
                    var totalDx = 0f
                    var totalDy = 0f
                    detectDragGestures(
                        onDragStart = {
                            totalDx = 0f
                            totalDy = 0f
                        },
                        onDrag = { _, dragAmount ->
                            totalDx += dragAmount.x
                            totalDy += dragAmount.y
                        },
                        onDragEnd = {
                            if (activeOverlay != ActiveOverlay.NONE || pendingMindfulApp != null) return@detectDragGestures
                            val threshold = 110f
                            if (abs(totalDy) > abs(totalDx)) {
                                if (totalDy < -threshold) {
                                    activeOverlay = ActiveOverlay.DRAWER
                                }
                            } else {
                                when {
                                    totalDx < -threshold -> viewModel.triggerSwipeLeft()
                                    totalDx > threshold -> viewModel.triggerSwipeRight()
                                }
                            }
                        },
                    )
                },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                renderer.RenderHome(state = state, actions = actions)
            }

            // Minimal non-intrusive bottom bar for Apps & Config
            val navFont = if (state.themeId != ThemeId.MINIMALIST) FontFamily.Monospace else FontFamily.Default
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black)
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Apps ↑",
                    color = Color.White.copy(alpha = 0.6f),
                    fontFamily = navFont,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable { activeOverlay = ActiveOverlay.DRAWER }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
                Text(
                    text = "Config",
                    color = Color.White.copy(alpha = 0.6f),
                    fontFamily = navFont,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable { activeOverlay = ActiveOverlay.SETTINGS }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        // Active Overlays
        when (activeOverlay) {
            ActiveOverlay.NONE -> Unit
            ActiveOverlay.DRAWER -> {
                AppDrawerOverlay(
                    state = state,
                    onLaunchApp = { requestLaunch(it) },
                    onEditApp = { editingApp = it },
                    onDismiss = { activeOverlay = ActiveOverlay.NONE },
                )
            }
            ActiveOverlay.GROUP_MODAL -> {
                val group = state.groups.firstOrNull { it.id == activeGroupId }
                if (group != null) {
                    GroupModalOverlay(
                        group = group,
                        state = state,
                        onLaunchApp = { requestLaunch(it) },
                        onOpenDrawer = { activeOverlay = ActiveOverlay.DRAWER },
                        onDismiss = {
                            activeOverlay = ActiveOverlay.NONE
                            activeGroupId = null
                        },
                    )
                }
            }
            ActiveOverlay.SETTINGS -> {
                SettingsOverlay(
                    state = state,
                    onSelectTheme = { viewModel.setTheme(it) },
                    onSelectPalette = { viewModel.setPalette(it) },
                    onSelectFontStyle = { viewModel.setFontStyle(it) },
                    onSelectAlignment = { viewModel.setListAlignment(it) },
                    onSelectTextScale = { viewModel.setTextScale(it) },
                    onScanlineChange = { viewModel.setScanlineOpacity(it) },
                    onToggle24h = { viewModel.setUse24hClock(it) },
                    onToggleJpHeaders = { viewModel.setJpHeaders(it) },
                    onSetMindfulDelay = { viewModel.setMindfulDelaySeconds(it) },
                    onToggleAutoLaunch = { viewModel.setAutoLaunchSingleMatch(it) },
                    onResetSwipeLeft = { viewModel.setSwipeLeftApp(null) },
                    onResetSwipeRight = { viewModel.setSwipeRightApp(null) },
                    onRenameGroup = { id, name -> viewModel.renameGroup(id, name) },
                    onUnhideApp = { viewModel.toggleHidden(it) },
                    onDismiss = { activeOverlay = ActiveOverlay.NONE },
                )
            }
        }

        // App Edit Sheet (can appear over App Drawer)
        val appBeingEdited = editingApp?.let { target ->
            state.allApps.firstOrNull { it.componentKey == target.componentKey } ?: target
        }
        if (appBeingEdited != null) {
            AppActionSheet(
                app = appBeingEdited,
                groups = state.groups,
                isSwipeLeft = state.behavior.swipeLeftAppKey == appBeingEdited.componentKey,
                isSwipeRight = state.behavior.swipeRightAppKey == appBeingEdited.componentKey,
                onRename = { viewModel.setCustomLabel(appBeingEdited.componentKey, it) },
                onTogglePin = { viewModel.togglePinned(appBeingEdited.componentKey) },
                onToggleMindful = { viewModel.toggleMindful(appBeingEdited.componentKey) },
                onAssignGroup = { viewModel.assignAppToGroup(appBeingEdited.componentKey, it) },
                onSetSwipeLeft = { viewModel.setSwipeLeftApp(appBeingEdited.componentKey) },
                onSetSwipeRight = { viewModel.setSwipeRightApp(appBeingEdited.componentKey) },
                onToggleHide = { viewModel.toggleHidden(appBeingEdited.componentKey) },
                onDismiss = { editingApp = null },
            )
        }

        // Mindful Launch Delay Interlock (highest z-order)
        val mindfulTarget = pendingMindfulApp
        if (mindfulTarget != null) {
            MindfulPauseOverlay(
                app = mindfulTarget,
                state = state,
                onConfirmLaunch = {
                    pendingMindfulApp = null
                    activeOverlay = ActiveOverlay.NONE
                    activeGroupId = null
                    viewModel.launchApp(mindfulTarget)
                },
                onCancel = {
                    pendingMindfulApp = null
                },
            )
        }
    }
}
