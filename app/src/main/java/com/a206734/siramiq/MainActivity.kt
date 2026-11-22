package com.a206734.siramiq

// ╔══════════════════════════════════════════════════════════════╗
//  SiramIQ — PROJECT 1 · Complete SDG Mobile Application
//  TTTM2213 Mobile Application Programming | A206734 ZHU LIYU
//  SDG 6 — Clean Water and Sanitation
//
//  ■ 这个文件只剩「入口」。Project 1 有 6 个屏，职责这样切：
//
//      MainActivity.kt   ← 你正在看的这个文件：只负责「装主题 + 上导航」
//      ui/SiramIQNav.kt  ← 路由表（6 条 route）、NavHost、顶部 AppBar
//      ui/screens/*.kt   ← 六个屏，一个屏一个文件
//      data/*.kt         ← data class + ViewModel（全 App 唯一的状态源）
//      ui/theme/*.kt     ← 沿用 Lab 3 由 #1B7F5A 生成的 Material 3 色板
//
//  ⭐ 讲师 Live Q&A 第一问通常是：「你的导航从哪里开始？」
//     -> 就是这个文件：setContent { SiramIQTheme { SiramIQApp() } }
//        SiramIQApp() 里面才有 NavHost；主题包在导航外面，
//        所以六个屏共用同一套颜色和字号。
//
//  ⭐ 第二问常见是：「一个 ViewModel 怎么让六个屏都拿到？」
//     -> SiramIQApp() 顶层调用一次 viewModel()，作为参数往下传。
//        谁都不 new，谁都不 setContent 一个自己的实例。
// ╚══════════════════════════════════════════════════════════════╝

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import com.a206734.siramiq.ui.SiramIQApp
import com.a206734.siramiq.ui.theme.SiramIQTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // ⭐ 主题在最外层 —— 六个屏全部继承这里的一套颜色 / 字号 / 圆角。
            SiramIQTheme {
                SiramIQApp()
            }
        }
    }
}
