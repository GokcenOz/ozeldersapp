package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BidEntity
import com.example.data.model.LessonRequestEntity
import com.example.data.model.TutorEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DersOnayDao {
    @Query("SELECT * FROM tutors ORDER BY createdAtMillis DESC")
    fun observeTutors(): Flow<List<TutorEntity>>

    @Query("SELECT COUNT(*) FROM tutors")
    suspend fun getTutorCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTutors(tutors: List<TutorEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTutor(tutor: TutorEntity)

    @Update
    suspend fun updateTutor(tutor: TutorEntity)

    @Query("DELETE FROM tutors")
    suspend fun clearTutors()

    @Query("SELECT * FROM lesson_requests ORDER BY createdAtMillis DESC")
    fun observeRequests(): Flow<List<LessonRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequests(requests: List<LessonRequestEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: LessonRequestEntity)

    @Update
    suspend fun updateRequest(request: LessonRequestEntity)

    @Query("UPDATE lesson_requests SET status = :status, acceptedBidId = :acceptedBidId WHERE id = :requestId")
    suspend fun updateRequestMatch(requestId: String, status: String, acceptedBidId: String)

    @Query("DELETE FROM lesson_requests")
    suspend fun clearRequests()

    @Query("SELECT * FROM bids ORDER BY createdAtMillis DESC")
    fun observeBids(): Flow<List<BidEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBids(bids: List<BidEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBid(bid: BidEntity)

    @Query("UPDATE bids SET status = :status WHERE id = :bidId")
    suspend fun updateBidStatus(bidId: String, status: String)

    @Query("UPDATE bids SET status = :closedStatus WHERE requestId = :requestId AND id != :acceptedBidId AND status = :pendingStatus")
    suspend fun closeOtherPendingBids(
        requestId: String,
        acceptedBidId: String,
        closedStatus: String,
        pendingStatus: String
    )

    @Query("DELETE FROM bids")
    suspend fun clearBids()
}
