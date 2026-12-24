package coldboot.launcher.ui.theme

import androidx.compose.runtime.Composable
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.AppGroup
import coldboot.launcher.model.HomeState
import coldboot.launcher.model.ThemeId

data class ThemeActions(
    val onLaunchApp: (AppEntry) -> Unit,
    val onLaunchFrequentedApp: (AppEntry) -> Unit = onLaunchApp,
    val onToggleGroup: (String) -> Unit,
    val onOpenGroupModal: (AppGroup) -> Unit,
    val onOpenDrawer: () -> Unit,
    val onOpenSettings: () -> Unit,
    val onOpenClock: () -> Unit = {},
    val onOpenCalendar: () -> Unit = {},
    val onOpenBatterySettings: () -> Unit = {},
    val onAutoOrganize: () -> Unit = {},
    val onEditApp: (AppEntry) -> Unit = {},
)

/**
 * Contract for pluggable home-screen renderers. Every theme receives the exact same
 * HomeState and dispatches user intents through ThemeActions.
 */
interface ThemeRenderer {
    val id: ThemeId

    @Composable
    fun RenderHome(
        state: HomeState,
        actions: ThemeActions,
    )
}

object ThemeRegistry {
    private val renderers: Map<ThemeId, ThemeRenderer> = mapOf(
        ThemeId.MINIMALIST to MinimalistRenderer,
        ThemeId.TACTICAL_HUD to TacticalHudRenderer,
        ThemeId.TERMINAL to TerminalRenderer,
        ThemeId.PAPER to PaperRenderer,
    )

    fun rendererFor(themeId: ThemeId): ThemeRenderer =
        renderers[themeId] ?: MinimalistRenderer
}
