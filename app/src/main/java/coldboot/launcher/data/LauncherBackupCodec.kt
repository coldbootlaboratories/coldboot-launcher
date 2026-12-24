package coldboot.launcher.data

import coldboot.launcher.model.AppGroup
import coldboot.launcher.model.FontStyleId
import coldboot.launcher.model.LauncherBehavior
import coldboot.launcher.model.ListAlignment
import coldboot.launcher.model.PaletteId
import coldboot.launcher.model.ScriptPadConfig
import coldboot.launcher.model.TextScaleOption
import coldboot.launcher.model.ThemeId
import coldboot.launcher.model.ThemeTokens

/**
 * Dependency-free JSON backup/restore codec for Coldboot Launcher preferences.
 * Produces human-readable JSON for export via Storage Access Framework and safely
 * ignores unknown fields for forward/backward compatibility across app updates.
 */
object LauncherBackupCodec {
    private const val CURRENT_SCHEMA_VERSION = 2

    fun encode(prefs: PersistedLauncherPrefs): String {
        val sb = StringBuilder()
        sb.appendLine("{")
        sb.appendLine("  \"schemaVersion\": $CURRENT_SCHEMA_VERSION,")
        sb.appendLine("  \"themeId\": ${quote(prefs.themeId.storageKey)},")
        sb.appendLine("  \"paletteId\": ${quote(prefs.tokens.paletteId.storageKey)},")
        sb.appendLine("  \"scanlineOpacity\": ${prefs.tokens.scanlineOpacity},")
        sb.appendLine("  \"use24hClock\": ${prefs.tokens.use24hClock},")
        sb.appendLine("  \"jpHeaders\": ${prefs.tokens.jpHeaders},")
        sb.appendLine("  \"fontStyle\": ${quote(prefs.tokens.fontStyle.storageKey)},")
        sb.appendLine("  \"listAlignment\": ${quote(prefs.tokens.listAlignment.storageKey)},")
        sb.appendLine("  \"textScale\": ${quote(prefs.tokens.textScale.storageKey)},")
        sb.appendLine("  \"mindfulDelaySeconds\": ${prefs.behavior.mindfulDelaySeconds},")
        sb.appendLine("  \"autoLaunchSingleMatch\": ${prefs.behavior.autoLaunchSingleMatch},")
        sb.appendLine("  \"swipeLeftAppKey\": ${quoteNullable(prefs.behavior.swipeLeftAppKey)},")
        sb.appendLine("  \"swipeRightAppKey\": ${quoteNullable(prefs.behavior.swipeRightAppKey)},")
        sb.appendLine("  \"dailyIntention\": ${quote(prefs.behavior.dailyIntention)},")
        sb.appendLine("  \"scriptPadEnabled\": ${prefs.scriptPad.enabled},")
        sb.appendLine("  \"scriptPadDrawOnHome\": ${prefs.scriptPad.drawOnHome},")
        sb.appendLine("  \"scriptPadShowHints\": ${prefs.scriptPad.showHints},")
        sb.appendLine("  \"scriptPadAudioEnabled\": ${prefs.scriptPad.audioEnabled},")
        sb.appendLine("  \"scriptPadQuizMode\": ${prefs.scriptPad.quizMode},")
        sb.appendLine("  \"pinnedKeys\": ${encodeStringList(prefs.pinnedKeys.sorted())},")
        sb.appendLine("  \"hiddenKeys\": ${encodeStringList(prefs.hiddenKeys.sorted())},")
        sb.appendLine("  \"mindfulKeys\": ${encodeStringList(prefs.mindfulKeys.sorted())},")
        sb.appendLine("  \"customLabels\": ${encodeStringMap(prefs.customLabels)},")
        sb.appendLine("  \"groupAssignments\": ${encodeStringMap(prefs.groupAssignments)},")
        sb.appendLine("  \"groupNames\": ${encodeStringMap(prefs.groupNames)},")
        sb.appendLine("  \"kanaBindings\": ${encodeStringMap(prefs.kanaBindings)}")
        sb.append("}")
        return sb.toString()
    }

    fun decode(json: String): Result<PersistedLauncherPrefs> = runCatching {
        val parser = MiniJsonParser(json)
        val root = parser.parseObject()

        val themeId = ThemeId.fromKey(root["themeId"] as? String)
        val tokens = ThemeTokens(
            paletteId = PaletteId.fromKey(root["paletteId"] as? String),
            scanlineOpacity = ((root["scanlineOpacity"] as? Number)?.toFloat() ?: 0.35f).coerceIn(0f, 0.7f),
            use24hClock = (root["use24hClock"] as? Boolean) ?: true,
            jpHeaders = (root["jpHeaders"] as? Boolean) ?: true,
            fontStyle = FontStyleId.fromKey(root["fontStyle"] as? String),
            listAlignment = ListAlignment.fromKey(root["listAlignment"] as? String),
            textScale = TextScaleOption.fromKey(root["textScale"] as? String),
        )
        val behavior = LauncherBehavior(
            mindfulDelaySeconds = ((root["mindfulDelaySeconds"] as? Number)?.toInt() ?: 5).coerceIn(3, 15),
            autoLaunchSingleMatch = (root["autoLaunchSingleMatch"] as? Boolean) ?: true,
            swipeLeftAppKey = (root["swipeLeftAppKey"] as? String)?.takeIf { it.isNotBlank() },
            swipeRightAppKey = (root["swipeRightAppKey"] as? String)?.takeIf { it.isNotBlank() },
            dailyIntention = (root["dailyIntention"] as? String).orEmpty().trim(),
        )
        val scriptPad = ScriptPadConfig(
            enabled = (root["scriptPadEnabled"] as? Boolean) ?: true,
            drawOnHome = (root["scriptPadDrawOnHome"] as? Boolean) ?: false,
            showHints = (root["scriptPadShowHints"] as? Boolean) ?: true,
            audioEnabled = (root["scriptPadAudioEnabled"] as? Boolean) ?: true,
            quizMode = (root["scriptPadQuizMode"] as? Boolean) ?: false,
        )

        val storedGroupNames = asStringMap(root["groupNames"])

        PersistedLauncherPrefs(
            themeId = themeId,
            tokens = tokens,
            behavior = behavior,
            scriptPad = scriptPad,
            pinnedKeys = asStringSet(root["pinnedKeys"]),
            hiddenKeys = asStringSet(root["hiddenKeys"]),
            mindfulKeys = asStringSet(root["mindfulKeys"]),
            customLabels = asStringMap(root["customLabels"]),
            groupAssignments = asStringMap(root["groupAssignments"]),
            groupNames = AppGroup.DEFAULT_NAMES + storedGroupNames,
            kanaBindings = asStringMap(root["kanaBindings"]),
        )
    }

