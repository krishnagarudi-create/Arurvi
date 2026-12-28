package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.BusinessSettings
import com.example.data.CurrencyFormatter
import com.example.data.JobStatus
import com.example.data.PropertyType
import com.example.data.QuoteProjectType
import com.example.data.QuoteRequestEntity
import com.example.data.QuoteStatus
import com.example.data.ServiceBookingEntity
import com.example.data.UrgencyLevel
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object WhatsAppHelper {

    fun openChat(
        context: Context,
        settings: BusinessSettings,
        message: String,
        targetPhoneOverride: String? = null
    ): Boolean {
        val rawDigits = if (!targetPhoneOverride.isNullOrBlank()) {
            val digits = targetPhoneOverride.filter { it.isDigit() }
            if (digits.length == 10) "${settings.countryCode}$digits" else digits
        } else {
            settings.fullDialNumber
        }
        val encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.name())
        val uri = Uri.parse("https://wa.me/$rawDigits?text=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun openDialer(
        context: Context,
        phone: String
    ): Boolean {
        val cleaned = phone.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun quickInquiryMessage(businessName: String): String =
        "Hello $businessName, I need electrical service assistance. Could you please help me schedule a visit?"

    fun emergencyMessage(businessName: String): String =
        "URGENT ELECTRICAL HELP - $businessName\nI have an urgent electrical issue and need immediate technician support. Please call back as soon as possible."

    fun bookingMessage(booking: ServiceBookingEntity, businessName: String): String {
        val urgency = UrgencyLevel.fromName(booking.urgency)
        val status = JobStatus.fromName(booking.status)
        return buildString {
            appendLine("*New Service Booking — $businessName*")
            appendLine("Job ID: ${booking.jobCode}")
            appendLine("Service: ${booking.serviceTitle}")
            appendLine("Priority: ${urgency.label}")
            appendLine("Preferred: ${booking.preferredDate} | ${booking.timeSlot}")
            appendLine("Name: ${booking.customerName}")
            appendLine("Phone: ${booking.customerPhone}")
            appendLine("Address: ${booking.address}")
            if (booking.issueNotes.isNotBlank()) {
                appendLine("Notes: ${booking.issueNotes}")
            }
            appendLine("Est. Visit Fee: ${CurrencyFormatter.formatInr(booking.estimatedFee)}")
            append("Current Status: ${status.label}")
        }
    }

    fun statusUpdateMessage(booking: ServiceBookingEntity, businessName: String): String {
        val status = JobStatus.fromName(booking.status)
        return buildString {
            appendLine("*Live Service Update — $businessName*")
            appendLine("Job ID: ${booking.jobCode} (${booking.serviceTitle})")
            appendLine("Status: ${status.label}")
            appendLine("Technician: ${booking.technicianName}")
            appendLine("ETA: ${booking.etaText}")
            booking.finalAmount?.let {
                appendLine("Final Bill: ${CurrencyFormatter.formatInr(it)}")
            }
            append("Need help? Reply to this WhatsApp message.")
        }
    }

    fun quoteMessage(quote: QuoteRequestEntity, businessName: String): String {
        val project = QuoteProjectType.fromName(quote.projectType)
        val property = PropertyType.fromName(quote.propertyType)
        val status = QuoteStatus.fromName(quote.status)
        return buildString {
            appendLine("*Electrical Quote Request — $businessName*")
            appendLine("Quote ID: ${quote.quoteCode}")
            appendLine("Project: ${project.label} (${property.label})")
            appendLine("Scale: ${quote.unitCount} ${project.unitLabel}")
            appendLine("Timeline: ${quote.timeline}")
            appendLine("Budget Pref: ${quote.budgetPreference}")
            appendLine("Ballpark Est: ${CurrencyFormatter.formatRange(quote.estimatedMin, quote.estimatedMax)}")
            quote.offeredAmount?.let {
                appendLine("Official Quote: ${CurrencyFormatter.formatInr(it)}")
            }
            appendLine("Name: ${quote.customerName}")
            appendLine("Phone: ${quote.customerPhone}")
            appendLine("Address: ${quote.address}")
            if (quote.scopeDescription.isNotBlank()) {
                appendLine("Details: ${quote.scopeDescription}")
            }
            append("Status: ${status.label}")
        }
    }
}
