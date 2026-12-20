package calculator.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import calculator.ui.CalculatorScreen
import calculator.ui.CalculatorViewModel
import calculator.ui.HistoryScreen
import calculator.ui.HistoryViewModel
import calculator.ui.SettingsScreen
import calculator.ui.SettingsViewModel

object Routes {
    const val CALCULATOR = "calculator"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
}

@Composable
fun AppNavigation(
    calc: CalculatorViewModel,
    settings: SettingsViewModel,
    history: HistoryViewModel
) {
    val nav = rememberNavController()
    NavHost(
        navController = nav,
        startDestination = Routes.CALCULATOR,
        enterTransition = { fadeIn(tween(220)) },
        exitTransition = { fadeOut(tween(180)) },
        popEnterTransition = { fadeIn(tween(220)) },
        popExitTransition = { fadeOut(tween(180)) }
    ) {
        composable(Routes.CALCULATOR) {
            CalculatorScreen(
                calc = calc,
                onOpenHistory = { nav.navigate(Routes.HISTORY) },
                onOpenSettings = { nav.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.HISTORY) {
            HistoryScreen(
                vm = history,
                onBack = { nav.popBackStack() },
                onRestore = { expression ->
                    calc.restoreExpression(expression)
                    nav.popBackStack()
                }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(vm = settings, onBack = { nav.popBackStack() })
        }
    }
}
