package com.caiwuguan.ui.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caiwuguan.ui.theme.DarkOutline
import com.caiwuguan.ui.theme.SegmentedControlBackground
import com.caiwuguan.ui.theme.SurfaceTileDark2

// ============================================================
// 财务官 — iOS 风格分段控制器（收支切换等互斥选项）
//
//   - 轨道/选中/文字色全部跟随主题：深色模式下轨道用深灰，不再残留浅色硬编码
//   - selectable + Role.RadioButton：读屏能读出"已选中"，点击区域是整个分段
//   - 选中态用弹簧动画过渡颜色
// ============================================================

@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // 浅色轨道 #E5E5EA 与页面底色 #F2F2F7 有别；surfaceVariant 与页面底色同色，不能当轨道色
    val isDark = isSystemInDarkTheme()
    val trackColor = if (isDark) SurfaceTileDark2 else SegmentedControlBackground
    // 选中块要比轨道更亮才读得出"选中"；深色模式下 surface 比轨道还暗，不能用
    val selectedColor = if (isDark) DarkOutline else MaterialTheme.colorScheme.surface
    val selectedContent = MaterialTheme.colorScheme.onSurface
    val unselectedContent = MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(MaterialTheme.shapes.small)
            .background(trackColor)
            .padding(2.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = selectedIndex == index
            val animatedBackground by animateColorAsState(
                targetValue = if (isSelected) selectedColor else Color.Transparent,
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                label = "segment_bg"
            )
            val animatedTextColor by animateColorAsState(
                targetValue = if (isSelected) selectedContent else unselectedContent,
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                label = "segment_text"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(animatedBackground)
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onSelect(index) }
                    )
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    fontSize = 15.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = animatedTextColor,
                    maxLines = 1
                )
            }
        }
    }
}
