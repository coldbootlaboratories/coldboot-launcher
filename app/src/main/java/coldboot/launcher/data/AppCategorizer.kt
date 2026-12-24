package coldboot.launcher.data

import android.content.pm.ApplicationInfo
import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.AppGroup

/**
 * Signals gathered from Android's PackageManager for an installed app.
 * Separated into a pure data class so the classification rules are 100% unit-testable on the JVM.
 */
data class AppClassificationHints(
    val osCategory: Int = ApplicationInfo.CATEGORY_UNDEFINED,
    val intentCapabilityGroup: String? = null,
)

/**
 * Offline, zero-permission 4-layer app categorizer mapping installed apps into Coldboot's
 * 3 core groups: Productivity (grp-1), Comms (grp-2), and Media (grp-3).
 *
 * Priority order:
 * 1. Curated popular package table (exact / prefix match for apps that omit android:appCategory)
 * 2. System Intent capabilities (Dialer, SMS, Calendar, Email, Browser, Camera, Gallery, Music)
 * 3. Android native ApplicationInfo.category (API 26+)
 * 4. Lightweight label/package keyword fallback (catches OEM & regional apps)
 */
object AppCategorizer {

    data class AutoOrganizeResult(
        val updatedAssignments: Map<String, String>,
        val newlyAssignedCount: Int,
        val countsByGroup: Map<String, Int>,
    )

    fun classify(
        app: AppEntry,
        hints: AppClassificationHints = AppClassificationHints(),
    ): String? {
        val pkg = app.packageName.lowercase()

        // Layer 1: Curated package lookup (exact then prefix)
        CURATED_EXACT_PACKAGES[pkg]?.let { return it }
        CURATED_PREFIX_PACKAGES.firstOrNull { (prefix, _) -> pkg.startsWith(prefix) }?.let { return it.second }

        // Layer 2: System intent capabilities
        hints.intentCapabilityGroup?.let { return it }

        // Layer 3: Android native ApplicationInfo.category
        when (hints.osCategory) {
            ApplicationInfo.CATEGORY_PRODUCTIVITY,
            ApplicationInfo.CATEGORY_MAPS,
            ApplicationInfo.CATEGORY_NEWS,
            -> return AppGroup.GROUP_1_ID

            ApplicationInfo.CATEGORY_SOCIAL -> return AppGroup.GROUP_2_ID

            ApplicationInfo.CATEGORY_AUDIO,
            ApplicationInfo.CATEGORY_VIDEO,
            ApplicationInfo.CATEGORY_IMAGE,
            ApplicationInfo.CATEGORY_GAME,
            -> return AppGroup.GROUP_3_ID
        }

        // Layer 4: Keyword fallback on package name and default label
        val haystack = "$pkg ${app.defaultLabel.lowercase()}"
        if (COMMS_KEYWORDS.any { haystack.contains(it) }) return AppGroup.GROUP_2_ID
        if (MEDIA_KEYWORDS.any { haystack.contains(it) }) return AppGroup.GROUP_3_ID
        if (PRODUCTIVITY_KEYWORDS.any { haystack.contains(it) }) return AppGroup.GROUP_1_ID

        return null
    }

    /**
     * Produces updated group assignments. When [overwriteExisting] is false, any app already
     * assigned to a group by the user is preserved untouched.
     */
    fun autoOrganize(
        apps: List<AppEntry>,
        existingAssignments: Map<String, String>,
        hintsByPackage: Map<String, AppClassificationHints>,
        overwriteExisting: Boolean = false,
    ): AutoOrganizeResult {
        val result = if (overwriteExisting) mutableMapOf() else existingAssignments.toMutableMap()
        var newlyAssigned = 0

        for (app in apps) {
            if (app.isHidden) continue
            if (!overwriteExisting && app.componentKey in result) continue

            val hints = hintsByPackage[app.packageName] ?: AppClassificationHints()
            val groupId = classify(app, hints) ?: continue
            result[app.componentKey] = groupId
            newlyAssigned++
        }

        val counts = AppGroup.ORDERED_IDS.associateWith { gid ->
            result.values.count { it == gid }
        }

        return AutoOrganizeResult(
            updatedAssignments = result,
            newlyAssignedCount = newlyAssigned,
            countsByGroup = counts,
        )
    }

