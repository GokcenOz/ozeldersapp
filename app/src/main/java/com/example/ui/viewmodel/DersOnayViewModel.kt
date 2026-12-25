package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DersOnayDatabase
import com.example.data.model.AppTab
import com.example.data.model.BidEntity
import com.example.data.model.LessonRequestEntity
import com.example.data.model.TutorConstants
import com.example.data.model.TutorEntity
import com.example.data.repository.DersOnayRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DersOnayUiState(
    val activeTab: AppTab = AppTab.LANDING,
    val tutors: List<TutorEntity> = emptyList(),
    val requests: List<LessonRequestEntity> = emptyList(),
    val bids: List<BidEntity> = emptyList(),
    val activeTutorId: String = "tutor-1",
    val showCreateRequestForm: Boolean = false,
    val bidModalRequest: LessonRequestEntity? = null,
    val diplomaPreviewTutor: TutorEntity? = null,
    val rejectModalTutor: TutorEntity? = null,
    val isLoading: Boolean = true
) {
    val activeTutor: TutorEntity?
        get() = tutors.find { it.id == activeTutorId }

    val verifiedTutorsCount: Int
        get() = tutors.count { it.status == TutorConstants.STATUS_APPROVED }

    val pendingAdminCount: Int
        get() = tutors.count { it.status == TutorConstants.STATUS_PENDING }

    val pendingBidsCount: Int
        get() = bids.count { it.status == TutorConstants.BID_PENDING }

    val activeRequestsCount: Int
        get() = requests.count { it.status == TutorConstants.REQUEST_OPEN }

    val completedMatchesCount: Int
        get() = requests.count { it.status == TutorConstants.REQUEST_MATCHED }
}

private data class TransientUiState(
    val activeTab: AppTab = AppTab.LANDING,
    val activeTutorId: String = "tutor-1",
    val showCreateRequestForm: Boolean = false,
    val bidModalRequest: LessonRequestEntity? = null,
    val diplomaPreviewTutor: TutorEntity? = null,
    val rejectModalTutor: TutorEntity? = null,
    val isInitialized: Boolean = false
)

data class FeedbackMessage(
    val text: String,
    val isInfo: Boolean = false
)

class DersOnayViewModel(application: Application) : AndroidViewModel(application) {
    private val database = DersOnayDatabase.getInstance(application)
    private val repository = DersOnayRepository(database)

    private val transientState = MutableStateFlow(TransientUiState())

    private val _feedback = MutableSharedFlow<FeedbackMessage>(extraBufferCapacity = 4)
    val feedback: SharedFlow<FeedbackMessage> = _feedback.asSharedFlow()

    val uiState: StateFlow<DersOnayUiState> = combine(
        repository.tutors,
        repository.requests,
        repository.bids,
        transientState
    ) { tutors, requests, bids, ui ->
        val safeActiveTutorId = when {
            ui.activeTutorId == TutorConstants.NEW_TUTOR_ID -> TutorConstants.NEW_TUTOR_ID
            tutors.any { it.id == ui.activeTutorId } -> ui.activeTutorId
            tutors.isNotEmpty() -> tutors.first().id
            else -> TutorConstants.NEW_TUTOR_ID
        }
        DersOnayUiState(
            activeTab = ui.activeTab,
            tutors = tutors,
            requests = requests,
            bids = bids,
            activeTutorId = safeActiveTutorId,
            showCreateRequestForm = ui.showCreateRequestForm,
            bidModalRequest = ui.bidModalRequest,
            diplomaPreviewTutor = ui.diplomaPreviewTutor?.let { target ->
                tutors.find { it.id == target.id }
            },
            rejectModalTutor = ui.rejectModalTutor?.let { target ->
                tutors.find { it.id == target.id }
            },
            isLoading = !ui.isInitialized
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DersOnayUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            transientState.value = transientState.value.copy(isInitialized = true)
        }
    }

    fun selectTab(tab: AppTab) {
        transientState.value = transientState.value.copy(activeTab = tab)
    }

    fun startStudentRequestFlow() {
        transientState.value = transientState.value.copy(
            activeTab = AppTab.STUDENT,
            showCreateRequestForm = true
        )
    }

    fun setCreateRequestFormVisible(visible: Boolean) {
        transientState.value = transientState.value.copy(showCreateRequestForm = visible)
    }

    fun selectActiveTutor(tutorId: String) {
        transientState.value = transientState.value.copy(activeTutorId = tutorId)
    }

