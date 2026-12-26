package com.caiwuguan.ui.bill

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.caiwuguan.ui.addbill.NlBillConfirmDialog
import com.caiwuguan.ui.common.BackTopBar

// ============================================================
// 财务官 — 记账页
//   表单主体见 BillForm.kt（与编辑账单页共用）；本页只多一个"智能记账"输入入口。
// ============================================================

@Composable
fun AddBillScreen(
    navController: NavHostController,
    viewModel: AddBillViewModel = hiltViewModel()
) {
    val amount by viewModel.amount.collectAsState()
    val type by viewModel.type.collectAsState()
    val category by viewModel.category.collectAsState()
    val merchant by viewModel.merchant.collectAsState()
    val note by viewModel.note.collectAsState()
    val timestamp by viewModel.timestamp.collectAsState()
    val saved by viewModel.saved.collectAsState()
    val saving by viewModel.saving.collectAsState()
    val nlInput by viewModel.nlInput.collectAsState()
    val nlParsing by viewModel.nlParsing.collectAsState()
    val nlResult by viewModel.nlResult.collectAsState()
    val nlError by viewModel.nlError.collectAsState()
    val hapticFeedback = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(saved) {
        if (saved) navController.popBackStack()
    }
    LaunchedEffect(nlError) {
        nlError?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearNlError()
        }
    }

    Scaffold(
        topBar = {
            BackTopBar(title = "记账", onBack = { navController.popBackStack() })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // 配置了 API Key 才显示自然语言记账入口
            val naturalLanguageInput: (@Composable () -> Unit)? =
                if (viewModel.hasApiKey) {
                    {
                        NaturalLanguageInput(
                            input = nlInput,
                            parsing = nlParsing,
                            onInputChange = viewModel::updateNlInput,
                            onParse = viewModel::parseNaturalLanguage
                        )
                        Spacer(Modifier.height(16.dp))
                    }
                } else {
                    null
                }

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
                onDateChange = viewModel::updateDate,
                topContent = naturalLanguageInput
            )

            Spacer(Modifier.height(24.dp))
            PrimaryActionButton(
                text = "保存",
                // 金额不是有效的正数时按钮不可点，而不是点了没反应
                enabled = amount.toValidCents() != null && !saving,
                onClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.saveBill()
                },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(32.dp))
        }
    }

    nlResult?.let { result ->
        NlBillConfirmDialog(
            billData = result,
            onConfirm = viewModel::confirmNlBill,
            onDismiss = viewModel::dismissNlResult
        )
    }
}

/** 智能记账：一句话描述账单，由 AI 解析后填入表单 */
@Composable
private fun NaturalLanguageInput(
    input: String,
    parsing: Boolean,
    onInputChange: (String) -> Unit,
    onParse: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = input,
            onValueChange = onInputChange,
            label = { Text("智能记账") },
            placeholder = { Text("例：午饭花了35块") },
            singleLine = true,
            modifier = Modifier.weight(1f),
            enabled = !parsing,
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
        )
        IconButton(
            onClick = onParse,
            enabled = input.isNotBlank() && !parsing
        ) {
            if (parsing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    Icons.AutoMirrored.Outlined.Send,
                    contentDescription = "解析",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
