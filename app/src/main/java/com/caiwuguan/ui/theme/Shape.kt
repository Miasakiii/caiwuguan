package com.caiwuguan.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// ============================================================
// 财务官 — Apple-inspired Shape System
//
// Apple 的圆角语法（源自 apple-DESIGN.md）：
//   xs  5px  —— 极小工具元素（Chip 内的徽标 / 状态指示灯）
//   sm  8px  —— 紧凑控件（深色实用按钮 / 内联图片）
//   md  11px —— 胶囊次级按钮（Pearl Button）
//   lg  18px —— 卡片 / 实用网格（Store Utility Card）
//   pill 9999px —— 主 CTA / 搜索框 / Chip（Apple 的招牌）
//   full 50% —— 圆形浮层控件
//
// 原则：
//   - 不要混用档位；每个元素只选一个语法正确的档位
//   - 全出血（full-bleed）容器用 RoundedCornerShape(0)
//   - 卡片一律 lg (18dp)，按钮一律 pill
// ============================================================

val AppleShapes = Shapes(
    extraSmall = RoundedCornerShape(5.dp),   // xs
    small      = RoundedCornerShape(8.dp),   // sm
    medium     = RoundedCornerShape(11.dp),  // md
    large      = RoundedCornerShape(18.dp),  // lg
    extraLarge = RoundedCornerShape(28.dp),  // 超大容器（弹窗 / 底表）
)

// 扩展档位 —— 不在 Material Shapes 枚举中，调用方直接引用
object AppShapes {
    val Pill = RoundedCornerShape(9999.dp)          // 主 CTA / Chip / Search
    val Full = RoundedCornerShape(percent = 50)     // 圆形浮层按钮
    val None = RoundedCornerShape(0.dp)             // 全出血容器

    // 别名 —— 语义化调用
    val ButtonPrimary = Pill
    val ButtonUtility = RoundedCornerShape(8.dp)
    val ButtonPearl = RoundedCornerShape(11.dp)
    val Card = RoundedCornerShape(18.dp)
    val Chip = Pill
    val SearchInput = Pill
}
