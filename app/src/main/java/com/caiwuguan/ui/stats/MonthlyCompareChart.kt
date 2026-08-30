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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caiwuguan.domain.model.ChartMode
import com.caiwuguan.domain.model.MonthlySummary
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.patrykandpatrick.vico.core.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.core.common.Fill

private val ExpenseGreen = Color(0xFF34C759)
private val IncomeOrange = Color(0xFFFF9500)
private val BalanceBlue = Color(0xFF007AFF)

@Composable
fun MonthlyCompareChart(
    summaries: List<MonthlySummary>,
    mode: ChartMode,
    onModeChange: (ChartMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(summaries, mode) {
        modelProducer.runTransaction {
            lineSeries {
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

    val lineColors = when (mode) {
        ChartMode.EXPENSE -> listOf(ExpenseGreen)
        ChartMode.INCOME -> listOf(IncomeOrange)
        ChartMode.BALANCE -> listOf(BalanceBlue)
        ChartMode.ALL -> listOf(ExpenseGreen, IncomeOrange)
    }

    val lineLayer = rememberLineCartesianLayer(
        lineProvider = LineCartesianLayer.LineProvider.series(
            lines = lineColors.map { color ->
                LineCartesianLayer.rememberLine(LineCartesianLayer.LineFill.single(Fill(color.toArgb())))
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
                            "¥${(value / 100).toInt()}"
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
                    LegendItem(color = ExpenseGreen, label = "支出")
                    Spacer(Modifier.width(16.dp))
                    LegendItem(color = IncomeOrange, label = "收入")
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
