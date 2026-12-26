@file:OptIn(ExperimentalMaterial3Api::class)

package com.caiwuguan.ui.bill

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.model.Category
import com.caiwuguan.ui.common.SegmentedControl
import com.caiwuguan.ui.theme.AppShapes
import com.caiwuguan.util.DateUtils
import java.math.BigDecimal

// ============================================================
// 财务官 — 记账表单（记账页 / 编辑账单页共用）
//
//   - BillForm：收支切换 → 金额 → 分类 → 商户/日期/备注，两个页面同一套样式
//   - 日期只改"哪一天"，保留账单原有的时间（DatePicker 返回的是 UTC 零点）
//   - 分类格子用 selectable 语义，读屏能读出"已选中"
//   - FormCard / FormTextFieldRow 等小件对模板编辑页开放复用
// ============================================================

/** 金额输入过滤：只留数字和一个小数点，最多两位小数 */
internal fun sanitizeAmountInput(raw: String): String {
    val cleaned = StringBuilder()
    var dotSeen = false
    var decimals = 0
    for (ch in raw) {
        when {
            ch.isDigit() -> {
                if (dotSeen) {
                    if (decimals == 2) continue
                    decimals++
                }
                cleaned.append(ch)
            }
            ch == '.' && !dotSeen -> {
                // 以 "." 开头时补成 "0."
                if (cleaned.isEmpty()) cleaned.append('0')
                dotSeen = true
                cleaned.append(ch)
            }
        }
    }
    return cleaned.toString()
}

/** 金额输入框内容是否为有效的正数金额（元）；有效时返回换算后的分 */
internal fun String.toValidCents(): Long? {
    val cents = toBigDecimalOrNull()?.movePointRight(2)?.toLong() ?: return null
    return if (cents > 0) cents else null
}

/** 分 → 金额输入框用的纯数字串（"35.00"，不带千分位，可被 BigDecimal 解析） */
internal fun centsToInput(cents: Long): String = BigDecimal.valueOf(cents, 2).toPlainString()

/**
 * 记账 / 编辑账单共用的表单主体。
 * [onDateChange] 收到的是 DatePicker 的原始返回值（UTC 零点毫秒），由调用方决定如何套用到账单上。
 */
@Composable
internal fun BillForm(
    amount: String,
    type: BillType,
    category: Category,
    merchant: String,
    note: String,
    timestamp: Long,
    onAmountChange: (String) -> Unit,
    onToggleType: () -> Unit,
    onCategoryChange: (Category) -> Unit,
    onMerchantChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onDateChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
    topContent: (@Composable () -> Unit)? = null
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        topContent?.invoke()

        // 收入/支出
        SegmentedControl(
            options = listOf("支出", "收入"),
            selectedIndex = if (type == BillType.EXPENSE) 0 else 1,
            onSelect = { index ->
                val wantExpense = index == 0
                if (wantExpense != (type == BillType.EXPENSE)) onToggleType()
            },
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(20.dp))

        // 金额
        FormCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "¥",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(8.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = onAmountChange,
                    placeholder = {
                        Text(
                            text = "0.00",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        cursorColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }
        Spacer(Modifier.height(24.dp))

        // 分类
        FormSectionLabel("分类")
        FormCard {
            CategoryGrid(selected = category, onSelect = onCategoryChange)
        }
        Spacer(Modifier.height(24.dp))

        // 商户 / 日期 / 备注
        FormCard {
            FormTextFieldRow(
                label = "商户",
                value = merchant,
                onValueChange = onMerchantChange,
                placeholder = "选填"
            )
            FormDivider()
            FormDateRow(timestamp = timestamp, onClick = { showDatePicker = true })
            FormDivider()
            FormTextFieldRow(
                label = "备注",
                value = note,
                onValueChange = onNoteChange,
                placeholder = "选填",
                singleLine = false
            )
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.toPickerMillis(timestamp)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let(onDateChange)
                    showDatePicker = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("取消") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

/** 分类格子：等宽 5 列铺满卡片，选中项有淡色底 */
@Composable
internal fun CategoryGrid(
    selected: Category,
    onSelect: (Category) -> Unit,
    modifier: Modifier = Modifier,
    categories: List<Category> = Category.entries
) {
    val hapticFeedback = LocalHapticFeedback.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup()
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        categories.chunked(CATEGORY_COLUMNS).forEach { rowCategories ->
            Row(modifier = Modifier.fillMaxWidth()) {
                rowCategories.forEach { item ->
                    CategoryCell(
                        category = item,
                        isSelected = item == selected,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(item)
                        }
                    )
                }
                repeat(CATEGORY_COLUMNS - rowCategories.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private const val CATEGORY_COLUMNS = 5

@Composable
private fun CategoryCell(
    category: Category,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(
        modifier = modifier
            .padding(2.dp)
            .clip(MaterialTheme.shapes.small)
            .background(
                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.Transparent
            )
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Category.getMaterialIcon(category),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = category.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1
        )
    }
}

/** 主操作按钮（保存）：设计系统里按钮统一用胶囊形 */
@Composable
internal fun PrimaryActionButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = AppShapes.Pill,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
            disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/** 危险操作按钮（删除账单）：描边样式，避免和主操作抢视觉 */
@Composable
internal fun DestructiveActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = AppShapes.Pill,
        // 主题的 outline 是发丝线色，在页面底色上看不见描边，这里用错误色的半透明描边
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/** 表单分组标题（"分类"这类小标签） */
@Composable
internal fun FormSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp, letterSpacing = 0.5.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 36.dp, vertical = 8.dp)
    )
}

/** 表单分组卡片：白底、11dp 圆角、左右 20dp 边距 */
@Composable
internal fun FormCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column {
            content()
        }
    }
}

/** iOS 分组列表式的输入行：左侧固定宽度标签 + 无边框输入框 */
@Composable
internal fun FormTextFieldRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.width(60.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                )
            },
            singleLine = singleLine,
            visualTransformation = visualTransformation,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Composable
private fun FormDateRow(timestamp: Long, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "日期",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.width(60.dp)
        )
        Spacer(Modifier.width(16.dp))
        // 与输入框行等高（56dp），保证三行的基线对齐
        Row(
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .clip(MaterialTheme.shapes.extraSmall)
                .clickable(onClick = onClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = DateUtils.formatFriendlyDate(timestamp),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Outlined.EditCalendar,
                contentDescription = "选择日期",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
internal fun FormDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 76.dp),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
}
