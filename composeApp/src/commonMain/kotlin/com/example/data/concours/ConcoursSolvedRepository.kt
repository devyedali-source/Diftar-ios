package com.example.data.concours

import kotlinx.coroutines.IO
import com.example.compat.*
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONArray
import org.json.JSONObject

/** حل مواضيع مسابقة دخول سنة أولى إعدادية: صفحات الموضوع والتصحيح مرتبة حسب المادة ← السنة ← الولاية. */
class SolvedEntry(val name: String, val topic: List<Int>, val solution: List<Int>)
class SolvedSession(val year: Int, val entries: List<SolvedEntry>)
class SolvedSubject(val code: String, val name: String, val sessions: List<SolvedSession>) {
    val count: Int get() = sessions.sumOf { it.entries.size }
}

object ConcoursSolvedRepository {
    private const val DIR = "concours_solved"

    @Volatile private var cache: List<SolvedSubject>? = null

    fun subjects(context: Context): List<SolvedSubject> {
        cache?.let { return it }
        synchronized(this) {
            cache?.let { return it }
            val parsed = try {
                val text = ConcoursPack.readText(context, "index.json") ?: throw java.io.FileNotFoundException("index")
                val arr = JSONArray(text)
                (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    val ss = o.getJSONArray("sessions")
                    SolvedSubject(
                        o.getString("code"), o.getString("name"),
                        (0 until ss.length()).map { j ->
                            val s = ss.getJSONObject(j)
                            val es = s.getJSONArray("entries")
                            SolvedSession(
                                s.getInt("year"),
                                (0 until es.length()).map { k ->
                                    val e = es.getJSONObject(k)
                                    SolvedEntry(e.getString("name"), ints(e.getJSONArray("topic")), ints(e.getJSONArray("sol")))
                                }
                            )
                        }
                    )
                }
            } catch (e: Throwable) {
                emptyList()
            }
            if (parsed.isNotEmpty()) cache = parsed else ConcoursPack.ready(context)
            return parsed
        }
    }

    private fun ints(a: JSONArray): List<Int> = (0 until a.length()).map { a.getInt(it) }

    private val textCache = java.util.concurrent.ConcurrentHashMap<String, JSONObject>()

    /** نص الحل مكتوبًا (بدل صور التصحيح) إن توفّر؛ المفتاح «السنة|الولاية». الملفات: fr_sol / is_sol / ar_sol. */
    fun textSolution(context: Context, code: String, year: Int, name: String): List<String>? {
        if (code != "fr" && code != "is" && code != "ar") return null
        val root = textCache[code] ?: try {
            JSONObject(ConcoursPack.readText(context, "${code}_sol.json") ?: throw java.io.FileNotFoundException("sol"))
        } catch (e: Throwable) { JSONObject() }.also { if (it.length() > 0) textCache[code] = it }
        val arr = root.optJSONArray("$year|$name") ?: return null
        return (0 until arr.length()).map { arr.getString(it) }
    }

    fun totalEntries(context: Context): Int = subjects(context).sumOf { it.count }

    fun loadPage(context: Context, code: String, page: Int): Bitmap? = try {
        ConcoursPack.open(context, "$code/${"%03d".format(page)}.webp")?.use { BitmapFactory.decodeStream(it) }
    } catch (e: Throwable) {
        null
    }
}
