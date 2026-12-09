package com.example.ternakku.view

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ternakku.R
import com.example.ternakku.modeldata.StatusHewan
import java.text.NumberFormat
import java.util.Locale

// ---------- Status pemuatan & kegagalan ----------

@Composable
fun LoadingScreen(
    modifier: Modifier = Modifier,
    teks: String = stringResource(R.string.loading)
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(32.dp),
            strokeWidth = 3.dp,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.spasi_md)))
        Text(
            text = teks,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ErrorScreen(
    pesan: String,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.spasi_xl)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        KotakIkon(
            ikon = Icons.Default.Warning,
            warnaKontainer = MaterialTheme.colorScheme.errorContainer,
            warnaIsi = MaterialTheme.colorScheme.onErrorContainer
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.spasi_lg)))
        Text(
            text = stringResource(R.string.error_muat_judul),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.spasi_xs)))
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.spasi_lg)))
        Button(
            onClick = retryAction,
            shape = MaterialTheme.shapes.small,
            contentPadding = ButtonDefaults.ContentPadding
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(R.dimen.ikon_sm))
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.spasi_sm)))
            Text(stringResource(R.string.retry))
        }
    }
}

@Composable
fun EmptyState(
    ikon: ImageVector,
    judul: String,
    deskripsi: String,
    modifier: Modifier = Modifier,
    aksiLabel: String? = null,
    onAksi: (() -> Unit)? = null
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.spasi_xl)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        KotakIkon(
            ikon = ikon,
            warnaKontainer = MaterialTheme.colorScheme.primaryContainer,
            warnaIsi = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.spasi_lg)))
        Text(
            text = judul,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.spasi_xs)))
        Text(
            text = deskripsi,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (aksiLabel != null && onAksi != null) {
            Spacer(Modifier.height(dimensionResource(R.dimen.spasi_lg)))
            Button(onClick = onAksi, shape = MaterialTheme.shapes.small) {
                Text(aksiLabel)
            }
        }
    }
}

/** Ikon besar di dalam lingkaran berwarna, dipakai untuk empty/error state. */
@Composable
fun KotakIkon(
    ikon: ImageVector,
    warnaKontainer: Color,
    warnaIsi: Color,
    modifier: Modifier = Modifier,
    ukuran: Dp = 64.dp
) {
    Box(
        modifier = modifier
            .size(ukuran)
            .background(color = warnaKontainer, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = ikon,
            contentDescription = null,
            tint = warnaIsi,
            modifier = Modifier.size(ukuran / 2.4f)
        )
    }
}

/** Banner kesalahan inline yang diumumkan ke pembaca layar. */
@Composable
fun PesanKesalahan(teks: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer
    ) {
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.spasi_md)),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spasi_sm)),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(R.dimen.ikon_sm))
            )
            Text(text = teks, style = MaterialTheme.typography.bodySmall)
        }
    }
}

// ---------- Elemen data hewan ----------

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val tersedia = status == StatusHewan.TERSEDIA
    val warnaKontainer = if (tersedia) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val warnaIsi = if (tersedia) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = modifier
            .background(color = warnaKontainer, shape = RoundedCornerShape(percent = 50))
            .padding(horizontal = dimensionResource(R.dimen.spasi_sm), vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spasi_xs)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (tersedia) Icons.Default.CheckCircle else Icons.Default.ShoppingCart,
            contentDescription = null,
            tint = warnaIsi,
            modifier = Modifier.size(dimensionResource(R.dimen.ikon_xs))
        )
        Text(
            text = statusLabel(status),
            style = MaterialTheme.typography.labelSmall,
            color = warnaIsi
        )
    }
}

/** Monogram inisial nama hewan sebagai pengganti gambar/foto. */
@Composable
fun AvatarInisial(
    nama: String,
    modifier: Modifier = Modifier,
    ukuran: Dp = 48.dp
) {
    val inisial = nama.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    Box(
        modifier = modifier
            .size(ukuran)
            .background(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = inisial,
            style = if (ukuran >= 64.dp) {
                MaterialTheme.typography.headlineSmall
            } else {
                MaterialTheme.typography.titleLarge
            },
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun JudulBagian(
    teks: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = teks,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        trailing?.invoke()
    }
}

/** Kartu putih dengan garis tepi halus, konsisten untuk semua section. */
@Composable
fun KartuBagian(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.spasi_lg)),
            content = content
        )
    }
}

/** Bilah aksi tetap di bawah layar, selalu di atas area sistem navigasi. */
@Composable
fun BilahAksiBawah(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(dimensionResource(R.dimen.spasi_lg)),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spasi_md)),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/** Placeholder berkedip saat daftar pertama kali dimuat. */
@Composable
fun SkeletonDaftar(modifier: Modifier = Modifier) {
    val transisi = rememberInfiniteTransition(label = "skeleton")
    val alpha by transisi.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spasi_md))
    ) {
        repeat(3) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .padding(dimensionResource(R.dimen.spasi_lg))
                        .alpha(alpha),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(dimensionResource(R.dimen.avatar_md))
                            .background(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = CircleShape
                            )
                    )
                    Spacer(Modifier.width(dimensionResource(R.dimen.spasi_md)))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spasi_sm))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height(14.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(6.dp)
                                )
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.35f)
                                .height(12.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(6.dp)
                                )
                        )
                    }
                    Spacer(Modifier.width(dimensionResource(R.dimen.spasi_md)))
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 72.dp, minHeight = 24.dp)
                            .height(24.dp)
                            .width(72.dp)
                            .background(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(percent = 50)
                            )
                    )
                }
            }
        }
    }
}

// ---------- Format teks ----------

// Harga: 45000000 -> "Rp 45.000.000"
@Composable
fun formatRupiah(harga: Int): String {
    val angka = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(harga)
    return stringResource(R.string.harga_format, angka)
}

private val NAMA_BULAN = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

// Tanggal ISO dari API: "2024-05-16" -> "16 Mei 2024"
fun formatTanggalIndonesia(tanggal: String?): String? {
    if (tanggal.isNullOrBlank()) return null

    val bagian = tanggal.split("-")
    if (bagian.size != 3) return tanggal

    val bulan = bagian[1].toIntOrNull()?.let { NAMA_BULAN.getOrNull(it - 1) } ?: return tanggal
    val hari = bagian[2].toIntOrNull() ?: return tanggal
    return "$hari $bulan ${bagian[0]}"
}

// "tersedia"/"terjual" adalah nilai dari API, bukan teks tampilan
@Composable
fun statusLabel(status: String): String = when (status) {
    StatusHewan.TERSEDIA -> stringResource(R.string.status_tersedia)
    StatusHewan.TERJUAL -> stringResource(R.string.status_terjual)
    else -> status
}
