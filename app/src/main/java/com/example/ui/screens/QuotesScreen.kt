package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BusinessSettings
import com.example.data.CurrencyFormatter
import com.example.data.PropertyType
import com.example.data.QuoteProjectType
import com.example.data.QuoteRequestEntity
import com.example.data.QuoteStatus
import com.example.ui.components.StatusBadge
import com.example.ui.components.VoltCareDrawableImage
import com.example.ui.components.WhatsAppActionButton
import com.example.ui.components.formatTimestamp
import com.example.ui.components.quoteStatusColors
import com.example.ui.theme.DarkEmeraldContainer
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.LiveAmber
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.SignalEmerald

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuotesScreen(
    settings: BusinessSettings,
    quotes: List<QuoteRequestEntity>,
    lastCreatedQuote: QuoteRequestEntity?,
    onSubmitQuote: (
        projectType: QuoteProjectType,
        propertyType: PropertyType,
        unitCount: Int,
        budgetPreference: String,
        timeline: String,
        customerName: String,
        customerPhone: String,
        address: String,
        scopeDescription: String
    ) -> Unit,
    onDismissConfirmation: () -> Unit,
    onSendQuoteWhatsApp: (QuoteRequestEntity) -> Unit,
    onApproveAndBook: (QuoteRequestEntity) -> Unit,
    onOwnerUpdateQuote: (quoteId: Long, newStatus: QuoteStatus, offeredAmount: Int?, ownerNotes: String) -> Unit,
    onDeleteQuote: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSegment by rememberSaveable { mutableIntStateOf(0) }
    var editingQuote by remember { mutableStateOf<QuoteRequestEntity?>(null) }
    val dark = isSystemInDarkTheme()

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Quotes & Estimates",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val options = listOf(
                    "Request Quote",
                    if (quotes.isEmpty()) "My Quotes" else "My Quotes (${quotes.size})"
                )
                options.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = selectedSegment == index,
                        onClick = { selectedSegment = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("quote_segment_$index")
                    ) {
                        Text(text = label, maxLines = 1, softWrap = false)
                    }
                }
            }
        }

        AnimatedContent(
            targetState = selectedSegment,
            label = "quote_segment_switch",
            modifier = Modifier.weight(1f)
        ) { segment ->
            if (segment == 0) {
                QuoteRequestForm(onSubmitQuote = onSubmitQuote)
            } else {
                QuoteListContent(
                    quotes = quotes,
                    ownerMode = settings.ownerModeEnabled,
                    onSendQuoteWhatsApp = onSendQuoteWhatsApp,
                    onApproveAndBook = onApproveAndBook,
                    onEditQuote = { editingQuote = it },
                    onDeleteQuote = onDeleteQuote,
                    onSwitchToForm = { selectedSegment = 0 }
                )
            }
        }
    }

    if (lastCreatedQuote != null) {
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
                    text = "Quote Request Saved",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${lastCreatedQuote.quoteCode} • Ballpark ${
                        CurrencyFormatter.formatRange(
                            lastCreatedQuote.estimatedMin,
                            lastCreatedQuote.estimatedMax
                        )
                    }",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                WhatsAppActionButton(
                    text = "Send Quote on WhatsApp",
                    onClick = { onSendQuoteWhatsApp(lastCreatedQuote) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quote_confirm_whatsapp_button")
                )
                OutlinedButton(
                    onClick = {
                        onDismissConfirmation()
                        selectedSegment = 1
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(text = "View My Quotes")
                }
            }
        }
    }

    val currentEdit = editingQuote
    if (currentEdit != null) {
        OwnerQuoteUpdateSheet(
            quote = currentEdit,
            onDismiss = { editingQuote = null },
            onSave = { status, amount, notes ->
                onOwnerUpdateQuote(currentEdit.id, status, amount, notes)
                editingQuote = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuoteRequestForm(
    onSubmitQuote: (
        projectType: QuoteProjectType,
        propertyType: PropertyType,
        unitCount: Int,
        budgetPreference: String,
        timeline: String,
        customerName: String,
        customerPhone: String,
        address: String,
        scopeDescription: String
    ) -> Unit
) {
    val budgetOptions = listOf("Economy", "Standard", "Premium Materials")
    val timelineOptions = listOf("This Week", "Next 2 Weeks", "Flexible / Planning")

    var projectType by rememberSaveable { mutableStateOf(QuoteProjectType.FULL_WIRING) }
    var propertyType by rememberSaveable { mutableStateOf(PropertyType.APARTMENT) }
    var unitCount by rememberSaveable { mutableIntStateOf(4) }
    var budgetPref by rememberSaveable { mutableStateOf(budgetOptions[1]) }
    var timeline by rememberSaveable { mutableStateOf(timelineOptions[0]) }
    var customerName by rememberSaveable { mutableStateOf("") }
    var customerPhone by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var scopeDescription by rememberSaveable { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    val (estMin, estMax) = projectType.estimateRange(unitCount, propertyType.multiplier)

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7.5f)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                VoltCareDrawableImage(
                    resId = R.drawable.img_quote_panel,
                    contentDescription = stringResource(R.string.content_desc_quote_banner),
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    DeepNavy.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = "INSTANT BALLPARK ESTIMATE",
                            style = MaterialTheme.typography.labelSmall,
                            color = LiveAmber
                        )
                        Text(
                            text = CurrencyFormatter.formatRange(estMin, estMax),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "Site visit quote",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Project Type",
                    style = MaterialTheme.typography.titleMedium
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuoteProjectType.entries.forEach { type ->
                        FilterChip(
                            selected = projectType == type,
                            onClick = { projectType = type },
                            label = { Text(type.label, maxLines = 1, softWrap = false) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Property Type",
                    style = MaterialTheme.typography.titleMedium
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PropertyType.entries.forEach { type ->
                        FilterChip(
                            selected = propertyType == type,
                            onClick = { propertyType = type },
                            label = { Text(type.label, maxLines = 1, softWrap = false) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Estimated Scope",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Number of ${projectType.unitLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (unitCount > 1) unitCount-- },
                            modifier = Modifier.testTag("quote_unit_minus")
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease count")
                        }
                        Text(
                            text = unitCount.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(
                            onClick = { if (unitCount < 50) unitCount++ },
                            modifier = Modifier.testTag("quote_unit_plus")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase count")
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Material Preference", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    budgetOptions.forEach { option ->
                        FilterChip(
                            selected = budgetPref == option,
                            onClick = { budgetPref = option },
                            label = { Text(option, maxLines = 1, softWrap = false) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Preferred Timeline", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    timelineOptions.forEach { option ->
                        FilterChip(
                            selected = timeline == option,
                            onClick = { timeline = option },
                            label = { Text(option, maxLines = 1, softWrap = false) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Contact & Scope Details", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it; showError = false },
                    label = { Text("Your Name *") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    isError = showError && customerName.isBlank(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("quote_name_input")
                )
                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = { customerPhone = it; showError = false },
                    label = { Text("Mobile / WhatsApp Number *") },
                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    isError = showError && customerPhone.filter { it.isDigit() }.length < 7,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("quote_phone_input")
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it; showError = false },
                    label = { Text("Site Address *") },
                    leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
                    isError = showError && address.isBlank(),
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("quote_address_input")
                )
                OutlinedTextField(
                    value = scopeDescription,
                    onValueChange = { scopeDescription = it },
                    label = { Text("Work details & requirements") },
                    leadingIcon = { Icon(Icons.Rounded.Notes, contentDescription = null) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("quote_scope_input")
                )
                if (showError) {
                    Text(
                        text = "Please fill in your name, phone number, and site address.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    val valid = customerName.isNotBlank() &&
                        customerPhone.filter { it.isDigit() }.length >= 7 &&
                        address.isNotBlank()
                    if (!valid) {
                        showError = true
                    } else {
                        onSubmitQuote(
                            projectType,
                            propertyType,
                            unitCount,
                            budgetPref,
                            timeline,
                            customerName,
                            customerPhone,
                            address,
                            scopeDescription
                        )
                        scopeDescription = ""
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
                    .testTag("submit_quote_button")
            ) {
                Text(
                    text = "Submit Quote Request",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun QuoteListContent(
    quotes: List<QuoteRequestEntity>,
    ownerMode: Boolean,
    onSendQuoteWhatsApp: (QuoteRequestEntity) -> Unit,
    onApproveAndBook: (QuoteRequestEntity) -> Unit,
    onEditQuote: (QuoteRequestEntity) -> Unit,
    onDeleteQuote: (Long) -> Unit,
    onSwitchToForm: () -> Unit
) {
    if (quotes.isEmpty()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp)
        ) {
            VoltCareDrawableImage(
                resId = R.drawable.img_empty_tracker,
                contentDescription = stringResource(R.string.content_desc_empty_tracker),
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(22.dp))
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "No quote requests yet",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Submit project details to get a ballpark range and send it directly on WhatsApp.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onSwitchToForm,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Request First Quote")
            }
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(quotes, key = { it.id }) { quote ->
            val project = QuoteProjectType.fromName(quote.projectType)
            val property = PropertyType.fromName(quote.propertyType)
            val status = QuoteStatus.fromName(quote.status)

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${quote.quoteCode} • ${property.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = project.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        StatusBadge(
                            label = status.label,
                            colors = quoteStatusColors(status)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = if (quote.offeredAmount != null) "Official Quote" else "Ballpark Estimate",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (quote.offeredAmount != null) {
                                    CurrencyFormatter.formatInr(quote.offeredAmount)
                                } else {
                                    CurrencyFormatter.formatRange(quote.estimatedMin, quote.estimatedMax)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = formatTimestamp(quote.updatedAt),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = "${quote.unitCount} ${project.unitLabel} • ${quote.timeline} • ${quote.budgetPreference}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (quote.ownerNotes.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Note: ${quote.ownerNotes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        WhatsAppActionButton(
                            text = "WhatsApp",
                            onClick = { onSendQuoteWhatsApp(quote) },
                            filled = false,
                            modifier = Modifier.weight(1f)
                        )
                        if (status == QuoteStatus.ESTIMATED || status == QuoteStatus.PENDING) {
                            Button(
                                onClick = { onApproveAndBook(quote) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Book It", maxLines = 1, softWrap = false)
                            }
                        }
                        if (ownerMode) {
                            IconButton(
                                onClick = { onEditQuote(quote) },
                                modifier = Modifier.testTag("edit_quote_${quote.id}")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Update quote")
                            }
                        }
                        IconButton(
                            onClick = { onDeleteQuote(quote.id) },
                            modifier = Modifier.testTag("delete_quote_${quote.id}")
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete quote",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun OwnerQuoteUpdateSheet(
    quote: QuoteRequestEntity,
    onDismiss: () -> Unit,
    onSave: (QuoteStatus, Int?, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedStatus by remember { mutableStateOf(QuoteStatus.fromName(quote.status)) }
    var amountText by remember { mutableStateOf((quote.offeredAmount ?: quote.estimatedMin).toString()) }
    var ownerNotes by remember { mutableStateOf(quote.ownerNotes) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Update Quote ${quote.quoteCode}",
                style = MaterialTheme.typography.titleLarge
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuoteStatus.entries.forEach { status ->
                    FilterChip(
                        selected = selectedStatus == status,
                        onClick = { selectedStatus = status },
                        label = { Text(status.label) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                label = { Text("Official Quote Amount (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = ownerNotes,
                onValueChange = { ownerNotes = it },
                label = { Text("Notes / material details") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    onSave(selectedStatus, amountText.toIntOrNull(), ownerNotes)
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Save Quote Update")
            }
        }
    }
}
