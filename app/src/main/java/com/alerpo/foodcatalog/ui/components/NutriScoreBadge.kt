package com.alerpo.foodcatalog.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Цветная плашка Nutri-Score (A–E).
 *
 * Принимает строку в любом регистре ("a", "A"), приводит к верхнему.
 * Если grade == null или пустая — ничего не рисует (продукт без оценки).
 *
 * Цвета соответствуют официальной шкале Nutri-Score:
 * A — тёмно-зелёный, B — салатовый, C — жёлтый, D — оранжевый, E — красный.
 * На жёлтом фоне (C) текст чёрный — иначе нечитаемо.
 */
@Composable
fun NutriScoreBadge(
    grade: String?,
    modifier: Modifier = Modifier
) {
    if (grade.isNullOrBlank()) return

    val normalized = grade.trim().uppercase()
    val background = when (normalized) {
        "A" -> Color(0xFF2E7D32)
        "B" -> Color(0xFF9CCC65)
        "C" -> Color(0xFFFFEB3B)
        "D" -> Color(0xFFFF9800)
        "E" -> Color(0xFFD32F2F)
        else -> Color(0xFF9E9E9E)
    }
    val contentColor = if (normalized == "C") Color.Black else Color.White

    Surface(
        color = background,
        contentColor = contentColor,
        shape = RoundedCornerShape(4.dp),
        modifier = modifier
    ) {
        Text(
            text = normalized,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}