package com.a206734.siramiq.ui.screens

// ╔══════════════════════════════════════════════════════════════╗
//  屏 2 / 6 —— HISTORY（历史列表）
//
//  这一屏证明「同一份 ViewModel 数据可以被多个屏读」：
//  首页读的是汇总数字，这里读的是同一条列表的逐条内容。
//
//  ⭐ 点一张卡 → navigate("detail/$id")。传的是 id，不是对象。
// ╚══════════════════════════════════════════════════════════════╝

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

import com.a206734.siramiq.data.IrrigationEntry
import com.a206734.siramiq.data.SiramIQViewModel

@Composable
fun HistoryScreen(
    viewModel: SiramIQViewModel,
    onEntryClick: (String) -> Unit,
    onBackHome: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {

            // 顶部一行小字：条数 + 本周总量。两个数都直接读 ViewModel，
            // 所以在表单屏记一笔，退回这里数字已经变了。
            Text(
                text = "${viewModel.entryCount} entries · ${viewModel.weekTotalLitresText} L this week",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
            )

            // ⭐ LazyColumn = 只渲染屏幕内的行（相当于 Android 的 RecyclerView）。
            //    items(..., key = { it.id }) 的 key 很重要：删除中间一条时，
            //    Compose 靠 key 知道「哪一行被移走了」，不会把后面的内容错位刷新。
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(viewModel.entries, key = { it.id }) { entry ->
                    EntryRow(entry = entry, onClick = { onEntryClick(entry.id) })
                }
            }
        }
    }
}

/**
 * ▫ 列表里的一行 —— 左侧圆点、中间两行文字（地块名 + 时间/备注）、右侧水量。
 * ▫ Card(onClick=...) 整行可点：点进去传的是 entry.id，不是 entry 对象本身，
 *   详情屏再用 id 回 ViewModel 查 —— 这是路由参数的标准做法。
 */
@Composable
private fun EntryRow(entry: IrrigationEntry, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = entry.plotName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${entry.loggedAt} · ${entry.note}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "${entry.litresText} L",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
