package com.example.myweatherapp.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

@Composable
fun StepCircleChart(
    sectorCount: Int,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    val strokeWidthDp = 60.dp
    val strokeWidthPx = with(LocalDensity.current) { strokeWidthDp.toPx() }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    val isPreview = LocalInspectionMode.current

    val processedColors = remember(colors, sectorCount) {
        if (colors.isEmpty()) return@remember List(sectorCount) { Color.Gray }
        val result = mutableListOf<Color>()
        for (i in 0 until sectorCount) {
            var color = colors[i % colors.size]
            if (i > 0 && color == result.last()) {
                color = colors[(i + 1) % colors.size]
            }
            result.add(color)
        }
        result
    }

    // Use a starting value of 1f in preview to ensure the chart is visible immediately.
    // In actual app, it starts at 0f and animates to 1f.
    val animProgress = remember { Animatable(if (isPreview) 1f else 0f) }
    LaunchedEffect(sectorCount) {
        animProgress.animateTo(1f, tween(1000))
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(sectorCount) {
                    detectTapGestures { offset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val dx = offset.x - center.x
                        val dy = offset.y - center.y
                        val distance = sqrt(dx * dx + dy * dy)
                        val chartRadius = (min(size.width, size.height) - strokeWidthPx) / 2f

                        if (distance in (chartRadius - strokeWidthPx / 2)..(chartRadius + strokeWidthPx / 2)) {
                            val angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                            var normalizedAngle = (angle - 180f)
                            while (normalizedAngle < 0) normalizedAngle += 360f
                            val index = (normalizedAngle / (360f / sectorCount)).toInt().coerceIn(0, sectorCount - 1)
                            selectedIndex = if (selectedIndex == index) null else index
                        } else {
                            selectedIndex = null
                        }
                    }
                }
        ) {
            val chartRadius = (min(size.width, size.height) - strokeWidthPx) / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val stepAngle = 360f / sectorCount
            val startAngleOffset = 180f

            for (i in 0 until sectorCount) {
                val progress = animProgress.value * 360f
                val sectorStart = i * stepAngle
                if (progress <= sectorStart) continue
                val sweepAngle = if (progress >= (i + 1) * stepAngle) stepAngle else progress - sectorStart

                val baseColor = processedColors[i]
                val drawColor = if (selectedIndex == i) lerp(baseColor, Color.White, 0.4f) else baseColor

                drawArc(
                    color = drawColor,
                    startAngle = startAngleOffset + sectorStart,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidthPx),
                    size = Size(chartRadius * 2, chartRadius * 2),
                    topLeft = Offset(center.x - chartRadius, center.y - chartRadius)
                )
            }

            for (i in 0 until sectorCount) {
                val sectorEndAngle = (i + 1) * stepAngle
                if (animProgress.value * 360f < sectorEndAngle) continue

                val baseColor = processedColors[i]
                val drawColor = if (selectedIndex == i) lerp(baseColor, Color.White, 0.4f) else baseColor

                val endAngleRad = Math.toRadians((startAngleOffset + sectorEndAngle).toDouble())
                val capCenter = Offset(
                    x = center.x + chartRadius * cos(endAngleRad).toFloat(),
                    y = center.y + chartRadius * sin(endAngleRad).toFloat()
                )

                drawCircle(
                    color = drawColor,
                    radius = strokeWidthPx / 2f,
                    center = capCenter
                )
            }
        }

        Text(
            text = sectorCount.toString(),
            style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 44.sp
            )
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun StepCircleChartPreview() {
    MaterialTheme {
        Box(
            modifier = Modifier
                .size(400.dp)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            StepCircleChart(
                sectorCount = 6,
                colors = listOf(
                    Color(0xFF2196F3),
                    Color(0xFF4CAF50),
                    Color(0xFFFFEB3B),
                    Color(0xFF9C27B0),
                    Color(0xFFF44336),
                    Color(0xFF00BCD4)
                ),
                modifier = Modifier.size(300.dp)
            )
        }
    }
}