package com.example.data.models

import kotlinx.coroutines.IO
import com.example.compat.*
import androidx.room.Entity
import androidx.room.Index

/**
 * غياب تلميذ عن مادة في فصل معيّن عند رصد النتائج.
 * justified = true: غياب مبرر (تُستثنى المادة من معدل الفصل والمجموع).
 * justified = false: غياب بدون مبرر (يُحسب صفرًا، ويُخزَّن معه سجل درجة 0 فيمرّ الحساب كما هو).
 */
@Entity(
    tableName = "grade_absences",
    primaryKeys = ["studentId", "subjectId", "termId"],
    indices = [Index(value = ["studentId"])]
)
data class GradeAbsence(
    val studentId: Long,
    val subjectId: Long,
    val termId: Int,
    val justified: Boolean
)
