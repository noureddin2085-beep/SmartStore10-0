package com.smartstore.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.smartstore.app.data.AdminAuditLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AuditLogScreen(logs: List<AdminAuditLog>) {
    val sc = LocalSmartStoreColors.current
    val cs = MaterialTheme.colorScheme
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(logs, query) {
        val q = query.trim()
        logs.filter {
            q.isEmpty() || it.action.contains(q, true) || it.username.contains(q, true) || it.accessMethod.contains(q, true)
        }
    }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.History, null, tint = cs.primary)
            Text(tr("سجل التدقيق"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Text(
            tr("كل العمليات الحساسة: إلغاء فواتير، جرد، إغلاق دوام، كلمات سر…"),
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(tr("بحث في السجل")) },
            shape = RoundedCornerShape(14.dp)
        )
        Text(tr("{0} سجل", filtered.size), style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
        if (filtered.isEmpty()) {
            Text(tr("لا توجد سجلات بعد"), color = cs.onSurfaceVariant)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(filtered, key = { it.id }) { log ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = sc.subtleSurface),
                    border = BorderStroke(1.dp, sc.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(log.action, fontWeight = FontWeight.SemiBold, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Text(
                            listOf(
                                log.username,
                                log.accessMethod,
                                SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(log.timestamp))
                            ).joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
