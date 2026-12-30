package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceLog
import com.example.data.ClassProRepository
import com.example.data.FeeInstallment
import com.example.data.FocusSession
import com.example.data.LectureSlot
import com.example.data.NoticeItem
import com.example.data.StudentAccount
import com.example.data.StudyMaterial
import com.example.data.SubjectItem
import com.example.data.TestScore
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ClassProViewModel(
    private val repository: ClassProRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val isAdmin: Boolean
) : ViewModel() {

    private val _selectedAccountId = MutableStateFlow(currentUserId)
    val selectedAccountId: StateFlow<String> = _selectedAccountId.asStateFlow()

    private val _bootstrapError = MutableStateFlow<String?>(null)
    val bootstrapError: StateFlow<String?> = _bootstrapError.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    // Focus timer state (Pomodoro / Deep Work / Sprint)
    private val _timerDurationSeconds = MutableStateFlow(25 * 60)
    val timerDurationSeconds: StateFlow<Int> = _timerDurationSeconds.asStateFlow()
    private val _timerRemainingSeconds = MutableStateFlow(25 * 60)
    val timerRemainingSeconds: StateFlow<Int> = _timerRemainingSeconds.asStateFlow()
    private val _timerRunning = MutableStateFlow(false)
    val timerRunning: StateFlow<Boolean> = _timerRunning.asStateFlow()
    private val _timerModeLabel = MutableStateFlow("Pomodoro 25m")
    val timerModeLabel: StateFlow<String> = _timerModeLabel.asStateFlow()
    private val _timerSubject = MutableStateFlow("Physics")
    val timerSubject: StateFlow<String> = _timerSubject.asStateFlow()
    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureCurrentUserBootstrapped()
                .onFailure { err ->
                    _bootstrapError.value = err.message ?: "Failed to initialize account"
                }
        }
    }

    val accountsState: StateFlow<UiState<List<StudentAccount>>> =
        repository.observeAccounts(currentUserId, isAdmin)
            .toUiStateFlow("Failed to load accounts")

    val subjectsState: StateFlow<UiState<List<SubjectItem>>> =
        _selectedAccountId.flatMapLatest { id -> repository.observeSubjects(id, currentUserId) }
            .toUiStateFlow("Failed to load subjects")

    val lecturesState: StateFlow<UiState<List<LectureSlot>>> =
        _selectedAccountId.flatMapLatest { id -> repository.observeLectures(id, currentUserId) }
            .toUiStateFlow("Failed to load timetable")

    val attendanceState: StateFlow<UiState<List<AttendanceLog>>> =
        _selectedAccountId.flatMapLatest { id -> repository.observeAttendanceLogs(id, currentUserId) }
            .toUiStateFlow("Failed to load attendance")

    val testsState: StateFlow<UiState<List<TestScore>>> =
        _selectedAccountId.flatMapLatest { id -> repository.observeTests(id, currentUserId) }
            .toUiStateFlow("Failed to load test scorecards")

    val materialsState: StateFlow<UiState<List<StudyMaterial>>> =
        _selectedAccountId.flatMapLatest { id -> repository.observeMaterials(id, currentUserId) }
            .toUiStateFlow("Failed to load study vault")

    val feesState: StateFlow<UiState<List<FeeInstallment>>> =
        _selectedAccountId.flatMapLatest { id -> repository.observeFees(id, currentUserId) }
            .toUiStateFlow("Failed to load fees")

    val noticesState: StateFlow<UiState<List<NoticeItem>>> =
        _selectedAccountId.flatMapLatest { id -> repository.observeNotices(id, currentUserId) }
            .toUiStateFlow("Failed to load notices")

    val focusState: StateFlow<UiState<List<FocusSession>>> =
        _selectedAccountId.flatMapLatest { id -> repository.observeFocusSessions(id, currentUserId) }
            .toUiStateFlow("Failed to load focus history")

    private fun <T> Flow<List<T>>.toUiStateFlow(fallbackMessage: String): StateFlow<UiState<List<T>>> =
        this.map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w("ClassProVM", fallbackMessage, rootError)
                emit(UiState.Error(rootError.message ?: fallbackMessage))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    fun selectAccount(accountId: String) {
        if (!isAdmin && accountId != currentUserId) return
        _selectedAccountId.value = accountId
    }

    fun retryBootstrap() {
        _bootstrapError.value = null
        viewModelScope.launch {
            repository.ensureCurrentUserBootstrapped()
                .onFailure { err -> _bootstrapError.value = err.message ?: "Failed to sync" }
        }
    }

    // --- Student Actions ---

    fun setAccentTheme(accentKey: String) {
        val targetId = _selectedAccountId.value
        viewModelScope.launch {
            repository.updateStudentPreferences(targetId, accentKey = accentKey)
                .onSuccess { _events.tryEmit("Accent theme updated") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to update accent") }
        }
    }

    fun setTargetAttendance(target: Int) {
        val targetId = _selectedAccountId.value
        viewModelScope.launch {
            repository.updateStudentPreferences(targetId, targetAttendance = target.toLong())
                .onFailure { _events.tryEmit(it.message ?: "Failed to update target") }
        }
    }

    fun toggleMaterialBookmark(material: StudyMaterial) {
        viewModelScope.launch {
            repository.updateMaterialFlags(
                _selectedAccountId.value,
                material.id,
                bookmarked = !material.bookmarked
            ).onFailure { _events.tryEmit(it.message ?: "Failed to update bookmark") }
        }
    }

    fun toggleMaterialDownloaded(material: StudyMaterial) {
        viewModelScope.launch {
            val next = !material.downloaded
            repository.updateMaterialFlags(
                _selectedAccountId.value,
                material.id,
                downloaded = next
            ).onSuccess {
                _events.tryEmit(if (next) "Saved to offline vault" else "Removed offline copy")
            }.onFailure { _events.tryEmit(it.message ?: "Failed to update download") }
        }
    }

    fun toggleMaterialReviewed(material: StudyMaterial, currentXp: Long) {
        viewModelScope.launch {
            val next = !material.reviewed
            repository.updateMaterialFlags(
                _selectedAccountId.value,
                material.id,
                reviewed = next
            ).onSuccess {
                if (next) {
                    repository.updateStudentPreferences(_selectedAccountId.value, xpDelta = 25L, currentXp = currentXp)
                    _events.tryEmit("Marked reviewed • +25 XP")
                }
            }.onFailure { _events.tryEmit(it.message ?: "Failed to update status") }
        }
    }

    fun markNoticeRead(noticeId: String) {
        viewModelScope.launch {
            repository.markNoticeRead(_selectedAccountId.value, noticeId)
        }
    }

    fun markAllNoticesRead(notices: List<NoticeItem>) {
        val unread = notices.filter { !it.read }.map { it.id }
        viewModelScope.launch {
            repository.markAllNoticesRead(_selectedAccountId.value, unread)
                .onSuccess { if (unread.isNotEmpty()) _events.tryEmit("All notices marked read") }
        }
    }

    fun markAttendance(subject: SubjectItem, status: String) {
        viewModelScope.launch {
            repository.markSubjectAttendance(
                accountId = _selectedAccountId.value,
                subject = subject,
                status = status,
                dateLabel = "Dec 30, 2026",
                timeLabel = "Live Check-in",
                remarks = "Logged via ClassPro Dark"
            ).onSuccess {
                _events.tryEmit("${subject.name}: marked $status")
            }.onFailure {
                _events.tryEmit(it.message ?: "Could not mark attendance")
            }
        }
    }

    // --- Focus Timer Controls ---

    fun selectTimerMode(minutes: Int, label: String) {
        timerJob?.cancel()
        _timerRunning.value = false
        _timerDurationSeconds.value = minutes * 60
        _timerRemainingSeconds.value = minutes * 60
        _timerModeLabel.value = label
    }

    fun selectTimerSubject(subject: String) {
        _timerSubject.value = subject
    }

    fun toggleTimer(currentXp: Long) {
        if (_timerRunning.value) {
            timerJob?.cancel()
            _timerRunning.value = false
            return
        }
        if (_timerRemainingSeconds.value <= 0) {
            _timerRemainingSeconds.value = _timerDurationSeconds.value
        }
        _timerRunning.value = true
        timerJob = viewModelScope.launch {
            while (_timerRemainingSeconds.value > 0 && _timerRunning.value) {
                delay(1000L)
                _timerRemainingSeconds.value = (_timerRemainingSeconds.value - 1).coerceAtLeast(0)
            }
            if (_timerRemainingSeconds.value == 0) {
                _timerRunning.value = false
                completeFocusSession(currentXp)
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        _timerRunning.value = false
        _timerRemainingSeconds.value = _timerDurationSeconds.value
    }

    fun completeFocusSession(currentXp: Long) {
        timerJob?.cancel()
        _timerRunning.value = false
        val mins = (_timerDurationSeconds.value / 60).coerceAtLeast(1)
        val subj = _timerSubject.value
        val mode = _timerModeLabel.value
        _timerRemainingSeconds.value = _timerDurationSeconds.value
        viewModelScope.launch {
            repository.logFocusSession(_selectedAccountId.value, subj, mins, mode, "Wed")
                .onSuccess {
                    repository.updateStudentPreferences(
                        _selectedAccountId.value,
                        xpDelta = mins * 2L,
                        currentXp = currentXp
                    )
                    _events.tryEmit("Focus session logged • +${mins * 2} XP")
                }
                .onFailure { _events.tryEmit(it.message ?: "Failed to save session") }
        }
    }

    // --- Admin Actions (somethingrandomformyself2@gmail.com only) ---

    fun adminCreateAccount(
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
    ) {
        viewModelScope.launch {
            repository.adminCreateAccount(
                fullName, email, rollNumber, batchName, instituteName,
                phone, parentPhone, targetAttendance, role, seedStarter
            ).onSuccess { newId ->
                _selectedAccountId.value = newId
                _events.tryEmit("Created account for $fullName")
            }.onFailure { _events.tryEmit(it.message ?: "Failed to create account") }
        }
    }

    fun adminUpdateAccount(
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
    ) {
        viewModelScope.launch {
            repository.adminUpdateAccount(
                accountId, fullName, email, rollNumber, batchName,
                instituteName, phone, parentPhone, targetAttendance, role
            ).onSuccess {
                _events.tryEmit("Updated $fullName")
            }.onFailure { _events.tryEmit(it.message ?: "Failed to update account") }
        }
    }

    fun adminDeleteAccount(accountId: String, name: String) {
        viewModelScope.launch {
            repository.adminDeleteAccount(accountId)
                .onSuccess {
                    if (_selectedAccountId.value == accountId) {
                        _selectedAccountId.value = currentUserId
                    }
                    _events.tryEmit("Deleted account $name")
                }
                .onFailure { _events.tryEmit(it.message ?: "Failed to delete account") }
        }
    }

    fun adminAddSubject(name: String, code: String, faculty: String, room: String, attended: Long, total: Long, colorKey: String) {
        viewModelScope.launch {
            repository.adminAddSubject(_selectedAccountId.value, name, code, faculty, room, attended, total, colorKey)
                .onSuccess { _events.tryEmit("Added subject $name") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to add subject") }
        }
    }

    fun adminAddTestScore(title: String, subject: String, dateLabel: String, obtained: Long, total: Long, classAvg: Long, rank: Long, totalStudents: Long, percentile: Double, remarks: String) {
        viewModelScope.launch {
            repository.adminAddTestScore(_selectedAccountId.value, title, subject, dateLabel, obtained, total, classAvg, rank, totalStudents, percentile, remarks)
                .onSuccess { _events.tryEmit("Added test $title") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to add test") }
        }
    }

    fun adminAddMaterial(title: String, subject: String, category: String, fileSize: String, uploadedBy: String, summary: String) {
        viewModelScope.launch {
            repository.adminAddMaterial(_selectedAccountId.value, title, subject, category, fileSize, uploadedBy, summary)
                .onSuccess { _events.tryEmit("Added material $title") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to add material") }
        }
    }

    fun adminAddFee(title: String, amount: Long, dueDate: String, status: String) {
        viewModelScope.launch {
            repository.adminAddFee(_selectedAccountId.value, title, amount, dueDate, status)
                .onSuccess { _events.tryEmit("Added fee installment") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to add fee") }
        }
    }

    fun adminMarkFeePaid(feeId: String) {
        viewModelScope.launch {
            repository.adminUpdateFeeStatus(_selectedAccountId.value, feeId, "PAID", "Admin Verified")
                .onSuccess { _events.tryEmit("Fee marked PAID") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to update fee") }
        }
    }

    fun adminAddNotice(title: String, body: String, category: String, pinned: Boolean) {
        viewModelScope.launch {
            repository.adminAddNotice(_selectedAccountId.value, title, body, category, pinned)
                .onSuccess { _events.tryEmit("Published notice") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to publish notice") }
        }
    }

    fun adminDeleteSubDoc(collection: String, docId: String, label: String) {
        viewModelScope.launch {
            repository.adminDeleteSubDoc(_selectedAccountId.value, collection, docId)
                .onSuccess { _events.tryEmit("Deleted $label") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to delete $label") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
