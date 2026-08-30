package com.caiwuguan.ui.common

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SummaryMiniCard(
    label: String,
    amount: Long,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp)
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = textColor.copy(alpha = 0.7f),
                letterSpacing = 0.2.sp
            )
            // 金额数字滚动动画（与首页 hero 卡一致）
            AnimatedContent(
                targetState = amount,
                transitionSpec = {
                    (slideInVertically(initialOffsetY = { it / 3 }) + fadeIn())
                        .togetherWith(slideOutVertically(targetOffsetY = { -it / 3 }) + fadeOut())
                },
                label = "mini_amount"
            ) { value ->
                Text(
                    text = "¥${String.format("%.2f", value / 100.0)}",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor,
                    letterSpacing = (-0.2).sp
                )
            }
        }
    }
}
