package com.example.ternakku.viewmodel

import com.example.ternakku.modeldata.DetailHewan

private val formatTanggal = Regex("""\d{4}-\d{2}-\d{2}""")

fun DetailHewan.isValid(): Boolean =
    nama.isNotBlank() &&
            jenis.isNotBlank() &&
            (harga.toIntOrNull() ?: 0) > 0 &&
            (tanggalLahir.isBlank() || formatTanggal.matches(tanggalLahir)) &&
            status in listOf("tersedia", "terjual")