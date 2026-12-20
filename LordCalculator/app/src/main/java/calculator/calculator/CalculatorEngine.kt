package calculator.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.acosh
import kotlin.math.asin
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.atanh
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

enum class AngleMode { DEG, RAD }

enum class CalcError(val message: String) {
    DIVISION_BY_ZERO("Division by zero"),
    INVALID_SYNTAX("Invalid expression"),
    DOMAIN("Undefined for this input"),
    OVERFLOW("Result is too large"),
    EMPTY("Nothing to calculate")
}

sealed interface CalcResult {
    data class Success(val value: Double) : CalcResult
    data class Failure(val error: CalcError) : CalcResult
}

internal class CalcException(val error: CalcError) : RuntimeException(error.message)

/** Pure, UI-independent expression evaluator. No eval, no reflection. */
object CalculatorEngine {

    fun evaluate(expression: String, angle: AngleMode = AngleMode.DEG): CalcResult =
        try {
            val tokens = Tokenizer.tokenize(expression)
            if (tokens.isEmpty()) throw CalcException(CalcError.EMPTY)
            val value = Parser(closeParentheses(tokens), angle).parse()
            CalcResult.Success(checked(value))
        } catch (e: CalcException) {
            CalcResult.Failure(e.error)
        }

    /** Auto-closes unbalanced '(' the way a physical calculator does. */
    private fun closeParentheses(tokens: List<Token>): List<Token> {
        var depth = 0
        for (t in tokens) {
            if (t is Token.Symbol) {
                if (t.char == '(') depth++
                if (t.char == ')') depth--
            }
        }
        if (depth < 0) throw CalcException(CalcError.INVALID_SYNTAX)
        return tokens + List(depth) { Token.Symbol(')') }
    }
}

internal sealed interface Token {
    data class Number(val value: Double) : Token
    data class Name(val name: String) : Token
    data class Symbol(val char: Char) : Token
}

internal object Tokenizer {
    private const val SYMBOLS = "+-*/^%!(),"

    fun tokenize(input: String): List<Token> {
        val tokens = ArrayList<Token>()
        var i = 0
        while (i < input.length) {
            val c = normalize(input[i])
            when {
                c.isWhitespace() -> i++
                c.isDigit() || c == '.' -> {
                    val start = i
                    while (i < input.length && (input[i].isDigit() || input[i] == '.')) i++
                    if (i < input.length && (input[i] == 'e' || input[i] == 'E')) {
                        var j = i + 1
                        if (j < input.length && (input[j] == '+' || input[j] == '-')) j++
                        if (j < input.length && input[j].isDigit()) {
                            while (j < input.length && input[j].isDigit()) j++
                            i = j
                        }
                    }
                    val number = input.substring(start, i).toDoubleOrNull()
                        ?: throw CalcException(CalcError.INVALID_SYNTAX)
                    tokens += Token.Number(number)
                }
                c.isLetter() -> {
                    val start = i
                    while (i < input.length && input[i].isLetter()) i++
                    tokens += Token.Name(input.substring(start, i).lowercase())
                }
                SYMBOLS.indexOf(c) >= 0 -> {
                    tokens += Token.Symbol(c)
                    i++
                }
                else -> throw CalcException(CalcError.INVALID_SYNTAX)
            }
        }
        return tokens
    }

    private fun normalize(ch: Char): Char = when (ch) {
        '×', '·' -> '*'
        '÷' -> '/'
        '−', '–' -> '-'
        else -> ch
    }
}

/**
 * Recursive-descent parser. Grammar (lowest to highest precedence):
 *   expression := term (('+' | '-') term)*
 *   term       := unary (('*' | '/' | implicit) unary)*
 *   unary      := ('-' | '+') unary | power
 *   power      := postfix ('^' unary)?          (right-associative)
 *   postfix    := primary ('!' | '%')*
 *   primary    := number | constant | function '(' args ')' | '(' expression ')'
 */
internal class Parser(private val tokens: List<Token>, private val angle: AngleMode) {
    private var pos = 0

    fun parse(): Double {
        val value = parseExpression()
        if (pos != tokens.size) throw syntax()
        return value
    }