    fun openBidModal(request: LessonRequestEntity?) {
        transientState.value = transientState.value.copy(bidModalRequest = request)
    }

    fun openDiplomaPreview(tutor: TutorEntity?) {
        transientState.value = transientState.value.copy(diplomaPreviewTutor = tutor)
    }

    fun openRejectModal(tutor: TutorEntity?) {
        transientState.value = transientState.value.copy(rejectModalTutor = tutor)
    }

    fun createRequest(
        studentName: String,
        subject: String,
        level: String,
        format: String,
        city: String,
        district: String,
        frequency: String,
        budgetMin: Int,
        budgetMax: Int,
        description: String
    ) {
        viewModelScope.launch {
            repository.createRequest(
                studentName = studentName,
                subject = subject,
                level = level,
                format = format,
                city = city,
                district = district,
                frequency = frequency,
                budgetMin = budgetMin,
                budgetMax = budgetMax,
                description = description
            )
            transientState.value = transientState.value.copy(showCreateRequestForm = false)
            _feedback.emit(
                FeedbackMessage("Özel ders talebiniz yayınlandı! Onaylı öğretmenler teklif gönderebilir.")
            )
        }
    }

    fun acceptBid(bidId: String, requestId: String) {
        viewModelScope.launch {
            repository.acceptBid(bidId, requestId)
            _feedback.emit(
                FeedbackMessage("Teklif kabul edildi! Öğretmenin iletişim bilgileri açıldı.")
            )
        }
    }

    fun rejectBid(bidId: String) {
        viewModelScope.launch {
            repository.rejectBid(bidId)
            _feedback.emit(FeedbackMessage("Teklif reddedildi.", isInfo = true))
        }
    }

    fun submitTutorApplication(
        isNewApplication: Boolean,
        name: String,
        subjects: List<String>,
        university: String,
        department: String,
        graduationYear: String,
        diplomaFileName: String,
        bio: String,
        phone: String,
        email: String
    ) {
        viewModelScope.launch {
            val existing = if (isNewApplication) null else uiState.value.activeTutor
            val saved = repository.createOrUpdateTutorApplication(
                existingTutor = existing,
                name = name,
                subjects = subjects,
                university = university,
                department = department,
                graduationYear = graduationYear,
                diplomaFileName = diplomaFileName,
                bio = bio,
                phone = phone,
                email = email
            )
            transientState.value = transientState.value.copy(activeTutorId = saved.id)
            val msg = if (isNewApplication) {
                "Başvurunuz ve diplomanız Admin onay kuyruğuna iletildi!"
            } else {
                "Güncellenmiş başvurunuz tekrar onaya gönderildi."
            }
            _feedback.emit(FeedbackMessage(msg))
        }
    }

    fun sendBid(requestId: String, price: Int, message: String) {
        val currentTutorId = uiState.value.activeTutorId
        if (currentTutorId == TutorConstants.NEW_TUTOR_ID) return
        viewModelScope.launch {
            repository.sendBid(
                requestId = requestId,
                tutorId = currentTutorId,
                price = price,
                message = message
            )
            transientState.value = transientState.value.copy(bidModalRequest = null)
            _feedback.emit(FeedbackMessage("Teklifiniz öğrenciye başarıyla iletildi!"))
        }
    }

    fun approveTutor(tutor: TutorEntity) {
        viewModelScope.launch {
            repository.approveTutor(tutor)
            transientState.value = transientState.value.copy(diplomaPreviewTutor = null)
            _feedback.emit(
                FeedbackMessage("Öğretmen diploması onaylandı! Artık teklif verebilir.")
            )
        }
    }

    fun rejectTutor(tutor: TutorEntity, reason: String) {
        viewModelScope.launch {
            repository.rejectTutor(tutor, reason)
            transientState.value = transientState.value.copy(
                rejectModalTutor = null,
                diplomaPreviewTutor = null
            )
            _feedback.emit(FeedbackMessage("Öğretmen başvurusu reddedildi.", isInfo = true))
        }
    }

    fun resetDemo() {
        viewModelScope.launch {
            repository.resetDemoData()
            transientState.value = transientState.value.copy(
                activeTutorId = "tutor-1",
                showCreateRequestForm = false,
                bidModalRequest = null,
                diplomaPreviewTutor = null,
                rejectModalTutor = null
            )
            _feedback.emit(
                FeedbackMessage("Demo verileri başlangıç durumuna sıfırlandı.", isInfo = true)
            )
        }
    }
}
