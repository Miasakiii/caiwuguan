package com.caiwuguan.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.caiwuguan.domain.model.StatsOverview
import com.caiwuguan.ui.common.SummaryMiniCard
import com.caiwuguan.ui.theme.BalanceYellowDark
import com.caiwuguan.ui.theme.BalanceYellowLight
import com.caiwuguan.ui.theme.ExpenseRedDark
import com.caiwuguan.ui.theme.ExpenseRedLight
import com.caiwuguan.ui.theme.IncomeGreenDark
import com.caiwuguan.ui.theme.IncomeGreenLight

@Composable
fun StatsOverviewCard(
    overview: StatsOverview,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SummaryMiniCard(
            label = "支出",
            amount = overview.expense,
            backgroundColor = ExpenseRedLight,
            textColor = ExpenseRedDark,
            modifier = Modifier.weight(1f)
        )
        SummaryMiniCard(
            label = "收入",
            amount = overview.income,
            backgroundColor = IncomeGreenLight,
            textColor = IncomeGreenDark,
            modifier = Modifier.weight(1f)
        )
        SummaryMiniCard(
            label = "结余",
            amount = overview.balance,
            backgroundColor = BalanceYellowLight,
            textColor = BalanceYellowDark,
            modifier = Modifier.weight(1f)
        )
    }
}
