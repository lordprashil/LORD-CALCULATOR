package calculator.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import calculator.calculator.AngleMode
import calculator.calculator.CalcResult
import calculator.calculator.CalculatorEngine
import calculator.calculator.ResultFormatter
import calculator.data.CalculatorDatabase
import calculator.data.HistoryRepository
import calculator.data.MemoryRepository
import calculator.data.SettingsRepository
import calculator.domain.AppSettings
import calculator.domain.CalcCommand
import calculator.domain.KeyAction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalcUiState(
    val expression: String = "",
    val cursor: Int = 0,
    val preview: String = "",
    val result: String = "",
    val resultValue: Double? = null,
    val hasResult: Boolean = false,
    val error: String? = null,
    val memory: Double = 0.0,
    val settings: AppSettings = AppSettings()
)

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepo = SettingsRepository(application)
    private val historyRepo = HistoryRepository(CalculatorDatabase.get(application).historyDao())
    private val memoryRepo = MemoryRepository(application)

    private val _state = MutableStateFlow(CalcUiState())
    val state: StateFlow<CalcUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepo.settings.collect { settings ->
                _state.update { it.copy(settings = settings) }
                refreshPreview()
            }
        }
        // Memory is restored from DataStore and kept in sync with it.
        viewModelScope.launch {
            memoryRepo.memory.collect { value ->
                _state.update { it.copy(memory = value) }
            }
        }
    }

    fun onAction(action: KeyAction) {
        when (action) {
            is KeyAction.Insert -> insert(action.text)
            is KeyAction.Command -> command(action.command)
        }
    }

    /** Restores a history entry's expression into the editor, ready to recalculate. */
    fun restoreExpression(expression: String) {
        setExpression(expression, expression.length)
    }

    fun toggleAngle() {
        val next = if (_state.value.settings.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
        viewModelScope.launch { settingsRepo.setAngleMode(next) }
    }

    fun toggleScientific() {
        val next = !_state.value.settings.scientificPanel
        viewModelScope.launch { settingsRepo.setScientificPanel(next) }
    }

    private fun insert(text: String) {
        val s = _state.value
        var expr = s.expression
        var pos = s.cursor
        if (s.hasResult) {
            if (text.first() in CHAINABLE) {
                // Continue from the previous result, e.g. 5 = then +2.
                expr = s.resultValue?.let { v -> if (v < 0) "($v)" else "$v" } ?: s.result
                pos = expr.length
            } else {
                expr = ""
                pos = 0
            }
        }
        setExpression(expr.substring(0, pos) + text + expr.substring(pos), pos + text.length)
    }

    private fun command(cmd: CalcCommand) {
        val s = _state.value
        when (cmd) {
            CalcCommand.CLEAR -> resetAll()
            CalcCommand.DELETE -> when {
                s.hasResult -> resetAll()
                s.cursor > 0 -> setExpression(
                    s.expression.removeRange(s.cursor - 1, s.cursor),
                    s.cursor - 1
                )
            }
            CalcCommand.LEFT -> if (!s.hasResult) {
                _state.update { it.copy(cursor = (it.cursor - 1).coerceAtLeast(0)) }
            }
            CalcCommand.RIGHT -> if (!s.hasResult) {
                _state.update { it.copy(cursor = (it.cursor + 1).coerceAtMost(it.expression.length)) }
            }
            CalcCommand.EQUALS -> evaluate()
            CalcCommand.MEMORY_CLEAR -> viewModelScope.launch { memoryRepo.clear() }
            CalcCommand.MEMORY_RECALL -> {
                val v = s.memory
                insert(if (v < 0) "(${v})" else v.toString())
            }
            CalcCommand.MEMORY_ADD -> memoryOp(+1.0)
            CalcCommand.MEMORY_SUBTRACT -> memoryOp(-1.0)
        }
    }

    private fun evaluate() {
        val s = _state.value
        if (s.hasResult || s.expression.isBlank()) return
        when (val r = CalculatorEngine.evaluate(s.expression, s.settings.angleMode)) {
            is CalcResult.Success -> {
                val text = format(r.value, s.settings)
                _state.update {
                    it.copy(
                        result = text,
                        resultValue = r.value,
                        hasResult = true,
                        error = null,
                        preview = "",
                        cursor = it.expression.length
                    )
                }
                if (s.settings.historyEnabled) {
                    viewModelScope.launch { historyRepo.add(s.expression, text, r.value) }
                }
            }
            is CalcResult.Failure -> _state.update { it.copy(error = r.error.message) }
        }
    }

    private fun memoryOp(sign: Double) {
        val v = currentValue()
        if (v == null) {
            _state.update { it.copy(error = "Nothing to store") }
            return
        }
        viewModelScope.launch { memoryRepo.add(sign * v) }
    }

    private fun currentValue(): Double? {
        val s = _state.value
        if (s.hasResult) return s.resultValue
        return (CalculatorEngine.evaluate(s.expression, s.settings.angleMode) as? CalcResult.Success)?.value
    }

    private fun setExpression(expr: String, cursor: Int) {
        _state.update {
            it.copy(
                expression = expr,
                cursor = cursor.coerceIn(0, expr.length),
                hasResult = false,
                error = null
            )
        }
        refreshPreview()
    }

    private fun resetAll() {
        _state.update {
            it.copy(
                expression = "",
                cursor = 0,
                preview = "",
                result = "",
                resultValue = null,
                hasResult = false,
                error = null
            )
        }
    }

    private fun refreshPreview() {
        _state.update { s ->
            val preview = if (s.expression.isBlank() || s.hasResult) {
                ""
            } else {
                when (val r = CalculatorEngine.evaluate(s.expression, s.settings.angleMode)) {
                    is CalcResult.Success -> format(r.value, s.settings)
                    is CalcResult.Failure -> ""
                }
            }
            s.copy(preview = preview)
        }
    }

    private fun format(value: Double, s: AppSettings): String =
        ResultFormatter.format(value, s.precision, s.scientificNotation, s.groupThousands)

    private companion object {
        const val CHAINABLE = "+−×÷^%!"
    }
}
