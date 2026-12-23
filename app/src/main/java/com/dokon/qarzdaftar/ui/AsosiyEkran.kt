package com.dokon.qarzdaftar.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dokon.qarzdaftar.viewmodel.AppViewModel
import com.dokon.qarzdaftar.viewmodel.YozishHolati

@Composable
fun AsosiyEkran(
    viewModel: AppViewModel,
    mikrofonSorash: () -> Unit
) {
    val holat by viewModel.yozishHolati.collectAsState()
    val qarzdorlar by viewModel.qarzdorlar.collectAsState()
    val tekshirilmaganlar by viewModel.tekshirilmaganlar.collectAsState()
    val qoldiqlar = remember { mutableStateMapOf<Long, Double>() }

    LaunchedEffect(qarzdorlar) {
        qarzdorlar.forEach { q ->
            qoldiqlar[q.id] = viewModel.qarzdorQoldiq(q.id)
        }
    }

    val yozilmoqda = holat is YozishHolati.Yozilmoqda
    val ovozHolatMatni = when (holat) {
        is YozishHolati.Yozilmoqda -> "Ovoz yozilmoqda... To'xtatishni bosing"
        is YozishHolati.Ishlanmoqda -> "Ovoz tahlil qilinmoqda..."
        else -> null
    }

    val uiQarzlar = remember(qarzdorlar, qoldiqlar.toMap()) {
        qarzdorlar.map { q ->
            val qoldiq = (qoldiqlar[q.id] ?: 0.0).toLong()
            QarzYozuvUi(
                id = q.id,
                ism = q.ism,
                mahsulotYokiIzoh = "",
                xona = "Oziq-ovqat",
                qolganSumma = qoldiq,
                sanaMatn = "Bugun",
                muddatiOtgan = false
            )
        }
    }

    val uiOvozlar = remember(tekshirilmaganlar) {
        tekshirilmaganlar.map { y ->
            TekshirilmaganOvozUi(
                id = y.id,
                sanaMatn = "Tekshirilmagan #${y.id}",
                taxminiyMatn = ""
            )
        }
    }

    Column {
        if (yozilmoqda) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ovoz yozilmoqda...",
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = { viewModel.yozishniToxtatish() }) {
                        Text("To'xtatish")
                    }
                }
            }
        }

        QarzEkran(
            qarzlar = uiQarzlar,
            tekshirilmaganOvozlar = uiOvozlar,
            ovozHolatMatni = ovozHolatMatni,
            onOvozBosildi = {
                if (yozilmoqda) {
                    viewModel.yozishniToxtatish()
                } else {
                    mikrofonSorash()
                }
            },
            onQoldaQarzQoshish = { ism, summa, bolim, izoh ->
                val qoshimchaIzoh = listOfNotNull(
                    bolim.takeIf { it.isNotBlank() },
                    izoh?.takeIf { it.isNotBlank() }
                ).joinToString(" - ").ifBlank { null }
                viewModel.qoldaQarzQoshish(ism, summa.toDouble(), qoshimchaIzoh)
            },
            onTolovQabulQilish = { id, summa ->
                viewModel.tolovQoshish(id, summa.toDouble())
            },
            onQarzniOchirish = { _ -> },
            onOvozniMatngaOtqazish = { ovozId, ism, summa, _, izoh ->
                val yozuv = tekshirilmaganlar.find { it.id == ovozId }
                if (yozuv != null) {
                    viewModel.tekshirilmaganniYangilash(yozuv, ism, summa.toDouble(), izoh.takeIf { it.isNotBlank() })
                }
            },
            onOvozniOchirish = { _ -> }
        )

        val joriyHolat = holat
        if (joriyHolat is YozishHolati.Tasdiqlash) {
            TasdiqlashDialog(
                natija = joriyHolat.natija,
                onSaqlash = { ism, summa, mahsulotlar, muddat, bolim ->
                    viewModel.tasdiqlashniSaqlash(ism, summa, mahsulotlar, muddat, bolim, joriyHolat.audioFile)
                },
                onBekorQilish = { viewModel.tasdiqlashniBekorQilish(joriyHolat.audioFile) }
            )
        }
    }
}
