package com.caiwuguan.ui.stats

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.caiwuguan.R
import com.caiwuguan.data.db.dao.DailyAmount
import com.caiwuguan.ui.common.MonthPickerDialog
import com.caiwuguan.ui.common.ScreenScaffold
import com.caiwuguan.ui.common.ScreenTitle
import com.caiwuguan.ui.common.horizontalSwipe
import com.caiwuguan.ui.common.screenHeader
import com.caiwuguan.ui.navigation.NavRoutes
import java.time.LocalDate

@Composable
fun StatsScreen(
    navController: NavHostController,
    topPadding: Dp = 0.dp,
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
    var showMonthPicker by rememberSaveable { mutableStateOf(false) }

    // 热力图默认选中今天（仅当查看的是本月）
    val today = LocalDate.now()
    var selectedDay by remember(year, month) {
        mutableStateOf(if (year == today.year && month == today.monthValue) today.dayOfMonth else null)
    }

    ScreenScaffold(topPadding = topPadding, bottomPadding = bottomPadding) {
        // 页面标题 + 月份切换（箭头 / 左右滑动 / 点标题选年月，与账单页一致）
        screenHeader {
            ScreenTitle(text = stringResource(R.string.nav_stats))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.extraSmall)
                        .horizontalSwipe(
                            onSwipeLeft = viewModel::nextMonth,
                            onSwipeRight = viewModel::previousMonth
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = viewModel::previousMonth) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.previous_month),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "${year}年${month}月",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.extraSmall)
                            .clickable { showMonthPicker = true }
                            .padding(horizontal = 8.dp, vertical = 12.dp)
                    )
                    IconButton(onClick = viewModel::nextMonth) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = stringResource(R.string.next_month),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // 翻到别的月份时给一个一步回到本月的入口
                    if (!viewModel.isCurrentMonth) {
                        IconButton(onClick = viewModel::resetToCurrentMonth) {
                            Icon(
                                Icons.Outlined.Today,
                                contentDescription = "回到本月",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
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
            Spacer(Modifier.height(20.dp))
        }

        // 收支总览
        item {
            CollapsibleSection(title = "收支总览", sectionKey = "overview") {
                StatsOverviewCard(overview = overview)
            }
        }

        item { Spacer(Modifier.height(28.dp)) }

        // 月度对比折线图
        item {
            CollapsibleSection(title = "月度对比", sectionKey = "compare") {
                MonthlyCompareChart(
                    summaries = monthlySummaries,
                    mode = chartMode,
                    onModeChange = { viewModel.setChartMode(it) }
                )
            }
        }

        item { Spacer(Modifier.height(28.dp)) }

        // 分类报表
        item {
            CollapsibleSection(title = "分类报表", sectionKey = "category") {
                CategoryReportCard(stats = categoryStats)
            }
        }

        item { Spacer(Modifier.height(28.dp)) }

        // 月报表：当前查看的月份加粗
        item {
            CollapsibleSection(title = "月报表", sectionKey = "table") {
                MonthlyReportTable(summaries = monthlySummaries, selectedMonth = month)
            }
        }

        item { Spacer(Modifier.height(28.dp)) }

        // 消费热力图
        item {
            CollapsibleSection(title = "消费热力图", sectionKey = "heatmap") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    HeatmapCalendar(
                        year = year,
                        month = month,
                        dailyExpenses = dailyTrend.map { (day, amount) -> DailyAmount(day, amount) },
                        selectedDay = selectedDay,
                        onDayClick = { day ->
                            selectedDay = if (selectedDay == day) null else day
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                    )
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }

    if (showMonthPicker) {
        MonthPickerDialog(
            year = year,
            month = month,
            onDismiss = { showMonthPicker = false },
            onPick = { pickedYear, pickedMonth ->
                showMonthPicker = false
                viewModel.selectMonth(pickedYear, pickedMonth)
            },
            onJumpToCurrent = {
                showMonthPicker = false
                viewModel.resetToCurrentMonth()
            }
        )
    }
}

/**
 * 可折叠区块：标题点击展开/收起，折叠状态按 sectionKey 记忆。
 * 解决统计页一屏长滚问题——用不到的分区可收起，直达关心的图表。
 */
@Composable
private fun CollapsibleSection(
    title: String,
    sectionKey: String,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by rememberSaveable(sectionKey) { mutableStateOf(true) }
    Column(modifier = Modifier.fillMaxWidth()) {
        // 整行都是点击区，且高度不小于 48dp（触控目标下限）
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(MaterialTheme.shapes.small)
                .clickable(role = Role.Button) { expanded = !expanded }
                .semantics { stateDescription = if (expanded) "已展开" else "已收起" }
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (expanded) {
                    Icons.Outlined.KeyboardArrowUp
                } else {
                    Icons.Outlined.KeyboardArrowDown
                },
                contentDescription = if (expanded) "收起$title" else "展开$title",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            content()
        }
    }
}
