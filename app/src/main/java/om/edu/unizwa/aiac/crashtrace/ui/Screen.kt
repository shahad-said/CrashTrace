package om.edu.unizwa.aiac.crashtrace.ui

sealed class Screen(val route: String) {
    data object Capture : Screen("capture")
    data object Analysis : Screen("analysis")
    data object History : Screen("history")
    data object Settings : Screen("settings")
}