package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ServiceBookingEntity::class,
        QuoteRequestEntity::class,
        StatusEventEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VoltCareDatabase : RoomDatabase() {
    abstract fun voltCareDao(): VoltCareDao

    companion object {
        @Volatile
        private var INSTANCE: VoltCareDatabase? = null

        fun getInstance(context: Context): VoltCareDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VoltCareDatabase::class.java,
                    "voltcare_service.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
