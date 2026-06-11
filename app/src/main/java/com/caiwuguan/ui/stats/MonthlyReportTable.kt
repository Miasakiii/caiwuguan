package com.caiwuguan.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caiwuguan.domain.model.MonthlySummary

@Composable
fun MonthlyReportTable(
    summaries: List<MonthlySummary>,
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
            // 表头
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TableHeaderText("月份", Modifier.weight(1f))
                TableHeaderText("收入", Modifier.weight(1.2f))
                TableHeaderText("支出", Modifier.weight(1.2f))
                TableHeaderText("结余", Modifier.weight(1.2f))
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )
            Spacer(Modifier.height(8.dp))

            // 数据行（倒序显示，最近月份在前）
            summaries.sortedByDescending { it.month }.forEach { summary ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TableCellText("${summary.month}月", Modifier.weight(1f), isLabel = true)
                    TableCellText(formatAmount(summary.income), Modifier.weight(1.2f))
                    TableCellText(formatAmount(summary.expense), Modifier.weight(1.2f))
                    TableCellText(
                        formatAmount(summary.balance),
                        Modifier.weight(1.2f),
                        isPositive = summary.balance >= 0
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )
            Spacer(Modifier.height(8.dp))

            // 平均行
            val avgIncome = if (summaries.isNotEmpty()) summaries.sumOf { it.income } / summaries.size else 0L
            val avgExpense = if (summaries.isNotEmpty()) summaries.sumOf { it.expense } / summaries.size else 0L
            val avgBalance = if (summaries.isNotEmpty()) summaries.sumOf { it.balance } / summaries.size else 0L

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TableCellText("平均", Modifier.weight(1f), isLabel = true, isBold = true)
                TableCellText(formatAmount(avgIncome), Modifier.weight(1.2f), isBold = true)
                TableCellText(formatAmount(avgExpense), Modifier.weight(1.2f), isBold = true)
                TableCellText(
                    formatAmount(avgBalance),
                    Modifier.weight(1.2f),
                    isPositive = avgBalance >= 0,
                    isBold = true
                )
            }
        }
    }
}

@Composable
private fun TableHeaderText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

@Composable
private fun TableCellText(
    text: String,
    modifier: Modifier = Modifier,
    isLabel: Boolean = false,
    isPositive: Boolean = true,
    isBold: Boolean = false
) {
    Text(
        text = text,
        style = if (isLabel) {
            MaterialTheme.typography.bodyMedium
        } else {
            MaterialTheme.typography.bodySmall
        },
        fontWeight = if (isBold) FontWeight.SemiBold else FontWeight.Normal,
        color = when {
            isLabel -> MaterialTheme.colorScheme.onSurface
            !isPositive -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.onSurface
        },
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

private fun formatAmount(amount: Long): String {
    return "¥%.2f".format(amount / 100.0)
}
