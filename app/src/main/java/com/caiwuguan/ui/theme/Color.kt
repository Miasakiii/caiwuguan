package com.caiwuguan.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================
// 财务官 — Trace-inspired Color System
// 参考：Trace 记账 App（黑色大卡片 + 彩色小卡片 + 大量留白）
// 原则：浅色明亮主题为主；深色模式保留 OLED 质感；
//       统一 20dp 圆角、柔和阴影、宽裕间距；
//       记账语义色（收入/支出）独立保留。
// ============================================================

// ===== Brand / Accent =====
val ActionBlue = Color(0xFF007AFF)             // iOS 蓝，交互主色
val ActionBlueFocus = Color(0xFF0071E3)
val ActionBlueOnDark = Color(0xFF2997FF)

// ===== Trace Accent =====
val TraceAmber = Color(0xFFFFB800)             // Trace 标志性琥珀黄
val TraceAmberContainer = Color(0xFFFFF4CC)    // 琥珀黄浅底
val TraceAmberOnContainer = Color(0xFF7A5800)

// ===== Light Surface =====
val CanvasWhite = Color(0xFFFFFFFF)            // 主画布
val CanvasParchment = Color(0xFFF2F2F7)        // iOS 系统灰背景（页面底色）
val SurfacePearl = Color(0xFFFAFAFC)
val SurfaceChipTranslucent = Color(0xFFD2D2D7)

// ===== Dark Surface =====
val SurfaceBlack = Color(0xFF000000)
val SurfaceTileDark1 = Color(0xFF1C1C1E)       // Trace 黑色卡片底色
val SurfaceTileDark2 = Color(0xFF2C2C2E)
val SurfaceTileDark3 = Color(0xFF3A3A3C)

// ===== Ink / Text =====
val Ink = Color(0xFF1C1C1E)                    // 近黑正文
val InkMuted80 = Color(0xFF3A3A3C)
val InkMuted48 = Color(0xFF8E8E93)             // 次级文本
val BodyMuted = Color(0xFFAEAEB2)              // 深色上次级文本

// ===== Hairline / Divider =====
val Hairline = Color(0xFFE5E5EA)               // iOS separator
val DividerSoft = Color(0xFFF2F2F7)

// ===== Semantic / Accounting =====
val IncomeGreen = Color(0xFF34C759)            // iOS 绿
val IncomeGreenBright = Color(0xFF30D158)
val IncomeGreenContainer = Color(0xFFE8F8ED)
val ExpenseRed = Color(0xFFFF3B30)             // iOS 红
val ExpenseRedBright = Color(0xFFFF453A)
val ExpenseRedContainer = Color(0xFFFDE8E8)

// 分类色（Trace 风格，明亮饱和）
val CategoryDining = Color(0xFFFF9500)
val CategoryTransport = Color(0xFF5AC8FA)
val CategoryShopping = Color(0xFFAF52DE)
val CategoryHousing = Color(0xFF007AFF)
val CategoryEntertainment = Color(0xFFFF2D55)
val CategoryMedical = Color(0xFFFF3B30)
val CategoryEducation = Color(0xFF5856D6)
val CategoryOther = Color(0xFF8E8E93)

// ===== Material 3 Scheme 映射 =====
val Primary = ActionBlue
val OnPrimary = Color(0xFFFFFFFF)
val PrimaryContainer = Color(0xFFD6EAFF)
val OnPrimaryContainer = Color(0xFF003A75)

val Secondary = Color(0xFF8E8E93)
val OnSecondary = Color(0xFFFFFFFF)
val SecondaryContainer = CanvasParchment
val OnSecondaryContainer = Ink

val Tertiary = Color(0xFF5856D6)
val OnTertiary = Color(0xFFFFFFFF)
val TertiaryContainer = Color(0xFFE8E7FF)
val OnTertiaryContainer = Color(0xFF1D1B8F)

val Error = ExpenseRed
val OnError = Color(0xFFFFFFFF)
val ErrorContainer = ExpenseRedContainer
val OnErrorContainer = Color(0xFF5C0000)

// 浅色模式画布
val Background = CanvasParchment               // iOS 系统灰
val OnBackground = Ink
val Surface = CanvasWhite                      // 卡片白
val OnSurface = Ink
val SurfaceVariant = CanvasParchment
val OnSurfaceVariant = InkMuted48
val Outline = Hairline
val OutlineVariant = DividerSoft

// ===== 深色模式 =====
val DarkPrimary = ActionBlueOnDark
val DarkOnPrimary = Color(0xFFFFFFFF)
val DarkPrimaryContainer = Color(0xFF004A8C)
val DarkOnPrimaryContainer = Color(0xFFD6EAFF)

val DarkSecondary = Color(0xFF8E8E93)
val DarkOnSecondary = Color(0xFFFFFFFF)
val DarkSecondaryContainer = SurfaceTileDark2
val DarkOnSecondaryContainer = Color(0xFFE5E5EA)

val DarkTertiary = Color(0xFF7D7AFF)
val DarkOnTertiary = Color(0xFFFFFFFF)
val DarkTertiaryContainer = Color(0xFF3D3BB0)
val DarkOnTertiaryContainer = Color(0xFFE8E7FF)

val DarkError = ExpenseRedBright
val DarkOnError = Color(0xFFFFFFFF)
val DarkErrorContainer = Color(0xFF6E0000)
val DarkOnErrorContainer = Color(0xFFFFDAD4)

val DarkBackground = SurfaceBlack
val DarkOnBackground = Color(0xFFE5E5EA)
val DarkSurface = SurfaceTileDark1
val DarkOnSurface = Color(0xFFE5E5EA)
val DarkSurfaceVariant = SurfaceTileDark2
val DarkOnSurfaceVariant = Color(0xFF8E8E93)
val DarkOutline = Color(0xFF48484A)
val DarkOutlineVariant = Color(0xFF38383A)

// ===== Trace 专用组件色 =====
@Deprecated("Use ActionBlue", ReplaceWith("ActionBlue"))
val Seed = ActionBlue
val AccentYellow = TraceAmber
val AccentYellowContainer = TraceAmberContainer
val OnAccentYellowContainer = TraceAmberOnContainer
val IncomeGreenLight = IncomeGreenContainer
val IncomeGreenDark = IncomeGreen
val ExpenseRedLight = ExpenseRedContainer
val ExpenseRedDark = ExpenseRed
val BalanceYellowLight = Color(0xFFFFF8E1)
val BalanceYellowDark = Color(0xFFF5A623)

// Trace 黑色大卡片
val PrimaryCardBackground = SurfaceTileDark1
val PrimaryCardOnBackground = Color(0xFFFFFFFF)

// Trace 分段控制器
val SegmentedControlBackground = Color(0xFFE5E5EA)   // iOS 灰色分段底色
val SegmentedControlSelected = CanvasWhite            // 选中项白色
val SegmentedControlSelectedText = Ink                // 选中项文字深色
val SegmentedControlUnselectedText = InkMuted48       // 未选中项灰色