    private fun parseExpression(): Double {
        var left = parseTerm()
        while (true) {
            left = when {
                // Conventional percentage: "A + B%" means A + A×B%, so 200 + 10% = 220.
                // Only a bare "<number>%" operand is treated relative to the left side.
                isSymbol('+') -> {
                    pos++
                    val start = pos
                    val right = parseTerm()
                    if (isPercentLiteral(start)) left + left * right else left + right
                }
                isSymbol('-') -> {
                    pos++
                    val start = pos
                    val right = parseTerm()
                    if (isPercentLiteral(start)) left - left * right else left - right
                }
                else -> return left
            }
        }
    }

    /** True when tokens from [start] form exactly "<number> %", e.g. "10%". */
    private fun isPercentLiteral(start: Int): Boolean =
        pos == start + 2 &&
            tokens[start] is Token.Number &&
            tokens[start + 1] == Token.Symbol('%')

    private fun parseTerm(): Double {
        var left = parseUnary()
        while (true) {
            left = when {
                isSymbol('*') -> { pos++; left * parseUnary() }
                isSymbol('/') -> {
                    pos++
                    val divisor = parseUnary()
                    if (divisor == 0.0) throw CalcException(CalcError.DIVISION_BY_ZERO)
                    left / divisor
                }
                startsPrimary() -> left * parseUnary()   // implicit multiplication, e.g. 2(3+1)
                else -> return left
            }
        }
    }

    private fun parseUnary(): Double = when {
        isSymbol('-') -> { pos++; -parseUnary() }
        isSymbol('+') -> { pos++; parseUnary() }
        else -> parsePower()
    }

    private fun parsePower(): Double {
        val base = parsePostfix()
        if (!isSymbol('^')) return base
        pos++
        return checked(base.pow(parseUnary()))   // -2^2 = -4, 2^3^2 = 2^9
    }

    private fun parsePostfix(): Double {
        var value = parsePrimary()
        while (true) {
            value = when {
                isSymbol('!') -> { pos++; factorial(value) }
                isSymbol('%') -> { pos++; value / 100.0 }
                else -> return value
            }
        }
    }

    private fun parsePrimary(): Double {
        val token = peek() ?: throw syntax()
        if (token is Token.Number) {
            pos++
            return token.value
        }
        if (token is Token.Symbol && token.char == '(') {
            pos++
            val inner = parseExpression()
            expect(')')
            return inner
        }
        if (token is Token.Name) {
            pos++
            constantOf(token.name)?.let { return it }
            val args = parseArguments()
            return applyFunction(token.name, args)
        }
        throw syntax()
    }

    private fun parseArguments(): List<Double> {
        expect('(')
        val args = mutableListOf(parseExpression())
        while (isSymbol(',')) {
            pos++
            args += parseExpression()
        }
        expect(')')
        return args
    }

    private fun constantOf(name: String): Double? = when (name) {
        "pi", "π" -> PI
        "e" -> E
        else -> null
    }

    private fun applyFunction(name: String, args: List<Double>): Double {
        fun arity(n: Int) { if (args.size != n) throw syntax() }
        return when (name) {
            "sin" -> { arity(1); tidy(sin(toRadians(args[0]))) }
            "cos" -> { arity(1); tidy(cos(toRadians(args[0]))) }
            "tan" -> {
                arity(1)
                val r = toRadians(args[0])
                domain(abs(cos(r)) > 1e-12)   // tan is undefined at 90°, 270°, …
                tidy(tan(r))
            }
            "asin" -> { arity(1); domain(args[0] in -1.0..1.0); fromRadians(asin(args[0])) }
            "acos" -> { arity(1); domain(args[0] in -1.0..1.0); fromRadians(acos(args[0])) }
            "atan" -> { arity(1); fromRadians(atan(args[0])) }
            "sinh" -> { arity(1); sinh(args[0]) }
            "cosh" -> { arity(1); cosh(args[0]) }
            "tanh" -> { arity(1); tanh(args[0]) }
            "asinh" -> { arity(1); asinh(args[0]) }
            "acosh" -> { arity(1); domain(args[0] >= 1.0); acosh(args[0]) }
            "atanh" -> { arity(1); domain(args[0] > -1.0 && args[0] < 1.0); atanh(args[0]) }
            "ln" -> { arity(1); domain(args[0] > 0.0); ln(args[0]) }
            "log" -> when (args.size) {
                1 -> { domain(args[0] > 0.0); log10(args[0]) }
                2 -> {
                    // log(base, x)
                    domain(args[0] > 0.0 && args[0] != 1.0 && args[1] > 0.0)
                    log(args[1], args[0])
                }
                else -> throw syntax()
            }
            "sqrt" -> { arity(1); domain(args[0] >= 0.0); sqrt(args[0]) }
            "cbrt" -> { arity(1); cbrt(args[0]) }
            "abs" -> { arity(1); abs(args[0]) }
            "root" -> { arity(2); nthRoot(args[0], args[1]) }
            else -> throw syntax()
        }
    }