    private fun asStringSet(value: Any?): Set<String> =
        (value as? List<*>)?.mapNotNull { it as? String }?.toSet().orEmpty()

    private fun asStringMap(value: Any?): Map<String, String> =
        (value as? Map<*, *>)?.entries
            ?.mapNotNull { (k, v) -> if (k is String && v is String) k to v else null }
            ?.toMap()
            .orEmpty()

    private fun encodeStringList(items: List<String>): String =
        items.joinToString(prefix = "[", postfix = "]") { quote(it) }

    private fun encodeStringMap(map: Map<String, String>): String =
        map.entries.sortedBy { it.key }
            .joinToString(prefix = "{", postfix = "}") { (k, v) -> "${quote(k)}: ${quote(v)}" }

    private fun quoteNullable(value: String?): String = if (value == null) "null" else quote(value)

    private fun quote(value: String): String {
        val sb = StringBuilder(value.length + 2)
        sb.append('"')
        for (ch in value) {
            when (ch) {
                '\\' -> sb.append("\\\\")
                '"' -> sb.append("\\\"")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (ch.code < 0x20) {
                    sb.append("\\u%04x".format(ch.code))
                } else {
                    sb.append(ch)
                }
            }
        }
        sb.append('"')
        return sb.toString()
    }

    private class MiniJsonParser(private val src: String) {
        private var pos = 0

        fun parseObject(): Map<String, Any?> {
            skipWs()
            expect('{')
            val map = linkedMapOf<String, Any?>()
            skipWs()
            if (peek() == '}') {
                pos++
                return map
            }
            while (true) {
                skipWs()
                val key = parseString()
                skipWs()
                expect(':')
                val value = parseValue()
                map[key] = value
                skipWs()
                when (peek()) {
                    ',' -> pos++
                    '}' -> {
                        pos++
                        return map
                    }
                    else -> error("Expected ',' or '}' at position $pos")
                }
            }
        }

        private fun parseArray(): List<Any?> {
            expect('[')
            val list = mutableListOf<Any?>()
            skipWs()
            if (peek() == ']') {
                pos++
                return list
            }
            while (true) {
                list += parseValue()
                skipWs()
                when (peek()) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return list
                    }
                    else -> error("Expected ',' or ']' at position $pos")
                }
            }
        }

        private fun parseValue(): Any? {
            skipWs()
            return when (val ch = peek()) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't' -> {
                    expectLiteral("true")
                    true
                }
                'f' -> {
                    expectLiteral("false")
                    false
                }
                'n' -> {
                    expectLiteral("null")
                    null
                }
                '-', in '0'..'9' -> parseNumber()
                else -> error("Unexpected token '$ch' at position $pos")
            }
        }

        private fun parseString(): String {
            expect('"')
            val sb = StringBuilder()
            while (pos < src.length) {
                val ch = src[pos++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (pos >= src.length) error("Unterminated escape")
                        when (val esc = src[pos++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                val hex = src.substring(pos, pos + 4)
                                sb.append(hex.toInt(16).toChar())
                                pos += 4
                            }
                            else -> error("Unknown escape \\$esc")
                        }
                    }
                    else -> sb.append(ch)
                }
            }
            error("Unterminated string")
        }

        private fun parseNumber(): Number {
            val start = pos
            if (peek() == '-') pos++
            while (pos < src.length && src[pos] in '0'..'9') pos++
            var isFloat = false
            if (pos < src.length && src[pos] == '.') {
                isFloat = true
                pos++
                while (pos < src.length && src[pos] in '0'..'9') pos++
            }
            if (pos < src.length && (src[pos] == 'e' || src[pos] == 'E')) {
                isFloat = true
                pos++
                if (pos < src.length && (src[pos] == '+' || src[pos] == '-')) pos++
                while (pos < src.length && src[pos] in '0'..'9') pos++
            }
            val token = src.substring(start, pos)
            return if (isFloat) token.toDouble() else token.toLong()
        }

        private fun expectLiteral(lit: String) {
            if (!src.startsWith(lit, pos)) error("Expected '$lit' at position $pos")
            pos += lit.length
        }

        private fun expect(expected: Char) {
            if (pos >= src.length || src[pos] != expected) {
                error("Expected '$expected' at position $pos")
            }
            pos++
        }

        private fun peek(): Char = if (pos < src.length) src[pos] else '\u0000'

        private fun skipWs() {
            while (pos < src.length && src[pos] in " \t\r\n") pos++
        }
    }
}
