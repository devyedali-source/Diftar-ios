@file:Suppress("unused", "ClassName", "PackageDirectoryMismatch")

package com.example

import com.example.compat.PlatformApi
import com.example.resources.Res
import com.example.resources.ic_facebook
import com.example.resources.ic_gmail
import com.example.resources.ic_google
import com.example.resources.ic_telegram
import com.example.resources.ic_whatsapp
import com.example.resources.ic_youtube
import com.example.resources.img_login_promo
import com.example.resources.img_login_promo_2
import com.example.resources.img_login_promo_3
import com.example.resources.img_login_promo_4
import com.example.resources.img_login_promo_5
import com.example.resources.img_mauritania_emblem
import com.example.resources.img_mauritania_seal
import com.example.resources.teacher_logo
import com.example.resources.guide_bar
import com.example.resources.guide_classes
import com.example.resources.guide_d_course
import com.example.resources.guide_d_exch
import com.example.resources.guide_d_guide
import com.example.resources.guide_d_home
import com.example.resources.guide_h_classes
import com.example.resources.guide_h_create
import com.example.resources.guide_h_docs
import com.example.resources.guide_h_years
import com.example.resources.guide_k_design
import com.example.resources.guide_k_settings
import com.example.resources.guide_k_stamp
import com.example.resources.guide_k_term
import com.example.resources.guide_k_types
import com.example.resources.guide_menu
import com.example.resources.guide_p_prog
import com.example.resources.guide_p_res
import com.example.resources.guide_p_terms
import com.example.resources.guide_p_tt
import com.example.resources.guide_p_week
import com.example.resources.guide_pull
import com.example.resources.guide_reg
import com.example.resources.guide_s_card
import com.example.resources.guide_s_login
import com.example.resources.ic_tiktok
import com.example.resources.wallet_bankily
import com.example.resources.wallet_bimbank
import com.example.resources.wallet_click
import com.example.resources.wallet_masrvi
import com.example.resources.wallet_sedad
import org.jetbrains.compose.resources.DrawableResource

/** بديل صنف R في أندرويد: أرقام الموارد المستعملة في التطبيق */
object R {
    object drawable {
        const val ic_facebook = 1001
        const val ic_gmail = 1002
        const val ic_google = 1003
        const val ic_telegram = 1004
        const val ic_whatsapp = 1005
        const val ic_youtube = 1006
        const val teacher_logo = 1007
        const val img_mauritania_seal = 1008
        const val img_login_promo = 1009
        const val img_login_promo_2 = 1010
        const val img_login_promo_3 = 1011
        const val img_login_promo_4 = 1012
        const val img_login_promo_5 = 1013
        const val img_mauritania_emblem = 1014
        const val guide_bar = 2100
        const val guide_classes = 2101
        const val guide_d_course = 2102
        const val guide_d_exch = 2103
        const val guide_d_guide = 2104
        const val guide_d_home = 2105
        const val guide_h_classes = 2106
        const val guide_h_create = 2107
        const val guide_h_docs = 2108
        const val guide_h_years = 2109
        const val guide_k_design = 2110
        const val guide_k_settings = 2111
        const val guide_k_stamp = 2112
        const val guide_k_term = 2113
        const val guide_k_types = 2114
        const val guide_menu = 2115
        const val guide_p_prog = 2116
        const val guide_p_res = 2117
        const val guide_p_terms = 2118
        const val guide_p_tt = 2119
        const val guide_p_week = 2120
        const val guide_pull = 2121
        const val guide_reg = 2122
        const val guide_s_card = 2123
        const val guide_s_login = 2124
        const val ic_tiktok = 2125
        const val wallet_bankily = 2126
        const val wallet_bimbank = 2127
        const val wallet_click = 2128
        const val wallet_masrvi = 2129
        const val wallet_sedad = 2130
    }

    object raw {
        const val img_mauritania_seal = 2001
    }

    object string {
        const val default_web_client_id = 3001
        const val app_name = 3002
    }

    object mipmap {
        const val ic_launcher = 1007
    }

