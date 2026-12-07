package com.example.ternakku.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.ternakku.modeldata.Pesan

@Composable
fun Pesan.asString(): String = when (this) {
    is Pesan.Teks -> teks
    is Pesan.Res -> stringResource(id)
}