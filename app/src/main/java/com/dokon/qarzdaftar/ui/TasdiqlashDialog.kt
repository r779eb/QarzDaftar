package com.dokon.qarzdaftar.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dokon.qarzdaftar.ai.AiNatija
import com.dokon.qarzdaftar.data.Bolim

@Composable
fun TasdiqlashDialog(
    natija: AiNatija,
    onSaqlash: (ism: String, summa: Double, mahsulotlar: String?, muddat: String?, bolim: String) -> Unit,
    onBekorQilish: () -> Unit
) {
    var ism by remember { mutableStateOf(natija.ism ?: "") }
    var summaMatn by remember { mutableStateOf(natija.summa?.let { "%.0f".format(it) } ?: "") }
    var mahsulotlar by remember { mutableStateOf(natija.mahsulotlar ?: "") }
    var muddat by remember { mutableStateOf(natija.muddat ?: "") }
    var bolim by remember { mutableStateOf(natija.bolim) }

    AlertDialog(
        onDismissRequest = onBekorQilish,
        title = { Text("Tasdiqlang") },
        text = {
            Column {
                natija.matn?.let {
                    Text("Eshitilgani: \"$it\"", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                }
                OutlinedTextField(value = ism, onValueChange = { ism = it }, label = { Text("Ism") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = summaMatn,
                    onValueChange = { summaMatn = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Summa (so'm)") },
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = mahsulotlar, onValueChange = { mahsulotlar = it }, label = { Text("Mahsulotlar (ixtiyoriy)") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = muddat, onValueChange = { muddat = it }, label = { Text("Muddat (ixtiyoriy)") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                Row {
                    listOf(Bolim.QARZ to "Qarz", Bolim.YOQILGI to "Yoqilg'i", Bolim.FOIZ to "Foiz").forEach { (qiymat, nom) ->
                        FilterChip(
                            selected = bolim == qiymat,
                            onClick = { bolim = qiymat },
                            label = { Text(nom) },
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val summa = summaMatn.toDoubleOrNull() ?: 0.0
                    if (ism.isNotBlank() && summa > 0) {
                        onSaqlash(ism.trim(), summa, mahsulotlar.ifBlank { null }, muddat.ifBlank { null }, bolim)
                    }
                },
                enabled = ism.isNotBlank() && (summaMatn.toDoubleOrNull() ?: 0.0) > 0
            ) { Text("Saqlash") }
        },
        dismissButton = { TextButton(onClick = onBekorQilish) { Text("Bekor qilish") } }
    )
}
