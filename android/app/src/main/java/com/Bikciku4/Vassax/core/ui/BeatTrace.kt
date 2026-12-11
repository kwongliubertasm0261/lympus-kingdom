package com.Bikciku4.Vassax.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.Bikciku4.Vassax.core.theme.LightGold
import com.Bikciku4.Vassax.core.theme.StoneDot
import com.Bikciku4.Vassax.core.theme.TempleGold
import com.Bikciku4.Vassax.domain.model.TraceStyle

data class TraceSeries(
    val routeBeats: Int,
    val openWeights: List<Int>,
    val color: Color,
    val alpha: Float = 1f
)

private const val ROUTE_LEVEL = 0.40f
private const val GATE_LEVEL = 0.70f
private const val RETURN_LEVEL = 1f

@Composable
fun BeatTrace(
    series: List<TraceSeries>,
    maxBeats: Int,
    style: TraceStyle,
    modifier: Modifier = Modifier,
    playheadBeat: Int = -1
) {
    Canvas(modifier = modifier) {
        val slots = maxBeats.coerceAtLeast(4)
        val step = size.width / slots
        var tick = 0
        while (tick <= slots) {
            val x = tick * step
            drawLine(
                color = StoneDot,
                start = Offset(x, size.height),
                end = Offset(x, size.height - size.height * 0.12f),
                strokeWidth = 1f
            )
            tick += 1
        }
        drawLine(
            color = StoneDot,
            start = Offset(0f, size.height - 0.5f),
            end = Offset(size.width, size.height - 0.5f),
            strokeWidth = 1f
        )
        for (entry in series) {
            val levels = levelsOf(entry, slots)
            if (style == TraceStyle.BARS) {
                drawBars(levels, entry, step)
            } else {
                drawWave(levels, entry, step)
            }
        }
        if (playheadBeat >= 0) {
            val x = (playheadBeat.coerceAtMost(slots)) * step
            drawLine(
                color = Color(0xFFF7F2E4),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 2.5f
            )
        }
    }
}

private fun levelsOf(entry: TraceSeries, slots: Int): FloatArray {
    val levels = FloatArray(slots + 1)
    var index = 0
    while (index < entry.routeBeats && index < levels.size) {
        levels[index] = ROUTE_LEVEL
        index += 1
    }
    for (weight in entry.openWeights) {
        var taken = 0
        while (taken < weight && index < levels.size) {
            levels[index] = GATE_LEVEL
            index += 1
            taken += 1
        }
    }
    if (index < levels.size) levels[index] = RETURN_LEVEL
    return levels
}

private fun DrawScope.drawBars(levels: FloatArray, entry: TraceSeries, step: Float) {
    val barWidth = (step * 0.46f).coerceAtLeast(1.6f)
    for (i in levels.indices) {
        val level = levels[i]
        if (level <= 0f) continue
        val isReturn = level >= RETURN_LEVEL
        val color = when {
            isReturn -> LightGold
            level >= GATE_LEVEL -> TempleGold
            else -> entry.color
        }
        val x = i * step + step / 2f
        val top = size.height * (1f - level * 0.86f)
        drawLine(
            color = color.copy(alpha = entry.alpha),
            start = Offset(x, size.height - 1f),
            end = Offset(x, top),
            strokeWidth = if (isReturn) barWidth * 1.3f else barWidth
        )
    }
}

private fun DrawScope.drawWave(levels: FloatArray, entry: TraceSeries, step: Float) {
    val path = Path()
    var started = false
    for (i in levels.indices) {
        val level = levels[i]
        val x = i * step + step / 2f
        val y = size.height * (1f - level * 0.86f)
        if (!started) {
            path.moveTo(x, y)
            started = true
        } else {
            path.lineTo(x, y)
        }
    }
    if (started) {
        drawPath(
            path = path,
            color = entry.color.copy(alpha = entry.alpha),
            style = Stroke(width = 3f)
        )
    }
    for (i in levels.indices) {
        if (levels[i] >= RETURN_LEVEL) {
            val x = i * step + step / 2f
            drawCircle(
                color = LightGold.copy(alpha = entry.alpha),
                radius = 4f,
                center = Offset(x, size.height * (1f - RETURN_LEVEL * 0.86f))
            )
        }
    }
}
