package com.caiwuguan.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.caiwuguan.R
import com.caiwuguan.ui.common.BillCard
import com.caiwuguan.ui.common.EmptyState
import com.caiwuguan.ui.common.SegmentedControl
import com.caiwuguan.ui.common.SummaryMiniCard
import com.caiwuguan.ui.navigation.NavRoutes
import com.caiwuguan.ui.theme.AccentYellow
import com.caiwuguan.ui.theme.BalanceYellowDark
import com.caiwuguan.ui.theme.BalanceYellowLight
import com.caiwuguan.ui.theme.ExpenseRedDark
import com.caiwuguan.ui.theme.ExpenseRedLight
import com.caiwuguan.ui.theme.Hairline
import com.caiwuguan.ui.theme.IncomeGreenDark
import com.caiwuguan.ui.theme.IncomeGreenLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    navController: NavHostController,
    bottomPadding: Dp = 0.dp,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val timeRange by viewModel.timeRange.collectAsState()
    val periodExpense by viewModel.periodExpense.collectAsState()
    val periodIncome by viewModel.periodIncome.collectAsState()
    val recentBills by viewModel.recentBills.collectAsState()

    val dateFormat = SimpleDateFormat("M月d日 EEEE", Locale.CHINESE)
    val periodBalance = periodIncome - periodExpense

    val timeRangeOptions = listOf("日", "月", "年")
    val selectedIndex = when (timeRange) {
        TimeRange.DAY -> 0
        TimeRange.MONTH -> 1
        TimeRange.YEAR -> 2
    }

    val primaryLabel = when (timeRange) {
        TimeRange.DAY -> "今日支出"
        TimeRange.MONTH -> "本月支出"
        TimeRange.YEAR -> "本年支出"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item { Spacer(Modifier.height(56.dp)) }

        // 日期
        item {
            Text(
                text = dateFormat.format(Date()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(4.dp))
        }

        // 页面标题
        item {
            Text(
                text = stringResource(R.string.nav_home),
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(20.dp))
        }

        // 分段控制器
        item {
            SegmentedControl(
                options = timeRangeOptions,
                selectedIndex = selectedIndex,
                onSelect = { index ->
                    val range = when (index) {
                        0 -> TimeRange.DAY
                        1 -> TimeRange.MONTH
                        else -> TimeRange.YEAR
                    }
                    viewModel.setTimeRange(range)
                },
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(20.dp))
        }

        // 黑色大金额卡片
        item {
            PrimaryAmountCard(
                label = primaryLabel,
                amount = periodExpense,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(12.dp))
        }

        // 三色小卡片
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMiniCard(
                    label = "收入",
                    amount = periodIncome,
                    backgroundColor = IncomeGreenLight,
                    textColor = IncomeGreenDark,
                    modifier = Modifier.weight(1f)
                )
                SummaryMiniCard(
                    label = "支出",
                    amount = periodExpense,
                    backgroundColor = ExpenseRedLight,
                    textColor = ExpenseRedDark,
                    modifier = Modifier.weight(1f)
                )
                SummaryMiniCard(
                    label = "结余",
                    amount = periodBalance,
                    backgroundColor = BalanceYellowLight,
                    textColor = BalanceYellowDark,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(24.dp))
        }

        // 功能入口
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FeatureEntryCard(
                    icon = Icons.Outlined.AutoAwesome,
                    iconTint = MaterialTheme.colorScheme.primary,
                    title = "AI 助手",
                    onClick = { navController.navigate(NavRoutes.AI_CHAT) },
                    modifier = Modifier.weight(1f)
                )
                FeatureEntryCard(
                    icon = Icons.Outlined.Bolt,
                    iconTint = AccentYellow,
                    title = "快捷模板",
                    onClick = { navController.navigate(NavRoutes.TEMPLATE) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(28.dp))
        }

        // 最近账单标题
        item {
            SectionHeader(
                title = stringResource(R.string.recent_bills),
                action = {
                    Text(
                        text = "查看全部",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                onActionClick = { navController.navigate(NavRoutes.BILL_LIST) }
            )
        }

        // 最近账单列表
        if (recentBills.isEmpty()) {
            item {
                EmptyState(message = stringResource(R.string.empty_bills))
            }
        } else {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, Hairline)
                ) {
                    recentBills.forEachIndexed { index, bill ->
                        BillCard(
                            bill = bill,
                            onClick = {
                                navController.navigate(NavRoutes.editBill(bill.id))
                            }
                        )
                        if (index < recentBills.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 68.dp),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    action: @Composable (() -> Unit)? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (action != null && onActionClick != null) {
            Box(
                modifier = Modifier.clickable(onClick = onActionClick)
            ) {
                action()
            }
        }
    }
}

@Composable
private fun FeatureEntryCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, Hairline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