    fun drawableResource(id: Int): DrawableResource = when (id) {
        drawable.ic_facebook -> Res.drawable.ic_facebook
        drawable.ic_gmail -> Res.drawable.ic_gmail
        drawable.ic_google -> Res.drawable.ic_google
        drawable.ic_telegram -> Res.drawable.ic_telegram
        drawable.ic_whatsapp -> Res.drawable.ic_whatsapp
        drawable.ic_youtube -> Res.drawable.ic_youtube
        drawable.img_mauritania_seal -> Res.drawable.img_mauritania_seal
        drawable.img_login_promo -> Res.drawable.img_login_promo
        drawable.img_login_promo_2 -> Res.drawable.img_login_promo_2
        drawable.img_login_promo_3 -> Res.drawable.img_login_promo_3
        drawable.img_login_promo_4 -> Res.drawable.img_login_promo_4
        drawable.img_login_promo_5 -> Res.drawable.img_login_promo_5
        drawable.img_mauritania_emblem -> Res.drawable.img_mauritania_emblem
        drawable.guide_bar -> Res.drawable.guide_bar
        drawable.guide_classes -> Res.drawable.guide_classes
        drawable.guide_d_course -> Res.drawable.guide_d_course
        drawable.guide_d_exch -> Res.drawable.guide_d_exch
        drawable.guide_d_guide -> Res.drawable.guide_d_guide
        drawable.guide_d_home -> Res.drawable.guide_d_home
        drawable.guide_h_classes -> Res.drawable.guide_h_classes
        drawable.guide_h_create -> Res.drawable.guide_h_create
        drawable.guide_h_docs -> Res.drawable.guide_h_docs
        drawable.guide_h_years -> Res.drawable.guide_h_years
        drawable.guide_k_design -> Res.drawable.guide_k_design
        drawable.guide_k_settings -> Res.drawable.guide_k_settings
        drawable.guide_k_stamp -> Res.drawable.guide_k_stamp
        drawable.guide_k_term -> Res.drawable.guide_k_term
        drawable.guide_k_types -> Res.drawable.guide_k_types
        drawable.guide_menu -> Res.drawable.guide_menu
        drawable.guide_p_prog -> Res.drawable.guide_p_prog
        drawable.guide_p_res -> Res.drawable.guide_p_res
        drawable.guide_p_terms -> Res.drawable.guide_p_terms
        drawable.guide_p_tt -> Res.drawable.guide_p_tt
        drawable.guide_p_week -> Res.drawable.guide_p_week
        drawable.guide_pull -> Res.drawable.guide_pull
        drawable.guide_reg -> Res.drawable.guide_reg
        drawable.guide_s_card -> Res.drawable.guide_s_card
        drawable.guide_s_login -> Res.drawable.guide_s_login
        drawable.ic_tiktok -> Res.drawable.ic_tiktok
        drawable.wallet_bankily -> Res.drawable.wallet_bankily
        drawable.wallet_bimbank -> Res.drawable.wallet_bimbank
        drawable.wallet_click -> Res.drawable.wallet_click
        drawable.wallet_masrvi -> Res.drawable.wallet_masrvi
        drawable.wallet_sedad -> Res.drawable.wallet_sedad
        else -> Res.drawable.teacher_logo
    }

    fun rawBytes(id: Int): ByteArray? = when (id) {
        raw.img_mauritania_seal, drawable.img_mauritania_seal -> PlatformApi.readBundledFile("raw/img_mauritania_seal.jpg")
        drawable.img_mauritania_emblem -> PlatformApi.readBundledFile("raw/img_mauritania_emblem.png")
        else -> null
    }

    fun stringValue(id: Int): String = when (id) {
        string.default_web_client_id -> "16610884498-n6670r0i5scer207l4jkuod0kamruapn.apps.googleusercontent.com"
        string.app_name -> "دفتر المعلم - DM"
        else -> ""
    }
}

object BuildConfig {
    @OptIn(kotlin.experimental.ExperimentalObjCRefinement::class)
    @kotlin.native.HiddenFromObjC
    const val DEBUG = false
    const val APPLICATION_ID = "com.elyedali.schoolmanager"
    const val BUILD_TYPE = "release"
    val VERSION_NAME: String get() = PlatformApi.appVersionName()
    val VERSION_CODE: Int get() = PlatformApi.appVersionCode().toInt()
}
