package com.caiwuguan.ui.bill

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.caiwuguan.R
import com.caiwuguan.domain.model.Bill
import com.caiwuguan.ui.common.BillCard
import com.caiwuguan.ui.common.EmptyState
import com.caiwuguan.ui.common.MonthPickerDialog
import com.caiwuguan.ui.common.ScreenScaffold
import com.caiwuguan.ui.common.ScreenTitle
import com.caiwuguan.ui.common.horizontalSwipe
import com.caiwuguan.ui.common.screenHeader
import com.caiwuguan.ui.navigation.NavRoutes
import com.caiwuguan.ui.theme.ExpenseRed
import com.caiwuguan.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun BillListScreen(
    navController: NavHostController,
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp,
    viewModel: BillListViewModel = hiltViewModel()
) {
    val bills by viewModel.bills.collectAsState()
    val year by viewModel.currentYear.collectAsState()
    val month by viewModel.currentMonth.collectAsState()
    val lastDeletedBill by viewModel.lastDeletedBill.collectAsState()
    var billToDelete by remember { mutableStateOf<Bill?>(null) }
    var showMonthPicker by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val hapticFeedback = LocalHapticFeedback.current

    LaunchedEffect(lastDeletedBill) {
        lastDeletedBill?.let { bill ->
            val result = snackbarHostState.showSnackbar(
                message = "已删除账单",
                actionLabel = "撤销",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoDelete()
            } else {
                viewModel.clearLastDeleted()
            }
        }
    }

    billToDelete?.let { bill ->
        AlertDialog(
            onDismissRequest = { billToDelete = null },
            title = { Text(stringResource(R.string.confirm_delete)) },
            text = { Text(stringResource(R.string.confirm_delete_message)) },
            confirmButton = {
                TextButton(onClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.deleteBill(bill)
                    billToDelete = null
                }) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { billToDelete = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    // 按天分组（key 为当天零点），分组标题用"今天 / 昨天 / 12月25日 星期五"
    val groupedBills = remember(bills) { bills.groupBy { DateUtils.getDayStart(it.timestamp) } }

    Scaffold(
        snackbarHost = {
            // 撤销提示条浮在悬浮按钮上方，避免"撤销"按钮被 FAB 挡住
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 104.dp)
            )
        }
    ) { innerPadding ->
        ScreenScaffold(
            topPadding = topPadding,
            bottomPadding = bottomPadding,
            modifier = Modifier.padding(innerPadding)
        ) {
            // 页面标题 + 月份切换
            screenHeader {
                ScreenTitle(text = stringResource(R.string.nav_bills))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 月份切换区：箭头、左右滑动、点标题直接选年月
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
                        // 翻到别的月份时给一个一步回到本月的入口（图标形式，与统计页一致）
                        if (!viewModel.isCurrentMonth) {
                            IconButton(onClick = viewModel::resetToCurrentMonth) {
                                Icon(
                                    Icons.Outlined.Today,
                                    contentDescription = "回到本月",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        IconButton(onClick = { navController.navigate(NavRoutes.SEARCH) }) {
                            Icon(
                                Icons.Outlined.Search,
                                contentDescription = "搜索",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            if (bills.isEmpty()) {
                item {
                    EmptyState(
                        message = stringResource(R.string.empty_month_bills),
                        actionLabel = "记一笔",
                        onActionClick = { navController.navigate(NavRoutes.ADD_BILL) }
                    )
                }
            } else {
                groupedBills.forEach { (dayStart, dateBills) ->
                    stickyHeader {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background)
                                .padding(horizontal = 24.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = DateUtils.formatDayHeader(dayStart),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier
                                .animateItem()
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column {
                                dateBills.forEachIndexed { index, bill ->
                                    val dismissState = rememberSwipeToDismissBoxState(
                                        confirmValueChange = { value ->
                                            if (value == SwipeToDismissBoxValue.EndToStart) {
                                                billToDelete = bill
                                                false
                                            } else false
                                        }
                                    )
                                    SwipeToDismissBox(
                                        state = dismissState,
                                        // 只响应左滑删除；右滑不露出"删除"，避免像是要做别的操作
                                        enableDismissFromStartToEnd = false,
                                        backgroundContent = {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        ExpenseRed,
                                                        MaterialTheme.shapes.large
                                                    )
                                                    .padding(horizontal = 24.dp),
                                                contentAlignment = Alignment.CenterEnd
                                            ) {
                                                Text(
                                                    "删除",
                                                    color = Color.White,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    ) {
                                        // 前景必须是不透明底色：滑动删除的背景层（红色"删除"）是常驻的，
                                        // 透明前景会把它透出来
                                        Surface(color = MaterialTheme.colorScheme.surface) {
                                            BillCard(bill = bill, onClick = {
                                                navController.navigate(NavRoutes.editBill(bill.id))
                                            })
                                        }
                                    }
                                    if (index < dateBills.lastIndex) {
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
                    item { Spacer(Modifier.height(12.dp)) }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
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
