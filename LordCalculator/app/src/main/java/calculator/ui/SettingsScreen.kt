package calculator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.BuildConfig
import calculator.calculator.AngleMode
import calculator.domain.ThemeMode
import calculator.theme.LordTheme
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val c = LordTheme.colors
    var confirmClear by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(c.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenHeader(title = "Settings", onBack = onBack)

        SectionCard("Appearance") {
            Text("Theme", color = c.textPrimary, style = MaterialTheme.typography.bodyLarge)
            ChoiceChips(
                options = ThemeMode.entries,
                selected = s.themeMode,
                label = { it.displayName() },
                onSelect = { mode -> vm.update { setThemeMode(mode) } }
            )
        }

        SectionCard("Calculation") {
            Text("Angle unit", color = c.textPrimary, style = MaterialTheme.typography.bodyLarge)
            ChoiceChips(
                options = AngleMode.entries,
                selected = s.angleMode,
                label = { it.name },
                onSelect = { mode -> vm.update { setAngleMode(mode) } }
            )
            SettingToggle(
                title = "Show scientific keys",
                subtitle = "Trig, logarithms, roots and constants",
                checked = s.scientificPanel,
                onCheckedChange = { on -> vm.update { setScientificPanel(on) } }
            )
            var sliderValue by remember(s.precision) { mutableStateOf(s.precision.toFloat()) }
            Text(
                "Significant digits: ${sliderValue.roundToInt()}",
                color = c.textPrimary,
                style = MaterialTheme.typography.bodyLarge
            )
            Slider(
                value = sliderValue,
                onValueChange = { sliderValue = it },
                onValueChangeFinished = { vm.update { setPrecision(sliderValue.roundToInt()) } },
                valueRange = 6f..15f,
                steps = 8
            )
        }

        SectionCard("Number format") {
            SettingToggle(
                title = "Scientific notation",
                subtitle = "Use E notation for very large or very small results",
                checked = s.scientificNotation,
                onCheckedChange = { on -> vm.update { setScientificNotation(on) } }
            )
            SettingToggle(
                title = "Group thousands",
                subtitle = "Show 1,234,567 instead of 1234567",
                checked = s.groupThousands,
                onCheckedChange = { on -> vm.update { setGrouping(on) } }
            )
        }

        SectionCard("Feedback") {
            SettingToggle(
                title = "Haptic feedback",
                checked = s.hapticsEnabled,
                onCheckedChange = { on -> vm.update { setHaptics(on) } }
            )
            SettingToggle(
                title = "Button sound",
                subtitle = "Plays the system key click",
                checked = s.soundEnabled,
                onCheckedChange = { on -> vm.update { setSound(on) } }
            )
        }

        SectionCard("History") {
            SettingToggle(
                title = "Save calculation history",
                subtitle = "Stored only on this device",
                checked = s.historyEnabled,
                onCheckedChange = { on -> vm.update { setHistoryEnabled(on) } }
            )
            TextButton(onClick = { confirmClear = true }) {
                Text("Clear history", color = c.error)
            }
        }

        SectionCard("About") {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SigmaLogo(Modifier.size(72.dp))
                Text(
                    "LORD CALCULATOR",
                    color = c.textPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 18.sp
                )
                Text(
                    "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                    color = c.textSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Fully offline · no ads · no analytics · no account",
                    color = c.textSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear history?") },
            text = { Text("All saved calculations will be deleted. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.clearHistory()
                    confirmClear = false
                }) { Text("Clear", color = c.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            }
        )
    }
}
