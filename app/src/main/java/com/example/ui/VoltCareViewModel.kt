package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppTab
import com.example.data.BookingFilter
import com.example.data.BusinessSettings
import com.example.data.JobStatus
import com.example.data.PropertyType
import com.example.data.QuoteProjectType
import com.example.data.QuoteRequestEntity
import com.example.data.QuoteStatus
import com.example.data.ServiceBookingEntity
import com.example.data.ServiceCategory
import com.example.data.StatusEventEntity
import com.example.data.UrgencyLevel
import com.example.data.VoltCareRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class VoltCareViewModel(
    private val repository: VoltCareRepository
) : ViewModel() {

    private val _activeTab = MutableStateFlow(AppTab.HOME)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _selectedServiceForBooking = MutableStateFlow(ServiceCategory.REPAIR)
    val selectedServiceForBooking: StateFlow<ServiceCategory> = _selectedServiceForBooking.asStateFlow()

    private val _selectedBookingId = MutableStateFlow<Long?>(null)
    val selectedBookingId: StateFlow<Long?> = _selectedBookingId.asStateFlow()

    private val _bookingFilter = MutableStateFlow(BookingFilter.ALL)
    val bookingFilter: StateFlow<BookingFilter> = _bookingFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _lastCreatedBooking = MutableStateFlow<ServiceBookingEntity?>(null)
    val lastCreatedBooking: StateFlow<ServiceBookingEntity?> = _lastCreatedBooking.asStateFlow()

    private val _lastCreatedQuote = MutableStateFlow<QuoteRequestEntity?>(null)
    val lastCreatedQuote: StateFlow<QuoteRequestEntity?> = _lastCreatedQuote.asStateFlow()

    private val _showSettingsSheet = MutableStateFlow(false)
    val showSettingsSheet: StateFlow<Boolean> = _showSettingsSheet.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val settings: StateFlow<BusinessSettings> = repository.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = BusinessSettings()
        )

    val allBookings: StateFlow<List<ServiceBookingEntity>> = repository.allBookings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val allQuotes: StateFlow<List<QuoteRequestEntity>> = repository.allQuotes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val filteredBookings: StateFlow<List<ServiceBookingEntity>> = combine(
        allBookings,
        bookingFilter,
        searchQuery
    ) { bookings, filter, query ->
        val trimmed = query.trim().lowercase()
        bookings.filter { booking ->
            val status = JobStatus.fromName(booking.status)
            val matchesFilter = when (filter) {
                BookingFilter.ALL -> true
                BookingFilter.ACTIVE -> status.isActive
                BookingFilter.COMPLETED -> status == JobStatus.COMPLETED
                BookingFilter.CANCELLED -> status == JobStatus.CANCELLED
            }
            val matchesQuery = trimmed.isEmpty() ||
                booking.jobCode.lowercase().contains(trimmed) ||
                booking.serviceTitle.lowercase().contains(trimmed) ||
                booking.customerName.lowercase().contains(trimmed) ||
                booking.address.lowercase().contains(trimmed)
            matchesFilter && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val selectedBooking: StateFlow<ServiceBookingEntity?> = _selectedBookingId
        .flatMapLatest { id -> if (id == null) flowOf(null) else repository.observeBooking(id) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )

    val selectedBookingEvents: StateFlow<List<StatusEventEntity>> = _selectedBookingId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeStatusEvents(id) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    fun selectTab(tab: AppTab) {
        _selectedBookingId.value = null
        _activeTab.value = tab
    }

    fun startBookingFor(category: ServiceCategory) {
        _selectedServiceForBooking.value = category
        _selectedBookingId.value = null
        _activeTab.value = AppTab.BOOK
    }

    fun openBookingDetail(bookingId: Long) {
        _selectedBookingId.value = bookingId
    }

    fun closeBookingDetail() {
        _selectedBookingId.value = null
    }

    fun setBookingFilter(filter: BookingFilter) {
        _bookingFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun dismissCreatedBooking() {
        _lastCreatedBooking.value = null
    }

    fun dismissCreatedQuote() {
        _lastCreatedQuote.value = null
    }

    fun setSettingsSheetVisible(visible: Boolean) {
        _showSettingsSheet.value = visible
    }

    fun submitBooking(
        category: ServiceCategory,
        urgency: UrgencyLevel,
        preferredDate: String,
        timeSlot: String,
        customerName: String,
        customerPhone: String,
        address: String,
        issueNotes: String
    ) {
        viewModelScope.launch {
            val created = repository.createBooking(
                category = category,
                urgency = urgency,
                preferredDate = preferredDate,
                timeSlot = timeSlot,
                customerName = customerName,
                customerPhone = customerPhone,
                address = address,
                issueNotes = issueNotes
            )
            _lastCreatedBooking.value = created
        }
    }

    fun advanceBookingStatus(
        booking: ServiceBookingEntity,
        nextStatus: JobStatus,
        note: String,
        technicianName: String,
        etaText: String,
        finalAmount: Int?
    ) {
        viewModelScope.launch {
            val updated = repository.updateBookingStatus(
                bookingId = booking.id,
                newStatus = nextStatus,
                note = note,
                technicianName = technicianName,
                etaText = etaText,
                finalAmount = finalAmount,
                updatedBy = settings.value.businessName
            )
            if (updated != null) {
                _messages.tryEmit("Status updated to ${nextStatus.label}")
            }
        }
    }

    fun cancelBooking(bookingId: Long) {
        viewModelScope.launch {
            repository.cancelBooking(bookingId, "Cancelled by customer from VoltCare app.")
            _messages.tryEmit("Appointment cancelled")
        }
    }

    fun deleteBooking(bookingId: Long) {
        viewModelScope.launch {
            if (_selectedBookingId.value == bookingId) _selectedBookingId.value = null
            repository.deleteBooking(bookingId)
            _messages.tryEmit("Booking removed")
        }
    }

    fun submitQuote(
        projectType: QuoteProjectType,
        propertyType: PropertyType,
        unitCount: Int,
        budgetPreference: String,
        timeline: String,
        customerName: String,
        customerPhone: String,
        address: String,
        scopeDescription: String
    ) {
        viewModelScope.launch {
            val created = repository.createQuote(
                projectType = projectType,
                propertyType = propertyType,
                unitCount = unitCount,
                budgetPreference = budgetPreference,
                timeline = timeline,
                customerName = customerName,
                customerPhone = customerPhone,
                address = address,
                scopeDescription = scopeDescription
            )
            _lastCreatedQuote.value = created
        }
    }

    fun updateQuote(
        quoteId: Long,
        newStatus: QuoteStatus,
        offeredAmount: Int?,
        ownerNotes: String
    ) {
        viewModelScope.launch {
            val updated = repository.updateQuoteByOwner(quoteId, newStatus, offeredAmount, ownerNotes)
            if (updated != null) {
                _messages.tryEmit("Quote ${updated.quoteCode} marked ${newStatus.label}")
            }
        }
    }

    fun approveQuoteAndBook(quote: QuoteRequestEntity) {
        viewModelScope.launch {
            val booking = repository.approveQuoteAndBook(quote)
            _messages.tryEmit("Quote approved! Job ${booking.jobCode} scheduled.")
            _activeTab.value = AppTab.TRACK
            _selectedBookingId.value = booking.id
        }
    }

    fun deleteQuote(quoteId: Long) {
        viewModelScope.launch {
            repository.deleteQuote(quoteId)
            _messages.tryEmit("Quote removed")
        }
    }

    fun saveSettings(
        whatsappNumber: String,
        countryCode: String,
        businessName: String,
        technicianDefault: String
    ) {
        viewModelScope.launch {
            repository.saveSettings(whatsappNumber, countryCode, businessName, technicianDefault)
            _showSettingsSheet.value = false
            _messages.tryEmit("Business settings saved")
        }
    }

    fun toggleOwnerMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.setOwnerMode(enabled)
            _messages.tryEmit(if (enabled) "Owner Console enabled" else "Customer View enabled")
        }
    }

    fun notifyMessage(text: String) {
        _messages.tryEmit(text)
    }
}
