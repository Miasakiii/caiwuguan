package com.caiwuguan.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.caiwuguan.ui.ai.AiChatScreen
import com.caiwuguan.ui.bill.AddBillScreen
import com.caiwuguan.ui.bill.BillEditScreen
import com.caiwuguan.ui.bill.BillListScreen
import com.caiwuguan.ui.budget.BudgetScreen
import com.caiwuguan.ui.export.ExportScreen
import com.caiwuguan.ui.home.HomeScreen
import com.caiwuguan.ui.dataimport.ImportScreen
import com.caiwuguan.ui.insights.InsightsScreen
import com.caiwuguan.ui.ledger.LedgerScreen
import com.caiwuguan.ui.report.AnnualReportScreen
import com.caiwuguan.ui.search.SearchScreen
import com.caiwuguan.ui.settings.ApiKeyScreen
import com.caiwuguan.ui.settings.SettingsScreen
import com.caiwuguan.ui.stats.StatsScreen
import com.caiwuguan.ui.template.TemplateEditScreen
import com.caiwuguan.ui.template.TemplateScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp
) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.HOME,
        // 页面过渡：淡入 + 轻微横向滑动（16 分之一屏），返回反向
        enterTransition = {
            fadeIn(animationSpec = tween(220)) +
                slideInHorizontally(animationSpec = tween(220)) { it / 16 }
        },
        exitTransition = {
            fadeOut(animationSpec = tween(160)) +
                slideOutHorizontally(animationSpec = tween(160)) { -it / 16 }
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(220)) +
                slideInHorizontally(animationSpec = tween(220)) { -it / 16 }
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(160)) +
                slideOutHorizontally(animationSpec = tween(160)) { it / 16 }
        }
    ) {
        composable(NavRoutes.HOME) {
            HomeScreen(navController, topPadding, bottomPadding)
        }
        composable(NavRoutes.BILL_LIST) {
            BillListScreen(navController, topPadding, bottomPadding)
        }
        composable(NavRoutes.ADD_BILL) {
            AddBillScreen(navController)
        }
        composable(
            route = NavRoutes.EDIT_BILL,
            arguments = listOf(navArgument("billId") { type = NavType.LongType })
        ) { backStackEntry ->
            val billId = backStackEntry.arguments?.getLong("billId") ?: return@composable
            BillEditScreen(navController, billId)
        }
        composable(NavRoutes.STATS) {
            StatsScreen(navController, topPadding, bottomPadding)
        }
        composable(NavRoutes.SETTINGS) {
            SettingsScreen(navController, topPadding, bottomPadding)
        }
        composable(NavRoutes.BUDGET) {
            BudgetScreen(
                bottomPadding = bottomPadding,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(NavRoutes.IMPORT) {
            ImportScreen(navController)
        }
        composable(NavRoutes.EXPORT) {
            ExportScreen(navController)
        }
        composable(NavRoutes.SEARCH) {
            SearchScreen(navController)
        }
        composable(NavRoutes.LEDGER) {
            LedgerScreen(navController)
        }
        composable(NavRoutes.API_KEY) {
            ApiKeyScreen(navController)
        }
        composable(NavRoutes.AI_CHAT) {
            AiChatScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(NavRoutes.INSIGHTS) {
            InsightsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(NavRoutes.TEMPLATE) {
            TemplateScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAdd = { navController.navigate(NavRoutes.TEMPLATE_EDIT) }
            )
        }
        composable(NavRoutes.TEMPLATE_EDIT) {
            TemplateEditScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(NavRoutes.ANNUAL_REPORT) {
            AnnualReportScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
