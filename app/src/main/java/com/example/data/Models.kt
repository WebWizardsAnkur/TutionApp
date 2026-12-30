package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object AdminConfig {
    const val ADMIN_EMAIL = "somethingrandomformyself2@gmail.com"
    fun isAdminEmail(email: String?): Boolean =
        email?.trim()?.equals(ADMIN_EMAIL, ignoreCase = true) == true
}

@Keep
@IgnoreExtraProperties
data class StudentAccount(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val fullName: String = "",
    val email: String = "",
    val rollNumber: String = "",
    val batchName: String = "",
    val instituteName: String = "",
    val phone: String = "",
    val parentPhone: String = "",
    val role: String = "STUDENT",
    val targetAttendance: Long = 75L,
    val streakDays: Long = 1L,
    val xpPoints: Long = 0L,
    val accentKey: String = "CYAN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val initials: String
        get() = fullName.trim()
            .split("\\s+".toRegex())
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "ST" }
}

@Keep
@IgnoreExtraProperties
data class SubjectItem(
    @DocumentId val id: String = "",
    val name: String = "",
    val code: String = "",
    val faculty: String = "",
    val room: String = "",
    val attendedClasses: Long = 0L,
    val totalClasses: Long = 0L,
    val colorKey: String = "CYAN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val percentage: Float
        get() = if (totalClasses <= 0L) 100f else (attendedClasses.toFloat() / totalClasses.toFloat()) * 100f
}

@Keep
@IgnoreExtraProperties
data class LectureSlot(
    @DocumentId val id: String = "",
    val dayOfWeek: Long = 1L,
    val startTime: String = "",
    val endTime: String = "",
    val startMinutes: Long = 540L,
    val subjectName: String = "",
    val faculty: String = "",
    val room: String = "",
    val slotType: String = "LECTURE",
    val colorKey: String = "CYAN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AttendanceLog(
    @DocumentId val id: String = "",
    val subjectName: String = "",
    val dateLabel: String = "",
    val timeLabel: String = "",
    val status: String = "PRESENT",
    val remarks: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestScore(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val dateLabel: String = "",
    val obtainedMarks: Long = 0L,
    val totalMarks: Long = 100L,
    val classAvg: Long = 0L,
    val rank: Long = 1L,
    val totalStudents: Long = 1L,
    val percentile: Double = 0.0,
    val remarks: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val percentage: Float
        get() = if (totalMarks <= 0L) 0f else (obtainedMarks.toFloat() / totalMarks.toFloat()) * 100f
}

@Keep
@IgnoreExtraProperties
data class StudyMaterial(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val category: String = "NOTES",
    val fileSizeLabel: String = "1.0 MB",
    val uploadedBy: String = "",
    val dateLabel: String = "",
    val summaryText: String = "",
    val downloaded: Boolean = false,
    val bookmarked: Boolean = false,
    val reviewed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FeeInstallment(
    @DocumentId val id: String = "",
    val title: String = "",
    val amount: Long = 0L,
    val dueDate: String = "",
    val paidDate: String = "",
    val status: String = "PENDING",
    val receiptNo: String = "",
    val paymentMode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NoticeItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "EXAM",
    val dateLabel: String = "",
    val pinned: Boolean = false,
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FocusSession(
    @DocumentId val id: String = "",
    val subjectName: String = "",
    val durationMinutes: Long = 25L,
    val modeLabel: String = "Pomodoro 25m",
    val dayLabel: String = "Wed",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object BunkCalculator {
    data class BunkResult(
        val canSkip: Int,
        val mustAttend: Int,
        val projectedPercent: Float,
        val isSafe: Boolean
    )

    fun calculate(attended: Int, total: Int, targetPercent: Int): BunkResult {
        if (total <= 0) {
            return BunkResult(canSkip = 0, mustAttend = 0, projectedPercent = 100f, isSafe = true)
        }
        val currentPct = (attended.toFloat() / total.toFloat()) * 100f
        val target = (targetPercent.coerceIn(50, 99)) / 100f
        return if (currentPct >= targetPercent) {
            // attended / (total + x) >= target  =>  x <= attended/target - total
            val maxSkip = kotlin.math.floor((attended / target) - total).toInt().coerceAtLeast(0)
            BunkResult(canSkip = maxSkip, mustAttend = 0, projectedPercent = currentPct, isSafe = true)
        } else {
            // (attended + x) / (total + x) >= target  =>  x >= (target*total - attended)/(1 - target)
            val needed = kotlin.math.ceil(((target * total) - attended) / (1f - target)).toInt().coerceAtLeast(1)
            BunkResult(canSkip = 0, mustAttend = needed, projectedPercent = currentPct, isSafe = false)
        }
    }
}
