package com.dokon.qarzdaftar.ui

import android.media.MediaPlayer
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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dokon.qarzdaftar.data.Bolim
import com.dokon.qarzdaftar.data.QarzYozuvi
import com.dokon.qarzdaftar.viewmodel.AppViewModel

@Composable
fun TekshirilmaganlarEkran(viewModel: AppViewModel, orqaga: () -> Unit) {
    val royxat by viewModel.tekshirilmaganlar.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = orqaga) { Icon(Icons.Default.ArrowBack, contentDescription = "Orqaga") }
            Spacer(Modifier.width(8.dp))
            Text("Tekshirilmagan ovozlar", style = MaterialTheme.typography.headlineSmall)
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(royxat, key = { it.id }) { yozuv ->
                TekshirilmaganQator(
                    yozuv = yozuv,
                    onSaqlash = { ism, summa, bolim -> viewModel.tekshirilmaganniYangilash(yozuv, ism, summa, bolim) }
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun TekshirilmaganQator(yozuv: QarzYozuvi, onSaqlash: (String, Double, String) -> Unit) {
    var ism by remember { mutableStateOf("") }
    var summaMatn by remember { mutableStateOf("") }
    var bolim by remember { mutableStateOf(Bolim.QARZ) }

    var xatoMatn by remember { mutableStateOf<String?>(null) }
    var joriyOynatgich by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            joriyOynatgich?.release()
            joriyOynatgich = null
        }
    }

    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                yozuv.audioPath?.let { yol ->
                    try {
                        joriyOynatgich?.release()
                        val oynatgich = MediaPlayer()
                        oynatgich.setDataSource(yol)
                        oynatgich.setOnCompletionListener { mp -> mp.release(); joriyOynatgich = null }
                        oynatgich.prepare()
                        oynatgich.start()
                        joriyOynatgich = oynatgich
                        xatoMatn = null
                    } catch (e: Exception) {
                        xatoMatn = "Ovozni ijro etib bo'lmadi: ${e.message}"
                    }
                }
            }) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Eshitish")
            }
            Text(yozuv.matn ?: "(matn yo'q)", style = MaterialTheme.typography.bodySmall)
        }
        xatoMatn?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        OutlinedTextField(value = ism, onValueChange = { ism = it }, label = { Text("Ism") }, singleLine = true)
        OutlinedTextField(
            value = summaMatn,
            onValueChange = { summaMatn = it.filter { ch -> ch.isDigit() } },
            label = { Text("Summa") },
            singleLine = true
        )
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
        Button(
            onClick = {
                val summa = summaMatn.toDoubleOrNull() ?: 0.0
                if (ism.isNotBlank() && summa > 0) onSaqlash(ism.trim(), summa, bolim)
            },
            enabled = ism.isNotBlank() && (summaMatn.toDoubleOrNull() ?: 0.0) > 0
        ) { Text("Saqlash") }
    }
}
