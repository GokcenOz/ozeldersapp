package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tutors")
data class TutorEntity(
    @PrimaryKey val id: String,
    val name: String,
    val avatarInitials: String,
    val avatarColorKey: String,
    val subjectsCsv: String,
    val university: String,
    val department: String,
    val graduationYear: String,
    val diplomaFileName: String,
    val bio: String,
    val status: String,
    val rejectionReason: String = "",
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val appliedAt: String,
    val phone: String,
    val email: String,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val subjects: List<String>
        get() = subjectsCsv.split("||").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "lesson_requests")
data class LessonRequestEntity(
    @PrimaryKey val id: String,
    val studentName: String,
    val studentPhone: String,
    val studentEmail: String,
    val subject: String,
    val level: String,
    val format: String,
    val city: String,
    val district: String,
    val frequency: String,
    val budgetMin: Int,
    val budgetMax: Int,
    val description: String,
    val createdAt: String,
    val status: String,
    val acceptedBidId: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "bids")
data class BidEntity(
    @PrimaryKey val id: String,
    val requestId: String,
    val tutorId: String,
    val price: Int,
    val message: String,
    val status: String,
    val createdAt: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

fun List<String>.toSubjectsCsv(): String = joinToString("||")
