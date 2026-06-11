package com.caiwuguan.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Typography

// ============================================================
// 财务官 — Apple-inspired Typography
//
// 设计原则（源自 Apple.com 解析）：
//   1. 字体栈：优先使用系统字体，保证各平台原生观感
//      - Android: Roboto
//      - iOS/macOS: SF Pro Display / SF Pro Text
//      - Fallback: Inter（开源替代）→ system-ui
//   2. Display 档位使用负 letter-spacing，重现 Apple 的"紧凑"标题节奏
//   3. Body 用 17px（不是常见的 16px），营造"阅读而非扫视"的节奏
//   4. 权重阶梯：300 / 400 / 600 / 700（刻意没有 500）
//   5. 行高：Display 紧凑 (1.07–1.20)，Body 宽松 (1.47)
// ============================================================

// 字体栈 —— 使用 Android 系统 SansSerif（Roboto 在 Android 12+ 已高度现代化，观感接近 Inter）
// 在 iOS / macOS 上浏览器预览时会自动回退到 SF Pro Text。
// 后续若想替换为 Inter / HarmonyOS Sans / MiSans 等，只需修改此变量。
private val AppDisplay: FontFamily = FontFamily.SansSerif

val Typography = Typography(
    // ===== Display —— 超大标题（Hero 数字、年度统计、大金额）=====
    displayLarge = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.SemiBold,
        fontSize = 56.sp,
        lineHeight = 60.sp,        // 1.07
        letterSpacing = (-0.28).sp // Apple tight
    ),
    displayMedium = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.SemiBold,
        fontSize = 40.sp,
        lineHeight = 44.sp,        // 1.10
        letterSpacing = 0.sp
    ),
    displaySmall = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.SemiBold,
        fontSize = 34.sp,
        lineHeight = 50.sp,        // 1.47（Display 档位中的例外，便于多行）
        letterSpacing = (-0.374).sp
    ),

    // ===== Headline —— 页面标题、区块头 =====
    headlineLarge = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 32.sp,        // 1.14
        letterSpacing = 0.2.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,        // ~1.33
        letterSpacing = 0.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 25.sp,        // 1.19
        letterSpacing = 0.23.sp
    ),

    // ===== Title —— 卡片标题、列表项主文 =====
    titleLarge = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 21.sp,        // 1.24（Apple body-strong）
        letterSpacing = (-0.374).sp
    ),
    titleSmall = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,        // 1.29
        letterSpacing = (-0.224).sp
    ),

    // ===== Body —— 正文字号，17px 是 Apple 的"阅读节奏"=====
    bodyLarge = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 25.sp,        // 1.47
        letterSpacing = (-0.374).sp
    ),
    bodyMedium = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,        // 1.47
        letterSpacing = (-0.2).sp
    ),
    bodySmall = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,        // 1.43
        letterSpacing = (-0.224).sp
    ),

    // ===== Label —— 按钮、Chip、导航项、标签 =====
    labelLarge = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 17.sp,        // 1.0（CTA 按钮紧凑）
        letterSpacing = 0.sp
    ),
    labelMedium = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 18.sp,        // 1.29
        letterSpacing = (-0.224).sp
    ),
    labelSmall = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 12.sp,        // 1.0
        letterSpacing = (-0.12).sp
    ),
)

// ============================================================
// 扩展文本样式（Material 3 Typography 没有覆盖的场景）
// ============================================================
object AppTextStyles {
    /** 法律细字 / 底部说明（12px / 400 / -0.12px） */
    val FinePrint = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 14.sp,
        letterSpacing = (-0.12).sp
    )

    /** 微法律字（10px / 400 / -0.08px） */
    val MicroLegal = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = (-0.08).sp
    )

    /** 大气 Hero CTA 按钮（18px / 300 —— 罕见轻权重） */
    val ButtonLarge = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.Light,
        fontSize = 18.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp
    )

    /** 轻量氛围文案（24px / 300） */
    val LeadAiry = TextStyle(
        fontFamily = AppDisplay,
        fontWeight = FontWeight.Light,
        fontSize = 24.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp
    )
}
