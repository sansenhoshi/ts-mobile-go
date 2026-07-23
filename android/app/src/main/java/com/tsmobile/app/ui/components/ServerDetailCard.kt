package com.tsmobile.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.tsmobile.app.data.ConnectionState
import com.tsmobile.app.data.ServerInfo
import com.tsmobile.app.ui.theme.UiTokens

@Composable
fun ServerDetailCard(
    serverInfo: ServerInfo?,
    serverName: String,
    serverAddress: String,
    connectionState: ConnectionState?,
    onDisconnect: () -> Unit,
    onDismiss: () -> Unit,
) {
    var showDisconnectDialog by remember { mutableStateOf(false) }
    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.8f).dp

    DetailSheetScaffold(
        title = serverName.ifEmpty { "服务器详情" },
        subtitle = serverAddress,
        onDismiss = onDismiss,
        modifier = Modifier.padding(UiTokens.Spacing.Large),
        maxHeight = maxHeight,
        content = { ServerInfoSection(serverInfo, connectionState) },
        footer = {
            OutlinedButton(
                onClick = { showDisconnectDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Icon(Icons.Default.LinkOff, contentDescription = null)
                Spacer(Modifier.width(UiTokens.Spacing.Small))
                Text("断开连接")
            }
        },
    )

    if (showDisconnectDialog) {
        DisconnectConfirmDialog(
            onConfirm = { showDisconnectDialog = false; onDisconnect() },
            onDismiss = { showDisconnectDialog = false },
        )
    }
}

@Composable
private fun ServerInfoSection(serverInfo: ServerInfo?, connectionState: ConnectionState?) {
    Column(verticalArrangement = Arrangement.spacedBy(UiTokens.Spacing.Small)) {
        DetailInfoRow("状态", when (connectionState) {
            is ConnectionState.Connected -> "已连接"
            is ConnectionState.Disconnecting -> "断开中..."
            is ConnectionState.Reconnecting -> "重连中 (${connectionState.attempt}/${connectionState.maxAttempts})"
            is ConnectionState.Disconnected -> "已断开"
            null -> "未连接"
        })
        if (serverInfo == null) {
            Text("正在加载服务器信息...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            DetailInfoRow("在线人数", "${serverInfo.clientsOnline} / ${serverInfo.maxClients}")
            DetailInfoRow("频道数", "${serverInfo.channelsOnline}")
            if (serverInfo.version.isNotEmpty()) DetailInfoRow("版本", serverInfo.version)
            if (serverInfo.platform.isNotEmpty()) DetailInfoRow("平台", serverInfo.platform)
            (serverInfo.uptime.toLongOrNull() ?: 0).takeIf { it > 0 }?.let { DetailInfoRow("运行时长", formatUptime(it)) }
            if (serverInfo.welcomeMessage.isNotEmpty()) {
                Spacer(Modifier.height(UiTokens.Spacing.Small))
                Text("欢迎消息", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(serverInfo.welcomeMessage, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private fun formatUptime(seconds: Long): String {
    val days = seconds / 86400
    val hours = (seconds % 86400) / 3600
    val minutes = (seconds % 3600) / 60
    return when { days > 0 -> "${days}天${hours}小时"; hours > 0 -> "${hours}小时${minutes}分钟"; else -> "${minutes}分钟" }
}
