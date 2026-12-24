package coldboot.launcher.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import coldboot.launcher.data.InstalledAppsRepository
import coldboot.launcher.data.LauncherPreferencesStore
import coldboot.launcher.data.SystemTelemetryProvider
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.FontStyleId
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.HomeStateBuilder
import coldboot.launcher.model.ListAlignment
import coldboot.launcher.model.PaletteId
import coldboot.launcher.model.TextScaleOption
import coldboot.launcher.model.ThemeId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    private val appsRepo = InstalledAppsRepository(application)
    private val prefsStore = LauncherPreferencesStore(application)
    private val telemetryProvider = SystemTelemetryProvider(application)
    private val pronouncer = coldboot.launcher.data.KanaPronouncer(application)

    private val expandedGroupIds = MutableStateFlow<Set<String>>(emptySet())

    val homeState: StateFlow<HomeState> = combine(
        appsRepo.observeInstalledApps(),
        prefsStore.prefsFlow,
        telemetryProvider.observeTelemetry(),
        expandedGroupIds,
    ) { installedApps, prefs, telemetry, expanded ->
        val hydratedApps = installedApps.map { app ->
            app.copy(
                customLabel = prefs.customLabels[app.componentKey],
                isPinned = app.componentKey in prefs.pinnedKeys,
                isHidden = app.componentKey in prefs.hiddenKeys,
                isMindful = app.componentKey in prefs.mindfulKeys,
                groupId = prefs.groupAssignments[app.componentKey],
            )
        }

        val appByKey = hydratedApps.associateBy { it.componentKey }
        val groups = HomeStateBuilder.buildGroups(hydratedApps, prefs.groupNames)
        val pinned = hydratedApps
            .filter { it.isPinned && !it.isHidden }
            .sortedBy { it.displayLabel.lowercase() }
        val recent = prefs.recentKeys
            .mapNotNull { appByKey[it] }
            .filterNot { it.isHidden }
        val hidden = hydratedApps
            .filter { it.isHidden }
            .sortedBy { it.displayLabel.lowercase() }

        val kanaMapped = prefs.kanaBindings.mapNotNull { (kana, key) ->
            val app = appByKey[key]
            if (app != null && !app.isHidden) kana to app else null
        }.toMap()

        HomeState(
            themeId = prefs.themeId,
            tokens = prefs.tokens,
            behavior = prefs.behavior,
            scriptPad = prefs.scriptPad,
            focusStats = prefs.focusStats,
            formattedTime = telemetry.formatTime(prefs.tokens.use24hClock),
            formattedDate = telemetry.formatDate(),
            batteryPercent = telemetry.batteryPercent,
            isCharging = telemetry.isCharging,
            groups = groups,
            expandedGroupIds = expanded,
            pinnedApps = pinned,
            recentApps = recent,
            allApps = hydratedApps,
            hiddenApps = hidden,
            swipeLeftApp = prefs.behavior.swipeLeftAppKey?.let { appByKey[it] },
            swipeRightApp = prefs.behavior.swipeRightAppKey?.let { appByKey[it] },
            kanaBindings = kanaMapped,
            kanaPracticeCounts = prefs.kanaPracticeCounts,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeState(),
    )

    fun launchApp(app: AppEntry) {
        if (appsRepo.launch(app)) {
            viewModelScope.launch {
                prefsStore.recordAppLaunch(app.componentKey)
            }
        }
    }

    fun recordDistractionSaved() = viewModelScope.launch {
        prefsStore.recordDistractionSaved()
    }

    fun triggerSwipeLeft() {
        val customApp = homeState.value.swipeLeftApp
        if (customApp != null) {
            launchApp(customApp)
        } else {
            appsRepo.launchDefaultCamera()
        }
    }

    fun triggerSwipeRight() {
        val customApp = homeState.value.swipeRightApp
        if (customApp != null) {
            launchApp(customApp)
        } else {
            appsRepo.launchDefaultDialer()
        }
    }

    fun openClock() {
        appsRepo.openClock()
    }

    fun openCalendar() {
        appsRepo.openCalendar()
    }

    fun openBatterySettings() {
        appsRepo.openBatterySettings()
    }

    fun openAppInfo(app: AppEntry) {
        appsRepo.openAppInfo(app.packageName)
    }

    fun requestUninstall(app: AppEntry) {
        appsRepo.requestUninstall(app.packageName)
    }

    suspend fun exportBackupJson(): String = prefsStore.exportBackupJson()

    suspend fun importBackupJson(json: String): Result<Unit> = prefsStore.importBackupJson(json)

    suspend fun autoOrganizeApps(overwriteExisting: Boolean): coldboot.launcher.data.AppCategorizer.AutoOrganizeResult {
        val currentState = homeState.value
        val existingAssignments = currentState.allApps
            .mapNotNull { app -> app.groupId?.let { app.componentKey to it } }
            .toMap()
        val hints = appsRepo.collectClassificationHints(currentState.allApps)
        val result = coldboot.launcher.data.AppCategorizer.autoOrganize(
            apps = currentState.allApps,
            existingAssignments = existingAssignments,
            hintsByPackage = hints,
            overwriteExisting = overwriteExisting,
        )
        prefsStore.replaceGroupAssignments(result.updatedAssignments)
        if (currentState.pinnedApps.isEmpty()) {
            val suggestedFrequented = coldboot.launcher.data.AppCategorizer.suggestFrequentedKeys(currentState.allApps)
            prefsStore.seedPinnedIfEmpty(suggestedFrequented)
        }
        return result
    }

    fun toggleGroupExpanded(groupId: String) {
        expandedGroupIds.update { current ->
            if (groupId in current) current - groupId else current + groupId
        }
    }

    fun setTheme(themeId: ThemeId) = viewModelScope.launch {
        prefsStore.setTheme(themeId)
    }

    fun setPalette(paletteId: PaletteId) = viewModelScope.launch {
        prefsStore.setPalette(paletteId)
    }

    fun setScanlineOpacity(opacity: Float) = viewModelScope.launch {
        prefsStore.setScanlineOpacity(opacity)
    }

    fun setUse24hClock(use24h: Boolean) = viewModelScope.launch {
        prefsStore.setUse24hClock(use24h)
    }

    fun setJpHeaders(enabled: Boolean) = viewModelScope.launch {
        prefsStore.setJpHeaders(enabled)
    }

    fun setFontStyle(fontStyle: FontStyleId) = viewModelScope.launch {
        prefsStore.setFontStyle(fontStyle)
    }

    fun setListAlignment(alignment: ListAlignment) = viewModelScope.launch {
        prefsStore.setListAlignment(alignment)
    }

    fun setTextScale(scale: TextScaleOption) = viewModelScope.launch {
        prefsStore.setTextScale(scale)
    }

    fun setMindfulDelaySeconds(seconds: Int) = viewModelScope.launch {
        prefsStore.setMindfulDelaySeconds(seconds)
    }

    fun setAutoLaunchSingleMatch(enabled: Boolean) = viewModelScope.launch {
        prefsStore.setAutoLaunchSingleMatch(enabled)
    }

    fun setDailyIntention(intention: String) = viewModelScope.launch {
        prefsStore.setDailyIntention(intention)
    }

    fun setSwipeLeftApp(componentKey: String?) = viewModelScope.launch {
        prefsStore.setSwipeLeftApp(componentKey)
    }

    fun setSwipeRightApp(componentKey: String?) = viewModelScope.launch {
        prefsStore.setSwipeRightApp(componentKey)
    }

    fun togglePinned(componentKey: String) = viewModelScope.launch {
        prefsStore.togglePinned(componentKey)
    }

    fun toggleHidden(componentKey: String) = viewModelScope.launch {
        prefsStore.toggleHidden(componentKey)
    }

    fun toggleMindful(componentKey: String) = viewModelScope.launch {
        prefsStore.toggleMindful(componentKey)
    }

    fun setCustomLabel(componentKey: String, label: String?) = viewModelScope.launch {
        prefsStore.setCustomLabel(componentKey, label)
    }

    fun assignAppToGroup(componentKey: String, groupId: String?) = viewModelScope.launch {
        prefsStore.assignAppToGroup(componentKey, groupId)
    }

    fun renameGroup(groupId: String, name: String) = viewModelScope.launch {
        prefsStore.renameGroup(groupId, name)
    }

    fun setScriptPadEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsStore.setScriptPadEnabled(enabled)
    }

    fun setScriptPadDrawOnHome(enabled: Boolean) = viewModelScope.launch {
        prefsStore.setScriptPadDrawOnHome(enabled)
    }

    fun setScriptPadShowHints(enabled: Boolean) = viewModelScope.launch {
        prefsStore.setScriptPadShowHints(enabled)
    }

    fun setScriptPadAudioEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsStore.setScriptPadAudioEnabled(enabled)
    }

    fun setScriptPadQuizMode(enabled: Boolean) = viewModelScope.launch {
        prefsStore.setScriptPadQuizMode(enabled)
    }

    fun speakKana(text: String) {
        if (homeState.value.scriptPad.audioEnabled) {
            pronouncer.speakJapanese(text)
        }
    }

    fun setKanaBinding(kanaChar: String?, componentKey: String) = viewModelScope.launch {
        prefsStore.setKanaBinding(kanaChar, componentKey)
    }

    fun recordKanaPractice(kanaChar: String) = viewModelScope.launch {
        prefsStore.recordKanaPractice(kanaChar)
    }

    suspend fun autoBindMnemonicKana(): Int {
        val currentState = homeState.value
        val existing = currentState.kanaBindings.mapValues { it.value.componentKey }
        val updated = coldboot.launcher.data.HiraganaCatalog.suggestMnemonicBindings(
            apps = currentState.allApps,
            existingBindings = existing,
        )
        prefsStore.replaceKanaBindings(updated)
        return (updated.size - existing.size).coerceAtLeast(0)
    }

    override fun onCleared() {
        super.onCleared()
        pronouncer.shutdown()
    }
}
