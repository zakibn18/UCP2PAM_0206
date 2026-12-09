package com.example.ternakku.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/*
 * Sudut membulat organik (8 - 28dp) agar terasa ramah dan natural,
 * konsisten untuk kartu, kolom input, dan tombol di seluruh aplikasi.
 */
val TernakShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)
