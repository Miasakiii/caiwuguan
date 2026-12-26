package com.caiwuguan.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.caiwuguan.R
import com.caiwuguan.ui.navigation.AppNavigation
import com.caiwuguan.ui.navigation.NavRoutes
import com.caiwuguan.ui.onboarding.OnboardingScreen
import com.caiwuguan.ui.theme.AccentYellow
import com.caiwuguan.ui.theme.Ink
import com.caiwuguan.ui.theme.TraceAmberContainer
import com.caiwuguan.ui.theme.TraceAmberContainerDark
import com.caiwuguan.ui.theme.TraceAmberOnContainer
import com.caiwuguan.ui.theme.TraceAmberOnContainerDark

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun MainScreen(viewModel: MainViewModel = hiltViewModel()) {
    val isFirstLaunch by viewModel.isFirstLaunch.collectAsState()

    if (isFirstLaunch) {
        OnboardingScreen(
            onCompleted = { /* 状态会自动更新，isFirstLaunch 变为 false */ }
        )
    } else {
        MainContent()
    }
}

@Composable
private fun MainContent() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomNavItems = listOf(
        BottomNavItem(stringResource(R.string.nav_home), Icons.Outlined.Home, NavRoutes.HOME),
        BottomNavItem(stringResource(R.string.nav_bills), Icons.AutoMirrored.Outlined.List, NavRoutes.BILL_LIST),
        BottomNavItem(stringResource(R.string.nav_stats), Icons.Outlined.BarChart, NavRoutes.STATS),
        BottomNavItem(stringResource(R.string.nav_settings), Icons.Outlined.Settings, NavRoutes.SETTINGS)
    )

    val showBottomBar = currentDestination?.route in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                Column {
                    // iOS 风格分割线
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                    // iOS 风格 TabBar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .height(50.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        bottomNavItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            IosTabItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = item.icon,
                                label = item.label
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (showBottomBar) {
                // Trace 风格 FAB — 黄色背景 + 深色加号（真 FloatingActionButton：按钮语义 + 波纹反馈）
                // 内容色固定为深墨色：琥珀黄上白字只有 1.7:1，深色模式下不能用 onSurface
                FloatingActionButton(
                    onClick = { navController.navigate(NavRoutes.ADD_BILL) },
                    modifier = Modifier
                        .offset(y = (-28).dp)
                        .size(52.dp),
                    shape = CircleShape,
                    containerColor = AccentYellow,
                    contentColor = Ink
                ) {
                    Icon(
                        Icons.Outlined.Add,
                        contentDescription = stringResource(R.string.fab_add_bill),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        AppNavigation(
            navController = navController,
            topPadding = innerPadding.calculateTopPadding(),
            // Scaffold 只为 FAB 的默认位置留出空间；FAB 被 offset 上移了 28dp，内容区要跟着补上
            bottomPadding = innerPadding.calculateBottomPadding() + 28.dp
        )
    }
}

@Composable
private fun IosTabItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String
) {
    val isDark = isSystemInDarkTheme()
    // 选中态：琥珀色胶囊底 + 深琥珀内容（浅色 #7A5800 on #FFF4CC ≈ 5.9:1；深色 #FFD666 on #3D2E00 ≈ 9.5:1）
    val selectedContainer = if (isDark) TraceAmberContainerDark else TraceAmberContainer
    val selectedContent = if (isDark) TraceAmberOnContainerDark else TraceAmberOnContainer
    // 未选中态：浅色 #707074（白底 ≈ 4.9:1）；深色模式用 onSurfaceVariant（#1C1C1E 底 ≈ 5.1:1）
    val unselectedContent = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else UnselectedTabGray
    val animatedContainer by animateColorAsState(
        targetValue = if (selected) selectedContainer else Color.Transparent,
        animationSpec = spring(),
        label = "tab_container"
    )
    val animatedColor by animateColorAsState(
        targetValue = if (selected) selectedContent else unselectedContent,
        animationSpec = spring(),
        label = "tab_color"
    )
    val animatedScale by animateFloatAsState(
        targetValue = if (selected) 1.05f else 1f,
        animationSpec = spring(stiffness = 800f),
        label = "tab_scale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(animatedContainer)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab
            )
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = animatedColor,
            modifier = Modifier
                .size(22.dp)
                .scale(animatedScale)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = animatedColor,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

// 未选中态：比 onSurfaceVariant 略深，确保 10sp 标签对比度 ≥ 4.5:1（≈4.9:1）
private val UnselectedTabGray = Color(0xFF707074)
