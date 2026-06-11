package com.caiwuguan.ui.stats

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.model.CategoryStatWithComparison
import com.caiwuguan.ui.common.AmountText
import com.caiwuguan.ui.common.CategoryColors
import com.caiwuguan.domain.model.BillType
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
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(12.dp),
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
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(12.dp),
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
                var animationPlayed by remember { mutableStateOf(false) }
                val animatedProgress by animateFloatAsState(
                    targetValue = if (animationPlayed) 1f else 0f,
                    animationSpec = androidx.compose.animation.core.tween(
                        durationMillis = 800,
                        easing = androidx.compose.animation.core.FastOutSlowInEasing
                    ),
                    label = "chart_animation"
                )

                LaunchedEffect(stats) {
                    animationPlayed = true
                }

                Canvas(modifier = Modifier.size(180.dp)) {
                    val strokeWidth = 36f
                    val radius = (size.minDimension - strokeWidth) / 2
                    val total = totalAmount.toFloat()
                    if (total <= 0f) return@Canvas

                    var startAngle = -90f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    stats.forEach { stat ->
                        val sweepAngle = (stat.total.toFloat() / total) * 360f * animatedProgress
                        val color = CategoryColors.getChartColor(stat.category)
                        drawArc(
                            color = color,
                            startAngle = startAngle,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            topLeft = Offset(center.x - radius, center.y - radius),
                            size = Size(radius * 2, radius * 2),
                            style = Stroke(width = strokeWidth)
                        )
                        startAngle += sweepAngle
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "支出比例",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AmountText(totalAmount, BillType.EXPENSE)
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
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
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

            // 环比变化
            val hasPrevious = stat.previousTotal > 0
            if (hasPrevious) {
                val isIncrease = stat.monthOverMonthChange > 0
                val changeText = if (isIncrease) "+" else ""
                val changeRateText = stat.monthOverMonthRate?.let { rate ->
                    val rateStr = "${(rate * 100).roundToInt()}%"
                    if (rate > 0) "+$rateStr" else rateStr
                } ?: "新增"

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isIncrease) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                        contentDescription = null,
                        tint = if (isIncrease) Color(0xFFFF3B30) else Color(0xFF34C759),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "$changeRateText",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isIncrease) Color(0xFFFF3B30) else Color(0xFF34C759)
                    )
                }
            } else {
                Text(
                    text = "新增",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 金额
        Column(horizontalAlignment = Alignment.End) {
            AmountText(stat.total, BillType.EXPENSE)
        }
    }
}
