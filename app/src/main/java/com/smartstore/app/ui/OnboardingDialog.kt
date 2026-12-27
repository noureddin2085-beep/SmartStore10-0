package com.smartstore.app.ui

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

object OnboardingPrefs {
    private const val P = "smartstore_onboarding"
    private const val K = "seen_v10_1"
    fun seen(ctx: Context) = ctx.getSharedPreferences(P, Context.MODE_PRIVATE).getBoolean(K, false)
    fun mark(ctx: Context) = ctx.getSharedPreferences(P, Context.MODE_PRIVATE).edit().putBoolean(K, true).apply()
}

@Composable
fun OnboardingDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("مرحباً بك في SmartStore"), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Text(tr("1) سجّل المبيعات من شاشة البيع — يمكنك إصدار فاتورة وطباعتها."))
                Text(tr("2) راقب المخزون والجرد من «المزيد» لضبط الكميات الفعلية."))
                Text(tr("3) أغلق الدوام يومياً بعد عدّ الصندوق لتطابق الأرقام."))
                Text(tr("4) النسخ الاحتياطي من القائمة يحمي بياناتك — فعّله بانتظام."))
                Text(tr("5) مركز الاستيراد والطباعة متاحان من «المزيد»."))
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("ابدأ")) } }
    )
}
