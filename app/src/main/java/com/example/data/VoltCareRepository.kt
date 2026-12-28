package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class VoltCareRepository(
    private val dao: VoltCareDao,
    private val settingsStore: SettingsStore
) {
    val allBookings: Flow<List<ServiceBookingEntity>> = dao.observeAllBookings()
    val allQuotes: Flow<List<QuoteRequestEntity>> = dao.observeAllQuotes()
    val settings: Flow<BusinessSettings> = settingsStore.settingsFlow

    fun observeBooking(id: Long): Flow<ServiceBookingEntity?> = dao.observeBookingById(id)
    fun observeStatusEvents(bookingId: Long): Flow<List<StatusEventEntity>> = dao.observeStatusEvents(bookingId)

    suspend fun createBooking(
        category: ServiceCategory,
        urgency: UrgencyLevel,
        preferredDate: String,
        timeSlot: String,
        customerName: String,
        customerPhone: String,
        address: String,
        issueNotes: String
    ): ServiceBookingEntity {
        val now = System.currentTimeMillis()
        val code = generateCode("VC")
        val fee = category.startingFee + urgency.surcharge
        val entity = ServiceBookingEntity(
            jobCode = code,
            serviceCategory = category.name,
            serviceTitle = category.title,
            urgency = urgency.name,
            preferredDate = preferredDate,
            timeSlot = timeSlot,
            customerName = customerName.trim(),
            customerPhone = customerPhone.trim(),
            address = address.trim(),
            issueNotes = issueNotes.trim(),
            estimatedFee = fee,
            status = JobStatus.REQUESTED.name,
            etaText = if (urgency == UrgencyLevel.EMERGENCY) "Est. 60–90 mins after confirm" else "$preferredDate • $timeSlot",
            createdAt = now,
            updatedAt = now
        )
        val insertedId = dao.insertBooking(entity)
        dao.insertStatusEvent(
            StatusEventEntity(
                bookingId = insertedId,
                status = JobStatus.REQUESTED.name,
                message = "Appointment requested for ${category.title} (${urgency.label}).",
                updatedBy = "Customer",
                timestamp = now
            )
        )
        return entity.copy(id = insertedId)
    }

    suspend fun updateBookingStatus(
        bookingId: Long,
        newStatus: JobStatus,
        note: String,
        technicianName: String? = null,
        etaText: String? = null,
        finalAmount: Int? = null,
        updatedBy: String = "Owner Console"
    ): ServiceBookingEntity? {
        val current = dao.getBookingById(bookingId) ?: return null
        val now = System.currentTimeMillis()
        val updated = current.copy(
            status = newStatus.name,
            technicianName = technicianName?.trim()?.takeIf { it.isNotEmpty() } ?: current.technicianName,
            etaText = etaText?.trim()?.takeIf { it.isNotEmpty() } ?: defaultEtaFor(newStatus, current),
            finalAmount = finalAmount ?: current.finalAmount,
            updatedAt = now
        )
        dao.updateBooking(updated)
        dao.insertStatusEvent(
            StatusEventEntity(
                bookingId = bookingId,
                status = newStatus.name,
                message = note.trim().ifBlank { newStatus.customerMessage },
                updatedBy = updatedBy,
                timestamp = now
            )
        )
        return updated
    }

    suspend fun cancelBooking(bookingId: Long, reason: String) {
        updateBookingStatus(
            bookingId = bookingId,
            newStatus = JobStatus.CANCELLED,
            note = reason.ifBlank { "Cancelled by customer." },
            etaText = "Cancelled",
            updatedBy = "Customer"
        )
    }

    suspend fun deleteBooking(bookingId: Long) = dao.deleteBookingById(bookingId)

    suspend fun createQuote(
        projectType: QuoteProjectType,
        propertyType: PropertyType,
        unitCount: Int,
        budgetPreference: String,
        timeline: String,
        customerName: String,
        customerPhone: String,
        address: String,
        scopeDescription: String
    ): QuoteRequestEntity {
        val now = System.currentTimeMillis()
        val (minEst, maxEst) = projectType.estimateRange(unitCount, propertyType.multiplier)
        val entity = QuoteRequestEntity(
            quoteCode = generateCode("QT"),
            projectType = projectType.name,
            propertyType = propertyType.name,
            unitCount = unitCount.coerceIn(1, 50),
            budgetPreference = budgetPreference,
            timeline = timeline,
            customerName = customerName.trim(),
            customerPhone = customerPhone.trim(),
            address = address.trim(),
            scopeDescription = scopeDescription.trim(),
            estimatedMin = minEst,
            estimatedMax = maxEst,
            status = QuoteStatus.PENDING.name,
            createdAt = now,
            updatedAt = now
        )
        val insertedId = dao.insertQuote(entity)
        return entity.copy(id = insertedId)
    }

    suspend fun updateQuoteByOwner(
        quoteId: Long,
        newStatus: QuoteStatus,
        offeredAmount: Int?,
        ownerNotes: String
    ): QuoteRequestEntity? {
        val current = dao.getQuoteById(quoteId) ?: return null
        val updated = current.copy(
            status = newStatus.name,
            offeredAmount = offeredAmount ?: current.offeredAmount,
            ownerNotes = ownerNotes.trim(),
            updatedAt = System.currentTimeMillis()
        )
        dao.updateQuote(updated)
        return updated
    }

    suspend fun approveQuoteAndBook(quote: QuoteRequestEntity): ServiceBookingEntity {
        val now = System.currentTimeMillis()
        dao.updateQuote(
            quote.copy(
                status = QuoteStatus.APPROVED.name,
                updatedAt = now
            )
        )
        val project = QuoteProjectType.fromName(quote.projectType)
        val mappedCategory = when (project) {
            QuoteProjectType.FULL_WIRING -> ServiceCategory.WIRING
            QuoteProjectType.PANEL_UPGRADE -> ServiceCategory.PANEL
            QuoteProjectType.LIGHTING_SETUP -> ServiceCategory.LIGHTING
            QuoteProjectType.INVERTER_BACKUP -> ServiceCategory.INVERTER
            QuoteProjectType.EV_CHARGER -> ServiceCategory.EV_CHARGER
            QuoteProjectType.COMMERCIAL -> ServiceCategory.SAFETY_AUDIT
            QuoteProjectType.CUSTOM -> ServiceCategory.REPAIR
        }
        val tomorrowLabel = SimpleDateFormat("EEE, dd MMM", Locale.getDefault())
            .format(Date(now + 86_400_000L))
        val agreedAmount = quote.offeredAmount ?: quote.estimatedMin
        val booking = ServiceBookingEntity(
            jobCode = generateCode("VC"),
            serviceCategory = mappedCategory.name,
            serviceTitle = "${project.label} (${quote.quoteCode})",
            urgency = UrgencyLevel.STANDARD.name,
            preferredDate = tomorrowLabel,
            timeSlot = TimeSlots.available.first(),
            customerName = quote.customerName,
            customerPhone = quote.customerPhone,
            address = quote.address,
            issueNotes = "Converted from ${quote.quoteCode}: ${quote.scopeDescription}",
            estimatedFee = agreedAmount,
            finalAmount = quote.offeredAmount,
            status = JobStatus.CONFIRMED.name,
            technicianName = "Assigned Lead Tech",
            etaText = "Scheduled: $tomorrowLabel",
            createdAt = now,
            updatedAt = now
        )
        val insertedId = dao.insertBooking(booking)
        dao.insertStatusEvent(
            StatusEventEntity(
                bookingId = insertedId,
                status = JobStatus.CONFIRMED.name,
                message = "Converted from approved quote ${quote.quoteCode} (${CurrencyFormatter.formatInr(agreedAmount)}).",
                updatedBy = "Customer",
                timestamp = now
            )
        )
        return booking.copy(id = insertedId)
    }

    suspend fun deleteQuote(quoteId: Long) = dao.deleteQuoteById(quoteId)

    suspend fun saveSettings(
        whatsappNumber: String,
        countryCode: String,
        businessName: String,
        technicianDefault: String
    ) = settingsStore.saveBusinessProfile(whatsappNumber, countryCode, businessName, technicianDefault)

    suspend fun setOwnerMode(enabled: Boolean) = settingsStore.setOwnerMode(enabled)

    private fun generateCode(prefix: String): String {
        val number = Random.nextInt(1000, 9999)
        return "$prefix-$number"
    }

    private fun defaultEtaFor(status: JobStatus, current: ServiceBookingEntity): String = when (status) {
        JobStatus.REQUESTED -> "Pending confirmation"
        JobStatus.CONFIRMED -> "${current.preferredDate} • ${current.timeSlot}"
        JobStatus.DISPATCHED -> "Arriving in ~25–35 mins"
        JobStatus.IN_PROGRESS -> "Technician on site"
        JobStatus.COMPLETED -> "Job completed"
        JobStatus.CANCELLED -> "Cancelled"
    }
}
