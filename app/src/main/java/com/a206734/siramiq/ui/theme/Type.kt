package com.a206734.siramiq.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ═══════════════════════════════════════════════════════════════
//  SiramIQ — Lab 3 · TYPOGRAPHY (the "T" in Material theming)
//
//  ■ 这个文件在做什么 / WHAT THIS FILE DOES
//    Material 3 的字体有固定层级：display / headline / title /
//    body / label，每级三档（Large / Medium / Small）。
//    这里把整个层级定义成 SiramIQ 自己的一套，然后交给 Theme.kt。
//
//    M3 has five type roles in three sizes each. We define the whole
//    scale once here; Theme.kt passes it to MaterialTheme, and every
//    Text() in the app can just use it:
//
//        style = MaterialTheme.typography.headlineMedium
//
//  ■ ⭐ 为什么不用硬写 fontSize
//    写死 fontSize = 42.sp 的话，换主题、改字号（系统辅助功能）
//    都不会跟着变。用 typography 里的样式，改一处全体生效。
//    Hard-coded sp values ignore theme + system font scaling;
//    named styles follow both.
//
//  ■ ⭐ 讲师 Q&A 最可能问
//    "标题用的是什么样式？" -> MaterialTheme.typography.headlineSmall
//    "想把标题调大？"       -> 改下面 headlineSmall 的 fontSize。
// ═══════════════════════════════════════════════════════════════

val SiramIQTypography = Typography(

    // ---------- Display：超大字，只给全屏数字用 ----------
    displaySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 40.sp,
        lineHeight = 46.sp,
        letterSpacing = (-0.5).sp
    ),

    // ---------- Headline：页面 / 卡片大标题 ----------
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,          // ⭐ 问候语「ZHU LIYU · A206734」用这一档。
        lineHeight = 26.sp,
        letterSpacing = 0.sp
    ),

    // ---------- Title：区块标题 ----------
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.1.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),

    // ---------- Body：正文 ----------
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,          // ⭐ 大部分说明文字用这一档。
        lineHeight = 19.sp,
        letterSpacing = 0.2.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.2.sp
    ),

    // ---------- Label：小标签、按钮、徽章 ----------
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,          // ⭐ 「WATER SAVED THIS WEEK」这种全大写小标签。
        lineHeight = 15.sp,
        letterSpacing = 0.8.sp      // 全大写时拉开一点字距更好读。
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp
    )
)
