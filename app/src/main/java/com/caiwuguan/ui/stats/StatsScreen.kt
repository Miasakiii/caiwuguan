package com.caiwuguan.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.caiwuguan.R
import com.caiwuguan.data.db.dao.DailyAmount
import com.caiwuguan.ui.navigation.NavRoutes

@Composable
fun StatsScreen(
    navController: NavHostController,
    bottomPadding: Dp = 0.dp,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val year by viewModel.currentYear.collectAsState()
    val month by viewModel.currentMonth.collectAsState()
    val overview by viewModel.overview.collectAsState()
    val monthlySummaries by viewModel.monthlySummaries.collectAsState()
    val chartMode by viewModel.chartMode.collectAsState()
    val categoryStats by viewModel.categoryStatsWithComparison.collectAsState()
    val dailyTrend by viewModel.dailyTrend.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item { Spacer(Modifier.height(56.dp)) }

        // 页面标题 + 月份切换
        item {
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text = stringResource(R.string.nav_stats),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { viewModel.previousMonth() }) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = stringResource(R.string.previous_month),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            "${year}年${month}月",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(onClick = { viewModel.nextMonth() }) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = stringResource(R.string.next_month),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Row {
                        IconButton(onClick = { navController.navigate(NavRoutes.INSIGHTS) }) {
                            Icon(
                                Icons.Outlined.AutoAwesome,
                                contentDescription = "AI 分析",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { navController.navigate(NavRoutes.ANNUAL_REPORT) }) {
                            Icon(
                                Icons.Outlined.Assessment,
                                contentDescription = "年度报告",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        // 收支总览
        item {
            SectionTitle("收支总览")
            StatsOverviewCard(overview = overview)
        }

        item { Spacer(Modifier.height(28.dp)) }

        // 月度对比折线图
        item {
            SectionTitle("月度对比")
            MonthlyCompareChart(
                summaries = monthlySummaries,
                mode = chartMode,
                onModeChange = { viewModel.setChartMode(it) }
            )
        }

        item { Spacer(Modifier.height(28.dp)) }

        // 分类报表
        item {
            SectionTitle("分类报表")
            CategoryReportCard(stats = categoryStats)
        }

        item { Spacer(Modifier.height(28.dp)) }

        // 月报表
        item {
            SectionTitle("月报表")
            MonthlyReportTable(summaries = monthlySummaries)
        }

        item { Spacer(Modifier.height(28.dp)) }

        // 消费热力图
        item {
            SectionTitle("消费热力图")
            HeatmapCalendar(
                year = year,
                month = month,
                dailyExpenses = dailyTrend.map { (day, amount) -> DailyAmount(day, amount) },
                onDayClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            )
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
    )
}
