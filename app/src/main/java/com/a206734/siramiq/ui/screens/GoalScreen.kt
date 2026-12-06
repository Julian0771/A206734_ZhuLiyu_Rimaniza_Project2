package com.a206734.siramiq.ui.screens

// ╔══════════════════════════════════════════════════════════════╗
//  屏 6 / 6 —— GOAL（周目标设置）
//
//  这一屏是 Project 1 的第二个新增目的地，也是「可写共享状态」的
//  最强证据：在这里把目标从 190 L 改成 250 L，退回首页，
//  那张大卡的百分比会立刻从 71% 变成 54%。
//
//  为什么这比「只是加一屏」有价值：
//    ① 前面的屏都只「读」 state，这一屏「写」 state。
//    ② 写完之后另外两个屏（首页、汇总）立刻跟着变 —— 一行回调、
//       一个 mutableStateOf，没有事件总线、没有广播。
//
//  ⭐ 讲师 Live Q&A：「现场把这个目标改一下」
//     -> 改 GOAL_OPTIONS 数组，或直接点别的档位。
//        「现场让目标改完自动跳回首页」
//     -> 在 onApply 里加 navController.popBackStack()。
// ╚══════════════════════════════════════════════════════════════╝

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.a206734.siramiq.data.SiramIQViewModel

/** 可选档位 —— 现场要改目标，改这个数组就行。 */
private val GOAL_OPTIONS = listOf(120.0, 190.0, 250.0, 320.0)

@Composable
fun GoalScreen(
    viewModel: SiramIQViewModel,
    onBackHome: () -> Unit
) {
    val current = viewModel.goalLitres

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(
                text = "Weekly water goal",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Set how much water you aim to save this week. The home screen " +
                        "and the insights screen read this same value, so both update " +
                        "the moment you pick a new one.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
            )

            // ---------- 当前目标 ----------
            // 展示当前值 + 本周已浇量 + 达成百分比。
            // 三个数都从 ViewModel 的派生值读：goalText / weekTotalLitresText / goalPercent，
            // 所以选完新档位不用手动刷新，这一块自己重绘。
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Text(
                        text = "CURRENT GOAL",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.80f)
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = viewModel.goalText,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = " L / week",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                            modifier = Modifier.padding(bottom = 9.dp, start = 2.dp)
                        )
                    }
                    Text(
                        text = "You have logged ${viewModel.weekTotalLitresText} L · " +
                                "${viewModel.goalPercent}% of this goal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    )
                }
            }

            // ---------- 档位 ----------
            // 四档固定目标，点一下调 setGoal() —— 这是全 App 里唯一
            // 写「目标」这个共享状态的地方。
            Text(
                text = "PICK A TARGET",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GOAL_OPTIONS.forEach { litres ->
                    GoalOption(
                        litres = litres,
                        // 用 text 比对而不是 == 比 Double，避免浮点误差的坑。
                        selected = viewModel.goalText == litres.toInt().toString(),
                        onPick = { viewModel.setGoal(litres) }
                    )
                }
            }

            // ---------- 说明：这份 state 住在哪 ----------
            // 和表单屏的说明卡同一种做法：纯讲解用，不参与业务逻辑。
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "WHERE THIS STATE LIVES",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "SiramIQViewModel · goalLitres (mutableStateOf)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    Text(
                        text = "Picking a target calls setGoal(); the home screen's " +
                                "progress bar has already re-read it by the time you get back.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            // Done 只是返回上一屏（点击已通过 setGoal() 立即生效，
            // 不需要「保存」按钮 —— 这也是一种设计选择，讲的时候可以提）。
            Button(
                onClick = onBackHome,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp)
            ) {
                Text("Done", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** 一个可选档位。选中 = primaryContainer 底色 + 右侧标签。 */
@Composable
private fun GoalOption(litres: Double, selected: Boolean, onPick: () -> Unit) {
    val label = String.format(java.util.Locale.US, "%.0f L per week", litres)
    Card(
        onClick = onPick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (selected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected)
                    MaterialTheme.colorScheme.onPrimaryContainer
                else
                    MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                Text(
                    text = "CURRENT",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}
