package calculator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import calculator.domain.CalcCommand
import calculator.domain.KeyAction
import calculator.theme.LordTheme

enum class KeyKind { DIGIT, FUNCTION, OPERATOR, ACCENT, MEMORY, CLEAR }

data class KeySpec(
    val label: String,
    val action: KeyAction,
    val kind: KeyKind,
    val span: Int = 1,
    val description: String = spokenName(label)
)

/** Spoken name for TalkBack; the visible label is often a glyph such as ⌫ or √. */
fun spokenName(label: String): String = when (label) {
    "÷" -> "divide"
    "×" -> "multiply"
    "−" -> "minus"
    "+" -> "plus"
    "=" -> "equals"
    "%" -> "percent"
    "^" -> "power"
    "!" -> "factorial"
    "." -> "decimal point"
    "AC" -> "all clear"
    "⌫" -> "backspace"
    "(" -> "open parenthesis"
    ")" -> "close parenthesis"
    "π" -> "pi"
    "e" -> "Euler's number"
    "√", "sqrt(" -> "square root"
    "ⁿ√" -> "nth root"
    "x²" -> "square"
    "x⁻¹" -> "reciprocal"
    "10ˣ" -> "ten to the power"
    "MC" -> "memory clear"
    "MR" -> "memory recall"
    "M+" -> "memory add"
    "M−" -> "memory subtract"
    "◀" -> "cursor left"
    "▶" -> "cursor right"
    "sin(" -> "sine"
    "cos(" -> "cosine"
    "tan(" -> "tangent"
    "asin(" -> "inverse sine"
    "acos(" -> "inverse cosine"
    "atan(" -> "inverse tangent"
    "sinh(" -> "hyperbolic sine"
    "cosh(" -> "hyperbolic cosine"
    "tanh(" -> "hyperbolic tangent"
    "asinh(" -> "inverse hyperbolic sine"
    "acosh(" -> "inverse hyperbolic cosine"
    "atanh(" -> "inverse hyperbolic tangent"
    "ln(" -> "natural log"
    "log(" -> "log base ten"
    "abs(" -> "absolute value"
    else -> label
}

object KeyLayouts {
    private fun digit(label: String, span: Int = 1) =
        KeySpec(label, KeyAction.Insert(label), KeyKind.DIGIT, span)

    private fun insert(
        label: String,
        text: String = label,
        kind: KeyKind = KeyKind.FUNCTION,
        span: Int = 1
    ) = KeySpec(label, KeyAction.Insert(text), kind, span)

    private fun command(label: String, cmd: CalcCommand, kind: KeyKind, span: Int = 1) =
        KeySpec(label, KeyAction.Command(cmd), kind, span)

    /** Basic keypad: 6 rows, 5 columns. */
    val basic: List<List<KeySpec>> = listOf(
        listOf(
            command("MC", CalcCommand.MEMORY_CLEAR, KeyKind.MEMORY),
            command("MR", CalcCommand.MEMORY_RECALL, KeyKind.MEMORY),
            command("M+", CalcCommand.MEMORY_ADD, KeyKind.MEMORY),
            command("M−", CalcCommand.MEMORY_SUBTRACT, KeyKind.MEMORY),
            command("⌫", CalcCommand.DELETE, KeyKind.CLEAR)
        ),
        listOf(
            command("AC", CalcCommand.CLEAR, KeyKind.CLEAR),
            insert("(", kind = KeyKind.FUNCTION),
            insert(")", kind = KeyKind.FUNCTION),
            insert("%", kind = KeyKind.OPERATOR),
            insert("÷", kind = KeyKind.OPERATOR)
        ),
        listOf(
            digit("7"), digit("8"), digit("9"),
            insert("^", kind = KeyKind.OPERATOR),
            insert("×", kind = KeyKind.OPERATOR)
        ),
        listOf(
            digit("4"), digit("5"), digit("6"),
            insert("−", kind = KeyKind.OPERATOR),
            insert("!", kind = KeyKind.OPERATOR)
        ),
        listOf(
            digit("1"), digit("2"), digit("3"),
            insert("+", kind = KeyKind.OPERATOR),
            insert("π", kind = KeyKind.FUNCTION)
        ),
        listOf(
            digit("0", span = 2),
            insert(".", kind = KeyKind.DIGIT),
            command("=", CalcCommand.EQUALS, KeyKind.ACCENT, span = 2)
        )
    )

    /** Scientific panel: 5 rows, 5 columns. */
    val scientific: List<List<KeySpec>> = listOf(
        listOf(
            command("◀", CalcCommand.LEFT, KeyKind.MEMORY),
            command("▶", CalcCommand.RIGHT, KeyKind.MEMORY),
            insert("π"),
            insert("e"),
            insert("abs(")
        ),
        listOf(
            insert("sin("), insert("cos("), insert("tan("), insert("ln("), insert("log(")
        ),
        listOf(
            insert("asin("), insert("acos("), insert("atan("),
            insert("√", "sqrt("), insert("ⁿ√", "root(")
        ),
        listOf(
            insert("sinh("), insert("cosh("), insert("tanh("),
            insert("x²", "^2"), insert("10ˣ", "10^")
        ),
        listOf(
            insert("asinh("), insert("acosh("), insert("atanh("),
            insert("x⁻¹", "^(-1)"), insert("!")
        )
    )
}

@Composable
fun KeyPad(
    rows: List<List<KeySpec>>,
    modifier: Modifier = Modifier,
    onKey: (KeySpec) -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { row ->
            Row(
                Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { spec ->
                    KeyButton(
                        spec = spec,
                        modifier = Modifier.weight(spec.span.toFloat()).fillMaxSize(),
                        onClick = { onKey(spec) }
                    )
                }
            }
        }
    }
}

@Composable
fun KeyButton(spec: KeySpec, modifier: Modifier, onClick: () -> Unit) {
    val c = LordTheme.colors
    val (background, foreground) = when (spec.kind) {
        KeyKind.DIGIT -> c.keyDigit to c.textPrimary
        KeyKind.FUNCTION -> c.keyFunction to c.textPrimary
        KeyKind.OPERATOR -> c.keyOperator to c.accent
        KeyKind.ACCENT -> c.keyAccent to c.onKeyAccent
        KeyKind.MEMORY -> c.keyFunction to c.textSecondary
        KeyKind.CLEAR -> c.keyFunction to c.textPrimary
    }
    val shape = RoundedCornerShape(20.dp)
    BoxWithConstraints(
        modifier
            .clip(shape)
            .background(background)
            .border(1.dp, c.border, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = spec.description },
        contentAlignment = Alignment.Center
    ) {
        val labelSize = (minOf(maxWidth, maxHeight).value * 0.36f).coerceIn(14f, 34f).sp
        Text(
            text = spec.label,
            color = foreground,
            fontSize = labelSize,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}
