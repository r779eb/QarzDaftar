
package com.dokon.qarzdaftar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

data class QarzYozuvUi(
    val id: Long,
    val ism: String,
    val mahsulotYokiIzoh: String,
    val xona: String = "Oziq-ovqat",
    val qolganSumma: Long,
    val sanaMatn: String = "Bugun",
    val muddatiOtgan: Boolean = false
)

data class TekshirilmaganOvozUi(
    val id: Long,
    val sanaMatn: String,
    val taxminiyMatn: String = ""
)

@Composable
fun QarzEkran(
    qarzlar: List<QarzYozuvUi>,
    tekshirilmaganOvozlar: List<TekshirilmaganOvozUi>,
    ovozHolatMatni: String? = null,
    onOvozBosildi: () -> Unit,
    onQoldaQarzQoshish: (ism: String, summa: Long, xona: String, izoh: String) -> Unit,
    onTolovQabulQilish: (id: Long, summa: Long) -> Unit,
    onQarzniOchirish: (id: Long) -> Unit,
    onOvozniMatngaOtqazish: (ovozId: Long, ism: String, summa: Long, xona: String, izoh: String) -> Unit = { _, _, _, _, _ -> },
    onOvozniOchirish: (ovozId: Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var qidiruv by remember { mutableStateOf("") }
    var faqatMuddatiOtgan by remember { mutableStateOf(false) }
    var qoldaDialogOchiq by remember { mutableStateOf(false) }
    var ovozRoyxatDialogOchiq by remember { mutableStateOf(false) }
    var tolovQarz by remember { mutableStateOf<QarzYozuvUi?>(null) }

    val jamiNasiya = remember(qarzlar) { qarzlar.sumOf { it.qolganSumma } }
    val filtrlanganQarzlar = remember(qarzlar, qidiruv, faqatMuddatiOtgan) {
        qarzlar.filter { item ->
            val mosQidiruv = qidiruv.isBlank() ||
                item.ism.contains(qidiruv, ignoreCase = true) ||
                item.mahsulotYokiIzoh.contains(qidiruv, ignoreCase = true) ||
                item.xona.contains(qidiruv, ignoreCase = true)
            val mosMuddat = !faqatMuddatiOtgan || item.muddatiOtgan
            mosQidiruv && mosMuddat
        }
    }

    val koKoyu = Color(0xFF0F2942)
    val yashil = Color(0xFF15803D)
    val ogohlantirishFon = Color(0xFFFEF2F2)
    val ogohlantirishMatn = Color(0xFFB91C1C)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6F9)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = koKoyu),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Jami ochiq nasiya",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${formatSom(jamiNasiya)} so'm",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Qarzdorlar: ${qarzlar.size} ta  •  Kechikkan: ${qarzlar.count { it.muddatiOtgan }} ta",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(yashil)
                            .clickable { onOvozBosildi() }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = "Ovoz bilan qarz yozish",
                            tint = Color.White,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Bir bosishda ovozli qarz",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (!ovozHolatMatni.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ogohlantirishFon,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.WarningAmber,
                                    contentDescription = null,
                                    tint = ogohlantirishMatn,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = ovozHolatMatni,
                                    color = ogohlantirishMatn,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { qoldaDialogOchiq = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Qo'lda qarz", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { ovozRoyxatDialogOchiq = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Ovozlar (${tekshirilmaganOvozlar.size})",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = qidiruv,
                onValueChange = { qidiruv = it },
                placeholder = { Text("Ism, mahsulot yoki bo'lim bo'yicha qidirish") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !faqatMuddatiOtgan,
                    onClick = { faqatMuddatiOtgan = false },
                    label = { Text("Barchasi") }
                )
                FilterChip(
                    selected = faqatMuddatiOtgan,
                    onClick = { faqatMuddatiOtgan = true },
                    label = { Text("Kechikkanlar") }
                )
            }
        }

        if (filtrlanganQarzlar.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Hozircha mos qarzdor topilmadi",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFF475569)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Mikrofonni bosing yoki «Qo'lda qarz» orqali yozuv qo'shing.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        } else {
            items(filtrlanganQarzlar, key = { it.id }) { qarz ->
                QarzKartochka(
                    qarz = qarz,
                    onTolov = { tolovQarz = qarz },
                    onOchirish = { onQarzniOchirish(qarz.id) }
                )
            }
        }
    }

    if (qoldaDialogOchiq) {
        QoldaQarzDialog(
            onDismiss = { qoldaDialogOchiq = false },
            onSaqlash = { ism, summa, xona, izoh ->
                onQoldaQarzQoshish(ism, summa, xona, izoh)
                qoldaDialogOchiq = false
            }
        )
    }

    val tanlanganTolov = tolovQarz
    if (tanlanganTolov != null) {
        TolovQabulDialog(
            qarz = tanlanganTolov,
            onDismiss = { tolovQarz = null },
            onTasdiqlash = { summa ->
                onTolovQabulQilish(tanlanganTolov.id, summa)
                tolovQarz = null
            }
        )
    }

    if (ovozRoyxatDialogOchiq) {
        TekshirilmaganOvozlarDialog(
            ovozlar = tekshirilmaganOvozlar,
            onDismiss = { ovozRoyxatDialogOchiq = false },
            onOchirish = onOvozniOchirish,
            onTasdiqlash = { ovozId, ism, summa, xona, izoh ->
                onOvozniMatngaOtqazish(ovozId, ism, summa, xona, izoh)
            }
        )
    }
}

