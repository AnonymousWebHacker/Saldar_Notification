package life.andre.message487

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun OverviewScreen(settings: ForwardingSettings, permissions: PermissionState, connected: Boolean,
    busy: Boolean, onConnection: () -> Unit, onSources: () -> Unit, model: ConnectionViewModel) {
    val ready = settings.notifications && permissions.notifications && connected && settings.packages.isNotEmpty()
    val status = when {
        settings.paused -> R.string.forwarding_paused
        ready -> R.string.forwarding_ready
        !settings.ready() -> R.string.setup_connection
        !permissions.notifications || !connected -> R.string.needs_setup
        else -> R.string.choose_sources
    }
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Panel {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(if (settings.paused) Icons.Outlined.PauseCircle else Icons.Outlined.SyncAlt, null,
                        tint = if (settings.paused) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(status), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        SupportingText(stringResource(if (settings.paused) R.string.paused_description else R.string.overview_description))
                    }
                }
                HorizontalDivider()
                StatusLine(stringResource(R.string.this_device), settings.deviceCode, Icons.Outlined.Smartphone)
                StatusLine(stringResource(R.string.forwarding_status), stringResource(if (settings.paused) R.string.stopped else R.string.running), Icons.Outlined.SyncAlt)
                StatusLine(stringResource(R.string.notification_listener_status),
                    stringResource(if (permissions.notifications && connected) R.string.running else R.string.stopped), Icons.Outlined.Notifications)
                StatusLine(stringResource(R.string.webhook_status), stringResource(if (settings.ready()) R.string.configured else R.string.not_configured), Icons.Outlined.Cloud)
                StatusLine(stringResource(R.string.selected_apps, settings.packages.size),
                    stringResource(if (settings.notifications) R.string.source_on else R.string.source_off), Icons.Outlined.Apps)
                FilledTonalButton(onClick = { model.pause(!settings.paused) }, enabled = !busy && settings.ready(),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Icon(if (settings.paused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(if (settings.paused) R.string.resume_forwarding else R.string.pause))
                }
            }
        }
        item {
            OutlinedButton(onClick = onConnection, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Link, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.connection_heading))
            }
        }
        item {
            OutlinedButton(onClick = onSources, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Notifications, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.sources_tab))
            }
        }
        if (settings.captureFailed) item {
            TextButton(onClick = model::clearError, enabled = !busy) { Text(stringResource(R.string.dismiss)) }
        }
    }
}

@Composable
private fun StatusLine(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
