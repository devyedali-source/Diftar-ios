package com.example.data.tahrirat

import kotlinx.coroutines.IO
import com.example.compat.*
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * «تحريراتي»: ورقة يكتبها المعلم (اختبار، امتحان، سلسلة تمارين، درس) لمستوى دراسي،
 * في صفحة التخطيط السنوي لذلك المستوى، ويسحبها PDF. levelCode = 1AP ... 6AP.
 */
@Entity(tableName = "tahrirat_documents")
data class TahriratDocument(
    @PrimaryKey val id: String,
    val levelCode: String,
    val type: String,
    val title: String,
    val body: String,
    val updatedAt: Long,
    val subjectCode: String,
    /** رأس الورقة (JSON): المدرسة، القسم، المعلم، التاريخ، المدة. */
    val header: String,
    /** صور الورقة (JSON: المعرّف ← JPEG بـbase64). */
    val images: String
)

object DocType {
    const val TEST = "test"       // اختبار
    const val EXAM = "exam"       // امتحان
    const val SERIES = "series"   // سلسلة تمارين
    const val LESSON = "lesson"   // درس
    val ALL = listOf(TEST, EXAM, SERIES, LESSON)
    /** للاختبار والامتحان مدة في رأس الورقة. */
    fun timed(t: String) = t == TEST || t == EXAM
}

@Dao
interface TahriratDao {
    @Query("SELECT * FROM tahrirat_documents WHERE levelCode = :level ORDER BY updatedAt DESC")
    fun observeByLevel(level: String): Flow<List<TahriratDocument>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(d: TahriratDocument)

    @Delete
    suspend fun delete(d: TahriratDocument)
}
