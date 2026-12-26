package com.caiwuguan.ui.common

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.caiwuguan.ui.theme.AccentYellow
import com.caiwuguan.ui.theme.Ink

// ============================================================
// 财务官 — 二级页面通用件
//   - BackTopBar：返回箭头 + 标题（取代各页面五花八门的"返回/取消"文字按钮）
//   - AccentFloatingActionButton：品牌琥珀色 FAB，与首页的记账按钮同色
// ============================================================

/** 二级页面通用顶栏：返回箭头 + 标题，底色与页面一致 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackTopBar(
    title: String,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "返回",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

/** 品牌琥珀色悬浮按钮（"新建"类动作）；内容色固定深墨色，琥珀底上白字对比度不够 */
@Composable
fun AccentFloatingActionButton(onClick: () -> Unit, contentDescription: String) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = AccentYellow,
        contentColor = Ink
    ) {
        Icon(
            imageVector = Icons.Outlined.Add,
            contentDescription = contentDescription
        )
    }
}
