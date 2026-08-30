package com.caiwuguan.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ============================================================
// 财务官 — 页面级脚手架（Phase 0 设计系统收紧）
//
// 统一规则：
//   - 状态栏/导航栏间距由 MainScreen 的 Scaffold insets 透传（topPadding/bottomPadding），
//     禁止页面内魔法数字（如 Spacer(56.dp)）
//   - 页面标题统一 ScreenTitle（headlineLarge + SemiBold）
//   - 头部区块统一水平边距 24dp、顶部呼吸 16dp
// ============================================================

/**
 * 标准页面容器：LazyColumn + 真实 insets。
 * 页面内容通过 [content] 以 LazyListScope 方式填充。
 */
@Composable
fun ScreenScaffold(
    topPadding: Dp,
    bottomPadding: Dp = 0.dp,
    modifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(top = topPadding)
            .padding(bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(0.dp),
        content = content
    )
}

/**
 * 标准页面头部区块：顶部呼吸 16dp + 水平边距 24dp。
 * 用法：ScreenScaffold { screenHeader { ... } }
 */
fun LazyListScope.screenHeader(
    horizontalPadding: Dp = 24.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    item {
        Column(modifier = Modifier.padding(horizontal = horizontalPadding)) {
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

/** 标准页面标题：headlineLarge + SemiBold，底部默认 16dp 间距 */
@Composable
fun ScreenTitle(
    text: String,
    bottomSpacing: Dp = 16.dp
) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.SemiBold
    )
    Spacer(Modifier.height(bottomSpacing))
}
