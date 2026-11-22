package com.a206734.siramiq.ui.screens

// ╔══════════════════════════════════════════════════════════════╗
// 屏 3 / 6 —— FORM（录入表单）
//
//  这一屏是**演示 ViewModel 的最强证据**：把字打进去 → 转屏 →
//  文字还在。因为草稿不在 Composable 里，在 ViewModel 里。
//
//  ⭐ 讲师 Live Q&A 最狠的一招：把 remember 改回来，转屏就会丢。
//     现场要能说清「为什么 remember 会丢、ViewModel 不会」：
//     · remember  活在 Composition 里，Activity 重建 → 整棵重组树丢弃
//     · ViewModel 活在 ViewModelStore 里，Activity 重建时被保留
//
//  ⭐ 另一个可能被要求现场改的点：把字段加上 @Composable 外的
//     savedStateHandle，也能活；或者把 plot 列表换掉 —— 都在这个文件。
// ╚══════════════════════════════════════════════════════════════╝

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import com.a206734.siramiq.data.IrrigationEntry
import com.a206734.siramiq.data.SiramIQViewModel

/**
 * 三块地 —— 定义在 IrrigationEntry.PLOTS，全 App 只有一份。
 * 表单屏用它做选项，汇总屏用它做分组，两边永远对得上。
 */
private val plots = IrrigationEntry.PLOTS

@Composable
fun EntryFormScreen(
    viewModel: SiramIQViewModel,
    onSaved: (String) -> Unit,
    onCancel: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(
                text = "New watering entry",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Pick a plot, type millilitres, save. Everything you type is " +
                        "held by the ViewModel, so it survives a screen rotation.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
            )

            // ---------- 地块选择 ----------
            Text(
                text = "PLOT",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(modifier = Modifier.padding(top = 8.dp)) {
                plots.forEach { plot ->
                    PlotOption(
                        label = plot,
                        selected = viewModel.draftPlot == plot,
                        onClick = { viewModel.setPlot(plot) }
                    )
                }
            }

            // ---------- 水量 ----------
            OutlinedTextField(
                value = viewModel.draftAmount,
                onValueChange = viewModel::setAmount,
                label = { Text("Water (ml)") },
                placeholder = { Text("e.g. 2500") },
                singleLine = true,
                isError = viewModel.draftError != null,
                shape = MaterialTheme.shapes.small,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )

            // ---------- 备注 ----------
            OutlinedTextField(
                value = viewModel.draftNote,
                onValueChange = viewModel::setNote,
                label = { Text("Note (optional)") },
                placeholder = { Text("e.g. After fertiliser") },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )

            if (viewModel.draftError != null) {
                Text(
                    text = viewModel.draftError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // ---------- 动作 ----------
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        // ⭐ 存进 ViewModel，拿回新 id，再去详情屏。
                        val newId = viewModel.saveDraft()
                        if (newId != null) onSaved(newId)
                    },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save entry", style = MaterialTheme.typography.labelLarge)
                }
                TextButton(
                    onClick = {
                        viewModel.resetDraft()
                        onCancel()
                    },
                    shape = MaterialTheme.shapes.small
                ) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge)
                }
            }

            // ---------- 说明卡 ----------
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "WHERE THIS STATE LIVES",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "SiramIQViewModel · draftPlot / draftAmount / draftNote",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }
}

/** ▫ 一个可点的地块选项 —— 选中 = 主色边框 + primaryContainer 底色。 */
@Composable
private fun PlotOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (selected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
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
                    text = "SELECTED",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}
