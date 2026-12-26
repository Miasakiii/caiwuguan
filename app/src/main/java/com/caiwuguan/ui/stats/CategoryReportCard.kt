package com.caiwuguan.ui.stats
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.model.CategoryStatWithComparison
import com.caiwuguan.ui.common.AmountText
import com.caiwuguan.ui.common.AnimatedAmount
import com.caiwuguan.ui.common.CategoryColors
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.ui.theme.expenseTextColor
import com.caiwuguan.ui.theme.incomeTextColor
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.pie.PieChart
import com.patrykandpatrick.vico.compose.pie.PieChartHost
import com.patrykandpatrick.vico.compose.pie.PieSize
import com.patrykandpatrick.vico.compose.pie.data.PieChartModelProducer
import com.patrykandpatrick.vico.compose.pie.data.pieSeries
import com.patrykandpatrick.vico.compose.pie.rememberPieChart
import kotlin.math.roundToInt
@Composable
fun CategoryReportCard(
    stats: List<CategoryStatWithComparison>,
    modifier: Modifier = Modifier
) {
    if (stats.isEmpty()) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "暂无支出数据",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }
    val totalAmount = stats.sumOf { it.total }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // 环形图
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                // Vico 环形图：自带入场动画、手势与提示
                val modelProducer = remember { PieChartModelProducer() }
                LaunchedEffect(stats) {
                    modelProducer.runTransaction {
                        pieSeries { series(stats.map { it.total.toFloat() }) }
                    }
                }
                PieChartHost(
                    chart = rememberPieChart(
                        sliceProvider = PieChart.SliceProvider.series(
                            stats.map { PieChart.Slice(fill = Fill(CategoryColors.getChartColor(it.category))) }
                        ),
                        innerSize = PieSize.Inner.fixed(120.dp),
                        spacing = 2.dp,
                    ),
                    modelProducer = modelProducer,
                    modifier = Modifier.size(180.dp),
                )
                // 环心叠层：本月总支出
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "总支出",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AnimatedAmount(
                        cents = totalAmount,
                        color = expenseTextColor(),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        autoSize = true
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            // 分类列表
            stats.forEachIndexed { index, stat ->
                CategoryReportItem(stat)
                if (index < stats.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 48.dp),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }
        }
    }
}
@Composable
private fun CategoryReportItem(stat: CategoryStatWithComparison) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 分类图标
        Icon(
            imageVector = Category.getMaterialIcon(stat.category),
            contentDescription = stat.category.displayName,
            tint = CategoryColors.getChartColor(stat.category),
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stat.category.displayName,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${(stat.percentage * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // 环比变化：上涨标红（支出变多）、下降标绿，新增/持平为中性灰
            val change = stat.monthOverMonthChange
            val rateText = stat.monthOverMonthRate?.let { rate ->
                val percentage = "${(rate * 100).roundToInt()}%"
                if (rate > 0) "+$percentage" else percentage
            }
            when {
                stat.previousTotal <= 0L -> ComparisonLabel("新增")
                change == 0L || rateText == null -> ComparisonLabel("与上月持平")
                else -> {
                    val isIncrease = change > 0
                    val changeColor = if (isIncrease) expenseTextColor() else incomeTextColor()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isIncrease) {
                                Icons.AutoMirrored.Outlined.TrendingUp
                            } else {
                                Icons.AutoMirrored.Outlined.TrendingDown
                            },
                            contentDescription = null,
                            tint = changeColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = rateText,
                            style = MaterialTheme.typography.labelSmall,
                            color = changeColor
                        )
                    }
                }
            }
        }
        // 金额
        Column(horizontalAlignment = Alignment.End) {
            AmountText(stat.total, BillType.EXPENSE)
        }
    }
}

@Composable
private fun ComparisonLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
