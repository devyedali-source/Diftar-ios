package com.example.compat

import androidx.compose.ui.text.font.FontFamily

/** خط من بايتات ملف ttf (يُنفَّذ في iosMain). */
expect fun fontFamilyFromBytes(identity: String, bytes: ByteArray): FontFamily
