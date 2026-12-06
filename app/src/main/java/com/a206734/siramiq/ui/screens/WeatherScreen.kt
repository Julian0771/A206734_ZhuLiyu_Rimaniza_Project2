package com.a206734.siramiq.ui.screens

// ╔══════════════════════════════════════════════════════════════╗
//  屏 8 / 9 —— WEATHER ADVISOR（Project 2 新增 · 支柱 2 + 支柱 4）
//
//  这一屏是「GPS + REST API」两个支柱的交点，也是整个 App 里
//  唯一一个**先有硬件、再有网络、最后才有结论**的流程：
//
//     GPS 拿到地块坐标
//        -> Retrofit 把坐标发给 Open-Meteo
//        -> 拿回未来四天降雨
//        -> buildAdvice() 由数据算出「今天该不该浇」
//
//  ⭐ Live Q&A 最可能在这里追问的三件事：
//    ① 权限：为什么要运行时申请、拒绝之后会怎样
//       -> 拒绝不会崩，退回「上次存过的坐标」；再没有就显示提示。
//    ② 网络：失败怎么办
//       -> weatherError 有值，界面显示原因 + 重试按钮，不吞错。
//    ③ 为什么建议是算出来的，不是写死的
//       -> 见 weatherAdvice；阈值就在 buildAdvice 里，换城市就换结论。
// ╚══════════════════════════════════════════════════════════════╝

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.a206734.siramiq.data.SiramIQViewModel
import com.a206734.siramiq.data.location.LocationPermission
import com.a206734.siramiq.data.remote.DailyRain
import com.a206734.siramiq.data.remote.RainVerdict

@Composable
fun WeatherScreen(
    viewModel: SiramIQViewModel,
    onLogWatering: () -> Unit,
    onOpenCommunity: () -> Unit
) {
    val context = LocalContext.current
    var permissionGranted by remember { mutableStateOf(LocationPermission.granted(context)) }

    // 运行时权限：用户点「允许」之后立刻拉一次。
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        permissionGranted = LocationPermission.granted(context)
        if (permissionGranted) viewModel.refreshWeather()
    }

    // 第一次进入时，如果已经有权限而且还没数据，自动拉一次。
    LaunchedEffect(Unit) {
        if (permissionGranted && viewModel.weatherDays.isEmpty()) {
            viewModel.refreshWeather()
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = "RAIN ADVISOR",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Should you water today?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Your GPS position is sent to Open-Meteo, and the forecast " +
                    "decides whether this cycle can be skipped.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
            )

            if (!permissionGranted) {
                PermissionCard(
                    onRequest = {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                )
            }

            // ---------- 建议大卡 ----------
            AdviceCard(viewModel = viewModel)

            // ---------- 坐标 / 数据来源 ----------
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SourceDot()
                Text(
                    text = if (viewModel.weatherCoordsText.isBlank()) {
                        "Waiting for a fix…"
                    } else {
                        "${viewModel.weatherCoordsText} · updated ${viewModel.weatherUpdatedText}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            // ---------- 四天降雨 ----------
            if (viewModel.weatherDays.isNotEmpty()) {
                Text(
                    text = "NEXT FOUR DAYS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
                )
                val maxMm = viewModel.weatherDays.maxOf { it.millimetres }.coerceAtLeast(1.0)
                viewModel.weatherDays.forEach { day ->
                    RainRow(day = day, maxMm = maxMm)
                }
            }

            viewModel.weatherError?.let { error ->
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            // ---------- 动作 ----------
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    if (permissionGranted) viewModel.refreshWeather()
                    else permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                },
                enabled = !viewModel.weatherLoading,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (viewModel.weatherLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "  Fetching…",
                        style = MaterialTheme.typography.labelLarge
                    )
                } else {
                    Text("Refresh forecast", style = MaterialTheme.typography.labelLarge)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onLogWatering,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Log watering", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onOpenCommunity,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Community", style = MaterialTheme.typography.labelLarge)
                }
            }

            Text(
                text = "Data: Open-Meteo (open-meteo.com) · no API key required. " +
                    "1 mm of rain over 1 m² is 1 L of water not pumped.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun PermissionCard(onRequest: () -> Unit) {
    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Location is off",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "The forecast needs the coordinates of your plot. " +
                    "Without them the app falls back to the last position it stored.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
            Button(
                onClick = onRequest,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Text("Allow location", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun AdviceCard(viewModel: SiramIQViewModel) {
    val advice = viewModel.weatherAdvice
    val verdict = advice?.verdict ?: RainVerdict.UNKNOWN
    val (container, content) = verdictColors(verdict)

    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(container)
                .padding(20.dp)
        ) {
            Text(
                text = verdictLabel(verdict),
                style = MaterialTheme.typography.labelMedium,
                color = content.copy(alpha = 0.75f)
            )
            Text(
                text = advice?.headline ?: "No forecast yet",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = content,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                text = advice?.detail ?: "Allow location access and tap refresh to begin.",
                style = MaterialTheme.typography.bodyMedium,
                color = content.copy(alpha = 0.9f),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun RainRow(day: DailyRain, maxMm: Double) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = day.label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(width = 108.dp, height = 18.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(5.dp)
                )
        ) {
            val fraction = (day.millimetres / maxMm).toFloat().coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceAtLeast(0.02f))
                    .height(10.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(5.dp)
                    )
            )
        }
        Text(
            text = "${day.mmText}  ${day.probabilityText}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 10.dp)
        )
    }
}

@Composable
private fun SourceDot() {
    Box(
        modifier = Modifier
            .size(6.dp)
            .background(color = MaterialTheme.colorScheme.primary, shape = CircleShape)
    )
}

private fun verdictLabel(verdict: RainVerdict): String = when (verdict) {
    RainVerdict.SKIP -> "SKIP THIS CYCLE"
    RainVerdict.HALF -> "WATER LESS"
    RainVerdict.IRRIGATE -> "IRRIGATE AS PLANNED"
    RainVerdict.UNKNOWN -> "NO DATA"
}

@Composable
private fun verdictColors(verdict: RainVerdict): Pair<Color, Color> = when (verdict) {
    RainVerdict.SKIP -> MaterialTheme.colorScheme.tertiaryContainer to
        MaterialTheme.colorScheme.onTertiaryContainer
    RainVerdict.HALF -> MaterialTheme.colorScheme.secondaryContainer to
        MaterialTheme.colorScheme.onSecondaryContainer
    RainVerdict.IRRIGATE -> MaterialTheme.colorScheme.primaryContainer to
        MaterialTheme.colorScheme.onPrimaryContainer
    RainVerdict.UNKNOWN -> MaterialTheme.colorScheme.surfaceContainerHighest to
        MaterialTheme.colorScheme.onSurfaceVariant
}
