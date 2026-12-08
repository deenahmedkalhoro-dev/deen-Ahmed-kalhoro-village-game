package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AjrakCrimson
import com.example.ui.theme.AjrakIndigo
import com.example.ui.theme.SindhGold
import com.example.ui.theme.WheatCream

/**
 * Geometric Sindhi Ajrak ornamental ribbon painted natively via Canvas.
 */
@Composable
fun AjrakBorderStrip(
    modifier: Modifier = Modifier,
    height: Dp = 14.dp
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val h = size.height
        val w = size.width
        drawRect(color = AjrakIndigo)
        drawLine(SindhGold.copy(alpha = 0.75f), Offset(0f, 1f), Offset(w, 1f), strokeWidth = 1.6f)
        drawLine(SindhGold.copy(alpha = 0.75f), Offset(0f, h - 1f), Offset(w, h - 1f), strokeWidth = 1.6f)

        val tile = h * 1.45f
        var x = 0f
        while (x < w + tile) {
            val cx = x + tile * 0.5f
            val cy = h * 0.5f
            val rx = tile * 0.36f
            val ry = h * 0.36f
            val path = Path().apply {
                moveTo(cx, cy - ry)
                lineTo(cx + rx, cy)
                lineTo(cx, cy + ry)
                lineTo(cx - rx, cy)
                close()
            }
            drawPath(path, color = AjrakCrimson)
            drawCircle(color = WheatCream, radius = h * 0.12f, center = Offset(cx, cy))
            drawCircle(color = SindhGold, radius = h * 0.08f, center = Offset(x, cy))
            x += tile
        }
    }
}

fun speakerAccentColor(speakerId: String): Color = when (speakerId) {
    "ahmed" -> SindhGold
    "ali" -> Color(0xFF5BC5CB)
    "aamir" -> Color(0xFF58B968)
    "ashan" -> Color(0xFFE0535E)
    "doctor" -> Color(0xFF4CC9B0)
    "baag" -> Color(0xFFD99B52)
    "enemy", "boss" -> Color(0xFFFF4D5A)
    else -> Color(0xFFE5C48B)
}
