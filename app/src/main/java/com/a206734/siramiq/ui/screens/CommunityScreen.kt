package com.a206734.siramiq.ui.screens

// ╔══════════════════════════════════════════════════════════════╗
//  屏 9 / 9 —— COMMUNITY WATER WALL（Project 2 新增 · 支柱 3）
//
//  Firestore 上的共享数据：一个人省下的水、一个人发现的漏，
//  全村人打开 App 都能看见 —— 这是「shared community data」，
//  不是「把自己的记录备份到云上」。
//
//  ⭐ Live Q&A 必问：这屏和 Home 有什么区别？
//    -> Home 读 Room，是本机的、私有的、离线的；
//       这一屏读 Firestore，是共享的、实时的、要联网的。
//       同一份「浇水」事实，两个存储层回答两个不同的问题。
//
//  ⭐ 没有 google-services.json 时为什么不是崩溃，而是这张说明卡？
//    -> 外部配置缺失是**可预期的**状态。App 要能跑起来告诉用户
//       缺什么、怎么补，而不是闪退。这也是 FirebaseApp.getApps()
//       那道判断的意义。
// ╚══════════════════════════════════════════════════════════════╝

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.a206734.siramiq.data.SiramIQViewModel
import com.a206734.siramiq.data.remote.CommunityPost
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CommunityScreen(viewModel: SiramIQViewModel) {
    var kind by remember { mutableStateOf(CommunityPost.KIND_SAVED) }
    var amountText by remember { mutableStateOf("") }
    var messageText by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = "COMMUNITY WALL",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "What the village saved today",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Saved water and leak reports are published to Firestore, " +
                    "so every phone in the community sees them within a second.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
            )

            if (!viewModel.communityConfigured) {
                CloudNotConfiguredCard()
                return@Column
            }

            // ---------- 发布表单 ----------
            ElevatedCard(
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Post to the wall",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KindChip(
                            text = "Saved water",
                            selected = kind == CommunityPost.KIND_SAVED,
                            onClick = { kind = CommunityPost.KIND_SAVED },
                            modifier = Modifier.weight(1f)
                        )
                        KindChip(
                            text = "Leak report",
                            selected = kind == CommunityPost.KIND_LEAK,
                            onClick = { kind = CommunityPost.KIND_LEAK },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { text ->
                            if (text.length <= 6 && text.all { it.isDigit() }) amountText = text
                        },
                        label = { Text("Litres saved (optional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    )

                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { if (it.length <= 90) messageText = it },
                        label = { Text("Note (e.g. hose burst at Plot B)") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    )

                    run {
                        Button(
                            onClick = {
                                viewModel.publishCommunityPost(
                                    kind = kind,
                                    // 「升」输入、存「毫升」—— 单位统一在数据层之前换算。
                                    millilitres = (amountText.toIntOrNull() ?: 0) * 1000,
                                    message = messageText
                                )
                                amountText = ""
                                messageText = ""
                            },
                            enabled = !viewModel.communityPublishing,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        ) {
                            if (viewModel.communityPublishing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Text("  Publishing…", style = MaterialTheme.typography.labelLarge)
                            } else {
                                Text("Publish", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            viewModel.communityNotice?.let { notice ->
                Text(
                    text = notice,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
            viewModel.communityError?.let { error ->
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }

            // ---------- 列表 ----------
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LIVE FEED",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (viewModel.communityLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(
                        text = "${viewModel.communityPosts.size} posts",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (viewModel.communityPosts.isEmpty() && !viewModel.communityLoading) {
                Text(
                    text = "Nothing on the wall yet. Be the first to post.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
                // Firestore 在规则拒绝时会**静默重连**，不一定马上回调 error。
                // 所以空列表时给一句诊断提示，避免演示现场对着 0 posts 干等。
                Text(
                    text = "If this stays empty after posting, check Firestore → Rules: " +
                        "test mode allows reads and writes, locked mode does not.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            viewModel.communityPosts.forEach { post ->
                PostRow(post)
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun KindChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val container = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val content = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = container,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = content
            )
        }
    }
}

@Composable
private fun PostRow(post: CommunityPost) {
    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
    ) {
        Row(modifier = Modifier.padding(14.dp)) {
            // 左侧色条区分「节水」和「漏水」，比多一行字更快被看到。
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 44.dp)
                    .background(
                        color = if (post.isLeak) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        shape = CircleShape
                    )
            )
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (post.isLeak) "LEAK" else "SAVED",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (post.isLeak) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                    if (post.millilitres > 0) {
                        Text(
                            text = "  ·  ${post.litresText}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "  ·  ${timeText(post.createdAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (post.message.isNotBlank()) {
                    Text(
                        text = post.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Text(
                    text = if (post.coordsText.isNotBlank()) {
                        "${post.author} · ${post.coordsText}"
                    } else {
                        post.author
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun CloudNotConfiguredCard() {
    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Cloud is not configured",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "This screen reads and writes a Firestore collection. " +
                    "The build has no Firebase credentials, so the app keeps working " +
                    "and shows this note instead of a crash.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                text = "To enable it: create a Firebase project, add an Android app " +
                    "with package name com.a206734.siramiq, download google-services.json " +
                    "and put it in the app/ folder. Rebuild — no code change needed.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}

private fun timeText(epochMillis: Long): String =
    if (epochMillis <= 0L) "—"
    else SimpleDateFormat("dd MMM HH:mm", Locale.US).format(Date(epochMillis))
