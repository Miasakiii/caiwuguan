package com.caiwuguan.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.caiwuguan.data.db.dao.DailyAmount
import com.caiwuguan.util.AmountFormat
import java.time.LocalDate

// ============================================================
// 财务官 — 消费热力图（手写 Canvas 之外的轻量网格实现）
//   - 周一开头（符合国内日历习惯），格子颜色随主题：
//     无支出的格子浅色模式为浅灰、深色模式为深灰，日期数字在两种模式下都可读
//   - 点某一天在下方显示当天支出
// ============================================================

@Composable
fun HeatmapCalendar(
    year: Int,
    month: Int,
    dailyExpenses: List<DailyAmount>,
    onDayClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    selectedDay: Int? = null
) {
    val expenseMap = dailyExpenses.associate { it.day to it.totalAmount }
    val maxExpense = dailyExpenses.maxOfOrNull { it.totalAmount } ?: 1L

    val firstDay = LocalDate.of(year, month, 1)
    val daysInMonth = firstDay.lengthOfMonth()
    // 周一为第一列：Monday=1 → 偏移 0
    val leadingEmptyCells = firstDay.dayOfWeek.value - 1
    val rows = (leadingEmptyCells + daysInMonth + 6) / 7

    Column(modifier = modifier.fillMaxWidth()) {
        // 星期头部
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("一", "二", "三", "四", "五", "六", "日").forEach { dayName ->
                Text(
                    text = dayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        for (row in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (col in 0..6) {
                    val day = row * 7 + col - leadingEmptyCells + 1
                    if (day in 1..daysInMonth) {
                        val expense = expenseMap[day] ?: 0L
                        val intensity = if (maxExpense > 0) {
                            (expense.toFloat() / maxExpense).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        val cellShape = RoundedCornerShape(5.dp)
                        val description = "${month}月${day}日，" +
                            if (expense > 0) "支出 ${AmountFormat.formatWithSymbol(expense)}" else "没有支出"
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(2.dp)
                                .clip(cellShape)
                                .background(heatColor(intensity))
                                .then(
                                    if (day == selectedDay) {
                                        Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, cellShape)
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { onDayClick(day) }
                                .semantics { contentDescription = description },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = cellTextColor(intensity, MaterialTheme.colorScheme.onSurface)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f).aspectRatio(1f).padding(2.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 选中某天时显示当天支出，否则提示可点选
            Text(
                text = if (selectedDay != null) {
                    val amount = expenseMap[selectedDay] ?: 0L
                    "${month}月${selectedDay}日 · " +
                        if (amount > 0) "支出 ${AmountFormat.formatWithSymbol(amount)}" else "没有支出"
                } else {
                    "点击日期查看当天支出"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "少",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                for (i in 0..4) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 1.dp)
                            .size(12.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(heatColor(i / 4f))
                    )
                }
                Text(
                    text = "多",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** 无支出的格子：浅色模式用比白底深一档的灰，深色模式用深灰 */
private val HeatEmptyLight = Color(0xFFE5E5EA)
private val HeatEmptyDark = Color(0xFF2C2C2E)

/** 浅绿格子上的深色数字：深浅色模式下都压得住 */
private val InkOnLightCell = Color(0xFF1C1C1E)

@Composable
private fun heatColor(intensity: Float): Color {
    if (intensity <= 0f) {
        return if (isSystemInDarkTheme()) HeatEmptyDark else HeatEmptyLight
    }
    return when {
        intensity < 0.25f -> Color(0xFFB8E6C2)      // 浅绿
        intensity < 0.5f -> Color(0xFF6CD486)       // 中绿
        intensity < 0.75f -> Color(0xFF34C759)      // iOS 绿
        else -> Color(0xFF1B8A3A)                   // 深绿
    }
}

private fun cellTextColor(intensity: Float, onSurface: Color): Color = when {
    intensity <= 0f -> onSurface          // 空格子颜色随主题，数字也随主题
    intensity > 0.5f -> Color.White       // 深绿底上用白字
    else -> InkOnLightCell                // 浅绿底上用深字
}