    /**
     * Picks up to [limit] everyday apps (Comms, Camera, Browser, Media) to seed the Frequented
     * section during first-run setup when the user hasn't picked any yet.
     */
    fun suggestFrequentedKeys(
        apps: List<AppEntry>,
        limit: Int = 5,
    ): Set<String> {
        val visible = apps.filterNot { it.isHidden }
        val priorityPackages = listOf(
            "com.google.android.apps.messaging",
            "com.samsung.android.messaging",
            "com.whatsapp",
            "com.snapchat.android",
            "com.instagram.android",
            "com.discord",
            "org.thoughtcrime.securesms",
            "com.google.android.youtube",
            "com.spotify.music",
            "com.android.chrome",
            "org.mozilla.firefox",
            "com.google.android.GoogleCamera",
            "com.sec.android.app.camera",
            "com.android.camera2",
            "com.google.android.dialer",
            "com.samsung.android.dialer",
            "com.google.android.gm",
            "com.google.android.calendar",
        )
        val picked = linkedSetOf<String>()
        for (pkg in priorityPackages) {
            if (picked.size >= limit) break
            val match = visible.firstOrNull { it.packageName.equals(pkg, ignoreCase = true) }
            if (match != null) picked += match.componentKey
        }
        if (picked.size < limit) {
            visible.forEach { app ->
                if (picked.size < limit) picked += app.componentKey
            }
        }
        return picked
    }

    private val P = AppGroup.GROUP_1_ID // Productivity
    private val C = AppGroup.GROUP_2_ID // Comms
    private val M = AppGroup.GROUP_3_ID // Media

    private val CURATED_EXACT_PACKAGES: Map<String, String> = mapOf(
        // Productivity, Work, AI, Browsers, Utilities, Finance, Navigation
        "md.obsidian" to P,
        "notion.id" to P,
        "com.todoist" to P,
        "com.ticktick.task" to P,
        "com.trello" to P,
        "com.asana.app" to P,
        "com.evernote" to P,
        "com.google.android.keep" to P,
        "com.google.android.calendar" to P,
        "com.google.android.gm" to P,
        "com.google.android.apps.docs" to P,
        "com.google.android.apps.docs.editors.docs" to P,
        "com.google.android.apps.docs.editors.sheets" to P,
        "com.google.android.apps.docs.editors.slides" to P,
        "com.google.android.apps.tasks" to P,
        "com.google.android.apps.maps" to P,
        "com.google.android.deskclock" to P,
        "com.google.android.calculator" to P,
        "com.google.android.apps.nbu.files" to P,
        "com.google.android.apps.authenticator2" to P,
        "com.google.android.apps.translate" to P,
        "com.google.android.apps.bard" to P,
        "com.android.chrome" to P,
        "org.mozilla.firefox" to P,
        "com.brave.browser" to P,
        "com.duckduckgo.mobile.android" to P,
        "com.opera.browser" to P,
        "com.vivaldi.browser" to P,
        "com.microsoft.emmx" to P,
        "com.microsoft.office.outlook" to P,
        "com.microsoft.office.onenote" to P,
        "com.microsoft.office.officehubrow" to P,
        "com.microsoft.todos" to P,
        "com.microsoft.skydrive" to P,
        "ch.protonmail.android" to P,
        "me.proton.android.calendar" to P,
        "me.proton.android.drive" to P,
        "com.x8bit.bitwarden" to P,
        "com.onepassword.android" to P,
        "com.agilebits.onepassword" to P,
        "com.authy.authy" to P,
        "com.openai.chatgpt" to P,
        "com.anthropic.claude" to P,
        "ai.perplexity.app.android" to P,
        "com.github.android" to P,
        "com.termux" to P,
        "com.dropbox.android" to P,
        "com.adobe.reader" to P,
        "com.waze" to P,
        "com.ubercab" to P,
        "me.lyft.android" to P,
        "com.paypal.android.p2pmobile" to P,
        "com.venmo" to P,
        "com.squareup.cash" to P,
        "com.chase.sig.android" to P,
        "com.wf.wellsfargomobile" to P,
        "com.infonow.bofa" to P,
        "com.coinbase.android" to P,
        "com.robinhood.android" to P,
        "jp.co.yahoo.android.apps.transit" to P,
        "com.navitime.local.navitime" to P,
        "jp.ne.paypay.android.app" to P,
        "com.duolingo" to P,
        "com.ichi2.anki" to P,

        // Comms & Social
        "com.google.android.dialer" to C,
        "com.google.android.apps.messaging" to C,
        "com.google.android.contacts" to C,
        "com.google.android.apps.tachyon" to C,
        "com.google.android.apps.dynamite" to C,
        "com.samsung.android.dialer" to C,
        "com.samsung.android.messaging" to C,
        "com.samsung.android.app.contacts" to C,
        "com.whatsapp" to C,
        "com.whatsapp.w4b" to C,
        "org.thoughtcrime.securesms" to C,
        "org.telegram.messenger" to C,
        "org.telegram.messenger.web" to C,
        "com.discord" to C,
        "com.Slack" to C,
        "com.slack" to C,
        "com.microsoft.teams" to C,
        "us.zoom.videomeetings" to C,
        "jp.naver.line.android" to C,
        "com.kakao.talk" to C,
        "com.tencent.mm" to C,
        "com.facebook.orca" to C,
        "com.facebook.katana" to C,
        "com.instagram.android" to C,
        "com.instagram.barcelona" to C,
        "com.snapchat.android" to C,
        "com.twitter.android" to C,
        "xyz.blueskyweb.app" to C,
        "com.reddit.frontpage" to C,
        "com.linkedin.android" to C,
        "org.joinmastodon.android" to C,
        "com.viber.voip" to C,
        "com.skype.raider" to C,
        "com.beeper.android" to C,

        // Media, Streaming, Camera, Gallery, Reading, Gaming
        "com.spotify.music" to M,
        "com.google.android.youtube" to M,
        "com.google.android.apps.youtube.music" to M,
        "com.google.android.apps.photos" to M,
        "com.google.android.GoogleCamera" to M,
        "com.google.android.googlecamera" to M,
        "com.google.android.videos" to M,
        "com.google.android.apps.books" to M,
        "com.google.android.apps.podcasts" to M,
        "com.sec.android.gallery3d" to M,
        "com.sec.android.app.camera" to M,
        "com.android.camera2" to M,
        "com.android.gallery3d" to M,
        "com.netflix.mediaclient" to M,
        "com.disney.disneyplus" to M,
        "com.amazon.avod.thirdpartyclient" to M,
        "com.hulu.plus" to M,
        "com.wbd.stream" to M,
        "tv.twitch.android.app" to M,
        "com.zhiliaoapp.musically" to M,
        "com.ss.android.ugc.trill" to M,
        "com.soundcloud.android" to M,
        "com.apple.android.music" to M,
        "com.aspiro.tidal" to M,
        "au.com.shiftyjelly.pocketcasts" to M,
        "com.audible.application" to M,
        "com.amazon.kindle" to M,
        "org.videolan.vlc" to M,
        "com.plexapp.android" to M,
        "com.crunchyroll.crunchyroid" to M,
        "com.pinterest" to M,
        "com.valvesoftware.android.steam.community" to M,
        "com.playstation.remoteplay" to M,
        "com.microsoft.xboxone.smartglass" to M,
        "com.nintendo.znca" to M,
        "eu.kanade.tachiyomi" to M,
        "app.mihon" to M,
        "jp.co.nicovideo.nicobox" to M,
        "tv.abema" to M,
    )

