package com.caiwuguan.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caiwuguan.ui.common.AnimatedAmount
import com.caiwuguan.ui.theme.PrimaryCardBackground
import com.caiwuguan.ui.theme.PrimaryCardOnBackground
import com.caiwuguan.util.AmountFormat

@Composable
fun PrimaryAmountCard(
    label: String,
    amount: Long,
    modifier: Modifier = Modifier,
    monthAmount: Long? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = PrimaryCardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                color = PrimaryCardOnBackground.copy(alpha = 0.5f),
                letterSpacing = 0.3.sp
            )
            Spacer(Modifier.height(8.dp))
            // 金额数字滚动动画：数据变化时旧数字滑出、新数字滑入
            AnimatedAmount(
                cents = amount,
                color = PrimaryCardOnBackground,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 36.sp,
                    lineHeight = 42.sp,
                    letterSpacing = (-0.5).sp
                ),
                autoSize = true,
                minFontSize = 24.sp
            )
            if (monthAmount != null) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "本月已支出 ${AmountFormat.formatWithSymbol(monthAmount)}",
                    fontSize = 12.sp,
                    color = PrimaryCardOnBackground.copy(alpha = 0.45f),
                    letterSpacing = 0.2.sp
                )
            }
        }
    }
}
