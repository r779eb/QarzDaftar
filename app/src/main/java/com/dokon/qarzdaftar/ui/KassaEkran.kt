package com.dokon.qarzdaftar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dokon.qarzdaftar.data.KassaTuri
import com.dokon.qarzdaftar.viewmodel.AppViewModel

@Composable
fun KassaEkran(viewModel: AppViewModel) {
    val bugun = viewModel.bugunChegaralari()
    val yozuvlar by viewModel.kassaDao.bugungiYozuvlar(bugun.first, bugun.second).collectAsState(initial = emptyList())
    var dialogTuri by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Bugungi kassa", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { dialogTuri = KassaTuri.NAQD }, modifier = Modifier.weight(1f)) { Text("Naqd savdo") }
            Button(onClick = { dialogTuri = KassaTuri.KARTA }, modifier = Modifier.weight(1f)) { Text("Karta") }
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = { dialogTuri = KassaTuri.YOQILGI }, modifier = Modifier.fillMaxWidth()) {
            Text("Yoqilg'i (solyarka/benzin/avtol)")
        }

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()

        val jamiNaqd = yozuvlar.filter { it.turi == KassaTuri.NAQD }.sumOf { it.summa }
        val jamiKarta = yozuvlar.filter { it.turi == KassaTuri.KARTA }.sumOf { it.summa }
        val jamiYoqilgi = yozuvlar.filter { it.turi == KassaTuri.YOQILGI }.sumOf { it.summa }

        Spacer(Modifier.height(8.dp))
        Text("Naqd: ${summaniFormatlash(jamiNaqd)} so'm")
        Text("Karta: ${summaniFormatlash(jamiKarta)} so'm")
        Text("Yoqilg'i: ${summaniFormatlash(jamiYoqilgi)} so'm")

        Spacer(Modifier.height(16.dp))
        Text("Bugungi yozuvlar:", style = MaterialTheme.typography.titleSmall)

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(yozuvlar, key = { it.id }) { yozuv ->
                ListItem(
                    headlineContent = { Text("${yozuv.turi}: ${summaniFormatlash(yozuv.summa)} so'm") },
                    supportingContent = { yozuv.izoh?.let { Text(it) } }
                )
                HorizontalDivider()
            }
        }
    }

    if (dialogTuri != null) {
        var summaMatn by remember { mutableStateOf("") }
        var izoh by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { dialogTuri = null },
            title = { Text("Yangi yozuv") },
            text = {
                Column {
                    OutlinedTextField(
                        value = summaMatn,
                        onValueChange = { summaMatn = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Summa (so'm)") },
                        singleLine = true
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = izoh, onValueChange = { izoh = it }, label = { Text("Izoh (ixtiyoriy)") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val summa = summaMatn.toDoubleOrNull() ?: 0.0
                    if (summa > 0) viewModel.kassaYozuvQoshish(dialogTuri!!, summa, izoh.ifBlank { null })
                    dialogTuri = null
                }) { Text("Saqlash") }
            },
            dismissButton = { TextButton(onClick = { dialogTuri = null }) { Text("Bekor qilish") } }
        )
    }
}
