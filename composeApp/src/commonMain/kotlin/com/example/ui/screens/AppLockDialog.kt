package com.example.ui.screens

import kotlinx.coroutines.IO
import com.example.compat.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.foundation.clickable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.security.AppLock

/** عنصر «حماية شاشة التطبيق» في القائمة الجانبية (إعدادات التطبيق)، ويفتح نافذة بصورة وشرح ومفتاح. */
@Composable
fun AppLockDrawerItem() {
    var show by remember { mutableStateOf(false) }
    if (show) AppLockDialog(onDismiss = { show = false })
    NavigationDrawerItem(
        label = { Text("🔒 حماية شاشة التطبيق", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
        selected = false,
        onClick = { show = true },
        icon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF534AB7)) },
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
    )
}

/** نفس العنصر لكن بصف صغير يوضع تحت زر الترجمة مباشرة. */
@Composable
fun AppLockCompactRow() {
    var show by remember { mutableStateOf(false) }
    if (show) AppLockDialog(onDismiss = { show = false })
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { show = true }
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("🔒 حماية شاشة التطبيق", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF534AB7), modifier = Modifier.weight(1f))
        Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF534AB7))
    }
}

@Composable
fun AppLockDialog(onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    var enabled by remember { mutableStateOf(AppLock.isEnabled(ctx)) }
    var msg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🔒 حماية شاشة التطبيق", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // صورة توضح الشاشة التي ستظهر عند فتح التطبيق
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(Brush.verticalGradient(listOf(Color(0xFF1B5E20), Color(0xFF042B08))), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier.size(64.dp).background(Color(0x33FFFFFF), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("بوابة الحماية والأمان 🔒", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("بصمة أو رمز قفل الهاتف", color = Color(0xCCFFFFFF), fontSize = 11.sp)
                    }
                }
                Text(
                    "عند تفعيل هذه الحماية تظهر الشاشة الخضراء الموضحة أعلاه كلما فتحت التطبيق، ولا يفتح إلا ببصمتك أو وجهك أو رمز قفل هاتفك. " +
                        "هكذا لا يستطيع أحد غيرك الاطلاع على بيانات التلاميذ ودرجاتهم إذا أخذ هاتفك.",
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
                Text(
                    "ملاحظة: يلزم أن يكون في هاتفك قفل شاشة (بصمة أو رمز) من إعدادات الهاتف.",
                    fontSize = 12.sp,
                    color = Color(0xFF666666)
                )
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(if (enabled) "الحماية مفعّلة ✅" else "الحماية غير مفعّلة", fontWeight = FontWeight.Bold)
                    Switch(
                        checked = enabled,
                        onCheckedChange = { want ->
                            msg = null
                            val v = AppLock.verifier
                            if (v == null) {
                                msg = "تعذر التحقق الآن، أعد فتح التطبيق وحاول مرة أخرى."
                            } else {
                                v { ok, err ->
                                    if (ok) {
                                        AppLock.setEnabled(ctx, want)
                                        enabled = want
                                    } else {
                                        msg = err ?: "لم يتم التحقق من هويتك، فلم يتغير شيء."
                                    }
                                }
                            }
                        }
                    )
                }
                msg?.let { Text(it, color = Color(0xFFC62828), fontSize = 12.sp, textAlign = TextAlign.Start) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("إغلاق") } }
    )
}
