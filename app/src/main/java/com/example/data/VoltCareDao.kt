package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VoltCareDao {

    // Bookings
    @Query("SELECT * FROM service_bookings ORDER BY updatedAt DESC")
    fun observeAllBookings(): Flow<List<ServiceBookingEntity>>

    @Query("SELECT * FROM service_bookings WHERE id = :id LIMIT 1")
    fun observeBookingById(id: Long): Flow<ServiceBookingEntity?>

    @Query("SELECT * FROM service_bookings WHERE id = :id LIMIT 1")
    suspend fun getBookingById(id: Long): ServiceBookingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: ServiceBookingEntity): Long

    @Update
    suspend fun updateBooking(booking: ServiceBookingEntity)

    @Query("DELETE FROM service_bookings WHERE id = :id")
    suspend fun deleteBookingById(id: Long)

    // Status Timeline Events
    @Query("SELECT * FROM status_events WHERE bookingId = :bookingId ORDER BY timestamp DESC, id DESC")
    fun observeStatusEvents(bookingId: Long): Flow<List<StatusEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatusEvent(event: StatusEventEntity)

    // Quotes
    @Query("SELECT * FROM quote_requests ORDER BY updatedAt DESC")
    fun observeAllQuotes(): Flow<List<QuoteRequestEntity>>

    @Query("SELECT * FROM quote_requests WHERE id = :id LIMIT 1")
    suspend fun getQuoteById(id: Long): QuoteRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuote(quote: QuoteRequestEntity): Long

    @Update
    suspend fun updateQuote(quote: QuoteRequestEntity)

    @Query("DELETE FROM quote_requests WHERE id = :id")
    suspend fun deleteQuoteById(id: Long)
}
