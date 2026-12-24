package coldboot.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.AppGroup
import coldboot.launcher.model.ScriptGlyph
import coldboot.launcher.model.ThemeId
import coldboot.launcher.ui.overlays.AppActionSheet
import coldboot.launcher.ui.overlays.AppDrawerOverlay
import coldboot.launcher.ui.overlays.GroupModalOverlay
import coldboot.launcher.ui.overlays.ScriptPadOverlay
import coldboot.launcher.ui.overlays.SettingsOverlay
import coldboot.launcher.ui.overlays.SymbolTraceGateOverlay
import coldboot.launcher.ui.theme.ThemeActions
import coldboot.launcher.ui.theme.ThemeRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

private enum class ActiveOverlay {
    NONE,
    DRAWER,
    SETTINGS,
    GROUP_MODAL,
    KANA_CHART,
}

private data class PendingTraceLaunch(
    val app: AppEntry,
    val glyph: ScriptGlyph,
)

@Composable
fun ColdbootRoot(
    viewModel: LauncherViewModel,
    onSystemBarAppearanceChanged: (isLightSurface: Boolean) -> Unit = {},
) {
    val state by viewModel.homeState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var activeOverlay by remember { mutableStateOf(ActiveOverlay.NONE) }
    var activeGroupId by remember { mutableStateOf<String?>(null) }
    var editingApp by remember { mutableStateOf<AppEntry?>(null) }
    var pendingTraceLaunch by remember { mutableStateOf<PendingTraceLaunch?>(null) }
    var backupStatus by remember { mutableStateOf<String?>(null) }
    var autoOrganizeStatus by remember { mutableStateOf<String?>(null) }

    fun runAutoOrganize() {
        coroutineScope.launch {
            val result = viewModel.autoOrganizeApps(overwriteExisting = false)
            val g1 = result.countsByGroup[AppGroup.GROUP_1_ID] ?: 0
            val g2 = result.countsByGroup[AppGroup.GROUP_2_ID] ?: 0
            val g3 = result.countsByGroup[AppGroup.GROUP_3_ID] ?: 0
            autoOrganizeStatus = "Organized apps ($g1 / $g2 / $g3 across folders)."
        }
    }

    // Sync system status/nav bar icon contrast whenever light/dark surface changes
    val effectiveLightBars = state.themeId.isLightSurface &&
        activeOverlay != ActiveOverlay.SETTINGS &&
        activeOverlay != ActiveOverlay.GROUP_MODAL &&
        editingApp == null
    LaunchedEffect(effectiveLightBars) {
        onSystemBarAppearanceChanged(effectiveLightBars)
    }

    // SAF JSON Backup Export & Import launchers (zero storage permissions needed)
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        coroutineScope.launch {
            val json = viewModel.exportBackupJson()
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } != null
                }.getOrDefault(false)
            }
            backupStatus = if (ok) "Backup saved." else "Could not save backup."
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        coroutineScope.launch {
            val text = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                }.getOrNull()
            }
            backupStatus = if (text == null) {
                "Could not read file."
            } else {
                val res = viewModel.importBackupJson(text)
                if (res.isSuccess) "Backup restored." else "Invalid backup file."
            }
        }
    }

    fun launchDirect(app: AppEntry) {
        activeOverlay = ActiveOverlay.NONE
        activeGroupId = null
        viewModel.launchApp(app)
    }

    fun launchWithFrequentedGate(app: AppEntry) {
        if (app.isPinned && state.scriptPad.enabled) {
            pendingTraceLaunch = PendingTraceLaunch(
                app = app,
                glyph = state.resolvedGlyphFor(app),
            )
        } else {
            launchDirect(app)
        }
    }

    // Home screen never finishes on Back press; instead dismisses any active overlay.
    BackHandler(enabled = true) {
        when {
            pendingTraceLaunch != null -> pendingTraceLaunch = null
            editingApp != null -> editingApp = null
            activeOverlay != ActiveOverlay.NONE -> {
                activeOverlay = ActiveOverlay.NONE
                activeGroupId = null
            }
        }
    }

    val actions = remember(viewModel, state.scriptPad.enabled, state.kanaBindings) {
        ThemeActions(
            onLaunchApp = { launchDirect(it) },
            onLaunchFrequentedApp = { launchWithFrequentedGate(it) },
            onToggleGroup = { viewModel.toggleGroupExpanded(it) },
            onOpenGroupModal = { group ->
                activeGroupId = group.id
                activeOverlay = ActiveOverlay.GROUP_MODAL
            },
            onOpenDrawer = { activeOverlay = ActiveOverlay.DRAWER },
            onOpenSettings = {
                backupStatus = null
                autoOrganizeStatus = null
                activeOverlay = ActiveOverlay.SETTINGS
            },
            onOpenClock = { viewModel.openClock() },
            onOpenCalendar = { viewModel.openCalendar() },
            onOpenBatterySettings = { viewModel.openBatterySettings() },
            onAutoOrganize = { runAutoOrganize() },
            onEditApp = { editingApp = it },
        )
    }

    val rootBg = if (state.themeId.isLightSurface) Color(0xFFF6F4EE) else Color.Black
    val navFg = if (state.themeId.isLightSurface) Color(0xFF141413) else Color.White

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(rootBg),
    ) {
        // Primary Home Surface + Quiet Bottom Bar (Apps · Settings)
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
                            if (activeOverlay != ActiveOverlay.NONE || pendingTraceLaunch != null) {
                                return@detectDragGestures
                            }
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
                AnimatedContent(
                    targetState = state.themeId,
                    transitionSpec = {
                        fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                    },
                    label = "themeCrossfade",
                ) { themeId ->
                    ThemeRegistry.rendererFor(themeId).RenderHome(state = state, actions = actions)
                }
            }

            // Ultra-quiet bottom bar: just Apps and Settings
            val navFont = when (state.themeId) {
                ThemeId.TACTICAL_HUD, ThemeId.TERMINAL -> FontFamily.Monospace
                ThemeId.PAPER -> FontFamily.Serif
                ThemeId.MINIMALIST -> FontFamily.Default
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(rootBg)
                    .padding(horizontal = 28.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Apps",
                    color = navFg.copy(alpha = 0.52f),
                    fontFamily = navFont,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable { activeOverlay = ActiveOverlay.DRAWER }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                )
                Text(
                    text = "Settings",
                    color = navFg.copy(alpha = 0.52f),
                    fontFamily = navFont,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable {
                            backupStatus = null
                            autoOrganizeStatus = null
                            activeOverlay = ActiveOverlay.SETTINGS
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                )
            }
        }

        // App Drawer Overlay
        AnimatedVisibility(
            visible = activeOverlay == ActiveOverlay.DRAWER,
            enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 6 },
            exit = fadeOut(tween(150)) + slideOutVertically(tween(180)) { it / 6 },
        ) {
            AppDrawerOverlay(
                state = state,
                onLaunchApp = { launchWithFrequentedGate(it) },
                onEditApp = { editingApp = it },
                onDismiss = { activeOverlay = ActiveOverlay.NONE },
            )
        }

        // Group Modal Overlay (for Tactical HUD cores)
        AnimatedVisibility(
            visible = activeOverlay == ActiveOverlay.GROUP_MODAL && activeGroupId != null,
            enter = fadeIn(tween(160)) + scaleIn(tween(180), initialScale = 0.94f),
            exit = fadeOut(tween(140)) + scaleOut(tween(150), targetScale = 0.94f),
        ) {
            val group = state.groups.firstOrNull { it.id == activeGroupId }
            if (group != null) {
                GroupModalOverlay(
                    group = group,
                    state = state,
                    onLaunchApp = { launchWithFrequentedGate(it) },
                    onOpenDrawer = { activeOverlay = ActiveOverlay.DRAWER },
                    onDismiss = {
                        activeOverlay = ActiveOverlay.NONE
                        activeGroupId = null
                    },
                )
            }
        }

        // Settings Overlay
        AnimatedVisibility(
            visible = activeOverlay == ActiveOverlay.SETTINGS,
            enter = fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 10 },
            exit = fadeOut(tween(150)) + slideOutVertically(tween(160)) { it / 10 },
        ) {
            SettingsOverlay(
                state = state,
                backupStatusMessage = backupStatus,
                autoOrganizeStatusMessage = autoOrganizeStatus,
                onSelectTheme = { viewModel.setTheme(it) },
                onSelectPalette = { viewModel.setPalette(it) },
                onSelectFontStyle = { viewModel.setFontStyle(it) },
                onSelectTextScale = { viewModel.setTextScale(it) },
                onToggle24h = { viewModel.setUse24hClock(it) },
                onToggleTraceEnabled = { viewModel.setScriptPadEnabled(it) },
                onToggleShowTraceGuide = { viewModel.setScriptPadShowHints(it) },
                onToggleAudio = { viewModel.setScriptPadAudioEnabled(it) },
                onOpenKanaChart = { activeOverlay = ActiveOverlay.KANA_CHART },
                onUpdateIntention = { viewModel.setDailyIntention(it) },
                onAutoOrganize = { runAutoOrganize() },
                onRenameGroup = { id, name -> viewModel.renameGroup(id, name) },
                onUnhideApp = { viewModel.toggleHidden(it) },
                onExportBackup = { exportLauncher.launch("coldboot-launcher-backup.json") },
                onImportBackup = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                onDismiss = { activeOverlay = ActiveOverlay.NONE },
            )
        }

        // Optional 50音 Chart & Practice Screen (launched from Settings)
        AnimatedVisibility(
            visible = activeOverlay == ActiveOverlay.KANA_CHART,
            enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 8 },
            exit = fadeOut(tween(150)) + slideOutVertically(tween(180)) { it / 8 },
        ) {
            ScriptPadOverlay(
                state = state,
                initialTraceGlyph = null,
                onMatchBoundApp = { _, app, _, _ -> launchDirect(app) },
                onSpeak = { viewModel.speakKana(it) },
                onRecordPractice = { viewModel.recordKanaPractice(it) },
                onAutoBindMnemonic = { coroutineScope.launch { viewModel.autoBindMnemonicKana() } },
                onToggleShowHints = { viewModel.setScriptPadShowHints(it) },
                onToggleDrawOnHome = { viewModel.setScriptPadDrawOnHome(it) },
                onToggleAudio = { viewModel.setScriptPadAudioEnabled(it) },
                onToggleQuizMode = { viewModel.setScriptPadQuizMode(it) },
                onDismiss = { activeOverlay = ActiveOverlay.SETTINGS },
            )
        }

        // App Action Sheet
        val appBeingEdited = editingApp?.let { target ->
            state.allApps.firstOrNull { it.componentKey == target.componentKey } ?: target
        }
        AnimatedVisibility(
            visible = appBeingEdited != null,
            enter = fadeIn(tween(150)) + slideInVertically(tween(200)) { it / 4 },
            exit = fadeOut(tween(140)) + slideOutVertically(tween(160)) { it / 4 },
        ) {
            if (appBeingEdited != null) {
                AppActionSheet(
                    app = appBeingEdited,
                    groups = state.groups,
                    resolvedGlyph = state.resolvedGlyphFor(appBeingEdited),
                    onRename = { viewModel.setCustomLabel(appBeingEdited.componentKey, it) },
                    onToggleFrequented = { viewModel.togglePinned(appBeingEdited.componentKey) },
                    onAssignGroup = { viewModel.assignAppToGroup(appBeingEdited.componentKey, it) },
                    onAssignKana = { kana -> viewModel.setKanaBinding(kana, appBeingEdited.componentKey) },
                    onToggleHide = { viewModel.toggleHidden(appBeingEdited.componentKey) },
                    onOpenAppInfo = { viewModel.openAppInfo(appBeingEdited) },
                    onRequestUninstall = { viewModel.requestUninstall(appBeingEdited) },
                    onDismiss = { editingApp = null },
                )
            }
        }

        // Calm Full-Screen Symbol Trace Gate (shown when tapping any Frequented app)
        val traceTarget = pendingTraceLaunch
        AnimatedVisibility(
            visible = traceTarget != null,
            enter = fadeIn(tween(180)) + scaleIn(tween(200), initialScale = 0.96f),
            exit = fadeOut(tween(150)),
        ) {
            if (traceTarget != null) {
                SymbolTraceGateOverlay(
                    app = traceTarget.app,
                    glyph = traceTarget.glyph,
                    state = state,
                    onSpeak = { viewModel.speakKana(it) },
                    onTraceComplete = {
                        viewModel.recordKanaPractice(traceTarget.glyph.char)
                        pendingTraceLaunch = null
                        launchDirect(traceTarget.app)
                    },
                    onDismiss = {
                        pendingTraceLaunch = null
                        viewModel.recordDistractionSaved()
                    },
                )
            }
        }
    }
}
