package com.tsmobile.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.tsmobile.app.data.ConnectionState
import com.tsmobile.app.ui.theme.UiTokens
import com.tsmobile.app.ui.theme.semanticColors

/**
 * 重连横幅 — 显示在频道列表页顶部。
 *
 * 对应 docs/UI架构设计.md 5.4 断线重连：
 * "自动重连：最多尝试 5 次，间隔递增（2s → 4s → 8s → 16s → 30s）"
 */
@Composable
fun ReconnectBanner(
    reconnectState: ConnectionState.Reconnecting,
    onManualReconnect: () -> Unit,
    onAbandon: () -> Unit,
) {
    val semanticColors = MaterialTheme.semanticColors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = semanticColors.warningContainer,
        contentColor = semanticColors.onWarningContainer,
        tonalElevation = UiTokens.Elevation.Subtle,
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = UiTokens.Spacing.Large,
                vertical = UiTokens.Spacing.Medium,
            ),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = semanticColors.warning,
                    modifier = Modifier.size(UiTokens.Size.IconMedium),
                )
                Spacer(Modifier.width(UiTokens.Spacing.Small))
                Text(
                    text = "连接已断开",
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Spacer(Modifier.height(UiTokens.Spacing.ExtraSmall))
            Text(
                text = "正在尝试重连... (${reconnectState.attempt}/${reconnectState.maxAttempts})",
                style = MaterialTheme.typography.bodySmall,
            )

            if (reconnectState.reason.isNotEmpty()) {
                Text(
                    text = reconnectState.reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = semanticColors.onWarningContainer.copy(alpha = 0.7f),
                )
            }

            Spacer(Modifier.height(UiTokens.Spacing.Small))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onManualReconnect) {
                    Text("手动重连")
                }
                TextButton(
                    onClick = onAbandon,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text("放弃")
                }
            }
        }
    }
}
