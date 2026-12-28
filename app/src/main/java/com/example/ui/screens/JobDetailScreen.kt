package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BusinessSettings
import com.example.data.CurrencyFormatter
import com.example.data.JobStatus
import com.example.data.ServiceBookingEntity
import com.example.data.StatusEventEntity
import com.example.ui.components.LiveProgressBar
import com.example.ui.components.StatusBadge
import com.example.ui.components.WhatsAppActionButton
import com.example.ui.components.formatTimestamp
import com.example.ui.components.jobStatusColors
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.DarkAmberContainer
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.LiveAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JobDetailScreen(
    booking: ServiceBookingEntity,
    events: List<StatusEventEntity>,
    settings: BusinessSettings,
    onBack: () -> Unit,
    onSendUpdateWhatsApp: (ServiceBookingEntity) -> Unit,
    onCallSupport: () -> Unit,
    onAdvanceStatus: (
        booking: ServiceBookingEntity,
        nextStatus: JobStatus,
        note: String,
        technicianName: String,
        etaText: String,
        finalAmount: Int?
    ) -> Unit,
    onCancelBooking: (Long) -> Unit,
    onDeleteBooking: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val status = JobStatus.fromName(booking.status)
    val dark = isSystemInDarkTheme()
    var ownerExpanded by remember(settings.ownerModeEnabled) { mutableStateOf(settings.ownerModeEnabled) }
    var targetStatus by remember(booking.status) { mutableStateOf(status.nextStatus() ?: status) }
    var techNameInput by remember(booking.technicianName) { mutableStateOf(booking.technicianName) }
    var etaInput by remember(booking.etaText) { mutableStateOf(booking.etaText) }
    var noteInput by remember { mutableStateOf("") }
    var finalBillInput by remember(booking.finalAmount) { mutableStateOf(booking.finalAmount?.toString() ?: "") }

    Column(modifier = modifier.fillMaxSize()) {
        // Top bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("detail_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.content_desc_back)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = booking.jobCode,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = booking.serviceTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { onDeleteBooking(booking.id) },
                modifier = Modifier.testTag("detail_delete_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete booking",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Live Status Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StatusBadge(
                                label = status.label,
                                colors = jobStatusColors(status),
                                showPulse = status.isActive
                            )
                            Text(
                                text = CurrencyFormatter.formatInr(booking.finalAmount ?: booking.estimatedFee),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = status.customerMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (status != JobStatus.CANCELLED) {
                            LiveProgressBar(status = status)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Rounded.Engineering,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = booking.technicianName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = booking.etaText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Direct Contact Actions
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    WhatsAppActionButton(
                        text = "Send Live Update",
                        onClick = { onSendUpdateWhatsApp(booking) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("detail_whatsapp_button")
                    )
                    OutlinedButton(
                        onClick = onCallSupport,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Call")
                    }
                }
            }

            // Owner Status Management Console
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (dark) DarkAmberContainer.copy(alpha = 0.65f) else AmberContainer.copy(alpha = 0.65f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(20.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Owner Status Console",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (dark) LiveAmber else DeepAmber
                                )
                                Text(
                                    text = "Update live job stage, technician & ETA",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (dark) LiveAmber.copy(alpha = 0.8f) else DeepAmber.copy(alpha = 0.8f)
                                )
                            }
                            IconButton(
                                onClick = { ownerExpanded = !ownerExpanded },
                                modifier = Modifier.testTag("owner_console_toggle")
                            ) {
                                Icon(
                                    imageVector = if (ownerExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (ownerExpanded) "Collapse console" else "Expand console",
                                    tint = if (dark) LiveAmber else DeepAmber
                                )
                            }
                        }

                        AnimatedVisibility(visible = ownerExpanded) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(top = 10.dp)
                            ) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    JobStatus.trackableSteps.forEach { step ->
                                        FilterChip(
                                            selected = targetStatus == step,
                                            onClick = { targetStatus = step },
                                            label = { Text(step.label, maxLines = 1, softWrap = false) },
                                            modifier = Modifier.height(48.dp)
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = techNameInput,
                                    onValueChange = { techNameInput = it },
                                    label = { Text("Technician Name") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = etaInput,
                                    onValueChange = { etaInput = it },
                                    label = { Text("ETA / Schedule Update") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = finalBillInput,
                                    onValueChange = { finalBillInput = it.filter { c -> c.isDigit() } },
                                    label = { Text("Final Bill Amount (₹, optional)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = noteInput,
                                    onValueChange = { noteInput = it },
                                    label = { Text("Timeline Note (optional)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        onAdvanceStatus(
                                            booking,
                                            targetStatus,
                                            noteInput,
                                            techNameInput,
                                            etaInput,
                                            finalBillInput.toIntOrNull()
                                        )
                                        noteInput = ""
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("owner_update_status_button")
                                ) {
                                    Text("Update Status to ${targetStatus.label}")
                                }
                            }
                        }
                    }
                }
            }

            // Booking Details
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text("Appointment Info", style = MaterialTheme.typography.titleMedium)
                        DetailRow("Customer", "${booking.customerName} • ${booking.customerPhone}")
                        DetailRow("Slot", "${booking.preferredDate} • ${booking.timeSlot}")
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp).padding(top = 2.dp)
                            )
                            Text(
                                text = booking.address,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (booking.issueNotes.isNotBlank()) {
                            DetailRow("Issue Notes", booking.issueNotes)
                        }
                    }
                }
            }

            // Vertical Timeline
            item {
                Text(
                    text = "Live Status Timeline",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(events, key = { it.id }) { event ->
                val eventStatus = JobStatus.fromName(event.status)
                val colors = jobStatusColors(eventStatus)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(colors.container)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = colors.content,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = eventStatus.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.content
                                )
                                Text(
                                    text = formatTimestamp(event.timestamp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = event.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Updated by ${event.updatedBy}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (status.isActive) {
                item {
                    TextButton(
                        onClick = { onCancelBooking(booking.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("cancel_booking_button")
                    ) {
                        Text(
                            text = "Cancel This Appointment",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
