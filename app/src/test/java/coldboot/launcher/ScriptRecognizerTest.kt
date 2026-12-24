package coldboot.launcher

import coldboot.launcher.data.HiraganaCatalog
import coldboot.launcher.data.LauncherBackupCodec
import coldboot.launcher.data.PersistedLauncherPrefs
import coldboot.launcher.data.ScriptRecognizer
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.KanaMasteryLevel
import coldboot.launcher.model.ScriptPadConfig
import coldboot.launcher.model.StrokeGrade
import coldboot.launcher.model.StrokePoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScriptRecognizerTest {

    @Test
    fun catalog_containsAll46UniqueGojuonHiraganaWithMnemonicsAndVocab() {
        assertEquals(46, HiraganaCatalog.all.size)
        assertEquals(46, HiraganaCatalog.all.map { it.char }.toSet().size)
        assertEquals(10, HiraganaCatalog.gojuonRows.size)
        assertEquals(46, HiraganaCatalog.gojuonRows.flatMap { it.second }.filterNotNull().size)

        HiraganaCatalog.all.forEach { glyph ->
            assertTrue("Missing romaji for ${glyph.char}", glyph.romaji.isNotBlank())
            assertTrue("Missing mnemonic for ${glyph.char}", glyph.mnemonic.isNotBlank())
            assertTrue("Missing exampleWord for ${glyph.char}", glyph.exampleWord.isNotBlank())
            assertTrue("No strokes for ${glyph.char}", glyph.strokes.isNotEmpty())
            glyph.strokes.forEach { stroke ->
                assertTrue("Stroke too short for ${glyph.char}", stroke.size >= 2)
            }
        }
    }

    @Test
    fun masteryLevelsAndStrokeGrades_mapCleanly() {
        assertEquals(KanaMasteryLevel.NEW, KanaMasteryLevel.fromCount(0))
        assertEquals(KanaMasteryLevel.NOVICE, KanaMasteryLevel.fromCount(2))
        assertEquals(KanaMasteryLevel.FAMILIAR, KanaMasteryLevel.fromCount(5))
        assertEquals(KanaMasteryLevel.PROFICIENT, KanaMasteryLevel.fromCount(10))
        assertEquals(KanaMasteryLevel.MASTERED, KanaMasteryLevel.fromCount(15))

        assertEquals("S", StrokeGrade.fromScore(0.90f).letter)
        assertEquals("A+", StrokeGrade.fromScore(0.75f).letter)
        assertEquals("A", StrokeGrade.fromScore(0.62f).letter)
        assertEquals("B", StrokeGrade.fromScore(0.50f).letter)
        assertEquals("C", StrokeGrade.fromScore(0.30f).letter)
    }

    @Test
    fun recognizer_identifiesScaledAndNoisyDrawingsAccurately() {
        val testChars = listOf("あ", "い", "う", "か", "く", "し", "つ", "の", "へ", "め", "ゆ", "ん")
        for (ch in testChars) {
            val glyph = HiraganaCatalog.findByChar(ch)!!
            val drawn = glyph.strokes.mapIndexed { sIdx, stroke ->
                stroke.mapIndexed { pIdx, pt ->
                    val jitterX = if ((sIdx + pIdx) % 2 == 0) 6f else -5f
                    val jitterY = if ((sIdx + pIdx) % 3 == 0) 5f else -4f
                    StrokePoint(
                        x = 120f + pt.x * 380f + jitterX,
                        y = 240f + pt.y * 380f + jitterY,
                    )
                }
            }

            val top = ScriptRecognizer.recognize(drawn, HiraganaCatalog.all, maxResults = 3).firstOrNull()
            assertEquals("Expected $ch to be top match", ch, top?.glyph?.char)
            assertTrue("Expected high confidence for $ch, got ${top?.score}", (top?.score ?: 0f) > 0.6f)
        }
    }

    @Test
    fun mnemonicAutoBinder_pairsMatchingSyllablesAndPreservesExisting() {
        val apps = listOf(
            AppEntry("c/.Cam", "c", ".Cam", "Camera", isPinned = true),
            AppEntry("m/.Msg", "m", ".Msg", "Messages", isPinned = true),
            AppEntry("o/.Obs", "o", ".Obs", "Obsidian"),
            AppEntry("s/.Snap", "s", ".Snap", "Snapchat"),
            AppEntry("y/.Yt", "y", ".Yt", "YouTube"),
        )

        val existing = mapOf("あ" to "s/.Snap")
        val updated = HiraganaCatalog.suggestMnemonicBindings(apps, existing)

        assertEquals("s/.Snap", updated["あ"])
        assertEquals("c/.Cam", updated["か"])
        assertEquals("m/.Msg", updated["め"])
        assertEquals("o/.Obs", updated["お"])
        assertEquals("y/.Yt", updated["よ"] ?: updated["ゆ"])
    }

    @Test
    fun backupCodec_roundTripsScriptPadConfigAndKanaBindings() {
        val original = PersistedLauncherPrefs(
            scriptPad = ScriptPadConfig(
                enabled = true,
                drawOnHome = true,
                showHints = false,
                audioEnabled = false,
                quizMode = true,
            ),
            kanaBindings = mapOf("あ" to "com.snapchat.android/.Main", "か" to "com.android.camera2/.Main"),
        )
        val json = LauncherBackupCodec.encode(original)
        val restored = LauncherBackupCodec.decode(json).getOrThrow()

        assertEquals(original.scriptPad, restored.scriptPad)
        assertEquals(original.kanaBindings, restored.kanaBindings)
    }

    @Test
    fun resolveGlyphForApp_usesExplicitOrPhoneticDefault() {
        val snap = AppEntry("com.snapchat.android/.Main", "com.snapchat.android", ".Main", "Snapchat")
        val cam = AppEntry("com.android.camera2/.Main", "com.android.camera2", ".Main", "Camera")

        val explicit = mapOf(snap.componentKey to "あ")
        assertEquals("あ", HiraganaCatalog.resolveGlyphForApp(snap, explicit).char)
        assertEquals("か", HiraganaCatalog.resolveGlyphForApp(cam, explicit).char)
    }

    @Test
    fun suggestFrequentedKeys_picksEverydayAppsUpToLimit() {
        val apps = listOf(
            AppEntry("com.whatsapp/.Main", "com.whatsapp", ".Main", "WhatsApp"),
            AppEntry("com.snapchat.android/.Main", "com.snapchat.android", ".Main", "Snapchat"),
            AppEntry("com.spotify.music/.Main", "com.spotify.music", ".Main", "Spotify"),
            AppEntry("com.example.hidden/.Main", "com.example.hidden", ".Main", "Hidden", isHidden = true),
        )
        val picked = coldboot.launcher.data.AppCategorizer.suggestFrequentedKeys(apps, limit = 2)
        assertEquals(2, picked.size)
        assertTrue(picked.contains("com.whatsapp/.Main"))
        assertTrue(picked.contains("com.snapchat.android/.Main"))
    }
}
