package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.DersOnayDao
import com.example.data.local.DersOnayDatabase
import com.example.data.model.BidEntity
import com.example.data.model.LessonRequestEntity
import com.example.data.model.SeedData
import com.example.data.model.TutorConstants
import com.example.data.model.TutorEntity
import com.example.data.model.toSubjectsCsv
import kotlinx.coroutines.flow.Flow

class DersOnayRepository(
    private val database: DersOnayDatabase,
    private val dao: DersOnayDao = database.dersOnayDao()
) {
    val tutors: Flow<List<TutorEntity>> = dao.observeTutors()
    val requests: Flow<List<LessonRequestEntity>> = dao.observeRequests()
    val bids: Flow<List<BidEntity>> = dao.observeBids()

    suspend fun ensureSeeded() {
        if (dao.getTutorCount() == 0) {
            seedInitialData()
        }
    }

    suspend fun resetDemoData() {
        database.withTransaction {
            dao.clearBids()
            dao.clearRequests()
            dao.clearTutors()
            dao.insertTutors(SeedData.INITIAL_TUTORS)
            dao.insertRequests(SeedData.INITIAL_REQUESTS)
            dao.insertBids(SeedData.INITIAL_BIDS)
        }
    }

    private suspend fun seedInitialData() {
        database.withTransaction {
            dao.insertTutors(SeedData.INITIAL_TUTORS)
            dao.insertRequests(SeedData.INITIAL_REQUESTS)
            dao.insertBids(SeedData.INITIAL_BIDS)
        }
    }

    suspend fun createRequest(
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
        val request = LessonRequestEntity(
            id = "req-${System.currentTimeMillis()}",
            studentName = studentName,
            studentPhone = "0532 901 44 55",
            studentEmail = "veli.ogrenci@example.com",
            subject = subject,
            level = level,
            format = format,
            city = if (format == "Yüz Yüze") city else "",
            district = if (format == "Yüz Yüze") district else "",
            frequency = frequency,
            budgetMin = budgetMin,
            budgetMax = budgetMax,
            description = description,
            createdAt = "Bugün",
            status = TutorConstants.REQUEST_OPEN,
            acceptedBidId = null,
            createdAtMillis = System.currentTimeMillis()
        )
        dao.insertRequest(request)
    }

    suspend fun acceptBid(bidId: String, requestId: String) {
        database.withTransaction {
            dao.updateRequestMatch(
                requestId = requestId,
                status = TutorConstants.REQUEST_MATCHED,
                acceptedBidId = bidId
            )
            dao.updateBidStatus(bidId, TutorConstants.BID_ACCEPTED)
            dao.closeOtherPendingBids(
                requestId = requestId,
                acceptedBidId = bidId,
                closedStatus = TutorConstants.BID_CLOSED,
                pendingStatus = TutorConstants.BID_PENDING
            )
        }
    }

    suspend fun rejectBid(bidId: String) {
        dao.updateBidStatus(bidId, TutorConstants.BID_REJECTED)
    }

    suspend fun createOrUpdateTutorApplication(
        existingTutor: TutorEntity?,
        name: String,
        subjects: List<String>,
        university: String,
        department: String,
        graduationYear: String,
        diplomaFileName: String,
        bio: String,
        phone: String,
        email: String
    ): TutorEntity {
        val initials = name
            .trim()
            .split("\\s+".toRegex())
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "ÖĞ" }

        val entity = if (existingTutor == null) {
            TutorEntity(
                id = "tutor-${System.currentTimeMillis()}",
                name = name.trim(),
                avatarInitials = initials,
                avatarColorKey = "indigo",
                subjectsCsv = subjects.toSubjectsCsv(),
                university = university.trim(),
                department = department.trim(),
                graduationYear = graduationYear.trim(),
                diplomaFileName = diplomaFileName.trim(),
                bio = bio.trim(),
                status = TutorConstants.STATUS_PENDING,
                rejectionReason = "",
                rating = 0.0,
                reviewCount = 0,
                appliedAt = "Bugün",
                phone = phone.trim().ifEmpty { "0536 440 21 90" },
                email = email.trim().ifEmpty { "ogretmen@dersonay.example.com" },
                createdAtMillis = System.currentTimeMillis()
            )
        } else {
            existingTutor.copy(
                name = name.trim(),
                avatarInitials = initials,
                subjectsCsv = subjects.toSubjectsCsv(),
                university = university.trim(),
                department = department.trim(),
                graduationYear = graduationYear.trim(),
                diplomaFileName = diplomaFileName.trim(),
                bio = bio.trim(),
                phone = phone.trim(),
                email = email.trim(),
                status = TutorConstants.STATUS_PENDING,
                rejectionReason = "",
                appliedAt = "Bugün"
            )
        }

        if (existingTutor == null) {
            dao.insertTutor(entity)
        } else {
            dao.updateTutor(entity)
        }
        return entity
    }

    suspend fun sendBid(
        requestId: String,
        tutorId: String,
        price: Int,
        message: String
    ) {
        val bid = BidEntity(
            id = "bid-${System.currentTimeMillis()}",
            requestId = requestId,
            tutorId = tutorId,
            price = price,
            message = message.trim(),
            status = TutorConstants.BID_PENDING,
            createdAt = "Bugün",
            createdAtMillis = System.currentTimeMillis()
        )
        dao.insertBid(bid)
    }

    suspend fun approveTutor(tutor: TutorEntity) {
        val updated = tutor.copy(
            status = TutorConstants.STATUS_APPROVED,
            rejectionReason = "",
            rating = if (tutor.rating > 0.0) tutor.rating else 5.0,
            reviewCount = if (tutor.reviewCount > 0) tutor.reviewCount else 1
        )
        dao.updateTutor(updated)
    }

    suspend fun rejectTutor(tutor: TutorEntity, reason: String) {
        val updated = tutor.copy(
            status = TutorConstants.STATUS_REJECTED,
            rejectionReason = reason.trim().ifEmpty { "Belge doğrulanamadı." }
        )
        dao.updateTutor(updated)
    }
}
