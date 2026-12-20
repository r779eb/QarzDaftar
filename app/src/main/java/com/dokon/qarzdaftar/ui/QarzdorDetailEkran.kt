package com.dokon.qarzdaftar.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dokon.qarzdaftar.data.Qarzdor
import com.dokon.qarzdaftar.viewmodel.AppViewModel

@Composable
fun QarzdorDetailEkran(qarzdor: Qarzdor, viewModel: AppViewModel, orqaga: () -> Unit) {
    val yozuvlar by viewModel.qarzDao.qarzdorYozuvlari(qarzdor.id).collectAsState(initial = emptyList())
    val tolovlar by viewModel.qarzDao.qarzdorTolovlari(qarzdor.id).collectAsState(initial = emptyList())
    var qoldiq by remember { mutableStateOf(0.0) }
    var tolovDialogOchiq by remember { mutableStateOf(false) }

    LaunchedEffect(yozuvlar, tolovlar) { qoldiq = viewModel.qarzdorQoldiq(qarzdor.id) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = orqaga) { Icon(Icons.Default.ArrowBack, contentDescription = "Orqaga") }
            Spacer(Modifier.width(8.dp))
            Text(qarzdor.ism, style = MaterialTheme.typography.headlineSmall)
        }

        Spacer(Modifier.height(8.dp))
        Text("Qoldiq: ${summaniFormatlash(qoldiq)} so'm", style = MaterialTheme.typography.titleMedium)

        Spacer(Modifier.height(8.dp))
        Button(onClick = { tolovDialogOchiq = true }) { Text("To'ladi (qisman to'lov)") }

        Spacer(Modifier.height(16.dp))
        Text("Tarix:", style = MaterialTheme.typography.titleSmall)

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(yozuvlar, key = { "y${it.id}" }) { yozuv ->
                ListItem(
                    headlineContent = {
                        Text(
                            if (yozuv.qoldimiTekshirilmagan) "Ovoz saqlandi (tekshirilmagan)"
                            else "+${summaniFormatlash(yozuv.summa)} so'm — ${yozuv.bolim}"
                        )
                    },
                    supportingContent = { Text(listOfNotNull(yozuv.mahsulotlar, yozuv.muddat).joinToString(" • ")) }
                )
                HorizontalDivider()
            }
            items(tolovlar, key = { "t${it.id}" }) { tolov ->
                ListItem(headlineContent = { Text("- ${summaniFormatlash(tolov.summa)} so'm to'landi") })
                HorizontalDivider()
            }
        }
    }

    if (tolovDialogOchiq) {
        var summaMatn by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { tolovDialogOchiq = false },
            title = { Text("To'lov summasi") },
            text = {
                OutlinedTextField(
                    value = summaMatn,
                    onValueChange = { summaMatn = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Summa (so'm)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val summa = summaMatn.toDoubleOrNull() ?: 0.0
                    if (summa > 0) viewModel.tolovQoshish(qarzdor.id, summa)
                    tolovDialogOchiq = false
                }) { Text("Saqlash") }
            },
            dismissButton = { TextButton(onClick = { tolovDialogOchiq = false }) { Text("Bekor qilish") } }
        )
    }
}
