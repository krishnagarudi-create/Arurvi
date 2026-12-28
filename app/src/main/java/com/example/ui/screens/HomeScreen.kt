package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BusinessSettings
import com.example.data.CurrencyFormatter
import com.example.data.JobStatus
import com.example.data.ServiceBookingEntity
import com.example.data.ServiceCategory
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.LiveProgressBar
import com.example.ui.components.LivePulseDot
import com.example.ui.components.LocalStorageNoticeBanner
import com.example.ui.components.QuickActionTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.VoltCareDrawableImage
import com.example.ui.components.WhatsAppActionButton
import com.example.ui.components.jobStatusColors
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.DarkAmberContainer
import com.example.ui.theme.DarkEmeraldContainer
import com.example.ui.theme.DarkNavyContainer
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.LiveAmber
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.SignalEmerald

@Composable
fun HomeScreen(
    settings: BusinessSettings,
    bookings: List<ServiceBookingEntity>,
    onBookService: (ServiceCategory) -> Unit,
    onOpenQuotes: () -> Unit,
    onOpenTrack: () -> Unit,
    onOpenBookingDetail: (Long) -> Unit,
    onWhatsAppInquiry: () -> Unit,
    onEmergencyWhatsApp: () -> Unit,
    onCallBusiness: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBookings = bookings.filter { JobStatus.fromName(it.status).isActive }
    val spotlightBooking = activeBookings.firstOrNull()
    val dark = isSystemInDarkTheme()

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Top Header Bar
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                BrandLogoMark()
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (settings.ownerModeEnabled) "Owner Console • ${settings.displayNumber}"
                        else settings.businessName,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (settings.ownerModeEnabled) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.content_desc_settings),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                VoltCareDrawableImage(
                    resId = R.drawable.img_hero_electrical,
                    contentDescription = stringResource(R.string.content_desc_hero_banner),
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    DeepNavy.copy(alpha = 0.94f),
                                    MidnightNavy.copy(alpha = 0.78f),
                                    MidnightNavy.copy(alpha = 0.22f)
                                )
                            )
                        )
                )
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        LivePulseDot(color = SignalEmerald, sizeDp = 7)
                        Text(
                            text = if (activeBookings.isNotEmpty()) "${activeBookings.size} Active Job${if (activeBookings.size == 1) "" else "s"} Live"
                            else "Fast Dispatch • WhatsApp Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(0.72f)
                    ) {
                        Text(
                            text = "Safe, fast\nelectrical care.",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Book a visit, get an upfront quote, and track every step live.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onBookService(ServiceCategory.REPAIR) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LiveAmber,
                                contentColor = DeepNavy
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("hero_book_button")
                        ) {
                            Text(
                                text = stringResource(R.string.action_book_now),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Quick Actions Row
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                QuickActionTile(
                    icon = Icons.Rounded.CalendarMonth,
                    label = "Book",
                    accentColor = if (dark) LiveAmber else MidnightNavy,
                    containerColor = if (dark) DarkNavyContainer else NavyContainer,
                    onClick = { onBookService(ServiceCategory.REPAIR) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_book_tile")
                )
                QuickActionTile(
                    icon = Icons.Rounded.RequestQuote,
                    label = "Quote",
                    accentColor = if (dark) LiveAmber else DeepAmber,
                    containerColor = if (dark) DarkAmberContainer else AmberContainer,
                    onClick = onOpenQuotes,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_quote_tile")
                )
                QuickActionTile(
                    icon = Icons.AutoMirrored.Rounded.Chat,
                    label = "WhatsApp",
                    accentColor = if (dark) SignalEmerald else DeepEmerald,
                    containerColor = if (dark) DarkEmeraldContainer else EmeraldContainer,
                    onClick = onWhatsAppInquiry,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_whatsapp_tile")
                )
                QuickActionTile(
                    icon = Icons.Rounded.Call,
                    label = "Call",
                    accentColor = if (dark) LiveAmber else MidnightNavy,
                    containerColor = if (dark) DarkNavyContainer else NavyContainer,
                    onClick = onCallBusiness,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_call_tile")
                )
            }
        }

        // Live Active Job Spotlight (if any)
        if (spotlightBooking != null) {
            item {
                val status = JobStatus.fromName(spotlightBooking.status)
                Surface(
                    onClick = { onOpenBookingDetail(spotlightBooking.id) },
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .testTag("spotlight_job_card")
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = "LIVE TRACKING • ${spotlightBooking.jobCode}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = spotlightBooking.serviceTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            StatusBadge(
                                label = status.label,
                                colors = jobStatusColors(status),
                                showPulse = status.isActive
                            )
                        }
                        LiveProgressBar(status = status)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = spotlightBooking.etaText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "View Details →",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Service Catalog Horizontal Highlight
        item {
            SectionHeader(
                title = "Electrical Services",
                subtitle = "Transparent starting visit fees",
                actionLabel = if (bookings.isNotEmpty()) "Track (${bookings.size})" else "Get Quote",
                onActionClick = if (bookings.isNotEmpty()) onOpenTrack else onOpenQuotes
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(ServiceCategory.entries.take(4)) { category ->
                    FeaturedServiceCard(
                        category = category,
                        onClick = { onBookService(category) }
                    )
                }
            }
        }

        // All Services List
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ServiceCategory.entries.drop(4).forEach { category ->
                    CompactServiceRow(
                        category = category,
                        onClick = { onBookService(category) }
                    )
                }
            }
        }

        // Direct WhatsApp Dispatch Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (dark) DarkNavyContainer else MidnightNavy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(LiveAmber.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ElectricBolt,
                                contentDescription = null,
                                tint = LiveAmber,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Power outage or sparking?",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Direct WhatsApp desk: ${settings.displayNumber}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        WhatsAppActionButton(
                            text = "Urgent WhatsApp",
                            onClick = onEmergencyWhatsApp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("emergency_whatsapp_button")
                        )
                        Surface(
                            onClick = onCallBusiness,
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = stringResource(R.string.action_call),
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_call),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }

        // Guarantees Strip
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                TrustChip(
                    icon = Icons.Rounded.VerifiedUser,
                    title = "Licensed",
                    subtitle = "Verified pros",
                    modifier = Modifier.weight(1f)
                )
                TrustChip(
                    icon = Icons.Rounded.Speed,
                    title = "On-Time",
                    subtitle = "Live ETA",
                    modifier = Modifier.weight(1f)
                )
                TrustChip(
                    icon = Icons.Rounded.WorkspacePremium,
                    title = "90-Day",
                    subtitle = "Warranty",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            LocalStorageNoticeBanner()
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun FeaturedServiceCard(
    category: ServiceCategory,
    onClick: () -> Unit
) {
    val dark = isSystemInDarkTheme()
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .width(172.dp)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                shape = RoundedCornerShape(20.dp)
            )
            .testTag("service_card_${category.name.lowercase()}")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (dark) DarkAmberContainer else AmberContainer)
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = category.title,
                    tint = if (dark) LiveAmber else DeepAmber,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = category.estimatedDuration,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "From ${CurrencyFormatter.formatInr(category.startingFee)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactServiceRow(
    category: ServiceCategory,
    onClick: () -> Unit
) {
    val dark = isSystemInDarkTheme()
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("service_row_${category.name.lowercase()}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (dark) DarkNavyContainer else NavyContainer)
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = category.title,
                    tint = if (dark) LiveAmber else MidnightNavy,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = category.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = CurrencyFormatter.formatInr(category.startingFee),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Book",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun TrustChip(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
