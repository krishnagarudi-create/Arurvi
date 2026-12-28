package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CurrencyFormatter
import com.example.data.ServiceBookingEntity
import com.example.data.ServiceCategory
import com.example.data.TimeSlots
import com.example.data.UrgencyLevel
import com.example.ui.components.WhatsAppActionButton
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.DarkAmberContainer
import com.example.ui.theme.DarkEmeraldContainer
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.LiveAmber
import com.example.ui.theme.SignalEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BookScreen(
    initialCategory: ServiceCategory,
    lastCreatedBooking: ServiceBookingEntity?,
    onSubmitBooking: (
        category: ServiceCategory,
        urgency: UrgencyLevel,
        preferredDate: String,
        timeSlot: String,
        customerName: String,
        customerPhone: String,
        address: String,
        issueNotes: String
    ) -> Unit,
    onDismissConfirmation: () -> Unit,
    onSendBookingWhatsApp: (ServiceBookingEntity) -> Unit,
    onTrackBooking: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val dateOptions = remember {
        val sdfDay = SimpleDateFormat("EEE", Locale.getDefault())
        val sdfDate = SimpleDateFormat("dd MMM", Locale.getDefault())
        val now = System.currentTimeMillis()
        (0..9).map { offset ->
            val ts = now + offset * 86_400_000L
            val dayLabel = when (offset) {
                0 -> "Today"
                1 -> "Tmrw"
                else -> sdfDay.format(Date(ts))
            }
            val fullLabel = "$dayLabel, ${sdfDate.format(Date(ts))}"
            Triple(dayLabel, sdfDate.format(Date(ts)), fullLabel)
        }
    }

    var selectedCategory by rememberSaveable { mutableStateOf(initialCategory) }
    var selectedUrgency by rememberSaveable { mutableStateOf(UrgencyLevel.STANDARD) }
    var selectedDateIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedSlot by rememberSaveable { mutableStateOf(TimeSlots.available.first()) }
    var customerName by rememberSaveable { mutableStateOf("") }
    var customerPhone by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var issueNotes by rememberSaveable { mutableStateOf("") }
    var showValidationError by remember { mutableStateOf(false) }

    LaunchedEffect(initialCategory) {
        selectedCategory = initialCategory
    }

    val totalEstimate = selectedCategory.startingFee + selectedUrgency.surcharge
    val dark = isSystemInDarkTheme()

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Book Appointment",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Choose a service and preferred slot. Confirm instantly via WhatsApp.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Service Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "1. Select Service",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ServiceCategory.entries.forEach { category ->
                        val selected = selectedCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = category },
                            label = {
                                Text(
                                    text = category.shortTitle,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (dark) DarkAmberContainer else AmberContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedCategory.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (dark) LiveAmber else DeepAmber
                            )
                            Text(
                                text = "${selectedCategory.description} • ${selectedCategory.estimatedDuration}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (dark) LiveAmber.copy(alpha = 0.85f) else DeepAmber.copy(alpha = 0.85f)
                            )
                        }
                        Text(
                            text = CurrencyFormatter.formatInr(selectedCategory.startingFee),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (dark) LiveAmber else DeepAmber
                        )
                    }
                }
            }
        }

        // Urgency Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "2. Priority",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    UrgencyLevel.entries.forEach { level ->
                        val selected = selectedUrgency == level
                        Surface(
                            onClick = { selectedUrgency = level },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    text = level.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = level.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (level.surcharge == 0) "Included" else "+${CurrencyFormatter.formatInr(level.surcharge)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (level.surcharge == 0) {
                                        if (dark) SignalEmerald else DeepEmerald
                                    } else {
                                        MaterialTheme.colorScheme.secondary
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Date & Time Slot Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "3. Preferred Date & Slot",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(dateOptions) { index, triple ->
                        val selected = selectedDateIndex == index
                        Surface(
                            onClick = { selectedDateIndex = index },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .border(
                                    width = 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = triple.first,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = triple.second,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimeSlots.available.forEach { slot ->
                        val selected = selectedSlot == slot
                        FilterChip(
                            selected = selected,
                            onClick = { selectedSlot = slot },
                            label = {
                                Text(
                                    text = slot,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }
        }

        // Customer Details Form
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "4. Contact & Address",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                OutlinedTextField(
                    value = customerName,
                    onValueChange = {
                        customerName = it
                        showValidationError = false
                    },
                    label = { Text("Full Name *") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    isError = showValidationError && customerName.isBlank(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_name_input")
                )
                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = {
                        customerPhone = it
                        showValidationError = false
                    },
                    label = { Text("Mobile / WhatsApp Number *") },
                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    isError = showValidationError && customerPhone.filter { c -> c.isDigit() }.length < 7,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_phone_input")
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = {
                        address = it
                        showValidationError = false
                    },
                    label = { Text("Service Address & Landmark *") },
                    leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
                    isError = showValidationError && address.isBlank(),
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_address_input")
                )
                OutlinedTextField(
                    value = issueNotes,
                    onValueChange = { issueNotes = it },
                    label = { Text("Describe the issue (optional)") },
                    leadingIcon = { Icon(Icons.Rounded.Notes, contentDescription = null) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_notes_input")
                )
                if (showValidationError) {
                    Text(
                        text = "Please enter your name, a valid phone number, and service address.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // Fee Summary & Submit CTA
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(18.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Estimated Visit Fee",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = CurrencyFormatter.formatInr(totalEstimate),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Includes inspection + ${selectedUrgency.label.lowercase()} dispatch. Final bill confirmed after inspection.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            val valid = customerName.isNotBlank() &&
                                customerPhone.filter { it.isDigit() }.length >= 7 &&
                                address.isNotBlank()
                            if (!valid) {
                                showValidationError = true
                            } else {
                                onSubmitBooking(
                                    selectedCategory,
                                    selectedUrgency,
                                    dateOptions[selectedDateIndex].third,
                                    selectedSlot,
                                    customerName,
                                    customerPhone,
                                    address,
                                    issueNotes
                                )
                                issueNotes = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_booking_button")
                    ) {
                        Text(
                            text = "Confirm Appointment",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (lastCreatedBooking != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissConfirmation,
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .padding(bottom = 24.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (dark) DarkEmeraldContainer else EmeraldContainer)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (dark) SignalEmerald else DeepEmerald,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Text(
                    text = "Booking Confirmed!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Job ID ${lastCreatedBooking.jobCode} • ${lastCreatedBooking.serviceTitle}\n${lastCreatedBooking.preferredDate} • ${lastCreatedBooking.timeSlot}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                WhatsAppActionButton(
                    text = "Send Booking on WhatsApp",
                    onClick = { onSendBookingWhatsApp(lastCreatedBooking) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("confirm_whatsapp_button")
                )
                OutlinedButton(
                    onClick = {
                        val id = lastCreatedBooking.id
                        onDismissConfirmation()
                        onTrackBooking(id)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_track_button")
                ) {
                    Text(text = "Track Live Status")
                }
            }
        }
    }
}
