package calculator.domain

import calculator.calculator.AngleMode

enum class ThemeMode { DARK, LIGHT, SYSTEM }

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val angleMode: AngleMode = AngleMode.DEG,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val precision: Int = 12,
    val scientificNotation: Boolean = true,
    val groupThousands: Boolean = false,
    val scientificPanel: Boolean = false,
    val historyEnabled: Boolean = true
)

enum class CalcCommand {
    CLEAR,
    DELETE,
    EQUALS,
    LEFT,
    RIGHT,
    MEMORY_CLEAR,
    MEMORY_RECALL,
    MEMORY_ADD,
    MEMORY_SUBTRACT
}

sealed interface KeyAction {
    data class Insert(val text: String) : KeyAction
    data class Command(val command: CalcCommand) : KeyAction
}
