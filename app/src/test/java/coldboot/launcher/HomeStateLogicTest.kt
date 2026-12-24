package coldboot.launcher

import coldboot.launcher.data.LauncherBackupCodec
import coldboot.launcher.data.LauncherPreferencesStore
import coldboot.launcher.data.PersistedLauncherPrefs
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.AppGroup
import coldboot.launcher.model.FontStyleId
import coldboot.launcher.model.HomeStateBuilder
import coldboot.launcher.model.LauncherBehavior
import coldboot.launcher.model.ListAlignment
import coldboot.launcher.model.PaletteId
import coldboot.launcher.model.TextScaleOption
import coldboot.launcher.model.ThemeId
import coldboot.launcher.model.ThemeTokens
import coldboot.launcher.ui.theme.ThemeRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
        AppEntry(
            componentKey = "com.example.num/.Main",
            packageName = "com.example.num",
            className = ".Main",
            defaultLabel = "1Password",
            groupId = null,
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
        assertEquals(listOf("1Password", "Calendar", "Messages", "Vault"), allVisible.map { it.displayLabel })

        val byDefault = HomeStateBuilder.filterDrawerApps(sampleApps, "obsid")
        assertEquals(listOf("Vault"), byDefault.map { it.displayLabel })

        val byCustom = HomeStateBuilder.filterDrawerApps(sampleApps, "vault")
        assertEquals(listOf("Vault"), byCustom.map { it.displayLabel })

        val hiddenQuery = HomeStateBuilder.filterDrawerApps(sampleApps, "insta")
        assertEquals(emptyList<AppEntry>(), hiddenQuery)
    }

    @Test
    fun buildAlphabetIndex_mapsFirstIndexPerBucket() {
        val sorted = HomeStateBuilder.filterDrawerApps(sampleApps, "")
        val index = HomeStateBuilder.buildAlphabetIndex(sorted)
        assertEquals(mapOf('#' to 0, 'C' to 1, 'M' to 2, 'V' to 3), index)
    }

    @Test
    fun recordRecentKey_deduplicatesAndCapsSize() {
        var recents = emptyList<String>()
        recents = HomeStateBuilder.recordRecentKey(recents, "a")
        recents = HomeStateBuilder.recordRecentKey(recents, "b")
        recents = HomeStateBuilder.recordRecentKey(recents, "c")
        recents = HomeStateBuilder.recordRecentKey(recents, "d")
        recents = HomeStateBuilder.recordRecentKey(recents, "b")
        recents = HomeStateBuilder.recordRecentKey(recents, "e")

        assertEquals(listOf("e", "b", "d", "c"), recents)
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
    fun backupCodec_roundTripsFullConfigurationWithEscapes() {
        val original = PersistedLauncherPrefs(
            themeId = ThemeId.PAPER,
            tokens = ThemeTokens(
                paletteId = PaletteId.CRIMSON,
                scanlineOpacity = 0.5f,
                use24hClock = false,
                jpHeaders = false,
                fontStyle = FontStyleId.SERIF,
                listAlignment = ListAlignment.CENTER,
                textScale = TextScaleOption.LARGE,
            ),
            behavior = LauncherBehavior(
                mindfulDelaySeconds = 10,
                autoLaunchSingleMatch = false,
                swipeLeftAppKey = "com.cam/.Main",
                swipeRightAppKey = null,
                dailyIntention = "Ship \"Coldboot\" v0.2 — stay calm",
            ),
            pinnedKeys = setOf("com.a/.Main", "com.b/.Main"),
            hiddenKeys = setOf("com.social/.Main"),
            mindfulKeys = setOf("com.video/.Main"),
            customLabels = mapOf("com.a/.Main" to "Inbox\tZero"),
            groupAssignments = mapOf("com.a/.Main" to AppGroup.GROUP_1_ID),
            groupNames = mapOf(
                AppGroup.GROUP_1_ID to "Deep Work",
                AppGroup.GROUP_2_ID to "Comms",
                AppGroup.GROUP_3_ID to "Play",
            ),
        )

        val json = LauncherBackupCodec.encode(original)
        val decoded = LauncherBackupCodec.decode(json).getOrThrow()

        assertEquals(original.themeId, decoded.themeId)
        assertEquals(original.tokens, decoded.tokens)
        assertEquals(original.behavior, decoded.behavior)
        assertEquals(original.pinnedKeys, decoded.pinnedKeys)
        assertEquals(original.hiddenKeys, decoded.hiddenKeys)
        assertEquals(original.mindfulKeys, decoded.mindfulKeys)
        assertEquals(original.customLabels, decoded.customLabels)
        assertEquals(original.groupAssignments, decoded.groupAssignments)
        assertEquals(original.groupNames, decoded.groupNames)
    }

    @Test
    fun backupCodec_rejectsMalformedJson() {
        assertTrue(LauncherBackupCodec.decode("not valid json").isFailure)
        assertTrue(LauncherBackupCodec.decode("{ \"themeId\": ").isFailure)
    }

    @Test
    fun enumLookupsAndRegistry_coverAllThemes() {
        assertEquals(ThemeId.TACTICAL_HUD, ThemeId.fromKey("tactical-hud"))
        assertEquals(ThemeId.TERMINAL, ThemeId.fromKey("terminal"))
        assertEquals(ThemeId.PAPER, ThemeId.fromKey("paper"))
        assertEquals(ThemeId.MINIMALIST, ThemeId.fromKey("unknown"))

        assertTrue(ThemeId.PAPER.isLightSurface)
        assertFalse(ThemeId.MINIMALIST.isLightSurface)

        ThemeId.entries.forEach { themeId ->
            assertEquals(themeId, ThemeRegistry.rendererFor(themeId).id)
        }

        assertEquals(PaletteId.PHOSPHOR, PaletteId.fromKey("phosphor"))
        assertEquals(PaletteId.AMBER_CYAN, PaletteId.fromKey(null))
        assertEquals(FontStyleId.MONO, FontStyleId.fromKey("mono"))
        assertEquals(ListAlignment.CENTER, ListAlignment.fromKey("center"))
        assertEquals(TextScaleOption.LARGE, TextScaleOption.fromKey("large"))
    }
}
