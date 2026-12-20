package calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import calculator.navigation.AppNavigation
import calculator.theme.LordCalculatorTheme
import calculator.theme.LordTheme
import calculator.ui.CalculatorViewModel
import calculator.ui.HistoryViewModel
import calculator.ui.SettingsViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val settingsVm: SettingsViewModel = viewModel()
            val calcVm: CalculatorViewModel = viewModel()
            val historyVm: HistoryViewModel = viewModel()
            val settings by settingsVm.settings.collectAsStateWithLifecycle()

            LordCalculatorTheme(themeMode = settings.themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = LordTheme.colors.background
                ) {
                    AppNavigation(calc = calcVm, settings = settingsVm, history = historyVm)
                }
            }
        }
    }
}
