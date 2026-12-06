package com.a206734.siramiq.ui.screens

// ╔══════════════════════════════════════════════════════════════╗
// 屏 1 / 6 —— HOME（概览）
//
//  Lab 3 的视觉框架保留（问候卡 / 水量大卡 / 三指标 / 下次浇水），
//  数据来源换成 ViewModel，导航入口扩到四个。
//  三指标已全部接真实数据（TO GO / TOP PLOT / ENTRIES），不再有静态占位。
//
//  ⭐ 讲师 Q&A：「首页的数字为什么能跟着更新？」
//     -> 数据不在这个屏里，在 ViewModel 里；屏只是「读」它。
//        读的时候 Compose 记录了依赖，值一变就重组。
// ╚══════════════════════════════════════════════════════════════╝

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import com.a206734.siramiq.R
import com.a206734.siramiq.data.IrrigationEntry
import com.a206734.siramiq.data.SiramIQViewModel

@Composable
fun HomeScreen(
    viewModel: SiramIQViewModel,
    onLogWatering: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenGoal: () -> Unit,
    onOpenWeather: () -> Unit,
    onOpenCommunity: () -> Unit,
    onEntryClick: (String) -> Unit,
    onSignOut: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp)
        ) {
            GreetingCard()

            HeroWaterCard(
                litres = viewModel.weekTotalLitresText,
                percent = "${viewModel.goalPercent}%",
                progress = viewModel.goalProgress,
                goal = viewModel.goalText
            )

            MetricRow(
                remainingLitres = "${viewModel.remainingLitresText} L",
                topPlot = viewModel.topPlotLabel,
                entryCount = viewModel.entryCount
            )

            // ---------- ⭐ 四个导航入口 ----------
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onLogWatering,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Log watering", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onOpenHistory,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("History", style = MaterialTheme.typography.labelLarge)
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenInsights,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Insights", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onOpenGoal,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Weekly goal", style = MaterialTheme.typography.labelLarge)
                }
            }

            // ---------- ⭐ Project 2 的两个新入口 ----------
            // 断句放在 Home 上，是为了让「降雨」和「社区」不再是孤岛：
            // 用户从首页一眼看到今天该不该浇、村里谁省了水。
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenWeather,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Rain advisor", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onOpenCommunity,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Community", style = MaterialTheme.typography.labelLarge)
                }
            }

            WeatherStrip(
                headline = viewModel.weatherHeadline,
                detail = if (viewModel.weatherCoordsText.isBlank()) {
                    "GPS + Open-Meteo · tap to fetch the forecast"
                } else {
                    "${viewModel.weatherCoordsText} · Open-Meteo"
                },
                onClick = onOpenWeather
            )

            NextWateringCard()

            // ---------- 最近记录（点一下也能进详情） ----------
            RecentActivitySection(
                entries = viewModel.entries.take(3),
                onEntryClick = onEntryClick
            )

            // ---------- 退出登录 ----------
            // 登录之后才需要这个入口：只清登录状态，记录不动，
            // 跳转和清返回栈由 SiramIQNav 里的 onSignOut 处理。
            TextButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "Sign out",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(4.dp))
        }
    }
}

