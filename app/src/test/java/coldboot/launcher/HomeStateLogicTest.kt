package coldboot.launcher

import coldboot.launcher.data.LauncherPreferencesStore
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.AppGroup
import coldboot.launcher.model.FontStyleId
import coldboot.launcher.model.HomeStateBuilder
import coldboot.launcher.model.ListAlignment
import coldboot.launcher.model.PaletteId
import coldboot.launcher.model.TextScaleOption
import coldboot.launcher.model.ThemeId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HomeStateLogicTest {

    private val sampleApps = listOf(
        AppEntry(
            componentKey = "com.example.cal/.Main",
            packageName = "com.example.cal",
            className = ".Main",
            defaultLabel = "Calendar",
            groupId = AppGroup.GROUP_1_ID,
            isPinned = true,
        ),
        AppEntry(
            componentKey = "com.example.notes/.Main",
            packageName = "com.example.notes",
            className = ".Main",
            defaultLabel = "Obsidian",
            customLabel = "Vault",
            groupId = AppGroup.GROUP_1_ID,
        ),
        AppEntry(
            componentKey = "com.example.social/.Main",
            packageName = "com.example.social",
            className = ".Main",
            defaultLabel = "Instagram",
            groupId = AppGroup.GROUP_2_ID,
            isHidden = true,
            isMindful = true,
        ),
        AppEntry(
            componentKey = "com.example.msg/.Main",
            packageName = "com.example.msg",
            className = ".Main",
            defaultLabel = "Messages",
            groupId = AppGroup.GROUP_2_ID,
        ),
    )

    @Test
    fun buildGroups_excludesHiddenApps_andAppliesCustomNames() {
        val groups = HomeStateBuilder.buildGroups(
            allApps = sampleApps,
            groupNames = mapOf(AppGroup.GROUP_1_ID to "Focus"),
        )

        assertEquals(3, groups.size)
        assertEquals("Focus", groups[0].name)
        assertEquals(listOf("Calendar", "Vault"), groups[0].apps.map { it.displayLabel })
        assertEquals("Comms", groups[1].name)
        assertEquals(listOf("Messages"), groups[1].apps.map { it.displayLabel })
        assertEquals("Media", groups[2].name)
        assertEquals(emptyList<AppEntry>(), groups[2].apps)
    }

    @Test
    fun filterDrawerApps_matchesCustomAndDefaultLabels_andSortsAlphabetically() {
        val allVisible = HomeStateBuilder.filterDrawerApps(sampleApps, "")
        assertEquals(listOf("Calendar", "Messages", "Vault"), allVisible.map { it.displayLabel })

        val byDefault = HomeStateBuilder.filterDrawerApps(sampleApps, "obsid")
        assertEquals(listOf("Vault"), byDefault.map { it.displayLabel })

        val byCustom = HomeStateBuilder.filterDrawerApps(sampleApps, "vault")
        assertEquals(listOf("Vault"), byCustom.map { it.displayLabel })

        val hiddenQuery = HomeStateBuilder.filterDrawerApps(sampleApps, "insta")
        assertEquals(emptyList<AppEntry>(), hiddenQuery)
    }

    @Test
    fun resolveAutoLaunchTarget_requiresEnabledAndAtLeastTwoCharsAndSingleMatch() {
        val singleMatch = HomeStateBuilder.filterDrawerApps(sampleApps, "va")
        assertEquals(
            "Vault",
            HomeStateBuilder.resolveAutoLaunchTarget(singleMatch, "va", autoLaunchEnabled = true)?.displayLabel,
        )
        assertNull(HomeStateBuilder.resolveAutoLaunchTarget(singleMatch, "v", autoLaunchEnabled = true))
        assertNull(HomeStateBuilder.resolveAutoLaunchTarget(singleMatch, "va", autoLaunchEnabled = false))

        val multiMatch = HomeStateBuilder.filterDrawerApps(sampleApps, "a")
        assertNull(HomeStateBuilder.resolveAutoLaunchTarget(multiMatch, "aa", autoLaunchEnabled = true))
    }

    @Test
    fun preferencesStore_mapEncodingRoundTrips() {
        val original = mapOf(
            "com.a/.Main" to "Work Mail",
            "com.b/.Main" to "Notes = 1",
        )
        val decoded = LauncherPreferencesStore.decodeMap(LauncherPreferencesStore.encodeMap(original))
        assertEquals(original, decoded)
    }

    @Test
    fun enumLookups_resolveAllValuesAndFallbackSafely() {
        assertEquals(ThemeId.TACTICAL_HUD, ThemeId.fromKey("tactical-hud"))
        assertEquals(ThemeId.TERMINAL, ThemeId.fromKey("terminal"))
        assertEquals(ThemeId.MINIMALIST, ThemeId.fromKey("unknown"))

        assertEquals(PaletteId.PHOSPHOR, PaletteId.fromKey("phosphor"))
        assertEquals(PaletteId.AMBER_CYAN, PaletteId.fromKey(null))

        assertEquals(FontStyleId.MONO, FontStyleId.fromKey("mono"))
        assertEquals(FontStyleId.SANS, FontStyleId.fromKey("bad"))

        assertEquals(ListAlignment.CENTER, ListAlignment.fromKey("center"))
        assertEquals(ListAlignment.START, ListAlignment.fromKey(null))

        assertEquals(TextScaleOption.LARGE, TextScaleOption.fromKey("large"))
        assertEquals(TextScaleOption.NORMAL, TextScaleOption.fromKey("bad"))
    }
}
