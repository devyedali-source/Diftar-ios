package com.example.data.concours

import kotlinx.coroutines.IO
import com.example.compat.*
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONArray
import org.json.JSONObject

/** مواضيع المسابقة المترجمة إلى العربية (الرياضيات والعلوم) مع صفحات الأصل، والمواد العربية الأصل (المدنية والتاريخ والجغرافيا). */
class TrEntry(
    val year: Int, val title: String,
    val exam: List<String>?, val sol: List<String>?,
    val proposed: Boolean, val note: String, val noteSol: String,
    val examImgs: List<String>, val solImgs: List<String>, val arabic: Boolean
)
class TrSubject(val code: String, val name: String, val entries: List<TrEntry>)

object ConcoursTranslatedRepository {
    private const val DIR = "concours_solved"
    @Volatile private var cache: List<TrSubject>? = null

    fun subjects(context: Context): List<TrSubject> {
        cache?.let { return it }
        synchronized(this) {
            cache?.let { return it }
            val parsed = try {
                val text = ConcoursPack.readText(context, "tr_index.json") ?: throw java.io.FileNotFoundException("tr_index")
                val arr = JSONArray(text)
                (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    val ss = o.getJSONArray("sessions")
                    TrSubject(o.getString("code"), o.getString("name"), (0 until ss.length()).map { entry(ss.getJSONObject(it)) })
                }
            } catch (e: Throwable) {
                emptyList()
            }
            if (parsed.isNotEmpty()) cache = parsed else ConcoursPack.ready(context)
            return parsed
        }
    }

    private fun strs(o: JSONObject, k: String): List<String>? =
        if (o.isNull(k)) null else o.getJSONArray(k).let { a -> (0 until a.length()).map { a.getString(it) } }

    private fun entry(o: JSONObject) = TrEntry(
        o.getInt("year"), o.getString("title"), strs(o, "exam"), strs(o, "sol"),
        o.optBoolean("proposed"), o.optString("note"), o.optString("noteSol"),
        strs(o, "examImgs") ?: emptyList(), strs(o, "solImgs") ?: emptyList(), o.optBoolean("arabic")
    )

    fun loadImage(context: Context, code: String, name: String): Bitmap? = try {
        ConcoursPack.open(context, "$code/$name")?.use { BitmapFactory.decodeStream(it) }
    } catch (e: Throwable) {
        null
    }
}
