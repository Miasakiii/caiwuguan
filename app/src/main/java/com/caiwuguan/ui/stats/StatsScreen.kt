package com.caiwuguan.ui.stats

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.caiwuguan.R
import com.caiwuguan.data.db.dao.DailyAmount
import com.caiwuguan.ui.navigation.NavRoutes
import com.caiwuguan.ui.theme.AccentYellow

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
        // 顶部间距
        item { Spacer(Modifier.height(56.dp)) }

        // 页面标题 + 月份切换
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = stringResource(R.string.nav_stats),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.previousMonth() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.previous_month),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        "${year}年${month}月",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row {
                        IconButton(onClick = { navController.navigate(NavRoutes.INSIGHTS) }) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = "AI 分析",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { navController.navigate(NavRoutes.ANNUAL_REPORT) }) {
                            Icon(
                                Icons.Default.Assessment,
                                contentDescription = "年度报告",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        IconButton(onClick = { viewModel.nextMonth() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = stringResource(R.string.next_month),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        // 收支总览
        item {
            SectionTitle("收支总览")
            StatsOverviewCard(overview = overview)
        }

        item { Spacer(Modifier.height(24.dp)) }

        // 月度对比折线图
        item {
            SectionTitle("月度对比")
            MonthlyCompareChart(
                summaries = monthlySummaries,
                mode = chartMode,
                onModeChange = { viewModel.setChartMode(it) }
            )
        }

        item { Spacer(Modifier.height(24.dp)) }

        // 分类报表
        item {
            SectionTitle("分类报表")
            CategoryReportCard(stats = categoryStats)
        }

        item { Spacer(Modifier.height(24.dp)) }

        // 月报表
        item {
            SectionTitle("月报表")
            MonthlyReportTable(summaries = monthlySummaries)
        }

        item { Spacer(Modifier.height(24.dp)) }

        // 消费热力图
        item {
            SectionTitle("消费热力图")
            com.caiwuguan.ui.stats.HeatmapCalendar(
                year = year,
                month = month,
                dailyExpenses = dailyTrend.map { (day, amount) -> DailyAmount(day, amount) },
                onDayClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(16.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(AccentYellow)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp),
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
