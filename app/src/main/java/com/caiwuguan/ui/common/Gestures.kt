package com.caiwuguan.ui.common

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ============================================================
// 财务官 — 切月滑动手势
//   挂在月份切换区上：左滑 → 下一个月，右滑 → 上一个月。
//   只挂在标题区，不挂在整个列表上，所以不会和列表项的左滑删除抢手势。
// ============================================================

/** 横向滑动超过 [threshold] 触发回调：左滑 [onSwipeLeft]，右滑 [onSwipeRight] */
fun Modifier.horizontalSwipe(
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    threshold: Dp = 80.dp
): Modifier = composed {
    val thresholdPx = with(LocalDensity.current) { threshold.toPx() }
    var dragTotal by remember { mutableFloatStateOf(0f) }
    pointerInput(Unit) {
        detectHorizontalDragGestures(
            onDragStart = { dragTotal = 0f },
            onHorizontalDrag = { _, dragAmount -> dragTotal += dragAmount },
            onDragEnd = {
                when {
                    dragTotal < -thresholdPx -> onSwipeLeft()
                    dragTotal > thresholdPx -> onSwipeRight()
                }
                dragTotal = 0f
            },
            onDragCancel = { dragTotal = 0f }
        )
    }
}
