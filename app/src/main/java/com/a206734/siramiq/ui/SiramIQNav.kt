package com.a206734.siramiq.ui

// ╔══════════════════════════════════════════════════════════════╗
//  Project 1 · Part 2 —— 路由表 + NavHost + AppBar
//
//  这个文件是整个 App 的「路牌」。六个屏分别住在哪、谁连着谁、
//  点返回键回到哪，全部只看这一个文件。
//
//       home ──► form ──► detail/{entryId}
//        │                    ▲
//        ├──► history ────────┘
//        ├──► insights ──► goal
//        └──► goal
//
//  ■ 三件 Navigation 的标准部件（讲师几乎必问）
//    ① NavController —— 管跳转的对象。rememberNavController() 拿到。
//    ② NavGraph      —— 路由表。这里由 NavHost 里的 composable() 声明。
//    ③ NavHost       —— 装当前屏的容器。route 变了就换里面显示的内容。
//
//  ■ 数据怎么在两屏之间走 —— 这里用了两种方式，缺一不可
//    (a) 共享 ViewModel：抬头就能读到同一份数据（首页的水量、
//        历史列表），不需要把对象塞进路由。
//    (b) 路由参数：detail/{entryId} 只传一个 id 字符串，
//        详情屏用 backStackEntry.arguments?.getString("entryId")
//        取回来，再去 ViewModel 换成完整的对象。
//        ⭐ 好处：进程被系统杀掉后重建，参数还在 back stack 里，
//           传整个对象就会丢。
// ╚══════════════════════════════════════════════════════════════╝

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.a206734.siramiq.R
import com.a206734.siramiq.data.SiramIQViewModel
import com.a206734.siramiq.ui.screens.CommunityScreen
import com.a206734.siramiq.ui.screens.EntryDetailScreen
import com.a206734.siramiq.ui.screens.EntryFormScreen
import com.a206734.siramiq.ui.screens.GoalScreen
import com.a206734.siramiq.ui.screens.HistoryScreen
import com.a206734.siramiq.ui.screens.HomeScreen
import com.a206734.siramiq.ui.screens.InsightsScreen
import com.a206734.siramiq.ui.screens.LoginScreen
import com.a206734.siramiq.ui.screens.WeatherScreen

// ================================================================
//  ■ 路由表 —— 一个 enum 把「路由字符串」和「AppBar 标题」绑在一起。
// ================================================================
//  ⭐ 为什么用 enum 而不是散落的字符串？
//     打错一个字母，编译器不管，运行时直接崩（IllegalArgumentException:
//     navigation destination not found）。用 enum 拼 .route，至少
//     起点屏和跳转目标都只写一次。
enum class SiramIQRoute(val route: String, val title: String) {
    // ↓ Project 1 追加的登录屏 —— 现在它是起点
    LOGIN("login", "Sign in"),
    HOME("home", "SiramIQ"),
    HISTORY("history", "Irrigation history"),
    FORM("form", "Log watering"),
    DETAIL("detail/{entryId}", "Entry details"),
    // ↓ Project 1 新增的两屏
    INSIGHTS("insights", "Weekly insights"),
    GOAL("goal", "Weekly goal"),
    // ↓ Project 2 新增的两屏（第 8、9 屏）
    WEATHER("weather", "Rain advisor"),
    COMMUNITY("community", "Community wall");

    companion object {
        /** 路由参数的键名 —— 定义和取值必须用同一个常量。 */
        const val ENTRY_ID = "entryId"

        /** 详情屏的真实路径，例如 detail/entry-1234567890 */
        fun detailRoute(entryId: String) = "detail/$entryId"
    }
}

