@file:OptIn(ExperimentalMaterial3Api::class)

package com.caiwuguan.ui.template

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.caiwuguan.domain.model.BillTemplate
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.ui.common.AccentFloatingActionButton
import com.caiwuguan.ui.common.AmountText
import com.caiwuguan.ui.common.BackTopBar
import com.caiwuguan.ui.common.CategoryIcon
import com.caiwuguan.ui.common.EmptyState
import com.caiwuguan.util.toCategoryOrDefault

// ============================================================
// 财务官 — 快捷模板
//   点一下模板即记一笔并返回；右侧删除有二次确认。
// ============================================================

@Composable
fun TemplateScreen(
    onNavigateBack: () -> Unit,
    onNavigateToAdd: () -> Unit,
    viewModel: TemplateViewModel = hiltViewModel()
) {
    val templates by viewModel.templates.collectAsState()
    val used by viewModel.used.collectAsState()
    var deleteTarget by remember { mutableStateOf<BillTemplate?>(null) }

    LaunchedEffect(used) {
        if (used) {
            onNavigateBack()
            viewModel.resetUsed()
        }
    }

    Scaffold(
        topBar = {
            BackTopBar(title = "快捷模板", onBack = onNavigateBack)
        },
        floatingActionButton = {
            AccentFloatingActionButton(onClick = onNavigateToAdd, contentDescription = "添加模板")
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (templates.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                EmptyState(
                    message = "还没有模板。把常记的账单存成模板，以后点一下就能记一笔",
                    actionLabel = "新建模板",
                    onActionClick = onNavigateToAdd
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                // 底部留出悬浮按钮的高度
                contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp)
            ) {
                items(templates, key = { it.id }) { template ->
                    TemplateCard(
                        template = template,
                        onClick = { viewModel.useTemplate(template) },
                        onDelete = { deleteTarget = template }
                    )
                }
            }
        }
    }

    deleteTarget?.let { template ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("删除模板") },
            text = { Text("确定要删除模板「${template.name}」吗？") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteTemplate(template.id)
                    deleteTarget = null
                }) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun TemplateCard(
    template: BillTemplate,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val category = template.category.toCategoryOrDefault()
    val billType = if (template.isExpense) BillType.EXPENSE else BillType.INCOME

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryIcon(category = category)

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = template.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (template.merchant.isNotEmpty()) {
                    Text(
                        text = template.merchant,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                // 原来用 outline 当文字色，在浅色底上几乎看不见
                Text(
                    text = "已使用 ${template.useCount} 次",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AmountText(amount = template.amount, type = billType)

            Spacer(Modifier.width(4.dp))

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = "删除",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
