package com.dokon.qarzdaftar

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.dokon.qarzdaftar.ui.AsosiyEkran
import com.dokon.qarzdaftar.ui.FoizEkran
import com.dokon.qarzdaftar.ui.KassaEkran
import com.dokon.qarzdaftar.ui.XulosaEkran
import com.dokon.qarzdaftar.viewmodel.AppViewModel

sealed class Ekran {
    object Asosiy : Ekran()
    object Kassa : Ekran()
    object Foiz : Ekran()
    object Xulosa : Ekran()
}

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    private val mikrofonRuxsatiSorash = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { ruxsatBerildi -> if (ruxsatBerildi) viewModel.yozishniBoshlash() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var joriyEkran by remember { mutableStateOf<Ekran>(Ekran.Asosiy) }

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = joriyEkran == Ekran.Asosiy,
                                onClick = { joriyEkran = Ekran.Asosiy },
                                icon = { Icon(Icons.Default.Mic, contentDescription = null) },
                                label = { Text("Qarz") }
                            )
                            NavigationBarItem(
                                selected = joriyEkran == Ekran.Kassa,
                                onClick = { joriyEkran = Ekran.Kassa },
                                icon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
                                label = { Text("Kassa") }
                            )
                            NavigationBarItem(
                                selected = joriyEkran == Ekran.Foiz,
                                onClick = { joriyEkran = Ekran.Foiz },
                                icon = { Icon(Icons.Default.Percent, contentDescription = null) },
                                label = { Text("Foiz") }
                            )
                            NavigationBarItem(
                                selected = joriyEkran == Ekran.Xulosa,
                                onClick = { joriyEkran = Ekran.Xulosa },
                                icon = { Icon(Icons.Default.Summarize, contentDescription = null) },
                                label = { Text("Xulosa") }
                            )
                        }
                    }
                ) { padding ->
                    Box(modifier = Modifier.padding(padding)) {
                        when (joriyEkran) {
                            Ekran.Asosiy -> AsosiyEkran(
                                viewModel = viewModel,
                                mikrofonSorash = { mikrofonTekshirishVaBoshlash() }
                            )
                            Ekran.Kassa -> KassaEkran(viewModel = viewModel)
                            Ekran.Foiz -> FoizEkran(viewModel = viewModel)
                            Ekran.Xulosa -> XulosaEkran(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }

    private fun mikrofonTekshirishVaBoshlash() {
        val ruxsat = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
        if (ruxsat == PackageManager.PERMISSION_GRANTED) {
            viewModel.yozishniBoshlash()
        } else {
            mikrofonRuxsatiSorash.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
}
