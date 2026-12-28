package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RequestQuote
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppTab
import com.example.data.JobStatus
import com.example.data.SettingsStore
import com.example.data.VoltCareDatabase
import com.example.data.VoltCareRepository
import com.example.ui.VoltCareViewModel
import com.example.ui.screens.BookScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JobDetailScreen
import com.example.ui.screens.QuotesScreen
import com.example.ui.screens.SettingsSheet
import com.example.ui.screens.TrackScreen
import com.example.ui.theme.VoltCareTheme
import com.example.util.WhatsAppHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VoltCareTheme {
                VoltCareApp()
            }
        }
    }
}

private fun AppTab.icon(selected: Boolean): ImageVector = when (this) {
    AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    AppTab.BOOK -> if (selected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
    AppTab.QUOTES -> if (selected) Icons.Rounded.RequestQuote else Icons.Outlined.RequestQuote
    AppTab.TRACK -> if (selected) Icons.Rounded.TrackChanges else Icons.Outlined.TrackChanges
}

@Composable
fun VoltCareApp() {
    val context = LocalContext.current
    val vm: VoltCareViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = VoltCareDatabase.getInstance(app)
                val settingsStore = SettingsStore(app)
                VoltCareViewModel(VoltCareRepository(db.voltCareDao(), settingsStore))
            }
        }
    )

    val activeTab by vm.activeTab.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val allBookings by vm.allBookings.collectAsStateWithLifecycle()
    val filteredBookings by vm.filteredBookings.collectAsStateWithLifecycle()
    val allQuotes by vm.allQuotes.collectAsStateWithLifecycle()
    val selectedService by vm.selectedServiceForBooking.collectAsStateWithLifecycle()
    val selectedBooking by vm.selectedBooking.collectAsStateWithLifecycle()
    val selectedEvents by vm.selectedBookingEvents.collectAsStateWithLifecycle()
    val bookingFilter by vm.bookingFilter.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val lastCreatedBooking by vm.lastCreatedBooking.collectAsStateWithLifecycle()
    val lastCreatedQuote by vm.lastCreatedQuote.collectAsStateWithLifecycle()
    val showSettings by vm.showSettingsSheet.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val activeJobCount = allBookings.count { JobStatus.fromName(it.status).isActive }

    LaunchedEffect(vm) {
        vm.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (activeTab != AppTab.HOME && selectedBooking == null) {
        BackHandler { vm.selectTab(AppTab.HOME) }
    }

    fun launchWhatsApp(message: String, phoneOverride: String? = null) {
        val opened = WhatsAppHelper.openChat(context, settings, message, phoneOverride)
        if (!opened) {
            vm.notifyMessage("WhatsApp not found. Message ${settings.displayNumber}.")
        }
    }

    fun launchDialer() {
        val opened = WhatsAppHelper.openDialer(context, settings.fullDialNumber)
        if (!opened) {
            vm.notifyMessage("Phone dialer unavailable. Call ${settings.displayNumber}.")
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && selectedBooking == null) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = {
                                    if (tab == AppTab.TRACK && activeJobCount > 0) {
                                        BadgedBox(badge = { Badge { Text(activeJobCount.toString()) } }) {
                                            Icon(tab.icon(selected), contentDescription = tab.label)
                                        }
                                    } else {
                                        Icon(tab.icon(selected), contentDescription = tab.label)
                                    }
                                },
                                label = { Text(tab.label, maxLines = 1, softWrap = false) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && selectedBooking == null) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = {
                                    if (tab == AppTab.TRACK && activeJobCount > 0) {
                                        BadgedBox(badge = { Badge { Text(activeJobCount.toString()) } }) {
                                            Icon(tab.icon(selected), contentDescription = tab.label)
                                        }
                                    } else {
                                        Icon(tab.icon(selected), contentDescription = tab.label)
                                    }
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.TopCenter,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    val contentModifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize()

                    val currentDetail = selectedBooking
                    if (currentDetail != null) {
                        JobDetailScreen(
                            booking = currentDetail,
                            events = selectedEvents,
                            settings = settings,
                            onBack = vm::closeBookingDetail,
                            onSendUpdateWhatsApp = { booking ->
                                launchWhatsApp(
                                    WhatsAppHelper.statusUpdateMessage(booking, settings.businessName)
                                )
                            },
                            onCallSupport = ::launchDialer,
                            onAdvanceStatus = vm::advanceBookingStatus,
                            onCancelBooking = vm::cancelBooking,
                            onDeleteBooking = vm::deleteBooking,
                            modifier = contentModifier
                        )
                    } else {
                        when (activeTab) {
                            AppTab.HOME -> HomeScreen(
                                settings = settings,
                                bookings = allBookings,
                                onBookService = vm::startBookingFor,
                                onOpenQuotes = { vm.selectTab(AppTab.QUOTES) },
                                onOpenTrack = { vm.selectTab(AppTab.TRACK) },
                                onOpenBookingDetail = vm::openBookingDetail,
                                onWhatsAppInquiry = {
                                    launchWhatsApp(
                                        WhatsAppHelper.quickInquiryMessage(settings.businessName)
                                    )
                                },
                                onEmergencyWhatsApp = {
                                    launchWhatsApp(
                                        WhatsAppHelper.emergencyMessage(settings.businessName)
                                    )
                                },
                                onCallBusiness = ::launchDialer,
                                onOpenSettings = { vm.setSettingsSheetVisible(true) },
                                modifier = contentModifier
                            )

                            AppTab.BOOK -> BookScreen(
                                initialCategory = selectedService,
                                lastCreatedBooking = lastCreatedBooking,
                                onSubmitBooking = vm::submitBooking,
                                onDismissConfirmation = vm::dismissCreatedBooking,
                                onSendBookingWhatsApp = { booking ->
                                    launchWhatsApp(
                                        WhatsAppHelper.bookingMessage(booking, settings.businessName)
                                    )
                                },
                                onTrackBooking = { id ->
                                    vm.selectTab(AppTab.TRACK)
                                    vm.openBookingDetail(id)
                                },
                                modifier = contentModifier
                            )

                            AppTab.QUOTES -> QuotesScreen(
                                settings = settings,
                                quotes = allQuotes,
                                lastCreatedQuote = lastCreatedQuote,
                                onSubmitQuote = vm::submitQuote,
                                onDismissConfirmation = vm::dismissCreatedQuote,
                                onSendQuoteWhatsApp = { quote ->
                                    launchWhatsApp(
                                        WhatsAppHelper.quoteMessage(quote, settings.businessName)
                                    )
                                },
                                onApproveAndBook = vm::approveQuoteAndBook,
                                onOwnerUpdateQuote = vm::updateQuote,
                                onDeleteQuote = vm::deleteQuote,
                                modifier = contentModifier
                            )

                            AppTab.TRACK -> TrackScreen(
                                bookings = filteredBookings,
                                totalCount = allBookings.size,
                                selectedFilter = bookingFilter,
                                searchQuery = searchQuery,
                                ownerMode = settings.ownerModeEnabled,
                                onFilterChange = vm::setBookingFilter,
                                onSearchChange = vm::setSearchQuery,
                                onOpenBookingDetail = vm::openBookingDetail,
                                onBookNew = { vm.selectTab(AppTab.BOOK) },
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSettings) {
        SettingsSheet(
            settings = settings,
            onDismiss = { vm.setSettingsSheetVisible(false) },
            onSave = vm::saveSettings,
            onToggleOwnerMode = vm::toggleOwnerMode
        )
    }
}