    /** root(n, x) = n-th root of x. Odd roots of negatives are allowed. */
    private fun nthRoot(n: Double, x: Double): Double {
        domain(n != 0.0 && n == floor(n))
        val odd = abs(n % 2.0) == 1.0
        return when {
            x >= 0.0 -> x.pow(1.0 / n)
            odd -> -((-x).pow(1.0 / n))
            else -> throw CalcException(CalcError.DOMAIN)
        }
    }

    private fun factorial(x: Double): Double {
        domain(x >= 0.0 && x == floor(x))
        if (x > 170) throw CalcException(CalcError.OVERFLOW)
        var result = 1.0
        for (i in 2..x.toInt()) result *= i
        return result
    }

    private fun toRadians(x: Double): Double = if (angle == AngleMode.DEG) x * PI / 180.0 else x
    private fun fromRadians(x: Double): Double = if (angle == AngleMode.DEG) x * 180.0 / PI else x

    private fun peek(): Token? = tokens.getOrNull(pos)

    private fun isSymbol(c: Char): Boolean = (peek() as? Token.Symbol)?.char == c

    private fun startsPrimary(): Boolean = when (val t = peek()) {
        is Token.Number, is Token.Name -> true
        is Token.Symbol -> t.char == '('
        null -> false
    }

    private fun expect(c: Char) {
        if (!isSymbol(c)) throw syntax()
        pos++
    }

    private fun domain(ok: Boolean) {
        if (!ok) throw CalcException(CalcError.DOMAIN)
    }

    private fun syntax() = CalcException(CalcError.INVALID_SYNTAX)
}

/** Removes floating-point noise such as sin(180°) = 1.2e-16 without touching real small values. */
private fun tidy(v: Double): Double = if (abs(v) < 1e-15) 0.0 else v

private fun checked(value: Double): Double = when {
    value.isNaN() -> throw CalcException(CalcError.DOMAIN)
    value.isInfinite() -> throw CalcException(CalcError.OVERFLOW)
    else -> value
}

/**
 * Converts raw doubles to display strings with controlled precision.
 * Uses BigDecimal so 0.1 + 0.2 renders as 0.3 instead of 0.30000000000000004.
 */
object ResultFormatter {

    fun format(
        value: Double,
        significantDigits: Int = 12,
        scientific: Boolean = true,
        grouping: Boolean = false
    ): String {
        if (value == 0.0) return "0"
        // The formatter honours any precision from 1 to 15. The settings UI
        // restricts the user-facing range to 6..15 (see SettingsRepository).
        val digits = significantDigits.coerceIn(1, 15)
        val rounded = BigDecimal(value)
            .round(MathContext(digits, RoundingMode.HALF_EVEN))
            .stripTrailingZeros()
        val magnitude = rounded.abs().toDouble()
        if (scientific && (magnitude >= 1e12 || magnitude < 1e-6)) {
            return toScientific(rounded)
        }
        val plain = rounded.toPlainString()
        return if (grouping) group(plain) else plain
    }

    private fun toScientific(value: BigDecimal): String {
        val exponent = value.precision() - value.scale() - 1
        val mantissa = value.movePointLeft(exponent).stripTrailingZeros().toPlainString()
        return "${mantissa}E$exponent"
    }

    private fun group(plain: String): String {
        val negative = plain.startsWith("-")
        val body = if (negative) plain.substring(1) else plain
        val integerPart = body.substringBefore('.')
        val fraction = if (body.contains('.')) "." + body.substringAfter('.') else ""
        val grouped = integerPart.reversed().chunked(3).joinToString(",").reversed()
        return (if (negative) "-" else "") + grouped + fraction
    }
}
