package com.ideacommons.app.ui.welcome

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Welcome / onboarding screen shown on first app launch.
 * Explains the purpose, philosophy, and usage conventions of Idea Commons.
 *
 * @param onGetStarted Callback when the user taps "开始探索".
 */
@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn() + slideInVertically { it / 2 }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // App title
                Text(
                    text = "灵感公地",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Idea Commons",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn() + slideInVertically { it / 3 }
        ) {
            Column {
                SectionText(
                    title = "🧠 这里是什么地方？",
                    body = "灵感公地是一个开放的创意共享社区。\n\n" +
                            "在这里，你可以发布你的奇思妙想——无论是一个改变世界的技术方案、" +
                            "一件先锋的艺术作品构想、一个有趣的社会实验，还是天马行空的纯幻想设定。"
                )

                Spacer(modifier = Modifier.height(24.dp))

                SectionText(
                    title = "📜 使用公约",
                    body = "1. 尊重授权：每个创意都受其作者选择的 Creative Commons 协议保护\n" +
                            "2. 友善评论：交流时保持礼貌和建设性\n" +
                            "3. 鼓励组队：找到志同道合的人一起实现创意\n" +
                            "4. 开放共享：平台数据对社区开放，创意内容版权归作者所有"
                )

                Spacer(modifier = Modifier.height(24.dp))

                SectionText(
                    title = "⚖️ 授权说明",
                    body = "提交创意时，你需要选择一种 Creative Commons 授权协议。\n" +
                            "这决定了他人如何使用你的创意内容。\n\n" +
                            "• CC BY-SA 4.0：允许商业使用和修改，但必须署名并以相同协议共享\n" +
                            "• CC BY-NC-SA 4.0：仅允许非商业使用\n" +
                            "• CC BY-ND 4.0：允许使用但不得修改\n" +
                            "• CC0：放弃版权，作品进入公共领域\n\n" +
                            "选择请谨慎，提交后不可修改授权类型哦！"
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onGetStarted,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = "开始探索",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SectionText(title: String, body: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
    )
}
