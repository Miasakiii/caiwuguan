package com.caiwuguan.ui.stats

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caiwuguan.domain.model.ChartMode
import com.caiwuguan.domain.model.MonthlySummary

@Composable
fun MonthlyCompareChart(
    summaries: List<MonthlySummary>,
    mode: ChartMode,
    onModeChange: (ChartMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // 折线图
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                var canvasWidth by remember { mutableStateOf(0f) }
                var canvasHeight by remember { mutableStateOf(0f) }

                val animationProgress by animateFloatAsState(
                    targetValue = 1f,
                    animationSpec = androidx.compose.animation.core.tween(1000),
                    label = "line_chart_anim"
                )

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .onSizeChanged { size ->
                            canvasWidth = size.width.toFloat()
                            canvasHeight = size.height.toFloat()
                        }
                ) {
                    if (summaries.isEmpty() || canvasWidth <= 0f || canvasHeight <= 0f) return@Canvas

                    val paddingLeft = 32f
                    val paddingRight = 16f
                    val paddingTop = 16f
                    val paddingBottom = 24f
                    val chartWidth = canvasWidth - paddingLeft - paddingRight
                    val chartHeight = canvasHeight - paddingTop - paddingBottom

                    // 计算最大值
                    val maxValue = when (mode) {
                        ChartMode.EXPENSE -> summaries.maxOfOrNull { it.expense } ?: 1L
                        ChartMode.INCOME -> summaries.maxOfOrNull { it.income } ?: 1L
                        ChartMode.BALANCE -> summaries.maxOfOrNull { kotlin.math.abs(it.balance) } ?: 1L
                        ChartMode.ALL -> {
                            val maxE = summaries.maxOfOrNull { it.expense } ?: 0L
                            val maxI = summaries.maxOfOrNull { it.income } ?: 0L
                            val maxB = summaries.maxOfOrNull { kotlin.math.abs(it.balance) } ?: 0L
                            maxOf(maxE, maxI, maxB).coerceAtLeast(1L)
                        }
                    }

                    // 绘制网格线
                    val gridLines = 4
                    for (i in 0..gridLines) {
                        val y = paddingTop + chartHeight * i / gridLines
                        drawLine(
                            color = Color.Gray.copy(alpha = 0.15f),
                            start = Offset(paddingLeft, y),
                            end = Offset(canvasWidth - paddingRight, y),
                            strokeWidth = 1f
                        )
                    }

                    // X轴标签
                    val xStep = chartWidth / (summaries.size - 1).coerceAtLeast(1)
                    summaries.forEachIndexed { index, summary ->
                        val x = paddingLeft + index * xStep
                        // 只显示奇数月份或每两个月显示一次，避免拥挤
                        if (summaries.size <= 6 || index % 2 == 0 || index == summaries.size - 1) {
                            // 这里用drawCircle代替文字，因为drawContext中文字比较麻烦
                            // 实际月份标签在下方用Compose Text显示
                        }
                    }

                    // 绘制数据线
                    when (mode) {
                        ChartMode.EXPENSE -> drawLineSeries(
                            summaries, { it.expense }, maxValue,
                            paddingLeft, paddingTop, chartWidth, chartHeight,
                            Color(0xFF34C759), animationProgress, true
                        )
                        ChartMode.INCOME -> drawLineSeries(
                            summaries, { it.income }, maxValue,
                            paddingLeft, paddingTop, chartWidth, chartHeight,
                            Color(0xFFFF9500), animationProgress, true
                        )
                        ChartMode.BALANCE -> drawLineSeries(
                            summaries, { it.balance }, maxValue,
                            paddingLeft, paddingTop, chartWidth, chartHeight,
                            Color(0xFF007AFF), animationProgress, false
                        )
                        ChartMode.ALL -> {
                            drawLineSeries(
                                summaries, { it.expense }, maxValue,
                                paddingLeft, paddingTop, chartWidth, chartHeight,
                                Color(0xFF34C759), animationProgress, true
                            )
                            drawLineSeries(
                                summaries, { it.income }, maxValue,
                                paddingLeft, paddingTop, chartWidth, chartHeight,
                                Color(0xFFFF9500), animationProgress, true
                            )
                        }
                    }
                }
            }

            // X轴月份标签
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                summaries.forEachIndexed { index, summary ->
                    if (summaries.size <= 6 || index % 2 == 0 || index == summaries.size - 1) {
                        Text(
                            text = "${summary.month}月",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // 模式切换按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val modes = listOf(
                    ChartMode.EXPENSE to "支出",
                    ChartMode.INCOME to "收入",
                    ChartMode.BALANCE to "结余",
                    ChartMode.ALL to "全部"
                )
                modes.forEach { (m, label) ->
                    val selected = mode == m
                    FilterChip(
                        selected = selected,
                        onClick = { onModeChange(m) },
                        label = {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 11.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.height(32.dp)
                    )
                }
            }

            // ALL模式图例
            if (mode == ChartMode.ALL) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendItem(color = Color(0xFF34C759), label = "支出")
                    Spacer(Modifier.width(16.dp))
                    LegendItem(color = Color(0xFFFF9500), label = "收入")
                }
            }
        }
    }
}

private fun DrawScope.drawLineSeries(
    summaries: List<MonthlySummary>,
    valueExtractor: (MonthlySummary) -> Long,
    maxValue: Long,
    paddingLeft: Float,
    paddingTop: Float,
    chartWidth: Float,
    chartHeight: Float,
    color: Color,
    animationProgress: Float,
    fillArea: Boolean
) {
    if (summaries.size < 2) return

    val xStep = chartWidth / (summaries.size - 1)

    val points = summaries.mapIndexed { index, summary ->
        val x = paddingLeft + index * xStep
        val value = valueExtractor(summary).toFloat()
        val normalizedValue = if (maxValue > 0) value / maxValue else 0f
        val y = paddingTop + chartHeight * (1f - normalizedValue * animationProgress)
        Offset(x, y)
    }

    // 绘制面积填充
    if (fillArea) {
        val fillPath = Path().apply {
            moveTo(points.first().x, paddingTop + chartHeight)
            points.forEach { lineTo(it.x, it.y) }
            lineTo(points.last().x, paddingTop + chartHeight)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(color.copy(alpha = 0.2f), color.copy(alpha = 0.0f)),
                startY = paddingTop,
                endY = paddingTop + chartHeight
            )
        )
    }

    // 绘制折线
    val linePath = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            // 简单直线连接
            lineTo(points[i].x, points[i].y)
        }
    }
    drawPath(
        path = linePath,
        color = color,
        style = Stroke(width = 2.5f, cap = StrokeCap.Round)
    )

    // 绘制数据点
    points.forEach { point ->
        drawCircle(
            color = color,
            radius = 3.5f,
            center = point
        )
        drawCircle(
            color = Color.White,
            radius = 1.5f,
            center = point
        )
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
