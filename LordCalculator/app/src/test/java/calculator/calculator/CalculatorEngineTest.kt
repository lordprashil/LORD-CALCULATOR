package calculator.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    private fun value(expr: String, angle: AngleMode = AngleMode.DEG): Double =
        when (val r = CalculatorEngine.evaluate(expr, angle)) {
            is CalcResult.Success -> r.value
            is CalcResult.Failure -> throw AssertionError("'$expr' failed with ${r.error}")
        }

    private fun errorOf(expr: String, angle: AngleMode = AngleMode.DEG): CalcError =
        when (val r = CalculatorEngine.evaluate(expr, angle)) {
            is CalcResult.Success -> throw AssertionError("'$expr' should fail but gave ${r.value}")
            is CalcResult.Failure -> r.error
        }

    // ---- basic arithmetic and precedence ----

    @Test fun addition() = assertEquals(5.0, value("2+3"), 0.0)
    @Test fun subtraction() = assertEquals(-1.0, value("2-3"), 0.0)
    @Test fun multiplicationBeforeAddition() = assertEquals(14.0, value("2+3*4"), 0.0)
    @Test fun parenthesesOverridePrecedence() = assertEquals(20.0, value("(2+3)*4"), 0.0)
    @Test fun unicodeOperators() = assertEquals(12.0, value("3×4"), 0.0)
    @Test fun unicodeDivision() = assertEquals(2.5, value("5÷2"), 0.0)
    @Test fun unicodeMinus() = assertEquals(1.0, value("3−2"), 0.0)
    @Test fun unaryMinusBindsLooserThanPower() = assertEquals(-4.0, value("-2^2"), 0.0)
    @Test fun powerIsRightAssociative() = assertEquals(512.0, value("2^3^2"), 0.0)
    @Test fun negativeTimesNegative() = assertEquals(15.0, value("-5*-3"), 0.0)
    @Test fun implicitMultiplication() = assertEquals(8.0, value("2(3+1)"), 0.0)
    @Test fun constantWithImplicitMultiplication() = assertEquals(2 * Math.PI, value("2π"), 1e-12)
    @Test fun percentage() = assertEquals(0.5, value("50%"), 1e-12)
    @Test fun decimalOperations() = assertEquals(0.3, value("0.1+0.2"), 1e-12)
    @Test fun scientificNotationInput() = assertEquals(1500.0, value("1.5e3"), 0.0)

    // ---- nested parentheses and auto-closing ----

    @Test fun nestedParentheses() = assertEquals(18.0, value("((1+2)*(3+(4-1)))"), 0.0)
    @Test fun missingClosingParenthesesAreAutoClosed() = assertEquals(5.0, value("(2+3"), 0.0)
    @Test fun extraClosingParenthesisIsInvalid() = assertEquals(CalcError.INVALID_SYNTAX, errorOf(")"))

    // ---- errors ----

    @Test fun divisionByZero() = assertEquals(CalcError.DIVISION_BY_ZERO, errorOf("1/0"))
    @Test fun divisionByZeroExpression() = assertEquals(CalcError.DIVISION_BY_ZERO, errorOf("5/(2-2)"))
    @Test fun zeroByZero() = assertEquals(CalcError.DIVISION_BY_ZERO, errorOf("0/0"))
    @Test fun trailingOperatorIsInvalid() = assertEquals(CalcError.INVALID_SYNTAX, errorOf("2+"))
    @Test fun doubleDecimalIsInvalid() = assertEquals(CalcError.INVALID_SYNTAX, errorOf("1..2"))
    @Test fun emptyExpression() = assertEquals(CalcError.EMPTY, errorOf("   "))
    @Test fun unknownFunctionIsInvalid() = assertEquals(CalcError.INVALID_SYNTAX, errorOf("foo(2)"))
    @Test fun overflowIsReported() = assertEquals(CalcError.OVERFLOW, errorOf("10^400"))

    // ---- DEG / RAD ----

    @Test fun sinDegrees() = assertEquals(0.5, value("sin(30)", AngleMode.DEG), 1e-12)
    @Test fun cosDegrees() = assertEquals(0.5, value("cos(60)", AngleMode.DEG), 1e-12)
    @Test fun sinOf180DegreesIsSnappedToZero() = assertEquals(0.0, value("sin(180)", AngleMode.DEG), 0.0)
    @Test fun sinRadians() = assertEquals(1.0, value("sin(pi/2)", AngleMode.RAD), 1e-12)
    @Test fun asinReturnsDegrees() = assertEquals(90.0, value("asin(1)", AngleMode.DEG), 1e-9)
    @Test fun atanReturnsRadians() = assertEquals(Math.PI / 4, value("atan(1)", AngleMode.RAD), 1e-12)
    @Test fun inverseTrigOutOfDomain() = assertEquals(CalcError.DOMAIN, errorOf("asin(2)"))

    // ---- scientific functions ----

    @Test fun squareRoot() = assertEquals(4.0, value("sqrt(16)"), 0.0)
    @Test fun squareRootOfNegativeIsDomainError() = assertEquals(CalcError.DOMAIN, errorOf("sqrt(-1)"))
    @Test fun naturalLog() = assertEquals(1.0, value("ln(e)"), 1e-12)
    @Test fun lnOfZeroIsDomainError() = assertEquals(CalcError.DOMAIN, errorOf("ln(0)"))
    @Test fun log10() = assertEquals(3.0, value("log(1000)"), 1e-12)
    @Test fun logWithBase() = assertEquals(3.0, value("log(2, 8)"), 1e-12)
    @Test fun nthRootOfPositive() = assertEquals(3.0, value("root(3,27)"), 1e-12)
    @Test fun oddRootOfNegative() = assertEquals(-2.0, value("root(3,-8)"), 1e-9)
    @Test fun evenRootOfNegativeIsDomainError() = assertEquals(CalcError.DOMAIN, errorOf("root(2,-4)"))
    @Test fun absoluteValue() = assertEquals(7.0, value("abs(-7)"), 0.0)
    @Test fun hyperbolicSinhOfZero() = assertEquals(0.0, value("sinh(0)"), 0.0)
    @Test fun eulerConstant() = assertEquals(Math.E, value("e"), 1e-12)
    @Test fun factorial() = assertEquals(120.0, value("5!"), 0.0)
    @Test fun zeroFactorial() = assertEquals(1.0, value("0!"), 0.0)
    @Test fun negativeFactorialIsDomainError() = assertEquals(CalcError.DOMAIN, errorOf("(-1)!"))
    @Test fun nonIntegerFactorialIsDomainError() = assertEquals(CalcError.DOMAIN, errorOf("3.5!"))
    @Test fun factorialOverflow() = assertEquals(CalcError.OVERFLOW, errorOf("171!"))

    // ---- formatting and floating-point precision ----

    @Test fun formatHidesBinaryNoise() = assertEquals("0.3", ResultFormatter.format(0.1 + 0.2))
    @Test fun formatRoundsToSignificantDigits() = assertEquals("0.333333333333", ResultFormatter.format(1.0 / 3.0))
    @Test fun formatRespectsPrecision() = assertEquals("0.33333", ResultFormatter.format(1.0 / 3.0, significantDigits = 5))
    @Test fun formatPlainNumber() = assertEquals("1234567.891", ResultFormatter.format(1234567.891))
    @Test fun formatGrouping() = assertEquals("1,234,567.5", ResultFormatter.format(1234567.5, grouping = true))
    @Test fun formatNegativeGrouping() = assertEquals("-1,000", ResultFormatter.format(-1000.0, grouping = true))
    @Test fun formatLargeAsScientific() = assertEquals("1E15", ResultFormatter.format(1e15))
    @Test fun formatLargeRoundedScientific() =
        assertEquals("1.23456789012E14", ResultFormatter.format(123456789012345.0))
    @Test fun formatSmallAsScientific() = assertEquals("1E-7", ResultFormatter.format(1e-7))
    @Test fun formatScientificDisabled() = assertTrue(ResultFormatter.format(1e15, scientific = false) == "1000000000000000")
    @Test fun formatZero() = assertEquals("0", ResultFormatter.format(0.0))
    @Test fun squareRootTwoIsAccurate() = assertEquals(Math.sqrt(2.0), value("2^0.5"), 1e-12)

    // ---- conventional percentage behaviour ----

    @Test fun percentAddition() = assertEquals(220.0, value("200+10%"), 1e-9)
    @Test fun percentAdditionWithSpaces() = assertEquals(220.0, value("200 + 10%"), 1e-9)
    @Test fun percentSubtraction() = assertEquals(180.0, value("200 - 10%"), 1e-9)
    @Test fun percentMultiplication() = assertEquals(20.0, value("200 × 10%"), 1e-9)
    @Test fun percentDivision() = assertEquals(2000.0, value("200 ÷ 10%"), 1e-9)
    @Test fun standalonePercent() = assertEquals(0.5, value("50%"), 1e-12)
    @Test fun chainedPercentAddition() = assertEquals(242.0, value("200+10%+10%"), 1e-9)
    @Test fun percentSubtractionOfNegativeBase() = assertEquals(-180.0, value("-200 - 10%"), 1e-9)
    @Test fun nonLiteralOperandIsNotPercentOfLeft() = assertEquals(200.2, value("200+2×10%"), 1e-9)

    // ---- review additions: signs, exponents, undefined points, formatting ----

    @Test fun unaryMinusBindsLooserThanPowerNoSpaces() = assertEquals(-25.0, value("-5^2"), 0.0)
    @Test fun parenthesisedNegativeBaseSquared() = assertEquals(25.0, value("(-5)^2"), 0.0)
    @Test fun negativeExponent() = assertEquals(0.25, value("2^-2"), 1e-12)
    @Test fun tenToMinusThree() = assertEquals(0.001, value("10^-3"), 1e-15)
    @Test fun eToOne() = assertEquals(Math.E, value("e^1"), 1e-12)
    @Test fun scientificInputNegativeExponent() = assertEquals(0.0015, value("1.5E-3"), 1e-15)
    @Test fun doubleFactorialPostfix() = assertEquals(720.0, value("3!!"), 0.0)
    @Test fun implicitMultiplicationWithSpace() = assertEquals(15.0, value("5 3"), 0.0)
    @Test fun implicitMultiplicationWithParenthesis() = assertEquals(6.0, value("2 (3)"), 0.0)
    @Test fun tanOfNinetyDegreesIsUndefined() = assertEquals(CalcError.DOMAIN, errorOf("tan(90)"))
    @Test fun tanOfHalfPiRadiansIsUndefined() = assertEquals(CalcError.DOMAIN, errorOf("tan(pi/2)", AngleMode.RAD))
    @Test fun tanOfFortyFiveRadiansIsFinite() = assertEquals(Math.tan(0.785398), value("tan(0.785398)", AngleMode.RAD), 1e-9)
    @Test fun tanOfFortyFiveDegrees() = assertEquals(1.0, value("tan(45)"), 1e-12)
    @Test fun cosOfOneEightyDegrees() = assertEquals(-1.0, value("cos(180)"), 1e-12)
    @Test fun acosOfMinusOneDegrees() = assertEquals(180.0, value("acos(-1)"), 1e-9)
    @Test fun atanhOfOneIsUndefined() = assertEquals(CalcError.DOMAIN, errorOf("atanh(1)"))
    @Test fun lnOfNegativeIsUndefined() = assertEquals(CalcError.DOMAIN, errorOf("ln(-1)"))
    @Test fun logOfZeroIsUndefined() = assertEquals(CalcError.DOMAIN, errorOf("log(0)"))
    @Test fun squareRootOfZero() = assertEquals(0.0, value("sqrt(0)"), 0.0)
    @Test fun thirdTimesThreeIsOne() = assertEquals(1.0, value("1/3*3"), 1e-12)
    @Test fun negativePercentAddition() = assertEquals(-220.0, value("-200 + 10%"), 1e-9)
    @Test fun fractionalPercentSubtraction() = assertEquals(99.5, value("100 - 0.5%"), 1e-9)
    @Test fun percentMultiplicationIsNotRelativeToLeft() = assertEquals(40.0, value("200 × 20%"), 1e-9)
    @Test fun unicodeMinusAfterPercent() = assertEquals(180.0, value("200 − 10%"), 1e-9)
    @Test fun trailingOperatorDoesNotCrash() = assertEquals(CalcError.INVALID_SYNTAX, errorOf("5×"))
    @Test fun emptyParenthesesAreInvalid() = assertEquals(CalcError.INVALID_SYNTAX, errorOf("()"))
    @Test fun formatExactlyTrillionIsScientific() = assertEquals("1E12", ResultFormatter.format(1e12))
    @Test fun formatBelowTrillionIsPlain() = assertEquals("100000000000", ResultFormatter.format(1e11))
    @Test fun formatNegativeDecimalGrouping() = assertEquals("-1,234.5", ResultFormatter.format(-1234.5, grouping = true))
    @Test fun formatNegativeZeroIsZero() = assertEquals("0", ResultFormatter.format(-0.0))

    // ---- precision handling ----

    @Test fun formatFiveDigitsIsHonoured() = assertEquals("0.33333", ResultFormatter.format(1.0 / 3.0, significantDigits = 5))
    @Test fun formatOneDigit() = assertEquals("0.3", ResultFormatter.format(1.0 / 3.0, significantDigits = 1))
    @Test fun formatTwoDigitsRoundsIntegerPart() = assertEquals("1200", ResultFormatter.format(1234.5, significantDigits = 2))
    @Test fun formatFifteenDigits() = assertEquals("0.333333333333333", ResultFormatter.format(1.0 / 3.0, significantDigits = 15))
    @Test fun formatPrecisionOutOfRangeIsClamped() = assertEquals("0.3", ResultFormatter.format(1.0 / 3.0, significantDigits = 0))
    @Test fun formatSmallValueKeepsTwoDigits() = assertEquals("0.00012", ResultFormatter.format(0.0001234, significantDigits = 2))
}
