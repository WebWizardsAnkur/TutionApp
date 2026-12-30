package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ClassProRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to access ClassPro Dark.")

    private fun isVerifiedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && AdminConfig.isAdminEmail(user.email)
    }

    private fun safeId(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(12)}"

    private fun accountRef(accountId: String) =
        db.collection("accounts").document(accountId)

    // --- Real-time Observers ---

    fun observeAccounts(currentUserId: String, isAdmin: Boolean): Flow<List<StudentAccount>> = flow {
        val path = "accounts"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("ownerUid", currentUserId)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(
                        StudentAccount::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<StudentAccount> { AdminConfig.isAdminEmail(it.email) }
                            .thenBy { it.fullName.lowercase() }
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeSubjects(accountId: String, currentUserId: String): Flow<List<SubjectItem>> = flow {
        val path = "accounts/$accountId/subjects"
        emitAll(
            accountRef(accountId).collection("subjects").snapshots()
                .map { snap ->
                    snap.toObjects(
                        SubjectItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.name.lowercase() }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeLectures(accountId: String, currentUserId: String): Flow<List<LectureSlot>> = flow {
        val path = "accounts/$accountId/lectures"
        emitAll(
            accountRef(accountId).collection("lectures").snapshots()
                .map { snap ->
                    snap.toObjects(
                        LectureSlot::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(compareBy({ it.dayOfWeek }, { it.startMinutes }))
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeAttendanceLogs(accountId: String, currentUserId: String): Flow<List<AttendanceLog>> = flow {
        val path = "accounts/$accountId/attendance"
        emitAll(
            accountRef(accountId).collection("attendance").snapshots()
                .map { snap ->
                    snap.toObjects(
                        AttendanceLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeTests(accountId: String, currentUserId: String): Flow<List<TestScore>> = flow {
        val path = "accounts/$accountId/tests"
        emitAll(
            accountRef(accountId).collection("tests").snapshots()
                .map { snap ->
                    snap.toObjects(
                        TestScore::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeMaterials(accountId: String, currentUserId: String): Flow<List<StudyMaterial>> = flow {
        val path = "accounts/$accountId/materials"
        emitAll(
            accountRef(accountId).collection("materials").snapshots()
                .map { snap ->
                    snap.toObjects(
                        StudyMaterial::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<StudyMaterial> { it.bookmarked }
                            .thenByDescending { it.createdAt?.seconds ?: 0L }
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeFees(accountId: String, currentUserId: String): Flow<List<FeeInstallment>> = flow {
        val path = "accounts/$accountId/fees"
        emitAll(
            accountRef(accountId).collection("fees").snapshots()
                .map { snap ->
                    snap.toObjects(
                        FeeInstallment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeNotices(accountId: String, currentUserId: String): Flow<List<NoticeItem>> = flow {
        val path = "accounts/$accountId/notices"
        emitAll(
            accountRef(accountId).collection("notices").snapshots()
                .map { snap ->
                    snap.toObjects(
                        NoticeItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<NoticeItem> { it.pinned }
                            .thenByDescending { it.createdAt?.seconds ?: 0L }
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeFocusSessions(accountId: String, currentUserId: String): Flow<List<FocusSession>> = flow {
        val path = "accounts/$accountId/focusSessions"
        emitAll(
            accountRef(accountId).collection("focusSessions").snapshots()
                .map { snap ->
                    snap.toObjects(
                        FocusSession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    private fun logStreamError(error: Throwable, op: OperationType, path: String, expectedUid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception) ?: return
        if (auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    // --- Account Bootstrap & Seed ---

    suspend fun ensureCurrentUserBootstrapped(): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val docRef = accountRef(uid)
        return try {
            val snapshot = docRef.get().await()
            val isAdmin = user.isEmailVerified && AdminConfig.isAdminEmail(user.email)
            if (!snapshot.exists()) {
                val displayName = user.displayName?.takeIf { it.isNotBlank() }?.take(100)
                    ?: (user.email?.substringBefore("@")?.replaceFirstChar { it.uppercase() } ?: "Student")
                val email = (user.email ?: "student@classpro.app").take(160)
                val roll = if (isAdmin) "ADM-2026-001" else "APX-2026-${uid.take(4).uppercase()}"
                val batch = if (isAdmin) "Apex Command • Admin" else "JEE Zenith A1"
                val accountMap = mapOf(
                    "ownerUid" to uid,
                    "fullName" to displayName,
                    "email" to email,
                    "rollNumber" to roll,
                    "batchName" to batch,
                    "instituteName" to "Apex Coaching Academy",
                    "phone" to "+91 98200 11223",
                    "parentPhone" to "+91 98200 44556",
                    "role" to if (isAdmin) "ADMIN" else "STUDENT",
                    "targetAttendance" to 75L,
                    "streakDays" to 14L,
                    "xpPoints" to 1280L,
                    "accentKey" to "CYAN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(accountMap).await()
                seedStarterSubcollections(uid, displayName)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    private suspend fun seedStarterSubcollections(accountId: String, studentName: String) {
        val batch = db.batch()
        val ref = accountRef(accountId)

        val subjects = listOf(
            Triple("Physics", "PHY-201", "CYAN") to Triple("Dr. R. Mehta", "Hall 204", 26L to 30L),
            Triple("Chemistry", "CHM-202", "INDIGO") to Triple("Prof. N. Kulkarni", "Lab 102", 22L to 28L),
            Triple("Mathematics", "MTH-203", "EMERALD") to Triple("Dr. S. Iyer", "Hall 301", 28L to 32L),
            Triple("Computer Sci", "CSC-204", "AMBER") to Triple("Ms. P. Rao", "Tech Lab", 14L to 16L),
            Triple("English", "ENG-105", "VIOLET") to Triple("Mr. A. Sen", "Room 108", 11L to 16L),
        )
        subjects.forEachIndexed { idx, (info, meta) ->
            val doc = ref.collection("subjects").document("sub_$idx")
            batch.set(doc, mapOf(
                "name" to info.first,
                "code" to info.second,
                "faculty" to meta.first,
                "room" to meta.second,
                "attendedClasses" to meta.third.first,
                "totalClasses" to meta.third.second,
                "colorKey" to info.third,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ))
        }

        val lectures = listOf(
            Triple(1L, "08:30 AM" to "10:00 AM", 510L) to listOf("Physics", "Dr. R. Mehta", "Hall 204", "LECTURE", "CYAN"),
            Triple(1L, "10:15 AM" to "11:45 AM", 615L) to listOf("Mathematics", "Dr. S. Iyer", "Hall 301", "LECTURE", "EMERALD"),
            Triple(1L, "12:15 PM" to "01:30 PM", 735L) to listOf("Chemistry", "Prof. N. Kulkarni", "Lab 102", "LAB", "INDIGO"),
            Triple(2L, "09:00 AM" to "10:30 AM", 540L) to listOf("Computer Sci", "Ms. P. Rao", "Tech Lab", "LAB", "AMBER"),
            Triple(2L, "11:00 AM" to "12:30 PM", 660L) to listOf("Physics", "Dr. R. Mehta", "Hall 204", "DOUBT", "CYAN"),
            Triple(3L, "08:30 AM" to "10:00 AM", 510L) to listOf("Mathematics", "Dr. S. Iyer", "Hall 301", "LECTURE", "EMERALD"),
            Triple(3L, "10:30 AM" to "12:00 PM", 630L) to listOf("Chemistry", "Prof. N. Kulkarni", "Hall 105", "LECTURE", "INDIGO"),
            Triple(4L, "09:00 AM" to "10:30 AM", 540L) to listOf("Physics", "Dr. R. Mehta", "Hall 204", "LECTURE", "CYAN"),
            Triple(4L, "11:00 AM" to "12:00 PM", 660L) to listOf("English", "Mr. A. Sen", "Room 108", "LECTURE", "VIOLET"),
            Triple(5L, "09:30 AM" to "11:30 AM", 570L) to listOf("Mock Test — PCM", "Exam Cell", "Audit Hall", "TEST", "CORAL"),
            Triple(6L, "10:00 AM" to "11:30 AM", 600L) to listOf("Mathematics", "Dr. S. Iyer", "Hall 301", "DOUBT", "EMERALD"),
        )
        lectures.forEachIndexed { idx, (timeMeta, info) ->
            val doc = ref.collection("lectures").document("lec_$idx")
            batch.set(doc, mapOf(
                "dayOfWeek" to timeMeta.first,
                "startTime" to timeMeta.second.first,
                "endTime" to timeMeta.second.second,
                "startMinutes" to timeMeta.third,
                "subjectName" to info[0],
                "faculty" to info[1],
                "room" to info[2],
                "slotType" to info[3],
                "colorKey" to info[4],
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ))
        }

        val logs = listOf(
            listOf("Physics", "Dec 30, 2026", "08:30 AM", "PRESENT", "Electrostatics Gauss Law"),
            listOf("Mathematics", "Dec 29, 2026", "10:15 AM", "PRESENT", "Definite Integrals DPP"),
            listOf("Chemistry", "Dec 29, 2026", "12:15 PM", "LATE", "Joined 10m late — Lab"),
            listOf("English", "Dec 28, 2026", "11:00 AM", "ABSENT", "Medical leave"),
            listOf("Computer Sci", "Dec 27, 2026", "09:00 AM", "PRESENT", "Dynamic Programming lab"),
        )
        logs.forEachIndexed { idx, l ->
            val doc = ref.collection("attendance").document("att_$idx")
            batch.set(doc, mapOf(
                "subjectName" to l[0],
                "dateLabel" to l[1],
                "timeLabel" to l[2],
                "status" to l[3],
                "remarks" to l[4],
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ))
        }

        val tests = listOf(
            listOf("Grand Mock Test #06", "Combined", "Dec 26, 2026", 248L, 300L, 194L, 4L, 128L, 96.9, "Top 3% batch finish!"),
            listOf("Calculus Sprint", "Mathematics", "Dec 18, 2026", 88L, 100L, 69L, 3L, 128L, 97.6, "Flawless integration speed"),
            listOf("Electrostatics Quiz", "Physics", "Dec 10, 2026", 74L, 100L, 66L, 14L, 128L, 89.1, "Revise Gauss surfaces"),
            listOf("Organic Reactions II", "Chemistry", "Dec 02, 2026", 81L, 100L, 63L, 7L, 128L, 94.5, "Great mechanisms accuracy"),
            listOf("Diagnostic Test #04", "Combined", "Nov 22, 2026", 214L, 300L, 182L, 19L, 128L, 85.2, "Solid baseline momentum"),
        )
        tests.forEachIndexed { idx, t ->
            val doc = ref.collection("tests").document("test_$idx")
            batch.set(doc, mapOf(
                "title" to t[0],
                "subject" to t[1],
                "dateLabel" to t[2],
                "obtainedMarks" to t[3],
                "totalMarks" to t[4],
                "classAvg" to t[5],
                "rank" to t[6],
                "totalStudents" to t[7],
                "percentile" to t[8],
                "remarks" to t[9],
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ))
        }

        val materials = listOf(
            Triple("Electrostatics Formula Deck", "Physics", "FORMULA") to Triple("2.4 MB", "Dr. R. Mehta", "E = kq/r² • Φ = q_in/ε₀ • Dipole τ = p×E • Capacitance C = Q/V • Energy U = ½CV²."),
            Triple("Definite Integrals DPP #14", "Mathematics", "DPP") to Triple("1.8 MB", "Dr. S. Iyer", "25 high-yield King's property, Wallis theorem, and Leibniz rule drill problems with hints."),
            Triple("Mock Test #06 Answer Key", "Combined", "ANSWER_KEY") to Triple("3.1 MB", "Exam Cell", "Step-by-step solutions for Physics Q1-30, Chemistry Q31-60, and Mathematics Q61-90."),
            Triple("Organic Name Reactions", "Chemistry", "NOTES") to Triple("4.6 MB", "Prof. N. Kulkarni", "Aldol, Cannizzaro, Friedel-Crafts, Grignard, and Reimer-Tiemann concise revision notes."),
            Triple("Graph Algorithms Cheat Sheet", "Computer Sci", "FORMULA") to Triple("1.2 MB", "Ms. P. Rao", "BFS/DFS O(V+E), Dijkstra O((V+E)logV), Topological Sort, Kruskal DSU patterns."),
        )
        materials.forEachIndexed { idx, (meta, details) ->
            val doc = ref.collection("materials").document("mat_$idx")
            batch.set(doc, mapOf(
                "title" to meta.first,
                "subject" to meta.second,
                "category" to meta.third,
                "fileSizeLabel" to details.first,
                "uploadedBy" to details.second,
                "dateLabel" to "Dec 2026",
                "summaryText" to details.third,
                "downloaded" to (idx == 0 || idx == 2),
                "bookmarked" to (idx == 0 || idx == 3),
                "reviewed" to (idx == 2),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ))
        }

        val fees = listOf(
            listOf("Term 1 — Tuition & Labs", 28000L, "Aug 10, 2026", "Aug 07, 2026", "PAID", "RCP-2608-412", "UPI"),
            listOf("Term 2 — Test Series Pack", 14500L, "Oct 15, 2026", "Oct 12, 2026", "PAID", "RCP-2610-889", "Card"),
            listOf("Term 3 — Final Sprint", 18000L, "Jan 15, 2027", "", "PENDING", "", ""),
            listOf("Lab Kit Replacement", 2500L, "Dec 20, 2026", "", "OVERDUE", "", ""),
        )
        fees.forEachIndexed { idx, f ->
            val doc = ref.collection("fees").document("fee_$idx")
            batch.set(doc, mapOf(
                "title" to f[0],
                "amount" to f[1],
                "dueDate" to f[2],
                "paidDate" to f[3],
                "status" to f[4],
                "receiptNo" to f[5],
                "paymentMode" to f[6],
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ))
        }

        val notices = listOf(
            listOf("Grand Mock Test #07 Schedule", "Full syllabus PCM test moved to Friday 9:30 AM in Audit Hall. Bring OMR pen & admit badge.", "EXAM", "Dec 30, 2026", true, false),
            listOf("Physics Doubt Marathon", "Dr. Mehta is hosting a 90-min numerical clearing desk this Saturday afternoon.", "SCHEDULE", "Dec 29, 2026", false, false),
            listOf("Term 3 Fee Reminder", "Installment due Jan 15, 2027. Contact the accounts desk for receipt updates.", "FEES", "Dec 28, 2026", false, true),
            listOf("Welcome to ClassPro Dark", "Hi $studentName! Your dark-mode student workspace is live and synced to cloud storage.", "EVENT", "Dec 27, 2026", false, true),
        )
        notices.forEachIndexed { idx, n ->
            val doc = ref.collection("notices").document("not_$idx")
            batch.set(doc, mapOf(
                "title" to n[0],
                "body" to n[1],
                "category" to n[2],
                "dateLabel" to n[3],
                "pinned" to n[4],
                "read" to n[5],
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ))
        }

        val sessions = listOf(
            listOf("Physics", 50L, "Deep Work 50m", "Mon"),
            listOf("Mathematics", 25L, "Pomodoro 25m", "Tue"),
            listOf("Chemistry", 50L, "Deep Work 50m", "Tue"),
            listOf("Physics", 25L, "Pomodoro 25m", "Wed"),
            listOf("Mathematics", 45L, "Deep Work 50m", "Thu"),
        )
        sessions.forEachIndexed { idx, s ->
            val doc = ref.collection("focusSessions").document("fs_$idx")
            batch.set(doc, mapOf(
                "subjectName" to s[0],
                "durationMinutes" to s[1],
                "modeLabel" to s[2],
                "dayLabel" to s[3],
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ))
        }

        batch.commit().await()
    }

    // --- Student Preference & Interactive Updates ---

    suspend fun updateStudentPreferences(
        accountId: String,
        targetAttendance: Long? = null,
        accentKey: String? = null,
        xpDelta: Long? = null,
        currentXp: Long = 0L
    ): Result<Unit> {
        val path = "accounts/$accountId"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            if (targetAttendance != null) updates["targetAttendance"] = targetAttendance.coerceIn(50L, 100L)
            if (accentKey != null) updates["accentKey"] = accentKey
            if (xpDelta != null) updates["xpPoints"] = (currentXp + xpDelta).coerceAtLeast(0L)
            accountRef(accountId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMaterialFlags(
        accountId: String,
        materialId: String,
        bookmarked: Boolean? = null,
        downloaded: Boolean? = null,
        reviewed: Boolean? = null
    ): Result<Unit> {
        val path = "accounts/$accountId/materials/$materialId"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            if (bookmarked != null) updates["bookmarked"] = bookmarked
            if (downloaded != null) updates["downloaded"] = downloaded
            if (reviewed != null) updates["reviewed"] = reviewed
            accountRef(accountId).collection("materials").document(materialId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markNoticeRead(accountId: String, noticeId: String): Result<Unit> {
        val path = "accounts/$accountId/notices/$noticeId"
        return try {
            requireUserId()
            accountRef(accountId).collection("notices").document(noticeId)
                .update(mapOf("read" to true, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markAllNoticesRead(accountId: String, noticeIds: List<String>): Result<Unit> {
        return try {
            requireUserId()
            if (noticeIds.isEmpty()) return Result.success(Unit)
            val batch = db.batch()
            noticeIds.forEach { id ->
                batch.update(
                    accountRef(accountId).collection("notices").document(id),
                    mapOf("read" to true, "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "accounts/$accountId/notices")
            Result.failure(e)
        }
    }

    suspend fun markSubjectAttendance(
        accountId: String,
        subject: SubjectItem,
        status: String,
        dateLabel: String,
        timeLabel: String,
        remarks: String = ""
    ): Result<Unit> {
        return try {
            requireUserId()
            val incAttended = if (status == "PRESENT" || status == "LATE") 1L else 0L
            val newAttended = subject.attendedClasses + incAttended
            val newTotal = subject.totalClasses + 1L
            val batch = db.batch()
            batch.update(
                accountRef(accountId).collection("subjects").document(subject.id),
                mapOf(
                    "attendedClasses" to newAttended,
                    "totalClasses" to newTotal,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val logRef = accountRef(accountId).collection("attendance").document(safeId("att"))
            batch.set(
                logRef,
                mapOf(
                    "subjectName" to subject.name.take(80),
                    "dateLabel" to dateLabel.take(40),
                    "timeLabel" to timeLabel.take(30),
                    "status" to status,
                    "remarks" to remarks.take(240),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "accounts/$accountId/attendance")
            Result.failure(e)
        }
    }

    suspend fun logFocusSession(
        accountId: String,
        subjectName: String,
        durationMinutes: Int,
        modeLabel: String,
        dayLabel: String
    ): Result<Unit> {
        val docId = safeId("fs")
        val path = "accounts/$accountId/focusSessions/$docId"
        return try {
            requireUserId()
            accountRef(accountId).collection("focusSessions").document(docId).set(
                mapOf(
                    "subjectName" to subjectName.ifBlank { "General" }.take(80),
                    "durationMinutes" to durationMinutes.coerceIn(1, 300).toLong(),
                    "modeLabel" to modeLabel.take(40),
                    "dayLabel" to dayLabel.take(20),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Admin Account & Record CRUD (Restricted by Firestore Rules to somethingrandomformyself2@gmail.com) ---

    suspend fun adminCreateAccount(
        fullName: String,
        email: String,
        rollNumber: String,
        batchName: String,
        instituteName: String,
        phone: String,
        parentPhone: String,
        targetAttendance: Long,
        role: String,
        seedStarter: Boolean
    ): Result<String> {
        val newId = safeId("stu")
        val path = "accounts/$newId"
        return try {
            require(isVerifiedAdmin()) { "Admin privileges require ${AdminConfig.ADMIN_EMAIL}" }
            require(fullName.isNotBlank()) { "Name is required" }
            require(email.isNotBlank()) { "Email is required" }
            val safeRole = if (role == "ADMIN") "ADMIN" else "STUDENT"
            accountRef(newId).set(
                mapOf(
                    "ownerUid" to "unclaimed",
                    "fullName" to fullName.trim().take(100),
                    "email" to email.trim().lowercase().take(160),
                    "rollNumber" to rollNumber.trim().ifBlank { "APX-2026-NEW" }.take(40),
                    "batchName" to batchName.trim().ifBlank { "General Batch" }.take(80),
                    "instituteName" to instituteName.trim().ifBlank { "Apex Coaching Academy" }.take(100),
                    "phone" to phone.trim().take(30),
                    "parentPhone" to parentPhone.trim().take(30),
                    "role" to safeRole,
                    "targetAttendance" to targetAttendance.coerceIn(50L, 100L),
                    "streakDays" to 1L,
                    "xpPoints" to 100L,
                    "accentKey" to "CYAN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (seedStarter) {
                seedStarterSubcollections(newId, fullName.trim())
            }
            Result.success(newId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateAccount(
        accountId: String,
        fullName: String,
        email: String,
        rollNumber: String,
        batchName: String,
        instituteName: String,
        phone: String,
        parentPhone: String,
        targetAttendance: Long,
        role: String
    ): Result<Unit> {
        val path = "accounts/$accountId"
        return try {
            require(isVerifiedAdmin()) { "Admin privileges require ${AdminConfig.ADMIN_EMAIL}" }
            accountRef(accountId).update(
                mapOf(
                    "fullName" to fullName.trim().take(100),
                    "email" to email.trim().lowercase().take(160),
                    "rollNumber" to rollNumber.trim().take(40),
                    "batchName" to batchName.trim().take(80),
                    "instituteName" to instituteName.trim().take(100),
                    "phone" to phone.trim().take(30),
                    "parentPhone" to parentPhone.trim().take(30),
                    "targetAttendance" to targetAttendance.coerceIn(50L, 100L),
                    "role" to if (role == "ADMIN") "ADMIN" else "STUDENT",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteAccount(accountId: String): Result<Unit> {
        val path = "accounts/$accountId"
        return try {
            require(isVerifiedAdmin()) { "Admin privileges require ${AdminConfig.ADMIN_EMAIL}" }
            val subcollections = listOf(
                "subjects", "lectures", "attendance", "tests",
                "materials", "fees", "notices", "focusSessions"
            )
            val batch = db.batch()
            for (sub in subcollections) {
                val snap = accountRef(accountId).collection(sub).get().await()
                snap.documents.forEach { batch.delete(it.reference) }
            }
            batch.delete(accountRef(accountId))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddSubject(
        accountId: String,
        name: String,
        code: String,
        faculty: String,
        room: String,
        attended: Long,
        total: Long,
        colorKey: String
    ): Result<Unit> {
        val docId = safeId("sub")
        val path = "accounts/$accountId/subjects/$docId"
        return try {
            require(isVerifiedAdmin()) { "Admin access required" }
            val safeTotal = total.coerceIn(0L, 10000L)
            val safeAttended = attended.coerceIn(0L, safeTotal)
            accountRef(accountId).collection("subjects").document(docId).set(
                mapOf(
                    "name" to name.trim().take(80),
                    "code" to code.trim().ifBlank { "SUB-101" }.take(24),
                    "faculty" to faculty.trim().ifBlank { "Faculty" }.take(80),
                    "room" to room.trim().ifBlank { "Room 101" }.take(40),
                    "attendedClasses" to safeAttended,
                    "totalClasses" to safeTotal,
                    "colorKey" to colorKey,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddTestScore(
        accountId: String,
        title: String,
        subject: String,
        dateLabel: String,
        obtained: Long,
        total: Long,
        classAvg: Long,
        rank: Long,
        totalStudents: Long,
        percentile: Double,
        remarks: String
    ): Result<Unit> {
        val docId = safeId("test")
        val path = "accounts/$accountId/tests/$docId"
        return try {
            require(isVerifiedAdmin()) { "Admin access required" }
            val safeTotal = total.coerceIn(1L, 10000L)
            val safeObt = obtained.coerceIn(0L, safeTotal)
            accountRef(accountId).collection("tests").document(docId).set(
                mapOf(
                    "title" to title.trim().take(100),
                    "subject" to subject.trim().ifBlank { "Combined" }.take(60),
                    "dateLabel" to dateLabel.trim().ifBlank { "Dec 30, 2026" }.take(40),
                    "obtainedMarks" to safeObt,
                    "totalMarks" to safeTotal,
                    "classAvg" to classAvg.coerceIn(0L, safeTotal),
                    "rank" to rank.coerceIn(1L, 1000000L),
                    "totalStudents" to totalStudents.coerceIn(1L, 1000000L),
                    "percentile" to percentile.coerceIn(0.0, 100.0),
                    "remarks" to remarks.trim().take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddMaterial(
        accountId: String,
        title: String,
        subject: String,
        category: String,
        fileSizeLabel: String,
        uploadedBy: String,
        summaryText: String
    ): Result<Unit> {
        val docId = safeId("mat")
        val path = "accounts/$accountId/materials/$docId"
        return try {
            require(isVerifiedAdmin()) { "Admin access required" }
            accountRef(accountId).collection("materials").document(docId).set(
                mapOf(
                    "title" to title.trim().take(120),
                    "subject" to subject.trim().ifBlank { "General" }.take(60),
                    "category" to category,
                    "fileSizeLabel" to fileSizeLabel.trim().ifBlank { "1.5 MB" }.take(24),
                    "uploadedBy" to uploadedBy.trim().ifBlank { "Admin" }.take(80),
                    "dateLabel" to "Dec 30, 2026",
                    "summaryText" to summaryText.trim().take(2000),
                    "downloaded" to false,
                    "bookmarked" to false,
                    "reviewed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddFee(
        accountId: String,
        title: String,
        amount: Long,
        dueDate: String,
        status: String
    ): Result<Unit> {
        val docId = safeId("fee")
        val path = "accounts/$accountId/fees/$docId"
        return try {
            require(isVerifiedAdmin()) { "Admin access required" }
            val isPaid = status == "PAID"
            accountRef(accountId).collection("fees").document(docId).set(
                mapOf(
                    "title" to title.trim().take(100),
                    "amount" to amount.coerceIn(0L, 10000000L),
                    "dueDate" to dueDate.trim().ifBlank { "Jan 31, 2027" }.take(40),
                    "paidDate" to if (isPaid) "Dec 30, 2026" else "",
                    "status" to status,
                    "receiptNo" to if (isPaid) "RCP-${docId.takeLast(6).uppercase()}" else "",
                    "paymentMode" to if (isPaid) "Admin Marked" else "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateFeeStatus(
        accountId: String,
        feeId: String,
        status: String,
        paymentMode: String = "UPI"
    ): Result<Unit> {
        val path = "accounts/$accountId/fees/$feeId"
        return try {
            require(isVerifiedAdmin()) { "Admin access required" }
            val isPaid = status == "PAID"
            accountRef(accountId).collection("fees").document(feeId).update(
                mapOf(
                    "status" to status,
                    "paidDate" to if (isPaid) "Dec 30, 2026" else "",
                    "receiptNo" to if (isPaid) "RCP-${feeId.takeLast(6).uppercase()}" else "",
                    "paymentMode" to if (isPaid) paymentMode else "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddNotice(
        accountId: String,
        title: String,
        body: String,
        category: String,
        pinned: Boolean
    ): Result<Unit> {
        val docId = safeId("not")
        val path = "accounts/$accountId/notices/$docId"
        return try {
            require(isVerifiedAdmin()) { "Admin access required" }
            accountRef(accountId).collection("notices").document(docId).set(
                mapOf(
                    "title" to title.trim().take(120),
                    "body" to body.trim().take(1500),
                    "category" to category,
                    "dateLabel" to "Dec 30, 2026",
                    "pinned" to pinned,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteSubDoc(accountId: String, collection: String, docId: String): Result<Unit> {
        val path = "accounts/$accountId/$collection/$docId"
        return try {
            require(isVerifiedAdmin()) { "Admin access required" }
            accountRef(accountId).collection(collection).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
