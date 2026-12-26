package com.caiwuguan.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

// ============================================================
// 财务官 — 月份选择器
//   点页面上的"xxxx年x月"标题弹出；顶部切年份，点任意月份立即选中并关闭。
//   比起只能逐月翻的箭头，看半年前的数据不用点十几次。
// ============================================================

private const val MIN_PICKABLE_YEAR = 2000

@Composable
fun MonthPickerDialog(
    year: Int,
    month: Int,
    onDismiss: () -> Unit,
    onPick: (year: Int, month: Int) -> Unit,
    onJumpToCurrent: () -> Unit
) {
    var shownYear by remember { mutableIntStateOf(year) }
    val now = Calendar.getInstance()
    val currentYear = now.get(Calendar.YEAR)
    val currentMonth = now.get(Calendar.MONTH) + 1
    val isViewingCurrent = year == currentYear && month == currentMonth

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { shownYear -= 1 },
                    enabled = shownYear > MIN_PICKABLE_YEAR
                ) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "上一年")
                }
                Text(
                    text = "${shownYear}年",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(
                    onClick = { shownYear += 1 },
                    enabled = shownYear < currentYear
                ) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = "下一年")
                }
            }
        },
        text = {
            Column(modifier = Modifier.selectableGroup()) {
                (1..12).chunked(4).forEach { rowMonths ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowMonths.forEach { pickerMonth ->
                            val isSelected = shownYear == year && pickerMonth == month
                            val isCurrent = shownYear == currentYear && pickerMonth == currentMonth
                            // 还没到的月份没有数据可看，不允许选
                            val isFuture = shownYear == currentYear && pickerMonth > currentMonth
                            val background = when {
                                isSelected -> MaterialTheme.colorScheme.primary
                                isCurrent -> MaterialTheme.colorScheme.primaryContainer
                                else -> Color.Transparent
                            }
                            val contentColor = when {
                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                isCurrent -> MaterialTheme.colorScheme.onPrimaryContainer
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                            Text(
                                text = "${pickerMonth}月",
                                fontSize = 15.sp,
                                fontWeight = if (isSelected || isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                color = contentColor,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .alpha(if (isFuture) 0.35f else 1f)
                                    .clip(MaterialTheme.shapes.small)
                                    .background(background)
                                    .selectable(
                                        selected = isSelected,
                                        role = Role.RadioButton,
                                        enabled = !isFuture,
                                        onClick = { onPick(shownYear, pickerMonth) }
                                    )
                                    .padding(vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onJumpToCurrent, enabled = !isViewingCurrent) {
                Text("回到本月")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
