package coldboot.launcher.model

/**
 * A logical app group rendered as a collapsible folder in Minimalist
 * and as one of the three polygonal cores in Tactical HUD.
 */
data class AppGroup(
    val id: String,
    val name: String,
    val code: String,
    val apps: List<AppEntry> = emptyList(),
) {
    companion object {
        const val GROUP_1_ID = "grp-1"
        const val GROUP_2_ID = "grp-2"
        const val GROUP_3_ID = "grp-3"

        val DEFAULT_NAMES: Map<String, String> = mapOf(
            GROUP_1_ID to "Productivity",
            GROUP_2_ID to "Comms",
            GROUP_3_ID to "Media",
        )

        val ORDERED_IDS: List<String> = listOf(GROUP_1_ID, GROUP_2_ID, GROUP_3_ID)
    }
}
