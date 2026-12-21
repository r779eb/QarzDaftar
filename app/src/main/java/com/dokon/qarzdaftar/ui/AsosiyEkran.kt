package com.dokon.qarzdaftar.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.dokon.qarzdaftar.viewmodel.AppViewModel
import com.dokon.qarzdaftar.viewmodel.YozishHolati
import kotlinx.coroutines.launch

@Composable
fun AsosiyEkran(
    viewModel: AppViewModel,
    mikrofonSorash: () -> Unit
) {
    val holat by viewModel.yozishHolati.collectAsState()
    val qarzdorlar by viewModel.qarzdorlar.collectAsState()
    val tekshirilmaganlar by viewModel.tekshirilmaganlar.collectAsState()
    val qoldiqlar = remember { mutableStateMapOf<Long, Double>() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(qarzdorlar) {
        qarzdorlar.forEach { q ->
            qoldiqlar[q.id] = viewModel.qarzdorQoldiq(q.id)
        }
    }

    val ovozHolatMatni = when (val h = holat) {
        is YozishHolati.Xato -> h.sabab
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

    QarzEkran(
        qarzlar = uiQarzlar,
        tekshirilmaganOvozlar = uiOvozlar,
        ovozHolatMatni = ovozHolatMatni,
        onOvozBosildi = mikrofonSorash,
        onQoldaQarzQoshish = { ism, summa, bolim, _ ->
            val yozuv = tekshirilmaganlar.firstOrNull()
            if (yozuv != null) {
                viewModel.tekshirilmaganniYangilash(yozuv, ism, summa.toDouble(), bolim)
            }
        },
        onTolovQabulQilish = { id, summa ->
            viewModel.tolovQoshish(id, summa.toDouble())
        },
        onQarzniOchirish = { _ -> },
        onOvozniMatngaOtqazish = { ovozId, ism, summa, bolim, _ ->
            val yozuv = tekshirilmaganlar.find { it.id == ovozId }
            if (yozuv != null) {
                viewModel.tekshirilmaganniYangilash(yozuv, ism, summa.toDouble(), bolim)
            }
        },
        onOvozniOchirish = { ovozId ->
            val yozuv = tekshirilmaganlar.find { it.id == ovozId }
            if (yozuv != null) {
                scope.launch {
                    viewModel.tasdiqlashniBekorQilish(yozuv.audioFile)
                }
            }
        }
    )
}
