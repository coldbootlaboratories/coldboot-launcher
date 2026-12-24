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
import coldboot.launcher.model.StrokePoint
import coldboot.launcher.model.ThemeId
import coldboot.launcher.ui.overlays.AppActionSheet
import coldboot.launcher.ui.overlays.AppDrawerOverlay
import coldboot.launcher.ui.overlays.GroupModalOverlay
import coldboot.launcher.ui.overlays.HomeEmbeddedScriptPad
import coldboot.launcher.ui.overlays.IdealKanaRevealOverlay
import coldboot.launcher.ui.overlays.MindfulPauseOverlay
import coldboot.launcher.ui.overlays.ScriptPadOverlay
import coldboot.launcher.ui.overlays.SettingsOverlay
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
    SCRIPT_PAD,
}

private data class PendingKanaReveal(
    val glyph: ScriptGlyph,
    val app: AppEntry,
    val userStrokes: List<List<StrokePoint>>,
    val matchScore: Float?,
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
    var pendingMindfulApp by remember { mutableStateOf<AppEntry?>(null) }
    var pendingKanaReveal by remember { mutableStateOf<PendingKanaReveal?>(null) }
    var padTraceTarget by remember { mutableStateOf<ScriptGlyph?>(null) }
    var backupStatus by remember { mutableStateOf<String?>(null) }
    var autoOrganizeStatus by remember { mutableStateOf<String?>(null) }
    var scriptPadStatus by remember { mutableStateOf<String?>(null) }

    fun runAutoOrganize(overwriteExisting: Boolean) {
        coroutineScope.launch {
            val result = viewModel.autoOrganizeApps(overwriteExisting = overwriteExisting)
            autoOrganizeStatus = if (result.newlyAssignedCount == 0 && !overwriteExisting) {
                "All recognizable apps are already sorted."
            } else {
                val g1 = result.countsByGroup[AppGroup.GROUP_1_ID] ?: 0
                val g2 = result.countsByGroup[AppGroup.GROUP_2_ID] ?: 0
                val g3 = result.countsByGroup[AppGroup.GROUP_3_ID] ?: 0
                "Sorted ${result.newlyAssignedCount} apps ($g1 / $g2 / $g3 across 3 groups)."
            }
        }
    }

    fun runAutoBindKana() {
        coroutineScope.launch {
            val added = viewModel.autoBindMnemonicKana()
            scriptPadStatus = if (added > 0) {
                "Bound $added apps to matching Hiragana."
            } else {
                "No additional phonetic matches available."
            }
        }
    }

    // Sync system status/nav bar icon contrast whenever light/dark surface changes
    val effectiveLightBars = state.themeId.isLightSurface &&
        activeOverlay != ActiveOverlay.SETTINGS &&
        activeOverlay != ActiveOverlay.GROUP_MODAL &&
        pendingMindfulApp == null &&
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
            backupStatus = if (ok) "Backup exported successfully." else "Failed to write backup file."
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
                "Could not read selected file."
            } else {
                val res = viewModel.importBackupJson(text)
                if (res.isSuccess) "Configuration restored." else "Invalid backup JSON."
            }
        }
    }

    fun requestLaunch(app: AppEntry) {
        if (app.isMindful) {
            pendingMindfulApp = app
        } else {
            activeOverlay = ActiveOverlay.NONE
            activeGroupId = null
            viewModel.launchApp(app)
        }
    }

    fun triggerKanaMatch(
        glyph: ScriptGlyph,
        app: AppEntry,
        userStrokes: List<List<StrokePoint>>,
        score: Float?,
    ) {
        viewModel.recordKanaPractice(glyph.char)
        pendingKanaReveal = PendingKanaReveal(glyph, app, userStrokes, score)
    }

    // Home screen should never finish on Back press; instead close any open overlay.
    BackHandler(enabled = true) {
        when {
            pendingKanaReveal != null -> pendingKanaReveal = null
            pendingMindfulApp != null -> {
                pendingMindfulApp = null
                viewModel.recordDistractionSaved()
            }
            editingApp != null -> editingApp = null
            activeOverlay != ActiveOverlay.NONE -> {
                activeOverlay = ActiveOverlay.NONE
                activeGroupId = null
                padTraceTarget = null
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
            onOpenSettings = {
                backupStatus = null
                autoOrganizeStatus = null
                scriptPadStatus = null
                activeOverlay = ActiveOverlay.SETTINGS
            },
            onOpenClock = { viewModel.openClock() },
            onOpenCalendar = { viewModel.openCalendar() },
            onOpenBatterySettings = { viewModel.openBatterySettings() },
            onAutoOrganize = { runAutoOrganize(overwriteExisting = false) },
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
        // Primary Home Surface + Optional Embedded Drawing Pad + Bottom Quick Bar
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
                            if (activeOverlay != ActiveOverlay.NONE || pendingMindfulApp != null || pendingKanaReveal != null) {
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
                // Smooth crossfade when switching themes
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

            // Optional direct-draw Hiragana pad on the lower Home canvas
            AnimatedVisibility(
                visible = state.scriptPad.enabled && state.scriptPad.drawOnHome,
                enter = fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 2 },
                exit = fadeOut(tween(150)) + slideOutVertically(tween(160)) { it / 2 },
            ) {
                HomeEmbeddedScriptPad(
                    state = state,
                    onMatchBoundApp = { glyph, app, strokes, score ->
                        triggerKanaMatch(glyph, app, strokes, score)
                    },
                    onOpenFullPad = {
                        padTraceTarget = null
                        activeOverlay = ActiveOverlay.SCRIPT_PAD
                    },
                )
            }

            // Minimal non-intrusive bottom bar for Apps, Script Pad (あ), and Config
            val navFont = when (state.themeId) {
                ThemeId.TACTICAL_HUD, ThemeId.TERMINAL -> FontFamily.Monospace
                ThemeId.PAPER -> FontFamily.Serif
                ThemeId.MINIMALIST -> FontFamily.Default
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(rootBg)
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Apps ↑",
                    color = navFg.copy(alpha = 0.65f),
                    fontFamily = navFont,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable { activeOverlay = ActiveOverlay.DRAWER }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
                if (state.scriptPad.enabled) {
                    Text(
                        text = "あ",
                        color = navFg.copy(alpha = 0.8f),
                        fontSize = 16.sp,
                        modifier = Modifier
                            .clickable {
                                padTraceTarget = null
                                activeOverlay = ActiveOverlay.SCRIPT_PAD
                            }
                            .padding(horizontal = 14.dp, vertical = 2.dp),
                    )
                }
                Text(
                    text = "Config",
                    color = navFg.copy(alpha = 0.65f),
                    fontFamily = navFont,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable {
                            backupStatus = null
                            autoOrganizeStatus = null
                            scriptPadStatus = null
                            activeOverlay = ActiveOverlay.SETTINGS
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        // Animated App Drawer Overlay (slide up + fade)
        AnimatedVisibility(
            visible = activeOverlay == ActiveOverlay.DRAWER,
            enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 6 },
            exit = fadeOut(tween(150)) + slideOutVertically(tween(180)) { it / 6 },
        ) {
            AppDrawerOverlay(
                state = state,
                onLaunchApp = { requestLaunch(it) },
                onEditApp = { editingApp = it },
                onDismiss = { activeOverlay = ActiveOverlay.NONE },
            )
        }

        // Animated Hiragana Script Pad Overlay (slide up + fade)
        AnimatedVisibility(
            visible = activeOverlay == ActiveOverlay.SCRIPT_PAD,
            enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 6 },
            exit = fadeOut(tween(150)) + slideOutVertically(tween(180)) { it / 6 },
        ) {
            ScriptPadOverlay(
                state = state,
                initialTraceGlyph = padTraceTarget,
                onMatchBoundApp = { glyph, app, strokes, score ->
                    triggerKanaMatch(glyph, app, strokes, score)
                },
                onSpeak = { viewModel.speakKana(it) },
                onRecordPractice = { viewModel.recordKanaPractice(it) },
                onAutoBindMnemonic = { runAutoBindKana() },
                onToggleShowHints = { viewModel.setScriptPadShowHints(it) },
                onToggleDrawOnHome = { viewModel.setScriptPadDrawOnHome(it) },
                onToggleAudio = { viewModel.setScriptPadAudioEnabled(it) },
                onToggleQuizMode = { viewModel.setScriptPadQuizMode(it) },
                onDismiss = {
                    padTraceTarget = null
                    activeOverlay = ActiveOverlay.NONE
                },
            )
        }

        // Animated Group Modal Overlay (fade + scale)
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
                    onLaunchApp = { requestLaunch(it) },
                    onOpenDrawer = { activeOverlay = ActiveOverlay.DRAWER },
                    onDismiss = {
                        activeOverlay = ActiveOverlay.NONE
                        activeGroupId = null
                    },
                )
            }
        }

        // Animated Settings Overlay (fade + subtle slide)
        AnimatedVisibility(
            visible = activeOverlay == ActiveOverlay.SETTINGS,
            enter = fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 10 },
            exit = fadeOut(tween(150)) + slideOutVertically(tween(160)) { it / 10 },
        ) {
            SettingsOverlay(
                state = state,
                backupStatusMessage = backupStatus,
                autoOrganizeStatusMessage = autoOrganizeStatus,
                scriptPadStatusMessage = scriptPadStatus,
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
                onUpdateIntention = { viewModel.setDailyIntention(it) },
                onResetSwipeLeft = { viewModel.setSwipeLeftApp(null) },
                onResetSwipeRight = { viewModel.setSwipeRightApp(null) },
                onRenameGroup = { id, name -> viewModel.renameGroup(id, name) },
                onAutoOrganizeNew = { runAutoOrganize(overwriteExisting = false) },
                onAutoOrganizeResetAll = { runAutoOrganize(overwriteExisting = true) },
                onToggleScriptPadEnabled = { viewModel.setScriptPadEnabled(it) },
                onToggleScriptPadDrawOnHome = { viewModel.setScriptPadDrawOnHome(it) },
                onToggleScriptPadShowHints = { viewModel.setScriptPadShowHints(it) },
                onToggleScriptPadAudio = { viewModel.setScriptPadAudioEnabled(it) },
                onToggleScriptPadQuizMode = { viewModel.setScriptPadQuizMode(it) },
                onAutoBindMnemonicKana = { runAutoBindKana() },
                onClearKanaBinding = { componentKey -> viewModel.setKanaBinding(null, componentKey) },
                onUnhideApp = { viewModel.toggleHidden(it) },
                onExportBackup = { exportLauncher.launch("coldboot-launcher-backup.json") },
                onImportBackup = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                onDismiss = { activeOverlay = ActiveOverlay.NONE },
            )
        }

        // Animated App Edit Sheet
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
                    isSwipeLeft = state.behavior.swipeLeftAppKey == appBeingEdited.componentKey,
                    isSwipeRight = state.behavior.swipeRightAppKey == appBeingEdited.componentKey,
                    assignedKana = state.kanaForApp(appBeingEdited.componentKey),
                    launchesToday = state.focusStats.launchesFor(appBeingEdited.componentKey),
                    onRename = { viewModel.setCustomLabel(appBeingEdited.componentKey, it) },
                    onTogglePin = { viewModel.togglePinned(appBeingEdited.componentKey) },
                    onToggleMindful = { viewModel.toggleMindful(appBeingEdited.componentKey) },
                    onAssignGroup = { viewModel.assignAppToGroup(appBeingEdited.componentKey, it) },
                    onAssignKana = { kana -> viewModel.setKanaBinding(kana, appBeingEdited.componentKey) },
                    onSetSwipeLeft = {
                        val next = if (state.behavior.swipeLeftAppKey == appBeingEdited.componentKey) null else appBeingEdited.componentKey
                        viewModel.setSwipeLeftApp(next)
                    },
                    onSetSwipeRight = {
                        val next = if (state.behavior.swipeRightAppKey == appBeingEdited.componentKey) null else appBeingEdited.componentKey
                        viewModel.setSwipeRightApp(next)
                    },
                    onToggleHide = { viewModel.toggleHidden(appBeingEdited.componentKey) },
                    onOpenAppInfo = { viewModel.openAppInfo(appBeingEdited) },
                    onRequestUninstall = { viewModel.requestUninstall(appBeingEdited) },
                    onDismiss = { editingApp = null },
                )
            }
        }

        // Animated Ideal Kana Stroke Reveal Overlay
        val reveal = pendingKanaReveal
        AnimatedVisibility(
            visible = reveal != null,
            enter = fadeIn(tween(160)) + scaleIn(tween(200), initialScale = 0.94f),
            exit = fadeOut(tween(140)) + scaleOut(tween(150), targetScale = 0.95f),
        ) {
            if (reveal != null) {
                IdealKanaRevealOverlay(
                    glyph = reveal.glyph,
                    targetApp = reveal.app,
                    userStrokes = reveal.userStrokes,
                    matchScore = reveal.matchScore,
                    practiceCount = (state.kanaPracticeCounts[reveal.glyph.char] ?: 1) - 1,
                    state = state,
                    onSpeak = { viewModel.speakKana(it) },
                    onTraceAgain = {
                        pendingKanaReveal = null
                        padTraceTarget = reveal.glyph
                        activeOverlay = ActiveOverlay.SCRIPT_PAD
                    },
                    onLaunchNow = {
                        pendingKanaReveal = null
                        padTraceTarget = null
                        activeOverlay = ActiveOverlay.NONE
                        requestLaunch(reveal.app)
                    },
                    onCancel = {
                        pendingKanaReveal = null
                    },
                )
            }
        }

        // Animated Mindful Launch Delay Interlock (highest z-order)
        val mindfulTarget = pendingMindfulApp
        AnimatedVisibility(
            visible = mindfulTarget != null,
            enter = fadeIn(tween(180)) + scaleIn(tween(200), initialScale = 0.96f),
            exit = fadeOut(tween(150)),
        ) {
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
                        viewModel.recordDistractionSaved()
                    },
                )
            }
        }
    }
}
