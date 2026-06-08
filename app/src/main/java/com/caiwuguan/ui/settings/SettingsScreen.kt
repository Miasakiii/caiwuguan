package com.caiwuguan.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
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
import com.caiwuguan.R
import com.caiwuguan.ui.navigation.NavRoutes
import com.caiwuguan.ui.theme.ExpenseRed
import com.caiwuguan.ui.theme.IncomeGreen
import com.caiwuguan.util.PhoneManufacturer

@Composable
fun SettingsScreen(
    navController: NavHostController,
    bottomPadding: Dp = 0.dp,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val isNotificationListenerEnabled by viewModel.isNotificationListenerEnabled.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = bottomPadding)
            .verticalScroll(rememberScrollState())
    ) {
        // 顶部间距
        Spacer(Modifier.height(56.dp))

        // 页面标题
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(24.dp))

        // ===== 权限设置 =====
        IosSettingsSection(title = "权限设置") {
            IosSettingsRow(
                label = stringResource(R.string.notification_permission),
                value = if (isNotificationListenerEnabled) stringResource(R.string.enabled) else "未开启",
                valueColor = if (isNotificationListenerEnabled) IncomeGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = { viewModel.openNotificationListenerSettings() }
            )
            IosSettingsRow(
                label = stringResource(R.string.battery_optimization),
                subtitle = stringResource(R.string.battery_optimization_desc),
                onClick = { viewModel.requestIgnoreBatteryOptimization {} }
            )
            IosSettingsRow(
                label = "厂商保活设置",
                subtitle = "根据手机品牌进行后台设置",
                trailing = {
                    if (PhoneManufacturer.isAutoStartProbablyRestricted()) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFFF9500),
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
        IosSettingsSection(title = "数据管理") {
            IosSettingsRow(
                label = "预算管理",
                subtitle = "设置每月各分类的预算上限",
                onClick = { navController.navigate(NavRoutes.BUDGET) }
            )
            IosSettingsRow(
                label = "导入账单",
                subtitle = "从微信或支付宝导入历史记录",
                onClick = { navController.navigate(NavRoutes.IMPORT) }
            )
            IosSettingsRow(
                label = "导出账单",
                subtitle = "导出为 CSV 文件",
                onClick = { navController.navigate(NavRoutes.EXPORT) }
            )
            IosSettingsRow(
                label = "账本管理",
                subtitle = "管理多个账本",
                onClick = { navController.navigate(NavRoutes.LEDGER) },
                showDivider = false
            )
        }

        Spacer(Modifier.height(24.dp))

        // ===== AI 功能 =====
        IosSettingsSection(title = "AI 功能") {
            IosSettingsRow(
                label = "AI 智能记账",
                subtitle = "配置 DeepSeek API Key",
                onClick = { navController.navigate(NavRoutes.API_KEY) }
            )
            IosSettingsRow(
                label = "AI 助手",
                subtitle = "分析消费情况、获取理财建议",
                onClick = { navController.navigate(NavRoutes.AI_CHAT) }
            )
            IosSettingsRow(
                label = "快捷模板",
                subtitle = "管理常用账单模板",
                onClick = { navController.navigate(NavRoutes.TEMPLATE) },
                showDivider = false
            )
        }

        Spacer(Modifier.height(24.dp))

        // ===== 关于 =====
        IosSettingsSection(title = "关于") {
            IosInfoRow(label = stringResource(R.string.app_name_label), value = stringResource(R.string.app_name))
            IosInfoRow(label = stringResource(R.string.version), value = "1.0.0")
            IosInfoRow(label = stringResource(R.string.data_storage), value = stringResource(R.string.data_storage_value))
            IosInfoRow(
                label = stringResource(R.string.background_service),
                value = stringResource(R.string.enabled),
                showDivider = false
            )
        }

        Spacer(Modifier.height(32.dp))
    }
}

// ===== iOS 风格设置组件 =====

@Composable
private fun IosSettingsSection(
    title: String? = null,
    content: @Composable () -> Unit
) {
    Column {
        if (title != null) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp, letterSpacing = 0.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 36.dp, vertical = 8.dp)
            )
        }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(12.dp),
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
private fun IosSettingsRow(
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
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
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
private fun IosInfoRow(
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
