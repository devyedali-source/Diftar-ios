package com.example.compat

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.platform.Font

actual fun fontFamilyFromBytes(identity: String, bytes: ByteArray): FontFamily =
    FontFamily(Font(identity = identity, data = bytes))
