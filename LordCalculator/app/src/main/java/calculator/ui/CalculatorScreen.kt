package calculator.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.view.SoundEffectConstants
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.calculator.AngleMode
import calculator.theme.LordTheme

@Composable
fun CalculatorScreen(
    calc: CalculatorViewModel,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val state by calc.state.collectAsStateWithLifecycle()
    val settings = state.settings
    val view = LocalView.current
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val c = LordTheme.colors
    var showHelp by rememberSaveable { mutableStateOf(false) }
    var showAbout by rememberSaveable { mutableStateOf(false) }

    fun press(spec: KeySpec) {
        if (settings.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (settings.soundEnabled) view.playSoundEffect(SoundEffectConstants.CLICK)
        calc.onAction(spec.action)
    }

    fun copyResult() {
        if (state.result.isEmpty()) return
        context.getSystemService(ClipboardManager::class.java)
            ?.setPrimaryClip(ClipData.newPlainText("Calculator result", state.result))
        Toast.makeText(context, "Result copied", Toast.LENGTH_SHORT).show()
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(c.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(12.dp)
    ) {
        val landscape = maxWidth > maxHeight

        Column(Modifier.fillMaxSize()) {
            Header(
                state = state,
                onAngle = { calc.toggleAngle() },
                onScientific = { calc.toggleScientific() },
                onHistory = onOpenHistory,
                onSettings = onOpenSettings,
                onHelp = { showHelp = true },
                onAbout = { showAbout = true }
            )

            if (!landscape) {
                DisplayPanel(
                    state = state,
                    modifier = Modifier
                        .weight(if (settings.scientificPanel) 0.30f else 0.36f)
                        .fillMaxWidth(),
                    onCopy = { copyResult() }
                )
                if (settings.scientificPanel) {
                    KeyPad(
                        rows = KeyLayouts.scientific,
                        modifier = Modifier.weight(0.32f).fillMaxWidth(),
                        onKey = { press(it) }
                    )
                }
                KeyPad(
                    rows = KeyLayouts.basic,
                    modifier = Modifier
                        .weight(if (settings.scientificPanel) 0.38f else 0.64f)
                        .fillMaxWidth(),
                    onKey = { press(it) }
                )
            } else {
                Row(
                    Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DisplayPanel(
                        state = state,
                        modifier = Modifier
                            .weight(if (settings.scientificPanel) 0.28f else 0.40f)
                            .fillMaxHeight(),
                        onCopy = { copyResult() }
                    )
                    if (settings.scientificPanel) {
                        KeyPad(
                            rows = KeyLayouts.scientific,
                            modifier = Modifier.weight(0.40f).fillMaxHeight(),
                            onKey = { press(it) }
                        )
                    }
                    KeyPad(
                        rows = KeyLayouts.basic,
                        modifier = Modifier
                            .weight(if (settings.scientificPanel) 0.32f else 0.60f)
                            .fillMaxHeight(),
                        onKey = { press(it) }
                    )
                }
            }
        }
    }

    if (showHelp) {
        AlertDialog(
            onDismissRequest = { showHelp = false },
            title = { Text("Help") },
            text = { Text("What Help do you need to use a calculator bro lmao") },
            confirmButton = {
                TextButton(onClick = { showHelp = false }) { Text("OK") }
            }
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            icon = { SigmaLogo(Modifier.size(64.dp)) },
            title = { Text("LORD CALCULATOR") },
            text = { Text("Built with purpose. Defined by precision. — LORD P. ⚡") },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) { Text("OK") }
            }
        )
    }
}

@Composable
private fun Header(
    state: CalcUiState,
    onAngle: () -> Unit,
    onScientific: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
    onHelp: () -> Unit,
    onAbout: () -> Unit
) {
    val c = LordTheme.colors
    val angleLabel = if (state.settings.angleMode == AngleMode.DEG) "DEG" else "RAD"
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onHistory) {
            Icon(Icons.Filled.History, contentDescription = "History", tint = c.textSecondary)
        }
        FilterChip(
            selected = true,
            onClick = onAngle,
            label = { Text(angleLabel) }
        )
        Spacer(Modifier.width(8.dp))
        FilterChip(
            selected = state.settings.scientificPanel,
            onClick = onScientific,
            label = { Text("SCI") }
        )
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            SigmaLogo(Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                "LORD CALCULATOR",
                style = MaterialTheme.typography.labelSmall,
                color = c.textSecondary,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Medium
            )
        }
        IconButton(onClick = onSettings) {
            Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = c.textSecondary)
        }
        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Filled.MoreVert, contentDescription = "More options", tint = c.textSecondary)
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(text = { Text("Settings") }, onClick = { menuOpen = false; onSettings() })
                DropdownMenuItem(text = { Text("History") }, onClick = { menuOpen = false; onHistory() })
                DropdownMenuItem(text = { Text("Help") }, onClick = { menuOpen = false; onHelp() })
                DropdownMenuItem(text = { Text("About") }, onClick = { menuOpen = false; onAbout() })
            }
        }
    }
}

@Composable
private fun DisplayPanel(state: CalcUiState, modifier: Modifier, onCopy: () -> Unit) {
    val c = LordTheme.colors
    val shape = RoundedCornerShape(28.dp)
    val input = state.inputText()
    val inputSize = when {
        state.hasResult -> 22.sp
        input.length > 30 -> 26.sp
        input.length > 18 -> 32.sp
        else -> 40.sp
    }
    val error = state.error
    val (line, lineColor) = when {
        error != null -> error to c.error
        state.hasResult -> state.result to c.accent
        state.preview.isNotEmpty() -> "= ${state.preview}" to c.textSecondary
        else -> "" to c.textSecondary
    }

    Column(
        modifier
            .clip(shape)
            .background(c.displayBackground)
            .border(1.dp, c.border, shape)
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (state.memory != 0.0) "M" else "",
                color = c.accent,
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(Modifier.weight(1f))
            if (state.hasResult && error == null) {
                IconButton(onClick = onCopy) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy result", tint = c.textSecondary)
                }
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = input,
                color = if (state.hasResult) c.textSecondary else c.textPrimary,
                fontSize = inputSize,
                fontWeight = FontWeight.Light,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End
            )
            Spacer(Modifier.size(6.dp))
            Text(
                text = line,
                color = lineColor,
                fontSize = if (state.hasResult) 48.sp else 24.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End
            )
        }
    }
}

/** Expression with a visible caret at the cursor position while editing. */
private fun CalcUiState.inputText(): String =
    if (hasResult) {
        expression
    } else {
        expression.substring(0, cursor) + "|" + expression.substring(cursor)
    }
