package com.smartstore.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.smartstore.app.data.Product

/**
 * جرد المخزون: إدخال الكمية الفعلية ومقارنتها بالنظام ثم تطبيق الفروقات.
 */
@Composable
fun StockCountScreen(
    products: List<Product>,
    canEdit: Boolean,
    onApply: (productId: Long, countedQty: Int) -> Unit
) {
    val sc = LocalSmartStoreColors.current
    val cs = MaterialTheme.colorScheme
    var query by rememberSaveable { mutableStateOf("") }
    var onlyDiff by rememberSaveable { mutableStateOf(false) }
    // local counted values: productId -> text
    val counted = remember { mutableStateMapOf<Long, String>() }

    val filtered = remember(products, query) {
        val q = query.trim()
        products.filter {
            q.isEmpty() || it.name.contains(q, true) || it.sku.contains(q, true) || it.category.contains(q, true)
        }.sortedBy { it.name }
    }

    val rows = remember(filtered, counted.toMap(), onlyDiff) {
        filtered.map { p ->
            val text = counted[p.id]
            val n = text?.toIntOrNull()
            Triple(p, text, n)
        }.filter { (p, _, n) -> !onlyDiff || (n != null && n != p.qty) }
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(tr("جرد المخزون"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            tr("أدخل الكمية الفعلية ثم اضغط تطبيق. الفرق يُحدَّث في المخزون ويُسجَّل في سجل التدقيق."),
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(tr("بحث")) },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            shape = RoundedCornerShape(14.dp)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilterChip(
                selected = onlyDiff,
                onClick = { onlyDiff = !onlyDiff },
                label = { Text(tr("فروقات فقط")) }
            )
            Spacer(Modifier.weight(1f))
            Text(tr("{0} منتج", filtered.size), style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(rows, key = { it.first.id }) { (p, text, n) ->
                val diff = n?.let { it - p.qty }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = sc.subtleSurface),
                    border = BorderStroke(1.dp, sc.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Inventory, null, tint = cs.primary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(p.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    listOf(p.category, p.sku).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "—" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                            Text(tr("نظام: {0}", p.qty), fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = text ?: "",
                                onValueChange = { counted[p.id] = it.filter { ch -> ch.isDigit() } },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                label = { Text(tr("الكمية الفعلية")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                enabled = canEdit
                            )
                            if (diff != null && diff != 0) {
                                Text(
                                    if (diff > 0) "+$diff" else "$diff",
                                    color = if (diff > 0) EmeraldProfit else RoseAlert,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Button(
                                onClick = {
                                    val v = counted[p.id]?.toIntOrNull() ?: return@Button
                                    onApply(p.id, v)
                                },
                                enabled = canEdit && n != null && n != p.qty,
                                shape = RoundedCornerShape(12.dp)
                            ) { Text(tr("تطبيق")) }
                        }
                    }
                }
            }
        }
    }
}
