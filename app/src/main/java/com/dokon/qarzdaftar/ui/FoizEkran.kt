package com.dokon.qarzdaftar.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import com.dokon.qarzdaftar.data.FoizMijoz
import com.dokon.qarzdaftar.data.FoizTuri
import com.dokon.qarzdaftar.viewmodel.AppViewModel

@Composable
fun FoizEkran(viewModel: AppViewModel) {
    val mijozlar by viewModel.foizDao.ochiqMijozlar().collectAsState(initial = emptyList())
    var yangiDialogOchiq by remember { mutableStateOf(false) }
    var tanlanganMijoz by remember { mutableStateOf<FoizMijoz?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Foiz daftari", style = MaterialTheme.typography.headlineSmall)
            Button(onClick = { yangiDialogOchiq = true }) { Text("Yangi") }
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(mijozlar, key = { it.id }) { mijoz ->
                ListItem(
                    headlineContent = { Text(mijoz.ism) },
                    supportingContent = { Text(run {
    val foizSumma = mijoz.summa * mijoz.foizStavka / 100.0
    val jami = mijoz.summa + foizSumma
    "${summaniFormatlash(mijoz.summa)} so'm + ${summaniFormatlash(foizSumma)} (${"%.0f".format(mijoz.foizStavka)}%, ${mijoz.turi}) = ${summaniFormatlash(jami)} so'm"
}) },
                    modifier = Modifier.clickable { tanlanganMijoz = mijoz }
                )
                HorizontalDivider()
            }
        }
    }

    if (yangiDialogOchiq) {
        var ism by remember { mutableStateOf("") }
        var summaMatn by remember { mutableStateOf("") }
        var stavka by remember { mutableStateOf(15.0) }
        var boshqaStavka by remember { mutableStateOf("") }
        var turi by remember { mutableStateOf(FoizTuri.MUDDATLI) }

        AlertDialog(
            onDismissRequest = { yangiDialogOchiq = false },
            title = { Text("Yangi foiz mijozi") },
            text = {
                Column {
                    OutlinedTextField(value = ism, onValueChange = { ism = it }, label = { Text("Ism") }, singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = summaMatn,
                        onValueChange = { summaMatn = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Summa (so'm)") },
                        singleLine = true
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Foiz stavkasi:")
                    Row {
                        listOf(5.0, 10.0, 15.0, 20.0).forEach { variant ->
                            FilterChip(
                                selected = stavka == variant && boshqaStavka.isBlank(),
                                onClick = { stavka = variant; boshqaStavka = "" },
                                label = { Text("${variant.toInt()}%") },
                                modifier = Modifier.padding(end = 4.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = boshqaStavka,
                        onValueChange = { boshqaStavka = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Boshqa % (ixtiyoriy)") },
                        singleLine = true
                    )
                    Spacer(Modifier.height(8.dp))
                    Row {
                        FilterChip(
                            selected = turi == FoizTuri.OYLIK,
                            onClick = { turi = FoizTuri.OYLIK },
                            label = { Text("Oylik foiz") },
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        FilterChip(
                            selected = turi == FoizTuri.MUDDATLI,
                            onClick = { turi = FoizTuri.MUDDATLI },
                            label = { Text("Muddatli kelishuv") }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val summa = summaMatn.toDoubleOrNull() ?: 0.0
                    val yakuniyStavka = boshqaStavka.toDoubleOrNull() ?: stavka
                    if (ism.isNotBlank() && summa > 0) viewModel.foizMijozQoshish(ism.trim(), summa, yakuniyStavka, turi)
                    yangiDialogOchiq = false
                }) { Text("Saqlash") }
            },
            dismissButton = { TextButton(onClick = { yangiDialogOchiq = false }) { Text("Bekor qilish") } }
        )
    }

    if (tanlanganMijoz != null) {
        val mijoz = tanlanganMijoz!!
        val tolovlar by viewModel.foizDao.mijozTolovlari(mijoz.id).collectAsState(initial = emptyList())
        var tolovMatn by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { tanlanganMijoz = null },
            title = { Text(mijoz.ism) },
            text = {
                Column {
                    Text("Asosiy summa: ${summaniFormatlash(mijoz.summa)} so'm")
                    val foizSumma = mijoz.summa * mijoz.foizStavka / 100.0
val jami = mijoz.summa + foizSumma
Text("Stavka: ${"%.1f".format(mijoz.foizStavka)}% (${mijoz.turi})")
Text("Foiz summasi: +${summaniFormatlash(foizSumma)} so'm")
Text("Foiz bilan jami: ${summaniFormatlash(jami)} so'm")
                    Spacer(Modifier.height(8.dp))
                    Text("To'langan foizlar:")
                    tolovlar.forEach { Text("- ${summaniFormatlash(it.summa)} so'm") }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = tolovMatn,
                        onValueChange = { tolovMatn = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Yangi foiz to'lovi") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val summa = tolovMatn.toDoubleOrNull() ?: 0.0
                    if (summa > 0) viewModel.foizTolovQoshish(mijoz.id, summa)
                    tolovMatn = ""
                }) { Text("To'lov qo'shish") }
            },
            dismissButton = { TextButton(onClick = { tanlanganMijoz = null }) { Text("Yopish") } }
        )
    }
}