@Composable
private fun QarzKartochka(
    qarz: QarzYozuvUi,
    onTolov: () -> Unit,
    onOchirish: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = qarz.ism,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${qarz.xona} • ${qarz.sanaMatn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B)
                    )
                }
                IconButton(onClick = onOchirish, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "O'chirish",
                        tint = Color(0xFF94A3B8)
                    )
                }
            }

            if (qarz.mahsulotYokiIzoh.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = qarz.mahsulotYokiIzoh,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF334155)
                )
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0))
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Qolgan qarz",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF64748B)
                    )
                    Text(
                        text = "${formatSom(qarz.qolganSumma)} so'm",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (qarz.muddatiOtgan) Color(0xFFB91C1C) else Color(0xFF0F2942)
                    )
                }
                Button(
                    onClick = onTolov,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D))
                ) {
                    Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("To'lov")
                }
            }
        }
    }
}

@Composable
private fun QoldaQarzDialog(
    onDismiss: () -> Unit,
    onSaqlash: (ism: String, summa: Long, xona: String, izoh: String) -> Unit
) {
    var ism by remember { mutableStateOf("") }
    var summaMatn by remember { mutableStateOf("") }
    var xona by remember { mutableStateOf("Oziq-ovqat") }
    var izoh by remember { mutableStateOf("") }
    val xonalar = listOf("Un/kepa", "Oziq-ovqat", "Ombor", "Yoqilg'i")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Qo'lda qarz yozish") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = ism,
                    onValueChange = { ism = it },
                    label = { Text("Mijoz ismi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = summaMatn,
                    onValueChange = { summaMatn = it.filter(Char::isDigit) },
                    label = { Text("Summa (so'm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    xonalar.take(2).forEach { bolim ->
                        FilterChip(
                            selected = xona == bolim,
                            onClick = { xona = bolim },
                            label = { Text(bolim, maxLines = 1) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    xonalar.drop(2).forEach { bolim ->
                        FilterChip(
                            selected = xona == bolim,
                            onClick = { xona = bolim },
                            label = { Text(bolim, maxLines = 1) }
                        )
                    }
                }
                OutlinedTextField(
                    value = izoh,
                    onValueChange = { izoh = it },
                    label = { Text("Mahsulot / izoh") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val summa = (summaMatn.toLongOrNull() ?: 0L).coerceAtMost(qarz.qolganSumma)
                    if (ism.isNotBlank() && summa > 0L) {
                        onSaqlash(ism.trim(), summa, xona, izoh.trim())
                    }
                }
            ) {
                Text("Saqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Bekor") }
        }
    )
}

@Composable
private fun TolovQabulDialog(
    qarz: QarzYozuvUi,
    onDismiss: () -> Unit,
    onTasdiqlash: (Long) -> Unit
) {
    var summaMatn by remember { mutableStateOf(qarz.qolganSumma.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${qarz.ism} — to'lov") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Joriy qarz: ${formatSom(qarz.qolganSumma)} so'm")
                OutlinedTextField(
                    value = summaMatn,
                    onValueChange = { summaMatn = it.filter(Char::isDigit) },
                    label = { Text("Qabul qilingan summa") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val summa = (summaMatn.toLongOrNull() ?: 0L).coerceAtMost(qarz.qolganSumma)
                    if (summa > 0L) onTasdiqlash(summa)
                }
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Tasdiqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Yopish") }
        }
    )
}

@Composable
private fun TekshirilmaganOvozlarDialog(
    ovozlar: List<TekshirilmaganOvozUi>,
    onDismiss: () -> Unit,
    onOchirish: (Long) -> Unit,
    onTasdiqlash: (ovozId: Long, ism: String, summa: Long, xona: String, izoh: String) -> Unit
) {
    var tahrirOvoz by remember { mutableStateOf<TekshirilmaganOvozUi?>(null) }
    var ism by remember { mutableStateOf("") }
    var summaMatn by remember { mutableStateOf("") }
    var izoh by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Saqlangan ovozlar (${ovozlar.size})") },
        text = {
            if (ovozlar.isEmpty()) {
                Text("Tekshirilmagan ovoz yo'q.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ovozlar, key = { it.id }) { ovoz ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(ovoz.sanaMatn, style = MaterialTheme.typography.labelMedium)
                                if (ovoz.taxminiyMatn.isNotBlank()) {
                                    Text(ovoz.taxminiyMatn, style = MaterialTheme.typography.bodySmall)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(
                                        onClick = {
                                            tahrirOvoz = ovoz
                                            ism = ""
                                            summaMatn = ""
                                            izoh = ovoz.taxminiyMatn
                                        }
                                    ) { Text("Qarzga o'tkazish") }
                                    TextButton(onClick = { onOchirish(ovoz.id) }) {
                                        Text("O'chirish", color = Color(0xFFB91C1C))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Yopish") }
        }
    )

    val joriyOvoz = tahrirOvoz
    if (joriyOvoz != null) {
        AlertDialog(
            onDismissRequest = { tahrirOvoz = null },
            title = { Text("Ovozdagi qarzni rasmiylashtirish") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ism,
                        onValueChange = { ism = it },
                        label = { Text("Mijoz ismi") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = summaMatn,
                        onValueChange = { summaMatn = it.filter(Char::isDigit) },
                        label = { Text("Summa (so'm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = izoh,
                        onValueChange = { izoh = it },
                        label = { Text("Mahsulot / izoh") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val summa = (summaMatn.toLongOrNull() ?: 0L).coerceAtMost(qarz.qolganSumma)
                        if (ism.isNotBlank() && summa > 0L) {
                            onTasdiqlash(joriyOvoz.id, ism.trim(), summa, "Oziq-ovqat", izoh.trim())
                            tahrirOvoz = null
                        }
                    }
                ) { Text("Saqlash") }
            },
            dismissButton = {
                TextButton(onClick = { tahrirOvoz = null }) { Text("Bekor") }
            }
        )
    }
}

private fun formatSom(summa: Long): String {
    val formatter = NumberFormat.getInstance(Locale.US)
    return formatter.format(summa).replace(',', ' ')
}

