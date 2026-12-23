package com.dokon.qarzdaftar.ui

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dokon.qarzdaftar.data.KassaTuri
import com.dokon.qarzdaftar.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@Composable
fun XulosaEkran(viewModel: AppViewModel) {
    val context = LocalContext.current
    val bugun = viewModel.bugunChegaralari()
    val qarzdorlar by viewModel.qarzdorlar.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var naqd by remember { mutableStateOf(0.0) }
    var karta by remember { mutableStateOf(0.0) }
    var yoqilgi by remember { mutableStateOf(0.0) }
    var yangiQarz by remember { mutableStateOf(0.0) }
    var qaytganQarz by remember { mutableStateOf(0.0) }
    var muddatiOtganlar by remember { mutableStateOf<List<String>>(emptyList()) }
    var exportXabari by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(qarzdorlar) {
        naqd = viewModel.kassaDao.bugungiJami(KassaTuri.NAQD, bugun.first, bugun.second)
        karta = viewModel.kassaDao.bugungiJami(KassaTuri.KARTA, bugun.first, bugun.second)
        yoqilgi = viewModel.kassaDao.bugungiJami(KassaTuri.YOQILGI, bugun.first, bugun.second)
        yangiQarz = viewModel.qarzDao.bugungiYangiQarz(bugun.first, bugun.second)
        qaytganQarz = viewModel.qarzDao.bugungiQaytganQarz(bugun.first, bugun.second)

        val otganlar = mutableListOf<String>()
        qarzdorlar.forEach { q ->
            if (q.ism != "Noma'lum") {
                val qoldiq = viewModel.qarzdorQoldiq(q.id)
                if (qoldiq > 0) otganlar.add("${q.ism}: ${summaniFormatlash(qoldiq)} so'm")
            }
        }
        muddatiOtganlar = otganlar
    }

    val jamiKassa = naqd + karta + yoqilgi

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Kechki xulosa", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        Text("Naqd savdo: ${summaniFormatlash(naqd)} so'm")
        Text("Karta: ${summaniFormatlash(karta)} so'm")
        Text("Yoqilg'i: ${summaniFormatlash(yoqilgi)} so'm")
        Text("Jami kassa: ${summaniFormatlash(jamiKassa)} so'm", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text("Yangi berilgan qarz: ${summaniFormatlash(yangiQarz)} so'm")
        Text("Qaytgan qarz: ${summaniFormatlash(qaytganQarz)} so'm")

        Spacer(Modifier.height(16.dp))
        Text("Ochiq qarzdorlar:", style = MaterialTheme.typography.titleSmall)

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(muddatiOtganlar) { matn -> Text(matn, modifier = Modifier.padding(vertical = 4.dp)) }
        }

        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = {
                val matn = buildString {
                    appendLine("Kechki xulosa (QarzDaftar)")
                    appendLine("Naqd: ${summaniFormatlash(naqd)} so'm")
                    appendLine("Karta: ${summaniFormatlash(karta)} so'm")
                    appendLine("Yoqilg'i: ${summaniFormatlash(yoqilgi)} so'm")
                    appendLine("Jami kassa: ${summaniFormatlash(jamiKassa)} so'm")
                    appendLine("Yangi qarz: ${summaniFormatlash(yangiQarz)} so'm")
                    appendLine("Qaytgan qarz: ${summaniFormatlash(qaytganQarz)} so'm")
                    if (muddatiOtganlar.isNotEmpty()) {
                        appendLine("Ochiq qarzdorlar:")
                        muddatiOtganlar.forEach { appendLine("- $it") }
                    }
                }
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, matn)
                }
                context.startActivity(Intent.createChooser(intent, "Xulosani ulashish"))
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Xulosani ulashish (Telegram / SMS)") }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                coroutineScope.launch {
                    val fayl = viewModel.zaxiraYaratish()
                    viewModel.zaxiraniUlashish(fayl)
                    exportXabari = "Zaxira yaratildi: ${fayl.name}"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Zaxira nusxa olish (JSON)") }

        exportXabari?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, style = MaterialTheme.typography.bodySmall)
        }
    }
}