    private val CURATED_PREFIX_PACKAGES: List<Pair<String, String>> = listOf(
        "com.samsung.android.calendar" to P,
        "com.samsung.android.app.notes" to P,
        "com.samsung.android.app.clockpackage" to P,
        "com.samsung.android.email" to P,
        "com.samsung.android.sbrowser" to P,
        "com.sec.android.app.sbrowser" to P,
        "com.sec.android.app.popupcalculator" to P,
        "com.sec.android.app.myfiles" to P,
        "com.oneplus.deskclock" to P,
        "com.oneplus.note" to P,
        "com.oneplus.camera" to M,
        "com.oneplus.gallery" to M,
        "com.miui.notes" to P,
        "com.miui.calculator" to P,
        "com.miui.gallery" to M,
        "com.android.camera" to M,
        "org.mozilla." to P,
        "com.microsoft.office." to P,
    )

    private val COMMS_KEYWORDS = listOf(
        "dialer", "phone", "messaging", "messages", "sms", "mms", "contacts",
        "chat", "messenger", "talk", "social", "voip", "meet", "signal", "telegram",
    )

    private val MEDIA_KEYWORDS = listOf(
        "camera", "gallery", "photos", "music", "audio", "podcast", "radio",
        "video", "player", "cinema", "stream", "manga", "comic", "ebook",
        "reader", "kindle", "tuner", "recorder", "game", "arcade",
    )

    private val PRODUCTIVITY_KEYWORDS = listOf(
        "calendar", "notes", "note", "memo", "task", "todo", "mail", "email",
        "browser", "calc", "calculator", "clock", "alarm", "timer", "files",
        "drive", "docs", "sheet", "office", "pdf", "scan", "bank", "wallet",
        "finance", "pay", "transit", "maps", "weather", "translate", "dict",
        "password", "vault", "auth", "vpn", "terminal", "code", "git",
    )
}
