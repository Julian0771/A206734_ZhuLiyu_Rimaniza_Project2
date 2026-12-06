package com.a206734.siramiq.ui.screens

// ╔══════════════════════════════════════════════════════════════╗
// 屏 4 / 6 —— DETAIL（详情，带路由参数）
//
//  这一屏把 Lab 4 的三件事一次演完：
//    ① 路由参数：entryId 从 detail/{entryId} 里取回来
//    ② ViewModel：拿 id 去 ViewModel 换完整的 IrrigationEntry
//    ③ Intent：点 Share 调起系统分享面板（Part A 里的 intent 用法）
//    ④ Project 1 新增：Delete this entry —— 从共享列表移除后，
//       历史屏少一行、首页水量下降、汇总条形图变短，三处一起变。
//       （详情页原有的路由信息说明卡已按需求移除，本屏不再展示路由细节。）
//
//  ⭐ 讲师 Q&A：为什么不直接把整个对象传过去？
//     -> 路由参数只能是字符串/基础类型，且要能存进 back stack。
//        传对象需要序列化；一旦系统杀进程重建，参数还在，对象就没了。
//        所以标准做法是「传 id，回来查」。
// ╚══════════════════════════════════════════════════════════════╝

import android.content.Intent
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

import com.a206734.siramiq.data.SiramIQViewModel

@Composable
fun EntryDetailScreen(
    entryId: String,
    viewModel: SiramIQViewModel,
    onBackToHome: () -> Unit,
    onDeleted: () -> Unit = {}
) {
    val context = LocalContext.current

    // ⭐ 路由参数 → ViewModel 里的对象。
    val entry = viewModel.entryById(entryId)

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            if (entry == null) {
                // 路由参数对不上（比如记录被删）时的兜底。
                Text(
                    text = "Entry not found",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "No entry with id \"$entryId\".",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            } else {
                // 标题区：地块名 + 记录时间。两个字段都来自路由参数换回来的对象。
                Text(
                    text = entry.plotName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = entry.loggedAt,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                // 大数字卡 —— 沿用 Lab 3 的水量大卡样式。
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                        Text(
                            text = "WATER LOGGED",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.80f)
                        )
                        Text(
                            text = "${entry.litresText} L",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "${entry.millilitres} ml",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                    }
                }

                // 明细：三条 label / value。
                DetailCard(
                    pairs = listOf(
                        "Plot" to entry.plotName,
                        "Volume" to "${entry.millilitres} ml",
                        "Note" to entry.note,
                        "Recorded" to entry.loggedAt,
                        // Project 2 · 支柱 4：录入时若盖了位置戳，这里能看到。
                        "Location" to entry.coordsText
                    )
                )

                // ---------- 动作 ----------
                // 左边返回首页、右边调系统分享面板（隐式 Intent）。
                // 两个按钮各占一半宽度：Button 与 OutlinedButton 用不同权重，
                // 主操作（回家）是实心按钮，次操作（分享）是描边按钮。
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 18.dp)
                ) {
                    Button(
                        onClick = onBackToHome,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Back to home", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = {
                            // ⭐ Intent：把这条记录交给别的 App（短信、邮件、笔记…）。
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "SiramIQ · ${entry.plotName}: ${entry.litresText} L " +
                                            "(${entry.millilitres} ml) at ${entry.loggedAt}. " +
                                            "Note: ${entry.note}"
                                )
                            }
                            context.startActivity(
                                Intent.createChooser(share, "Share this entry")
                            )
                        },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 10.dp)
                    ) {
                        Text("Share", style = MaterialTheme.typography.labelLarge)
                    }
                }

                // ---------- 删除这条 ----------
                // ⭐ 这是 App 里唯一「从共享列表里移除」的动作：
                //    _entries.removeAll{} → 历史屏少一行、首页水量减少、汇总条形变短，
                //    三处一起变，因为三处读的是同一个列表。
                TextButton(
                    onClick = {
                        if (viewModel.deleteEntry(entryId)) onDeleted()
                    },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    Text(
                        text = "Delete this entry",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

/**
 * ▫ 一张「标签 : 值」的明细卡 —— 详情页的 Plot / Volume / Note / Recorded 由它绘制。
 * ▫ 键值对用 Pair 列表传进来，所以同一套卡片既能画两条也能画六条，
 *    不需要为每种内容各写一个 Composable。
 * ▫ title 可选：当前没有调用点传值，保留是为了以后加带标题的卡片，
 *    不传就走 null 分支，不影响现有界面。
 */
@Composable
private fun DetailCard(
    pairs: List<Pair<String, String>>,
    title: String? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }
            pairs.forEachIndexed { index, (label, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = if (index == 0) 0.dp else 10.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(0.34f)
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(0.66f)
                    )
                }
            }
        }
    }
}
