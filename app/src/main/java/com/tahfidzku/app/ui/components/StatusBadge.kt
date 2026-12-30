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
        "MUMTAZ", "LULUS", "HADIR", "TERCAPAI", "AKTIF" -> Pair(Color(0xFFDCFCE7), StatusSuccess)
        "JAYYID JIDDAN", "SESUAI JALUR" -> Pair(Color(0xFFE0F2FE), StatusInfo)
        "JAYYID", "IZIN" -> Pair(Color(0xFFFEF9C3), Color(0xFF854D0E))
        "MAQBUL", "SAKIT", "SEDANG" -> Pair(Color(0xFFFFEDD5), Color(0xFFC2410C))
        "PERLU DIULANG", "ULANG", "ALPA", "TERTINGGAL", "NONAKTIF", "BELUM" -> Pair(Color(0xFFFEE2E2), StatusError)
        else -> Pair(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = status,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}
