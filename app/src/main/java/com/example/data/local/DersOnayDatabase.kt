package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.BidEntity
import com.example.data.model.LessonRequestEntity
import com.example.data.model.TutorEntity

@Database(
    entities = [
        TutorEntity::class,
        LessonRequestEntity::class,
        BidEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DersOnayDatabase : RoomDatabase() {
    abstract fun dersOnayDao(): DersOnayDao

    companion object {
        @Volatile
        private var INSTANCE: DersOnayDatabase? = null

        fun getInstance(context: Context): DersOnayDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DersOnayDatabase::class.java,
                    "dersonay_mvp.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
