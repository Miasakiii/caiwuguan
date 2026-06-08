package com.caiwuguan.ui.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.ui.theme.ExpenseRed
import com.caiwuguan.ui.theme.IncomeGreen

@Composable
fun AmountText(amount: Long, type: BillType) {
    val isExpense = type == BillType.EXPENSE
    val sign = if (isExpense) "-" else "+"
    val targetAmount = amount / 100f
    val color = if (isExpense) ExpenseRed else IncomeGreen

    var animatedAmount by remember { mutableFloatStateOf(0f) }
    val animatedValue by animateFloatAsState(
        targetValue = animatedAmount,
        animationSpec = tween(durationMillis = 400),
        label = "amount_animation"
    )

    LaunchedEffect(amount) {
        animatedAmount = targetAmount
    }

    Text(
        text = "$sign¥${String.format("%.2f", animatedValue)}",
        color = color,
        fontWeight = FontWeight.Medium,
        style = MaterialTheme.typography.bodyLarge
    )
}
