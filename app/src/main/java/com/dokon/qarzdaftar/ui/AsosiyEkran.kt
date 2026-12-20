package com.dokon.qarzdaftar.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dokon.qarzdaftar.data.Qarzdor
import com.dokon.qarzdaftar.viewmodel.AppViewModel
import com.dokon.qarzdaftar.viewmodel.YozishHolati

@Composable
fun AsosiyEkran(viewModel: AppViewModel, mikrofonSorash: () -> Unit) {
    val holat by viewModel.yozishHolati.collectAsState()
    val qarzdorlar by viewModel.qarzdorlar.collectAsState()
    val tekshirilmaganlar by viewModel.tekshirilmaganlar.collectAsState()
    var qidiruv by remember { mutableStateOf("") }
    var tanlanganQarzdor by remember { mutableStateOf<Qarzdor?>(null) }
    var tekshirilmaganKorinishda by remember { mutableStateOf(false) }
    val qoldiqlar = remember { mutableStateMapOf<Long, Double>() }

    LaunchedEffect(qarzdorlar) {
        qarzdorlar.forEach { q -> qoldiqlar[q.id] = viewModel.qarzdorQoldiq(q.id) }
    }

    if (tekshirilmaganKorinishda) {
        TekshirilmaganlarEkran(viewModel = viewModel, orqaga = { tekshirilmaganKorinishda = false })
        return
    }

    if (tanlanganQarzdor != null) {
        QarzdorDetailEkran(
            qarzdor = tanlanganQarzdor!!,
            viewModel = viewModel,
            orqaga = { tanlanganQarzdor = null }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            when (holat) {
                is YozishHolati.Tayyor, is YozishHolati.Xato -> {
                    Button(
                        onClick = { mikrofonSorash() },
                        modifier = Modifier.size(120.dp),
                        shape = CircleShape
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = "Yozish", modifier = Modifier.size(48.dp))
                    }
                }
                is YozishHolati.Yozilmoqda -> {
                    Button(
                        onClick = { viewModel.yozishniToxtatish() },
                        modifier = Modifier.size(120.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = "To'xtatish", modifier = Modifier.size(48.dp))
                    }
                }
                is YozishHolati.Ishlanmoqda -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(8.dp))
                        Text("Ishlanmoqda...")
                    }
                }
                is YozishHolati.Tasdiqlash -> {}
            }
        }

        Spacer(Modifier.height(8.dp))

        val joriyHolat = holat
        when (joriyHolat) {
            is YozishHolati.Tayyor -> Text("Gapirish uchun bosing", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            is YozishHolati.Yozilmoqda -> Text("Yozilmoqda... (to'xtatish uchun bosing)", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            is YozishHolati.Xato -> Text(
                joriyHolat.sabab + " — ovoz ro'yxatga saqlandi",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.error
            )
            else -> {}
        }

        if (joriyHolat is YozishHolati.Tasdiqlash) {
            TasdiqlashDialog(
                natija = joriyHolat.natija,
                onSaqlash = { ism, summa, mahsulotlar, muddat, bolim ->
                    viewModel.tasdiqlashniSaqlash(ism, summa, mahsulotlar, muddat, bolim, joriyHolat.audioFile)
                },
                onBekorQilish = { viewModel.tasdiqlashniBekorQilish(joriyHolat.audioFile) }
            )
        }

        if (tekshirilmaganlar.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { tekshirilmaganKorinishda = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Tekshirilmagan ovozlar (${tekshirilmaganlar.size})")
            }
        }

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = qidiruv,
            onValueChange = { qidiruv = it },
            label = { Text("Ism bo'yicha qidirish") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(8.dp))

        val royxat = qarzdorlar.filter { it.ism.contains(qidiruv, ignoreCase = true) && it.ism != "Noma'lum" }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(royxat, key = { it.id }) { qarzdor ->
                val qoldiq = qoldiqlar[qarzdor.id] ?: 0.0
                ListItem(
                    headlineContent = { Text(qarzdor.ism) },
                    supportingContent = { Text("Qoldiq: ${summaniFormatlash(qoldiq)} so'm") },
                    modifier = Modifier.clickable { tanlanganQarzdor = qarzdor }
                )
                HorizontalDivider()
            }
        }
    }
}

fun summaniFormatlash(summa: Double): String = "%,.0f".format(summa).replace(",", " ")
