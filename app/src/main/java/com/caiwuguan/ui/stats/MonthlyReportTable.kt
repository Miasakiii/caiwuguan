package com.caiwuguan.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.caiwuguan.domain.model.MonthlySummary
import com.caiwuguan.ui.common.AnimatedAmount

/**
 * 月报表：全年各月收支结余 + 平均行。
 * [selectedMonth]（1-12）对应的行加粗，方便在一整年的数据里定位当前查看的月份。
 */
@Composable
fun MonthlyReportTable(
    summaries: List<MonthlySummary>,
    modifier: Modifier = Modifier,
    selectedMonth: Int? = null
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = MaterialTheme.shapes.large,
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
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Spacer(Modifier.height(4.dp))
            // 数据行（倒序显示，最近月份在前）
            summaries.sortedByDescending { it.month }.forEach { summary ->
                val isSelected = summary.month == selectedMonth
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TableCellText("${summary.month}月", Modifier.weight(1f), isLabel = true, isBold = isSelected)
                    TableCellAmount(summary.income, Modifier.weight(1.2f), isBold = isSelected)
                    TableCellAmount(summary.expense, Modifier.weight(1.2f), isBold = isSelected)
                    TableCellAmount(
                        summary.balance,
                        Modifier.weight(1.2f),
                        isNegative = summary.balance < 0,
                        isBold = isSelected
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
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
                TableCellAmount(avgIncome, Modifier.weight(1.2f), isBold = true)
                TableCellAmount(avgExpense, Modifier.weight(1.2f), isBold = true)
                TableCellAmount(avgBalance, Modifier.weight(1.2f), isNegative = avgBalance < 0, isBold = true)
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
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

/** 金额单元格：放不下时自动缩小字号，避免大金额折行 */
@Composable
private fun TableCellAmount(
    cents: Long,
    modifier: Modifier = Modifier,
    isNegative: Boolean = false,
    isBold: Boolean = false
) {
    AnimatedAmount(
        cents = cents,
        // 负数结余由格式化函数输出为 "-¥1.00"，与账单行的符号位置一致
        prefix = "¥",
        color = if (isNegative) MaterialTheme.colorScheme.error else Color.Unspecified,
        style = MaterialTheme.typography.bodySmall.copy(
            fontWeight = if (isBold) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center
        ),
        autoSize = true,
        modifier = modifier.fillMaxWidth()
    )
}
