package com.caiwuguan.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caiwuguan.ui.theme.PrimaryCardBackground
import com.caiwuguan.ui.theme.PrimaryCardOnBackground

@Composable
fun PrimaryAmountCard(
    label: String,
    amount: Long,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryCardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = PrimaryCardOnBackground.copy(alpha = 0.5f),
                letterSpacing = 0.3.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "¥${String.format("%.2f", amount / 100.0)}",
                fontSize = 36.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryCardOnBackground,
                letterSpacing = (-0.5).sp
            )
        }
    }
}