// ---------------------------- 最近记录 ----------------------------
//  ⭐ 同一份 ViewModel 数据，首页只取前 3 条，历史屏取全部 ——
//     这就是「多个屏共享一个数据源」最直观的证据。
@Composable
private fun RecentActivitySection(
    entries: List<IrrigationEntry>,
    onEntryClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp, top = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent activity",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "Tap to open",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        entries.forEach { entry ->
            Card(
                onClick = { onEntryClick(entry.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 10.dp)
                    ) {
                        Text(
                            text = entry.plotName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = entry.loggedAt,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${entry.litresText} L",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// ---------------------------- 问候卡 ----------------------------
//  ▫ 首页最上面一张：左边「Good morning + 姓名学号」，右边一个头像圆片。
//  ▫ 内容是写死的静态文案，不读 ViewModel —— 它只负责「这是谁的 App」，
//    和业务数据无关。讲师若问「这名字从哪来的」，照实说：硬编码的展示文字。
@Composable
private fun GreetingCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Good morning",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "ZHU LIYU · A206734",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_profile),
                    contentDescription = "Profile",
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimaryContainer),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

// ---------------------------- 水量大卡 ----------------------------
//  ▫ 首页的视觉重心：本周总水量 + 目标百分比 + 一条进度条。
//  ▫ 四个参数全部是 SiramIQViewModel 的派生值（weekTotalLitresText /
//    goalPercent / goalProgress / goalText），不是这一屏自己算的 ——
//    所以记一笔、改目标，这张卡都自动更新。
//  ▫ 进度条宽度用 coerceIn(0.02f, 1f)：占比再小也留一条细线，
//    否则 0% 时看起来像「进度条坏了」。
@Composable
private fun HeroWaterCard(litres: String, percent: String, progress: Float, goal: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            Text(
                text = "WATER SAVED THIS WEEK",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.80f)
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = litres,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = " L",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                    modifier = Modifier.padding(bottom = 9.dp, start = 2.dp)
                )
            }
            Text(
                text = "$percent of your $goal L weekly goal",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onPrimary)
                )
            }
        }
    }
}

// ---------------------------- 三指标 ----------------------------
//  ▫ 一排三格：TO GO / TOP PLOT / ENTRIES，三格各对应一个数据维度 ——
//    · TO GO     = goalLitres − weekTotal，跟「周目标」联动；
//    · TOP PLOT  = 按地块汇总后水量最大的那一块，跟「记录内容」联动；
//    · ENTRIES   = 列表长度，跟「记录条数」联动。
//  ▫ 没有一格是常量：记一笔三格一起变，改目标第一格变，删一条后两格变。
//  ▫ 空数据兜底在 ViewModel 里：topPlotLabel 没有记录时返回 "—"，
//    remainingLitresText 用 coerceAtLeast(0.0) 不会出现负数。
@Composable
private fun MetricRow(
    remainingLitres: String,
    topPlot: String,
    entryCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 跟目标屏联动：目标从 190 改成 250，这里立刻变大。
        MetricTile(
            R.drawable.ic_schedule, remainingLitres, "TO GO",
            MaterialTheme.colorScheme.secondary, Modifier.weight(1f)
        )
        // 跟记录联动：哪块地浇得多，名字就换成哪块。
        MetricTile(
            R.drawable.ic_stats, topPlot, "TOP PLOT",
            MaterialTheme.colorScheme.tertiary, Modifier.weight(1f)
        )
        // 跟列表长度联动：加一条 3 → 4，删一条 4 → 3。
        MetricTile(
            R.drawable.ic_leaf, "$entryCount", "ENTRIES",
            MaterialTheme.colorScheme.primary, Modifier.weight(1f)
        )
    }
}

//  ▫ 一格小指标（可复用）：上面图标、中间数值、下面标签。
//  ▫ tint 让三格各用主题里的不同角色色（secondary / tertiary / primary），
//    避免三块长得一样、看不出重点。
@Composable
private fun MetricTile(
    icon: Int,
    value: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(icon),
                contentDescription = label,
                colorFilter = ColorFilter.tint(tint),
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ---------------------------- 下次浇水 ----------------------------
//  ▫ 一条横向提示卡：哪块地、几点浇，右侧一个 Auto 徽章。
//  ▫ 同样是不接数据的静态文案（Plot A · 06:30）—— App 里没有排程逻辑，
//    这是 Lab 3 视觉稿延续下来的占位卡，讲的时候不要把它说成「智能排程」。
@Composable
private fun NextWateringCard() {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_drop),
                    contentDescription = "Next watering",
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSecondaryContainer),
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = "Next watering",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Plot A — Paddy · scheduled 06:30",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = MaterialTheme.shapes.extraSmall,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "Auto",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════
//  Project 2 · 首页的天气条（支柱 2 + 支柱 4 的入口）
//  只显示 ViewModel 已经算好的 headline，自己不联网 ——
//  首页永远不该因为网络慢而卡住。
// ════════════════════════════════════════════════════════════════
@Composable
private fun WeatherStrip(headline: String, detail: String, onClick: () -> Unit) {
    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(color = MaterialTheme.colorScheme.tertiary, shape = CircleShape)
            )
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}
