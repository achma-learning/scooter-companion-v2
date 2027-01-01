package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

private val SignRed = Color(0xFFC8102E)
private val SignBlue = Color(0xFF0B5CAD)
private val SignYellow = Color(0xFFFFC72C)
private val SignBlack = Color(0xFF1A1A1A)
private val LampOff = Color(0xFF3A3F45)

/** Every sign this file can draw; PermisTest checks the question bank against it. */
val drawableSigns: Set<String> = setOf(
    "stop", "yield", "danger", "danger_temp", "no_entry", "speed_60", "end_all", "mandatory", "priority_road",
    "light_red", "light_yellow", "light_green", "light_red_blink", "line_solid", "line_mixed"
)

/** Road signs and lights drawn in code: sharp at any size, and no picture to license. */
@Composable
fun RoadSign(code: String, modifier: Modifier = Modifier, size: Dp = 120.dp) {
    val measurer = rememberTextMeasurer()
    Canvas(modifier = modifier.size(size)) {
        when (code) {
            "stop" -> {
                drawPath(polygon(8, this.size.minDimension / 2, 22.5f), SignRed)
                drawPath(polygon(8, this.size.minDimension * 0.46f, 22.5f), Color.White, style = Stroke(this.size.minDimension * 0.03f))
                label(measurer, "STOP", 0.25f, Color.White)
            }
            "yield" -> triangle(up = false, fill = Color.White)
            "danger" -> { triangle(up = true, fill = Color.White); exclamation() }
            "danger_temp" -> { triangle(up = true, fill = SignYellow); exclamation() }
            "no_entry" -> {
                drawCircle(SignRed)
                val w = this.size.width
                drawRect(Color.White, Offset(w * 0.18f, w * 0.41f), Size(w * 0.64f, w * 0.18f))
            }
            "speed_60" -> {
                drawCircle(SignRed)
                drawCircle(Color.White, this.size.minDimension * 0.38f)
                label(measurer, "60", 0.4f, SignBlack)
            }
            "end_all" -> {
                drawCircle(SignBlack)
                drawCircle(Color.White, this.size.minDimension * 0.47f)
                val w = this.size.width
                listOf(-0.08f, 0f, 0.08f).forEach { d ->
                    drawLine(SignBlack, Offset(w * (0.2f + d), w * (0.8f + d)), Offset(w * (0.8f + d), w * (0.2f + d)), w * 0.035f)
                }
            }
            "mandatory" -> {
                drawCircle(SignBlue)
                val w = this.size.width
                drawLine(Color.White, Offset(w * 0.22f, w * 0.5f), Offset(w * 0.66f, w * 0.5f), w * 0.12f)
                drawPath(Path().apply { moveTo(w * 0.58f, w * 0.27f); lineTo(w * 0.82f, w * 0.5f); lineTo(w * 0.58f, w * 0.73f); close() }, Color.White)
            }
            "priority_road" -> {
                val r = this.size.minDimension / 2
                drawPath(polygon(4, r, 0f), SignBlack)
                drawPath(polygon(4, r * 0.96f, 0f), Color.White)
                drawPath(polygon(4, r * 0.66f, 0f), SignYellow)
            }
            "light_red" -> lights(SignRed, LampOff, LampOff)
            "light_yellow" -> lights(LampOff, SignYellow, LampOff)
            "light_green" -> lights(LampOff, LampOff, Color(0xFF19A65B))
            "light_red_blink" -> {
                val w = this.size.width
                drawRoundRect(SignBlack, Offset(0f, w * 0.25f), Size(w, w * 0.5f), CornerRadius(w * 0.1f))
                drawCircle(SignRed, w * 0.17f, Offset(w * 0.27f, w * 0.5f))
                drawCircle(LampOff, w * 0.17f, Offset(w * 0.73f, w * 0.5f))
            }
            "line_solid" -> road(solidLeft = true, dashedRight = false)
            "line_mixed" -> road(solidLeft = true, dashedRight = true)
        }
    }
}

private fun DrawScope.polygon(sides: Int, radius: Float, startDegrees: Float): Path = Path().apply {
    repeat(sides) { i ->
        val a = Math.toRadians((startDegrees + i * 360f / sides).toDouble())
        val x = center.x + radius * cos(a).toFloat()
        val y = center.y + radius * sin(a).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun DrawScope.triangle(up: Boolean, fill: Color) {
    val w = size.width
    val stroke = w * 0.11f
    val (tip, base) = if (up) 0.12f to 0.88f else 0.88f to 0.12f
    val path = Path().apply {
        moveTo(w * 0.5f, w * tip)
        lineTo(w * 0.93f, w * base)
        lineTo(w * 0.07f, w * base)
        close()
    }
    drawPath(path, fill)
    drawPath(path, SignRed, style = Stroke(stroke, join = StrokeJoin.Round))
}

private fun DrawScope.exclamation() {
    val w = size.width
    drawLine(SignBlack, Offset(w * 0.5f, w * 0.4f), Offset(w * 0.5f, w * 0.63f), w * 0.07f, StrokeCap.Round)
    drawCircle(SignBlack, w * 0.045f, Offset(w * 0.5f, w * 0.75f))
}

private fun DrawScope.lights(red: Color, yellow: Color, green: Color) {
    val w = size.width
    drawRoundRect(SignBlack, Offset(w * 0.3f, 0f), Size(w * 0.4f, w), CornerRadius(w * 0.1f))
    listOf(red, yellow, green).forEachIndexed { i, color ->
        drawCircle(color, w * 0.13f, Offset(w * 0.5f, w * (0.19f + i * 0.31f)))
    }
}

/** Seen by the rider, who is always in the right-hand lane. */
private fun DrawScope.road(solidLeft: Boolean, dashedRight: Boolean) {
    val w = size.width
    drawRect(Color(0xFF5B6168))
    val left = if (dashedRight) 0.45f else 0.5f
    if (solidLeft) drawLine(Color.White, Offset(w * left, 0f), Offset(w * left, w), w * 0.035f)
    if (dashedRight) {
        repeat(4) { i ->
            drawLine(Color.White, Offset(w * 0.55f, w * (0.03f + i * 0.26f)), Offset(w * 0.55f, w * (0.17f + i * 0.26f)), w * 0.035f)
        }
    }
    // Up arrow: you are here, going this way.
    val x = w * 0.78f
    drawLine(SignYellow, Offset(x, w * 0.9f), Offset(x, w * 0.66f), w * 0.05f, StrokeCap.Round)
    drawPath(Path().apply { moveTo(x - w * 0.09f, w * 0.68f); lineTo(x + w * 0.09f, w * 0.68f); lineTo(x, w * 0.53f); close() }, SignYellow)
}

private fun DrawScope.label(measurer: TextMeasurer, text: String, heightFraction: Float, color: Color) {
    val style = TextStyle(color = color, fontSize = (size.height * heightFraction / density / fontScale).sp, fontWeight = FontWeight.Black)
    val layout = measurer.measure(text, style, softWrap = false)
    drawText(layout, topLeft = Offset(center.x - layout.size.width / 2f, center.y - layout.size.height / 2f))
}