// ================================================================
//  ■ 根组件 —— 主题之内的第一个 Composable，导航从这里开始。
// ================================================================
@Composable
fun SiramIQApp(
    // ⭐ viewModel() 把 ViewModel 绑到「当前 Activity 的 ViewModelStore」。
    //    所以四个屏拿到的是**同一个实例** —— 这才是跨屏共享数据的原因。
    viewModel: SiramIQViewModel = viewModel()
) {
    val navController = rememberNavController()

    // ⭐ 监听返回栈变化：每次跳转，这里都会给出「现在在哪一屏」。
    //    顶部标题和返回箭头都靠它决定。
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val isHome = currentRoute == SiramIQRoute.HOME.route
    val isLogin = currentRoute == SiramIQRoute.LOGIN.route
    val title = when (currentRoute) {
        SiramIQRoute.LOGIN.route -> SiramIQRoute.LOGIN.title
        SiramIQRoute.HISTORY.route -> SiramIQRoute.HISTORY.title
        SiramIQRoute.FORM.route -> SiramIQRoute.FORM.title
        SiramIQRoute.DETAIL.route -> SiramIQRoute.DETAIL.title
        SiramIQRoute.INSIGHTS.route -> SiramIQRoute.INSIGHTS.title
        SiramIQRoute.GOAL.route -> SiramIQRoute.GOAL.title
        SiramIQRoute.WEATHER.route -> SiramIQRoute.WEATHER.title
        SiramIQRoute.COMMUNITY.route -> SiramIQRoute.COMMUNITY.title
        else -> SiramIQRoute.HOME.title
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SiramIQTopBar(
                title = title,
                showBack = !isHome && !isLogin,   // ⭐ 登录屏和首页都不显示返回箭头。
                onBack = { navController.navigateUp() }
            )
        }
    ) { innerPadding ->

        // ⭐⭐ 导航的核心：NavHost。route 切换 = 换掉里面显示的 Composable。
        NavHost(
            navController = navController,
            // ⭐ 起点改成登录屏：没登录就看不到首页。
            startDestination = SiramIQRoute.LOGIN.route,
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {

            // ---------- 屏 0：登录（Project 1 追加） ----------
            composable(route = SiramIQRoute.LOGIN.route) {
                LoginScreen(
                    viewModel = viewModel,
                    onLoggedIn = {
                        // 登录成功：跳到首页，并把登录页从返回栈摘掉，
                        // 否则按返回键会退回登录页。
                        navController.navigate(SiramIQRoute.HOME.route) {
                            popUpTo(SiramIQRoute.LOGIN.route) { inclusive = true }
                        }
                    }
                )
            }

            // ---------- 屏 1：首页 / 概览 ----------
            composable(route = SiramIQRoute.HOME.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onLogWatering = { navController.navigate(SiramIQRoute.FORM.route) },
                    onOpenHistory = { navController.navigate(SiramIQRoute.HISTORY.route) },
                    onOpenInsights = { navController.navigate(SiramIQRoute.INSIGHTS.route) },
                    onOpenGoal = { navController.navigate(SiramIQRoute.GOAL.route) },
                    onOpenWeather = { navController.navigate(SiramIQRoute.WEATHER.route) },
                    onOpenCommunity = { navController.navigate(SiramIQRoute.COMMUNITY.route) },
                    onEntryClick = { id -> navController.navigate(SiramIQRoute.detailRoute(id)) },
                    onSignOut = {
                        // 退出登录：清状态，回登录页，并把整个返回栈清空，
                        // 避免返回键回到已退出的首页。
                        viewModel.logout()
                        navController.navigate(SiramIQRoute.LOGIN.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                )
            }

            // ---------- 屏 2：历史列表 ----------
            composable(route = SiramIQRoute.HISTORY.route) {
                HistoryScreen(
                    viewModel = viewModel,
                    onEntryClick = { id ->
                        // ⭐ 跳转时把 id 拼进路由 —— 这就是「传参」。
                        navController.navigate(SiramIQRoute.detailRoute(id))
                    },
                    onBackHome = { navController.popBackStack() }
                )
            }

            // ---------- 屏 3：录入表单 ----------
            composable(route = SiramIQRoute.FORM.route) {
                EntryFormScreen(
                    viewModel = viewModel,
                    onSaved = { newId ->
                        // 存完直接看这条记录的详情 —— 顺便演示跨屏取数。
                        navController.navigate(SiramIQRoute.detailRoute(newId))
                    },
                    onCancel = { navController.popBackStack() }
                )
            }

            // ---------- 屏 4：详情（带路由参数） ----------
            composable(
                route = SiramIQRoute.DETAIL.route,
                arguments = listOf(
                    // ⭐ 声明参数类型。少了这行，arguments 里取不到值。
                    navArgument(SiramIQRoute.ENTRY_ID) { type = NavType.StringType }
                )
            ) { entry ->
                // ⭐ 取参：从 back stack 条目里读回来。
                val entryId = entry.arguments?.getString(SiramIQRoute.ENTRY_ID).orEmpty()
                EntryDetailScreen(
                    entryId = entryId,
                    viewModel = viewModel,
                    onBackToHome = {
                        // 回首页并清掉中间屏，避免返回键又跳回详情。
                        navController.popBackStack(SiramIQRoute.HOME.route, inclusive = false)
                    },
                    onDeleted = {
                        // 删完回到列表 —— 少一行，看得见效果。
                        navController.popBackStack(SiramIQRoute.HOME.route, inclusive = false)
                        navController.navigate(SiramIQRoute.HISTORY.route)
                    }
                )
            }

            // ---------- 屏 5：本周汇总（Project 1 新增） ----------
            composable(route = SiramIQRoute.INSIGHTS.route) {
                InsightsScreen(
                    viewModel = viewModel,
                    onBackHome = { navController.popBackStack() },
                    onChangeGoal = { navController.navigate(SiramIQRoute.GOAL.route) }
                )
            }

            // ---------- 屏 6：周目标设置（Project 1 新增） ----------
            composable(route = SiramIQRoute.GOAL.route) {
                GoalScreen(
                    viewModel = viewModel,
                    onBackHome = { navController.popBackStack() }
                )
            }

            // ---------- 屏 7：降雨建议（Project 2 新增 · GPS + REST API） ----------
            composable(route = SiramIQRoute.WEATHER.route) {
                WeatherScreen(
                    viewModel = viewModel,
                    onLogWatering = { navController.navigate(SiramIQRoute.FORM.route) },
                    onOpenCommunity = { navController.navigate(SiramIQRoute.COMMUNITY.route) }
                )
            }

            // ---------- 屏 8：社区水源墙（Project 2 新增 · Firestore） ----------
            composable(route = SiramIQRoute.COMMUNITY.route) {
                CommunityScreen(viewModel = viewModel)
            }
        }
    }
}

// ================================================================
//  ■ 顶部 AppBar —— 起点屏显示标题，其它屏多一个返回箭头。
// ================================================================
//  ⭐ 这就是 codelab 里「让 AppBar 响应导航」的做法：用当前 route
//    决定要不要画返回键，而不是每个屏各自硬写死一个。
@Composable
private fun SiramIQTopBar(
    title: String,
    showBack: Boolean,
    onBack: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            } else {
                // 起点屏左侧留一点空，让标题和返回箭头那一档对齐。
                Row(modifier = Modifier.size(width = 12.dp, height = 1.dp)) {}
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = if (showBack) 2.dp else 10.dp)
            )
        }
    }
}
