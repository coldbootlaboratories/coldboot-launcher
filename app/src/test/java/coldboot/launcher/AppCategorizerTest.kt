package coldboot.launcher

import android.content.pm.ApplicationInfo
import coldboot.launcher.data.AppCategorizer
import coldboot.launcher.data.AppClassificationHints
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.AppGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppCategorizerTest {

    private fun app(pkg: String, label: String, hidden: Boolean = false) = AppEntry(
        componentKey = "$pkg/.Main",
        packageName = pkg,
        className = ".Main",
        defaultLabel = label,
        isHidden = hidden,
    )

    @Test
    fun classify_usesAllFourLayersInPriorityOrder() {
        // Layer 1: curated exact package (overrides OS category)
        assertEquals(
            AppGroup.GROUP_1_ID,
            AppCategorizer.classify(
                app("md.obsidian", "Obsidian"),
                AppClassificationHints(osCategory = ApplicationInfo.CATEGORY_GAME),
            ),
        )
        assertEquals(
            AppGroup.GROUP_2_ID,
            AppCategorizer.classify(app("jp.naver.line.android", "LINE")),
        )
        assertEquals(
            AppGroup.GROUP_3_ID,
            AppCategorizer.classify(app("com.spotify.music", "Spotify")),
        )

        // Layer 2: system intent capability
        assertEquals(
            AppGroup.GROUP_2_ID,
            AppCategorizer.classify(
                app("com.custom.dial", "MyApp"),
                AppClassificationHints(intentCapabilityGroup = AppGroup.GROUP_2_ID),
            ),
        )

        // Layer 3: Android native ApplicationInfo.category
        assertEquals(
            AppGroup.GROUP_3_ID,
            AppCategorizer.classify(
                app("com.indie.synth", "SynthBox"),
                AppClassificationHints(osCategory = ApplicationInfo.CATEGORY_AUDIO),
            ),
        )
        assertEquals(
            AppGroup.GROUP_1_ID,
            AppCategorizer.classify(
                app("com.indie.atlas", "Atlas"),
                AppClassificationHints(osCategory = ApplicationInfo.CATEGORY_MAPS),
            ),
        )

        // Layer 4: keyword fallback
        assertEquals(
            AppGroup.GROUP_1_ID,
            AppCategorizer.classify(app("jp.example.memoapp", "Quick Memo")),
        )
        assertEquals(
            AppGroup.GROUP_3_ID,
            AppCategorizer.classify(app("com.example.reader", "Manga Reader")),
        )

        // Unclassifiable stays null
        assertNull(AppCategorizer.classify(app("com.example.mystery", "Zorblax")))
    }

    @Test
    fun autoOrganize_preservesManualEditsUnlessOverwriteRequested() {
        val obsidian = app("md.obsidian", "Obsidian")
        val spotify = app("com.spotify.music", "Spotify")
        val hiddenDiscord = app("com.discord", "Discord", hidden = true)

        // User manually put Obsidian into Media (grp-3)
        val existing = mapOf(obsidian.componentKey to AppGroup.GROUP_3_ID)

        val nonDestructive = AppCategorizer.autoOrganize(
            apps = listOf(obsidian, spotify, hiddenDiscord),
            existingAssignments = existing,
            hintsByPackage = emptyMap(),
            overwriteExisting = false,
        )
        assertEquals(1, nonDestructive.newlyAssignedCount)
        assertEquals(AppGroup.GROUP_3_ID, nonDestructive.updatedAssignments[obsidian.componentKey])
        assertEquals(AppGroup.GROUP_3_ID, nonDestructive.updatedAssignments[spotify.componentKey])
        assertNull(nonDestructive.updatedAssignments[hiddenDiscord.componentKey])

        val fullReset = AppCategorizer.autoOrganize(
            apps = listOf(obsidian, spotify, hiddenDiscord),
            existingAssignments = existing,
            hintsByPackage = emptyMap(),
            overwriteExisting = true,
        )
        assertEquals(2, fullReset.newlyAssignedCount)
        assertEquals(AppGroup.GROUP_1_ID, fullReset.updatedAssignments[obsidian.componentKey])
        assertEquals(AppGroup.GROUP_3_ID, fullReset.updatedAssignments[spotify.componentKey])
    }
}
