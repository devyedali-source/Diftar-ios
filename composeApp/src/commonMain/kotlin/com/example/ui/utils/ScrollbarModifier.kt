package com.example.ui.utils

import kotlinx.coroutines.IO
import com.example.compat.*
import androidx.compose.foundation.ScrollState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** شريط تمرير ظاهر دائمًا على حافة القائمة، ليعرف المستخدم أن في الأسفل المزيد. */
fun Modifier.verticalScrollbar(
    state: ScrollState,
    width: Dp = 5.dp,
    color: Color = Color(0xFF534AB7).copy(alpha = 0.65f)
): Modifier = drawWithContent {
    drawContent()
    val viewH = size.height
    val max = state.maxValue
    if (max > 0 && max != Int.MAX_VALUE && viewH > 0f) {
        val total = viewH + max
        val barH = (viewH * viewH / total).coerceAtLeast(28.dp.toPx())
        val barY = (viewH - barH) * (state.value.toFloat() / max)
        val w = width.toPx()
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width - w, barY),
            size = Size(w, barH),
            cornerRadius = CornerRadius(w / 2f, w / 2f)
        )
    }
}
