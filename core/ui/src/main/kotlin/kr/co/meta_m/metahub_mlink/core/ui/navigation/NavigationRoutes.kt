package kr.co.meta_m.metahub_mlink.core.ui.navigation

enum class NavigationRoutes(
    val route: String
) {
    SPLASH("MO100000S"),
    PERMISSIONS("MO100001S"),

    LOGIN("MO100010S"),

    MAIN("MO100020S"),

    HOME("MO101000T"),

    CUSTOMERS("MO102000T"),
    CUSTOMER_MANAGEMENT("MO102010S"),
    CUSTOMER_MANAGEMENT_INFO("MO102011S"),
    CUSTOMER_MANAGEMENT_CONSULTATION_HISTORY("MO102012S"),
    CUSTOMER_MANAGEMENT_CALL_HISTORY("MO102013S"),

    CALL_HISTORY("MO103000T"),

    RECORDINGS("MO104000T"),
    RECORDINGS_ALL("MO104010T"),
    RECORDINGS_CALLS("MO104020T"),
    RECORDINGS_FACE_TO_FACE("MO104030T"),

    RECORDER("MO105000T"),

    MENUS("MO100030S"),
    RESEND_FILES("MO106000S"),
    MESSAGES("MO107000S"),
    MESSAGES_SMS("MO107010S"),
    MESSAGES_MMS("MO107020S"),
    CONSULTATIONS("MO108000S"),
    SETTINGS("MO109000S"),
    LOG_VIEWER("MO110000S");

    companion object {
        const val EXTRA_MAIN_ROUTE = "extra_main_route"

        val MainNavigationRoutes: List<NavigationRoutes>
            get() =
                listOf(
                    HOME,
                    CUSTOMERS,
                    CALL_HISTORY,
                    RECORDINGS,
                    RECORDER
                )

        fun isMainNavigationRoute(route: String) = MainNavigationRoutes.any { it.route == route }

        fun isNavigationRoute(route: String): Boolean {
            if (entries.any { it.route == route }) return true

            return entries.any { entry ->
                route.startsWith("${entry.route}/")
            }
        }
    }
}