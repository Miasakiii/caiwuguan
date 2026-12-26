package com.caiwuguan.ui.bill

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.caiwuguan.R
import com.caiwuguan.ui.common.BackTopBar

// ============================================================
// 财务官 — 编辑账单页
//   与记账页共用 BillForm；多一个"删除账单"（二次确认），日期可改且保留原时间。
// ============================================================

@Composable
fun BillEditScreen(
    navController: NavHostController,
    billId: Long,
    viewModel: BillEditViewModel = hiltViewModel()
) {
    LaunchedEffect(billId) { viewModel.loadBill(billId) }

    val bill by viewModel.bill.collectAsState()
    val amount by viewModel.amount.collectAsState()
    val type by viewModel.type.collectAsState()
    val category by viewModel.category.collectAsState()
    val merchant by viewModel.merchant.collectAsState()
    val note by viewModel.note.collectAsState()
    val timestamp by viewModel.timestamp.collectAsState()
    val saved by viewModel.saved.collectAsState()
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(saved) { if (saved) navController.popBackStack() }

    Scaffold(
        topBar = {
            BackTopBar(title = "编辑账单", onBack = { navController.popBackStack() })
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            if (bill == null) {
                // 账单异步加载中
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 96.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                BillForm(
                    amount = amount,
                    type = type,
                    category = category,
                    merchant = merchant,
                    note = note,
                    timestamp = timestamp,
                    onAmountChange = viewModel::updateAmount,
                    onToggleType = viewModel::toggleType,
                    onCategoryChange = viewModel::updateCategory,
                    onMerchantChange = viewModel::updateMerchant,
                    onNoteChange = viewModel::updateNote,
                    onDateChange = viewModel::updateDate
                )

                Spacer(Modifier.height(24.dp))
                PrimaryActionButton(
                    text = "保存修改",
                    enabled = amount.toValidCents() != null,
                    onClick = viewModel::saveBill,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(Modifier.height(12.dp))
                // 删除是不可撤销的操作，先二次确认
                DestructiveActionButton(
                    text = "删除这笔账单",
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(Modifier.height(32.dp))
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.confirm_delete)) },
            text = { Text(stringResource(R.string.confirm_delete_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    viewModel.deleteBill()
                }) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
