package com.tahfidzku.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tahfidzku.app.ui.theme.*

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (status.uppercase()) {
        "MUMTAZ" -> Pair(LightGold, OnLightGold)
        "LULUS", "HADIR", "TERCAPAI", "AKTIF", "SUDAH", "KHATAM" -> Pair(SuccessContainer, OnSuccessContainer)
        "JAYYID JIDDAN", "SESUAI JALUR", "TERPAKAI" -> Pair(InfoContainer, OnInfoContainer)
        "JAYYID", "IZIN" -> Pair(WarningContainer, OnWarningContainer)
        "MAQBUL", "SAKIT", "SEDANG" -> Pair(Color(0xFFFFEDD5), Color(0xFF9A3412))
        "PERLU DIULANG", "ULANG", "ALPA", "TERTINGGAL", "NONAKTIF", "BELUM", "DICABUT" -> Pair(ErrorContainer, OnErrorContainer)
        else -> Pair(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = status,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}
