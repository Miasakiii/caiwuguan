package com.caiwuguan.ui.stats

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caiwuguan.domain.model.ChartMode
import com.caiwuguan.domain.model.MonthlySummary
import com.caiwuguan.ui.theme.balanceTextColor
import com.caiwuguan.ui.theme.expenseTextColor
import com.caiwuguan.ui.theme.incomeTextColor
import com.caiwuguan.util.AmountFormat
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.lineModel
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.Fill

@Composable
fun MonthlyCompareChart(
    summaries: List<MonthlySummary>,
    mode: ChartMode,
    onModeChange: (ChartMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(summaries, mode) {
        // Vico 3 要求事务内至少一条非空 series,数据未加载时跳过
        if (summaries.isEmpty()) return@LaunchedEffect
        modelProducer.runTransaction {
            lineModel {
                when (mode) {
                    ChartMode.EXPENSE -> series(
                        x = summaries.map { it.month.toFloat() },
                        y = summaries.map { it.expense.toFloat() }
                    )
                    ChartMode.INCOME -> series(
                        x = summaries.map { it.month.toFloat() },
                        y = summaries.map { it.income.toFloat() }
                    )
                    ChartMode.BALANCE -> series(
                        x = summaries.map { it.month.toFloat() },
                        y = summaries.map { it.balance.toFloat() }
                    )
                    ChartMode.ALL -> {
                        series(
                            x = summaries.map { it.month.toFloat() },
                            y = summaries.map { it.expense.toFloat() }
                        )
                        series(
                            x = summaries.map { it.month.toFloat() },
                            y = summaries.map { it.income.toFloat() }
                        )
                    }
                }
            }
        }
    }

    // 语义色与页面其它地方一致：支出红、收入绿、结余琥珀。
    // 浅色模式用深色变体，保证折线在白底上有足够的线条对比度。
    val expenseLine = expenseTextColor()
    val incomeLine = incomeTextColor()
    val balanceLine = balanceTextColor()
    val lineColors = when (mode) {
        ChartMode.EXPENSE -> listOf(expenseLine)
        ChartMode.INCOME -> listOf(incomeLine)
        ChartMode.BALANCE -> listOf(balanceLine)
        ChartMode.ALL -> listOf(expenseLine, incomeLine)
    }

    val lineLayer = rememberLineCartesianLayer(
        lineProvider = LineCartesianLayer.LineProvider.series(
            lines = lineColors.map { color ->
                LineCartesianLayer.rememberLine(LineCartesianLayer.LineFill.single(Fill(color)))
            }
        )
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Vico 折线图：自带 tooltip、手势、入场动画、网格与坐标轴
            CartesianChartHost(
                chart = rememberCartesianChart(
                    lineLayer,
                    startAxis = VerticalAxis.rememberStart(
                        valueFormatter = CartesianValueFormatter { _, value, _ ->
                            // 万元以上的金额用"1.2万"，避免坐标轴标签过长
                            "¥" + AmountFormat.compactYuan(value.toLong())
                        }
                    ),
                    bottomAxis = HorizontalAxis.rememberBottom(
                        valueFormatter = CartesianValueFormatter { _, value, _ ->
                            "${value.toInt()}月"
                        }
                    )
                ),
                modelProducer = modelProducer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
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
            // ALL 模式图例
            if (mode == ChartMode.ALL) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendItem(color = expenseLine, label = "支出")
                    Spacer(Modifier.width(16.dp))
                    LegendItem(color = incomeLine, label = "收入")
                }
            }
        }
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
