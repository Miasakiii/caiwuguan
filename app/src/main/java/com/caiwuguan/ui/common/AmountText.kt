package com.caiwuguan.ui.common

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.takeOrElse
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.ui.theme.expenseTextColor
import com.caiwuguan.ui.theme.incomeTextColor
import com.caiwuguan.util.AmountFormat

// ============================================================
// 财务官 — 金额文本
//   - AnimatedAmount：数值变化时旧值滑出、新值滑入（变大从下往上，变小从上往下）
//   - 首帧直接显示真实值，列表行滚入视口时不会从 0 开始数
//   - AmountText：账单行用的带符号版本（支出 "-¥" 红 / 收入 "+¥" 绿）
// ============================================================

/**
 * 带滚动动画的金额文本，[cents] 单位为分。
 * [autoSize] 为 true 时宽度放不下会自动缩小字号到 [minFontSize]（三等分小卡等窄容器用）。
 */
@Composable
fun AnimatedAmount(
    cents: Long,
    modifier: Modifier = Modifier,
    prefix: String = "¥",
    color: Color = Color.Unspecified,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    autoSize: Boolean = false,
    minFontSize: TextUnit = 11.sp
) {
    // 与 material Text 一致：未指定颜色时依次回退到样式色、当前内容色
    val textColor = color.takeOrElse { style.color.takeOrElse { LocalContentColor.current } }
    val autoSizeSpec = if (autoSize) {
        TextAutoSize.StepBased(
            minFontSize = minFontSize,
            maxFontSize = style.fontSize.takeOrElse { 14.sp },
            stepSize = 0.5.sp
        )
    } else {
        null
    }
    AnimatedContent(
        targetState = cents,
        transitionSpec = {
            // 数值变大：新值自下而上；数值变小：新值自上而下
            val rising = targetState > initialState
            val enter = slideInVertically(tween(300)) { if (rising) it / 3 else -it / 3 } +
                fadeIn(tween(300))
            val exit = slideOutVertically(tween(300)) { if (rising) -it / 3 else it / 3 } +
                fadeOut(tween(300))
            // 位数变化时容器不裁切新旧文本
            (enter.togetherWith(exit)).using(SizeTransform(clip = false))
        },
        modifier = modifier,
        label = "animated_amount"
    ) { value ->
        BasicText(
            text = AmountFormat.formatWithSymbol(value, prefix),
            style = style.copy(color = textColor),
            autoSize = autoSizeSpec,
            maxLines = 1
        )
    }
}

/** 账单金额：支出 "-¥35.00" 红色，收入 "+¥35.00" 绿色 */
@Composable
fun AmountText(amount: Long, type: BillType, modifier: Modifier = Modifier) {
    val isExpense = type == BillType.EXPENSE
    AnimatedAmount(
        cents = amount,
        modifier = modifier,
        prefix = if (isExpense) "-¥" else "+¥",
        color = if (isExpense) expenseTextColor() else incomeTextColor(),
        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
    )
}
