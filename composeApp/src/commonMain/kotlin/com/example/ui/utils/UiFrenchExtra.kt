package com.example.ui.utils

import kotlinx.coroutines.IO
import com.example.compat.*

/** ترجمات فرنسية إضافية لعبارات الواجهة (المفتاح = النص العربي كما يظهر؛ {0} {1} للمتغيرات). */
object UiFrenchExtra {
    val map: Map<String, String> by lazy {
        val m = HashMap<String, String>()
        // PARTS
        frPartARS(m)
        frPartGD(m)
        frPartST(m)
        frPartVM(m)
        frPartD(m)
        frPartUG(m)
        frPartNW(m)
        frPartWA(m)
        frPartPI(m)
        frPartB2(m)
        frPartATT(m)
        frPartCIC(m)
        frPartAPF(m)
        frPartLP(m)
        frPartAP(m)
        frPartCT(m)
        frPartTAS(m)
        m
    }
}
