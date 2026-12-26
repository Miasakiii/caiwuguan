package com.caiwuguan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ============================================================
// 财务官 — 收支语义文字色
//
// iOS 红 #FF3B30 / 绿 #34C759 在白底上的对比度只有 3.3:1 / 2.2:1，
// 达不到 WCAG AA 正文要求的 4.5:1。浅色模式下文字改用深色变体，
// 深色模式在深色卡片上继续用亮色变体。图表、图标等非文字场景不受影响。
// ============================================================

/** 支出金额/文字用色 */
@Composable
fun expenseTextColor(): Color = if (isSystemInDarkTheme()) ExpenseRed else ExpenseTextLight

/** 收入金额/文字用色 */
@Composable
fun incomeTextColor(): Color = if (isSystemInDarkTheme()) IncomeGreen else IncomeTextLight

/** 结余金额/折线用色：浅色模式深琥珀（白底 6.1:1），深色模式亮琥珀 */
@Composable
fun balanceTextColor(): Color = if (isSystemInDarkTheme()) TraceAmber else TraceAmberOnContainer
