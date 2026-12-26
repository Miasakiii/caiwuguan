package com.caiwuguan.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.caiwuguan.R
import com.caiwuguan.ui.common.BillCard
import com.caiwuguan.ui.common.EmptyState
import com.caiwuguan.ui.common.ScreenScaffold
import com.caiwuguan.ui.common.ScreenTitle
import com.caiwuguan.ui.common.SummaryMiniCard
import com.caiwuguan.ui.common.screenHeader
import com.caiwuguan.ui.navigation.NavRoutes
import com.caiwuguan.ui.theme.AccentYellow
import com.caiwuguan.ui.theme.BalanceYellowDark
import com.caiwuguan.ui.theme.BalanceYellowLight
import com.caiwuguan.ui.theme.IncomeGreenDark
import com.caiwuguan.ui.theme.IncomeGreenLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ============================================================
// 财务官 — 首页（V2 样板）
//
// 信息架构调整：
//   1. 首页只做「今天」——移除日/月/年分段控制器（与统计页职责重复）
//   2. AI 助手从功能小卡升级为全宽渐变入口卡（核心卖点前置）
//   3. 支出大卡内置「本月已支出」次要信息，一卡两用
//   4. 三色小卡收敛为两卡（收入/结余），去掉与 hero 重复的支出卡
//   5. 状态栏改用真实 insets（topPadding），消灭魔法数字 Spacer(56dp)
//   6. 金额数字滚动动画
// ============================================================

@Composable
fun HomeScreen(
    navController: NavHostController,
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val periodExpense by viewModel.periodExpense.collectAsState()
    val periodIncome by viewModel.periodIncome.collectAsState()
    val monthExpense by viewModel.monthExpense.collectAsState()
    val recentBills by viewModel.recentBills.collectAsState()

    val dateFormat = remember { SimpleDateFormat("M月d日 EEEE", Locale.CHINESE) }
    val dayBalance = periodIncome - periodExpense

    ScreenScaffold(topPadding = topPadding, bottomPadding = bottomPadding) {
        // 日期 + 标题
        screenHeader {
            Text(
                text = dateFormat.format(Date()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            ScreenTitle(
                text = stringResource(R.string.nav_home),
                bottomSpacing = 20.dp
            )
        }

        // AI 入口大卡
        item {
            AiEntryCard(
                onClick = { navController.navigate(NavRoutes.AI_CHAT) },
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(20.dp))
        }

        // 今日支出 hero
        item {
            PrimaryAmountCard(
                label = "今日支出",
                amount = periodExpense,
                monthAmount = monthExpense,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(12.dp))
        }

        // 收入 / 结余
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMiniCard(
                    label = "今日收入",
                    amount = periodIncome,
                    backgroundColor = IncomeGreenLight,
                    textColor = IncomeGreenDark,
                    modifier = Modifier.weight(1f)
                )
                SummaryMiniCard(
                    label = "今日结余",
                    amount = dayBalance,
                    backgroundColor = BalanceYellowLight,
                    textColor = BalanceYellowDark,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(24.dp))
        }

        // 快捷模板
        item {
            CompactEntryRow(
                icon = Icons.Outlined.Bolt,
                iconTint = AccentYellow,
                title = "快捷模板",
                subtitle = "常用账单一键记录",
                onClick = { navController.navigate(NavRoutes.TEMPLATE) },
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(28.dp))
        }

        // 最近账单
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

        if (recentBills.isEmpty()) {
            item {
                EmptyState(
                    message = stringResource(R.string.empty_bills),
                    actionLabel = "记一笔",
                    onActionClick = { navController.navigate(NavRoutes.ADD_BILL) }
                )
            }
        } else {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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

/** AI 入口：蓝紫渐变全宽卡，核心卖点前置 */
@Composable
private fun AiEntryCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradient = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.tertiary
        )
    )
    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                role = Role.Button
                contentDescription = "AI 助手：和 AI 聊聊你的账单"
            }
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "和 AI 聊聊你的账单",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "一句话记账 · 智能问答 · 消费洞察",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.75f),
                        letterSpacing = 0.2.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/** 次级功能入口：横向单行卡片（icon + 标题 + 副标题 + chevron） */
@Composable
private fun CompactEntryRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                role = Role.Button
                contentDescription = title
            }
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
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
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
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
            // 触控区向四周扩到 48dp 高，文字的视觉位置不变
            Box(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.extraSmall)
                    .clickable(onClick = onActionClick, role = Role.Button)
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                action()
            }
        }
    }
}
