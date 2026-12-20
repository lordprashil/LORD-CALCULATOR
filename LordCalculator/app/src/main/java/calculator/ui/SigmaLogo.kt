package calculator.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import calculator.theme.LordTheme

/**
 * In-app Σ mark. Geometry matches res/drawable/ic_logo_sigma.xml and the
 * launcher foreground so the in-app mark and app icon are the same shape.
 * Source coordinates live in a 108-unit space: the glyph spans x 42..70, y 36..72.
 */
@Composable
fun SigmaLogo(modifier: Modifier = Modifier, color: Color = LordTheme.colors.accent) {
    Canvas(modifier) {
        val unit = minOf(size.width / 34f, size.height / 42f)
        val originX = (size.width - 28f * unit) / 2f
        val originY = (size.height - 36f * unit) / 2f

        fun px(v: Float) = originX + (v - 42f) * unit
        fun py(v: Float) = originY + (v - 36f) * unit

        val path = Path().apply {
            moveTo(px(70f), py(36f))
            lineTo(px(42f), py(36f))
            lineTo(px(56f), py(54f))
            lineTo(px(42f), py(72f))
            lineTo(px(70f), py(72f))
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 6f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
