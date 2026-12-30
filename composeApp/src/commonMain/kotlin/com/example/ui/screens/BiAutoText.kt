package com.example.ui.screens

import kotlinx.coroutines.IO
import com.example.compat.*
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.ui.utils.BiFr

/** true داخل التخطيط السنوي: أسماء المواد لا تُترجم. */
val LocalKeepSubjects = androidx.compose.runtime.compositionLocalOf { false }

/**
 * Text المشترك لكل شاشات هذه الحزمة: عند تفعيل «ترجمة الواجهات» يُظهر تحت النص العربي ترجمته الفرنسية
 * (إن وُجدت في القاموس) بخط أصغر، مع تصغير بسيط للعربي وتضييق الأسطر لتبقى الأزرار والبطاقات متناسقة.
 * النصوص التي لا ترجمة لها (الأسماء، الأرقام...) تُعرض كما هي تماماً.
 */
@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = androidx.compose.material3.LocalTextStyle.current
) {
    val on = BiFr.enabled && !com.example.ui.utils.LocalKeepContent.current
    val keep = LocalKeepSubjects.current
    val fr: String? = if (on) remember(text, keep) { if (keep && BiFr.isSubject(text)) null else BiFr.of(text) } else null
    if (fr.isNullOrBlank()) {
        androidx.compose.material3.Text(
            text = text, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle,
            fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing,
            textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight, overflow = overflow,
            softWrap = softWrap, maxLines = maxLines, minLines = minLines, onTextLayout = onTextLayout, style = style
        )
    } else {
        // وضع الفرنسية: تحلّ الترجمة محلّ العربية (لا نص عربي مع الفرنسي)
        androidx.compose.material3.Text(
            text = fr, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle,
            fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing,
            textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight, overflow = overflow,
            softWrap = softWrap, maxLines = maxLines, minLines = minLines, onTextLayout = onTextLayout, style = style
        )
    }
}
