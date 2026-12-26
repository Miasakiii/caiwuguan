package com.caiwuguan.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.caiwuguan.ui.bill.DestructiveActionButton
import com.caiwuguan.ui.bill.FormCard
import com.caiwuguan.ui.bill.FormTextFieldRow
import com.caiwuguan.ui.bill.PrimaryActionButton
import com.caiwuguan.ui.common.BackTopBar

// ============================================================
// 财务官 — AI 设置（DeepSeek API Key）
//   "清除 Key" 会关掉所有 AI 功能，改成需二次确认的危险操作按钮。
// ============================================================

@Composable
fun ApiKeyScreen(
    navController: NavHostController,
    viewModel: ApiKeyViewModel = hiltViewModel()
) {
    var apiKey by remember { mutableStateOf(viewModel.getApiKey() ?: "") }
    var saved by remember { mutableStateOf(false) }
    var saveFailed by remember { mutableStateOf(false) }
    var showClearConfirm by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            BackTopBar(title = "AI 设置", onBack = { navController.popBackStack() })
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(12.dp))

            FormCard {
                FormTextFieldRow(
                    label = "API Key",
                    value = apiKey,
                    onValueChange = {
                        apiKey = it
                        saved = false
                        saveFailed = false
                    },
                    placeholder = "sk-...",
                    visualTransformation = PasswordVisualTransformation()
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "输入您的 DeepSeek API Key 以启用智能记账功能。API Key 将加密存储在本地。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 36.dp)
            )

            Spacer(Modifier.height(24.dp))

            PrimaryActionButton(
                text = if (saved) "已保存" else "保存",
                enabled = apiKey.isNotBlank(),
                onClick = {
                    saved = viewModel.saveApiKey(apiKey.trim())
                    saveFailed = !saved
                },
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            if (saveFailed) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "保存失败，系统加密存储不可用。请稍后重试。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            if (viewModel.hasApiKey()) {
                Spacer(Modifier.height(12.dp))
                DestructiveActionButton(
                    text = "清除 API Key",
                    onClick = { showClearConfirm = true },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            Spacer(Modifier.height(24.dp))

            Column(modifier = Modifier.padding(horizontal = 36.dp)) {
                Text(
                    text = "如何获取 API Key：",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "1. 访问 platform.deepseek.com\n" +
                        "2. 注册并登录账号\n" +
                        "3. 在 API Keys 页面创建新的 Key\n" +
                        "4. 复制 Key 并粘贴到上方输入框",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("清除 API Key") },
            text = { Text("清除后智能记账、AI 助手和消费洞察将不可用，直到重新填写。确定清除吗？") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearApiKey()
                    apiKey = ""
                    saved = false
                    showClearConfirm = false
                }) {
                    Text("清除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("取消")
                }
            }
        )
    }
}
