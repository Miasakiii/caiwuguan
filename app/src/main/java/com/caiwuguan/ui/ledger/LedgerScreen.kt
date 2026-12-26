@file:OptIn(ExperimentalMaterial3Api::class)

package com.caiwuguan.ui.ledger

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.caiwuguan.domain.model.Ledger
import com.caiwuguan.ui.common.AccentFloatingActionButton
import com.caiwuguan.ui.common.BackTopBar
import com.caiwuguan.ui.common.EmptyState

// ============================================================
// 财务官 — 账本管理
//   卡片、悬浮按钮、空状态与其它页面统一；默认账本用淡蓝底标识。
// ============================================================

@Composable
fun LedgerScreen(
    navController: NavHostController,
    viewModel: LedgerViewModel = hiltViewModel()
) {
    val ledgers by viewModel.ledgers.collectAsState()
    val showAddDialog by viewModel.showAddDialog.collectAsState()
    val editingLedger by viewModel.editingLedger.collectAsState()

    Scaffold(
        topBar = {
            BackTopBar(title = "账本管理", onBack = { navController.popBackStack() })
        },
        floatingActionButton = {
            AccentFloatingActionButton(onClick = { viewModel.showAddDialog() }, contentDescription = "添加账本")
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        if (ledgers.isEmpty()) {
            EmptyState(
                modifier = Modifier.padding(paddingValues),
                message = "还没有账本，添加一个开始管理",
                actionLabel = "添加账本",
                onActionClick = { viewModel.showAddDialog() }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp)
            ) {
                items(ledgers, key = { it.id }) { ledger ->
                    LedgerItemCard(
                        ledger = ledger,
                        onSetDefault = { viewModel.setDefault(ledger) },
                        onEdit = { viewModel.showEditDialog(ledger) },
                        onDelete = { viewModel.deleteLedger(ledger) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        LedgerDialog(
            ledger = editingLedger,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { name, isDefault -> viewModel.saveLedger(name, isDefault) }
        )
    }
}

@Composable
private fun LedgerItemCard(
    ledger: Ledger,
    onSetDefault: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (ledger.isDefault) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ledger.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (ledger.isDefault) {
                    Text(
                        text = "默认账本",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (!ledger.isDefault) {
                IconButton(onClick = onSetDefault) {
                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = "设为默认",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            IconButton(onClick = onEdit) {
                Icon(
                    Icons.Outlined.Edit,
                    contentDescription = "编辑",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!ledger.isDefault) {
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = "删除",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("确认删除") },
            text = { Text("确定要删除账本「${ledger.name}」吗？") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete()
                    showDeleteConfirm = false
                }) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun LedgerDialog(
    ledger: Ledger?,
    onDismiss: () -> Unit,
    onSave: (String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf(ledger?.name ?: "") }
    var isDefault by remember { mutableStateOf(ledger?.isDefault ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (ledger != null) "编辑账本" else "添加账本") },
        text = {
            Column {
                TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("账本名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("设为默认账本")
                    Switch(
                        checked = isDefault,
                        onCheckedChange = { isDefault = it }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name, isDefault)
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
