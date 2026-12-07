package com.example.ternakku.modeldata

import androidx.annotation.StringRes
import com.example.ternakku.R

sealed interface Pesan {
    data class Teks(val teks: String) : Pesan
    data class Res(@StringRes val id: Int) : Pesan
}

class PesanException(val pesan: Pesan) : Exception()

fun Throwable.toPesan(): Pesan =
    (this as? PesanException)?.pesan ?: Pesan.Res(R.string.error_umum)