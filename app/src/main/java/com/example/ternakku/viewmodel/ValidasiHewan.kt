package com.example.ternakku.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.StatusHewan
import java.time.LocalDate
import java.time.format.DateTimeParseException

// Format YYYY-MM-DD dan harus tanggal yang benar (mis. 2023-13-45 ditolak)
@RequiresApi(Build.VERSION_CODES.O)
fun String.isTanggalValid(): Boolean = try {
    LocalDate.parse(this)
    true
} catch (e: DateTimeParseException) {
    false
}

@RequiresApi(Build.VERSION_CODES.O)
fun DetailHewan.isValid(): Boolean =
    nama.isNotBlank() &&
            jenis.isNotBlank() &&
            (harga.toIntOrNull() ?: 0) > 0 &&
            tanggalLahir.isTanggalValid() &&
            status in StatusHewan.semua