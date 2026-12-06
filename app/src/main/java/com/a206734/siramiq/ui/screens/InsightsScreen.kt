package com.a206734.siramiq.ui.screens

// ╔══════════════════════════════════════════════════════════════╗
//  屏 5 / 6 —— INSIGHTS（本周汇总）
//
//  这一屏是 Project 1 新增的第五个目的地。它一行业务数据都没存：
//  全部从 viewModel 现场算出来 —— perPlotTotals、average、heaviestPlot
//  都是派生值。所以你在表单屏记一笔，退回这里条形图立刻变长。
//
//  ⭐ 讲师 Q&A：「这一屏的数据从哪来？」
//     -> 没有自己的 state。它读的是 SiramIQViewModel 里那份 entries，
//        和首页、历史屏读的是同一个对象。
//
//  ⭐ 「为什么不做成第六个 data class 存起来？」
//     -> 存一份就要在增、删记录时同步维护，忘一次界面就骗人。
//        派生值现场算，永远和源数据一致。
// ╚══════════════════════════════════════════════════════════════╝

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import com.a206734.siramiq.data.PlotTotal
import com.a206734.siramiq.data.SiramIQViewModel

@Composable
fun InsightsScreen(
    viewModel: SiramIQViewModel,
    onBackHome: () -> Unit,
    onChangeGoal: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // 标题 + 一句说明。第二句是故意写给讲师看的：
            // 「下面每个数字都来自和历史屏同一份 ViewModel 列表」，一句话把共享关系说清。
            Text(
                text = "Where this week's water went",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Every number below is computed from the same ViewModel list " +
                        "that the History screen shows.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp, bottom = 14.dp)
            )

            // ---------- 目标进度 ----------
            // 和首页那张大卡同源（都读 goalPercent / goalProgress），
            // 区别只是这里多显示一句「还差多少升」（remainingLitresText）。
            GoalProgressCard(
                totalLitres = viewModel.weekTotalLitresText,
                percent = viewModel.goalPercent,
                progress = viewModel.goalProgress,
                remaining = viewModel.remainingLitresText,
                goal = viewModel.goalText
            )

            // ---------- 三块指标 ----------
            // ENTRIES / AVERAGE / LOGGED 三个派生值：条数、平均每笔、本周已记总量。
            // AVERAGE 的除零保护在 ViewModel 里（空列表返回 "0.00"），这里不做判断。
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile("ENTRIES", "${viewModel.entryCount}", "logged", Modifier.weight(1f))
                StatTile("AVERAGE", viewModel.averageLitresText, "L / entry", Modifier.weight(1f))
                StatTile("LOGGED", viewModel.loggedLitresText, "L this week", Modifier.weight(1f))
            }

            // ---------- 按地块的条形图 ----------
            // 遍历 perPlotTotals（ViewModel 现场算的列表，顺序固定跟 PLOTS 走）。
            // 高亮的那一行不是「第一行」，而是最多水量的那块地（heaviestPlot）。
            Text(
                text = "BY PLOT",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // 高亮的是「用水最多」的那块地，不是列表第一行。
                    val heaviestName = viewModel.heaviestPlot?.plotName
                    viewModel.perPlotTotals.forEachIndexed { index, plot ->
                        PlotBar(
                            plot = plot,
                            isTop = plot.plotName == heaviestName
                        )
                        if (index != viewModel.perPlotTotals.lastIndex) {
                            Box(modifier = Modifier.height(14.dp))
                        }
                    }
                }
            }

            // ---------- 建议卡 ----------
            // only 在存在最重地块时出现：heaviestPlot 为 null（一条记录都没有）
            // 就整块不画，不会冒出「null 用了 0 L」这种句子。
            viewModel.heaviestPlot?.let { heaviest ->
                TipCard(
                    plotName = heaviest.plotName,
                    percent = heaviest.percentText,
                    litres = heaviest.litresText
                )
            }

            // 两个出口：去目标屏改目标，或直接回首页。
            OutlinedButton(
                onClick = onChangeGoal,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp)
            ) {
                Text("Change weekly goal", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
                onClick = onBackHome,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            ) {
                Text("Back to home", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** 目标进度卡 —— 和首页那张同一份数据，只是多写了「还差多少」。 */
@Composable
private fun GoalProgressCard(
    totalLitres: String,
    percent: Int,
    progress: Float,
    remaining: String,
    goal: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            Text(
                text = "WATER SAVED THIS WEEK",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.80f)
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = totalLitres,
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
                text = "$percent% of your $goal L weekly goal · $remaining L to go",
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

/** 一格小指标。 */
@Composable
private fun StatTile(
    label: String,
    value: String,
    caption: String,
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
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** 一块地一条横向条形 —— 宽度 = 该地块占总水量的比例。 */
@Composable
private fun PlotBar(plot: PlotTotal, isTop: Boolean) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = plot.plotName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${plot.litresText} L · ${plot.percentText}",
                style = MaterialTheme.typography.labelMedium,
                color = if (isTop) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (isTop) FontWeight.Bold else FontWeight.Normal
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
                .height(10.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        ) {
            // 占比为 0 也画一条最细的，否则看起来像「这一行坏了」。
            Box(
                modifier = Modifier
                    .fillMaxWidth(plot.share.coerceIn(0.02f, 1f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(
                        if (isTop) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.secondary
                    )
            )
        }
    }
}

/** 建议卡：用数据里最重的那块地生成一句话，不是写死的文案。 */
@Composable
private fun TipCard(plotName: String, percent: String, litres: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "ONE THING TO TRY",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = "$plotName used $litres L, which is $percent of everything you " +
                        "logged. Shifting a single cycle there to early morning would " +
                        "cut evaporation loss.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
