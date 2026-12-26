package com.caiwuguan.ui.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.caiwuguan.BuildConfig
import com.caiwuguan.R
import com.caiwuguan.ui.navigation.NavRoutes
import com.caiwuguan.ui.theme.AccentYellow
import com.caiwuguan.ui.theme.IncomeGreen
import com.caiwuguan.ui.theme.PrimaryCardBackground
import com.caiwuguan.ui.theme.PrimaryCardOnBackground
import com.caiwuguan.util.AmountFormat
import com.caiwuguan.util.PhoneManufacturer

@Composable
fun SettingsScreen(
    navController: NavHostController,
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val isNotificationListenerEnabled by viewModel.isNotificationListenerEnabled.collectAsState()
    val hasNotificationPermission by viewModel.hasNotificationPermission.collectAsState()
    val autoRecordEnabled by viewModel.autoRecordEnabled.collectAsState()
    val autoAiInsightEnabled by viewModel.autoAiInsightEnabled.collectAsState()
    val keepAliveEnabled by viewModel.keepAliveEnabled.collectAsState()
    val totalBillCount by viewModel.totalBillCount.collectAsState()
    val currentMonthExpense by viewModel.currentMonthExpense.collectAsState()
    val consecutiveDays by viewModel.consecutiveDays.collectAsState()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        viewModel.checkPermissions()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topPadding)
            .padding(bottom = bottomPadding)
            .verticalScroll(rememberScrollState())
    ) {
        // 个人头像卡片
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(PrimaryCardBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        tint = PrimaryCardOnBackground,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "财务官用户",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "已记录 $totalBillCount 笔账单",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // 数据摘要行
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatsSummaryItem(
                label = "总记账",
                value = "$totalBillCount 笔",
                modifier = Modifier.weight(1f)
            )
            StatsSummaryItem(
                label = "本月支出",
                value = AmountFormat.formatWithSymbol(currentMonthExpense),
                modifier = Modifier.weight(1f)
            )
            StatsSummaryItem(
                label = "连续记账",
                value = "${consecutiveDays} 天",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(24.dp))

        // ===== 权限设置 =====
        SettingsSection(title = "权限设置") {
            SettingsRow(
                label = stringResource(R.string.notification_permission),
                value = if (isNotificationListenerEnabled) stringResource(R.string.enabled) else "未开启",
                valueColor = if (isNotificationListenerEnabled) IncomeGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = { viewModel.openNotificationListenerSettings() }
            )
            SettingsRow(
                label = "通知权限",
                subtitle = "用于显示记账结果与后台服务通知",
                value = if (hasNotificationPermission) "已授权" else "未授权",
                valueColor = if (hasNotificationPermission) IncomeGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.checkPermissions()
                    }
                }
            )
            SettingsToggleRow(
                label = "自动记账",
                subtitle = "监听到支付通知时自动记录账单",
                checked = autoRecordEnabled,
                onCheckedChange = { viewModel.setAutoRecordEnabled(it) }
            )
            SettingsRow(
                label = stringResource(R.string.battery_optimization),
                subtitle = stringResource(R.string.battery_optimization_desc),
                onClick = { viewModel.requestIgnoreBatteryOptimization {} }
            )
            SettingsToggleRow(
                label = "后台保活服务",
                subtitle = "显示常驻通知以降低自动记账被系统中断的概率，可随时关闭",
                checked = keepAliveEnabled,
                onCheckedChange = { viewModel.setKeepAliveEnabled(it) }
            )
            SettingsRow(
                label = "厂商保活设置",
                subtitle = "根据手机品牌进行后台设置",
                trailing = {
                    if (PhoneManufacturer.isAutoStartProbablyRestricted()) {
                        Icon(
                            imageVector = Icons.Outlined.Warning,
                            contentDescription = null,
                            tint = AccentYellow,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                onClick = { PhoneManufacturer.openAutoStartSettings(context) },
                showDivider = false
            )
        }

        Spacer(Modifier.height(24.dp))

        // ===== 数据管理 =====
        SettingsSection(title = "数据管理") {
            SettingsRow(
                label = "预算管理",
                subtitle = "设置每月各分类的预算上限",
                onClick = { navController.navigate(NavRoutes.BUDGET) }
            )
            SettingsRow(
                label = "导入账单",
                subtitle = "从微信或支付宝导入历史记录",
                onClick = { navController.navigate(NavRoutes.IMPORT) }
            )
            SettingsRow(
                label = "导出账单",
                subtitle = "导出为 CSV 文件",
                onClick = { navController.navigate(NavRoutes.EXPORT) }
            )
            SettingsRow(
                label = "账本管理",
                subtitle = "管理多个账本",
                onClick = { navController.navigate(NavRoutes.LEDGER) },
                showDivider = false
            )
        }

        Spacer(Modifier.height(24.dp))

        // ===== AI 功能 =====
        SettingsSection(title = "AI 功能") {
            SettingsRow(
                label = "AI 智能记账",
                subtitle = "配置 DeepSeek API Key（仅在启用 AI 功能时发送分析数据）",
                onClick = { navController.navigate(NavRoutes.API_KEY) }
            )
            SettingsRow(
                label = "AI 助手",
                subtitle = "分析消费情况、获取理财建议",
                onClick = { navController.navigate(NavRoutes.AI_CHAT) }
            )
            SettingsToggleRow(
                label = "每周自动 AI 洞察",
                subtitle = "开启后每周后台发送当月消费摘要至 DeepSeek 生成分析",
                checked = autoAiInsightEnabled,
                onCheckedChange = { viewModel.setAutoAiInsightEnabled(it) }
            )
            SettingsRow(
                label = "快捷模板",
                subtitle = "管理常用账单模板",
                onClick = { navController.navigate(NavRoutes.TEMPLATE) },
                showDivider = false
            )
        }

        Spacer(Modifier.height(24.dp))

        // ===== 关于 =====
        SettingsSection(title = "关于") {
            InfoRow(label = stringResource(R.string.app_name_label), value = stringResource(R.string.app_name))
            InfoRow(label = stringResource(R.string.version), value = BuildConfig.VERSION_NAME)
            InfoRow(label = stringResource(R.string.data_storage), value = stringResource(R.string.data_storage_value))
            InfoRow(
                label = stringResource(R.string.background_service),
                value = if (keepAliveEnabled) stringResource(R.string.enabled) else "已关闭",
                showDivider = false
            )
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun SettingsSection(
    title: String? = null,
    content: @Composable () -> Unit
) {
    Column {
        if (title != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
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
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column {
                content()
            }
        }
    }
}

@Composable
private fun SettingsRow(
    label: String,
    subtitle: String? = null,
    value: String? = null,
    valueColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    trailing: @Composable (() -> Unit)? = null,
    showDivider: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = valueColor
                )
                Spacer(Modifier.width(4.dp))
            }
            if (trailing != null) {
                trailing()
                Spacer(Modifier.width(4.dp))
            }
            if (onClick != null) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 16.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )
        }
    }
}

@Composable
private fun StatsSummaryItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    label: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    showDivider: Boolean = true
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 16.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    showDivider: Boolean = true
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 16.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )
        }
    }
}
