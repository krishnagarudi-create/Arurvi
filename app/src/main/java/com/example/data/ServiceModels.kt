package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cable
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.EvStation
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Power
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SmartButton
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppTab(val label: String) {
    HOME("Home"),
    BOOK("Book"),
    QUOTES("Quotes"),
    TRACK("Track")
}

enum class ServiceCategory(
    val title: String,
    val shortTitle: String,
    val description: String,
    val startingFee: Int,
    val estimatedDuration: String,
    val icon: ImageVector
) {
    REPAIR(
        title = "Electrical Repair",
        shortTitle = "Repair",
        description = "Short circuits, tripping breakers, faulty sockets & switches",
        startingFee = 299,
        estimatedDuration = "1–2 hrs",
        icon = Icons.Rounded.Build
    ),
    LIGHTING(
        title = "Fans & Lighting",
        shortTitle = "Lighting",
        description = "Ceiling fans, chandeliers, LED panels & decorative fixtures",
        startingFee = 349,
        estimatedDuration = "1–2 hrs",
        icon = Icons.Rounded.Lightbulb
    ),
    PANEL(
        title = "Panel & MCB Upgrade",
        shortTitle = "Panel/MCB",
        description = "DB box replacement, RCCB/MCB safety upgrades & load balancing",
        startingFee = 899,
        estimatedDuration = "2–4 hrs",
        icon = Icons.Rounded.ElectricalServices
    ),
    WIRING(
        title = "Wiring & Rewiring",
        shortTitle = "Wiring",
        description = "New concealed points, extension lines & full room rewiring",
        startingFee = 1299,
        estimatedDuration = "4–8 hrs",
        icon = Icons.Rounded.Cable
    ),
    INVERTER(
        title = "Inverter & Backup",
        shortTitle = "Inverter",
        description = "Inverter installation, battery wiring & UPS changeover setup",
        startingFee = 699,
        estimatedDuration = "2–3 hrs",
        icon = Icons.Rounded.BatteryChargingFull
    ),
    EV_CHARGER(
        title = "EV Charger Setup",
        shortTitle = "EV Setup",
        description = "Dedicated home EV wallbox circuit, earthing & surge protection",
        startingFee = 2499,
        estimatedDuration = "3–5 hrs",
        icon = Icons.Rounded.EvStation
    ),
    SMART_HOME(
        title = "Smart Home Switches",
        shortTitle = "Smart Home",
        description = "Wi-Fi touch switches, timers, motion sensors & smart dimmers",
        startingFee = 599,
        estimatedDuration = "2–3 hrs",
        icon = Icons.Rounded.SmartButton
    ),
    SAFETY_AUDIT(
        title = "Safety Inspection",
        shortTitle = "Audit",
        description = "Complete earthing check, leakage test & appliance load audit",
        startingFee = 499,
        estimatedDuration = "1–2 hrs",
        icon = Icons.Rounded.Shield
    );

    companion object {
        fun fromName(raw: String): ServiceCategory =
            entries.firstOrNull { it.name == raw } ?: REPAIR
    }
}

enum class UrgencyLevel(
    val label: String,
    val subtitle: String,
    val surcharge: Int
) {
    STANDARD("Standard", "Scheduled slot", 0),
    SAME_DAY("Same-Day", "Priority dispatch", 199),
    EMERGENCY("Emergency", "Within 60–90 mins", 399);

    companion object {
        fun fromName(raw: String): UrgencyLevel =
            entries.firstOrNull { it.name == raw } ?: STANDARD
    }
}

enum class JobStatus(
    val label: String,
    val customerMessage: String,
    val stepIndex: Int
) {
    REQUESTED("Requested", "Booking received and awaiting confirmation", 0),
    CONFIRMED("Confirmed", "Appointment slot confirmed by our team", 1),
    DISPATCHED("En Route", "Technician has been dispatched to your address", 2),
    IN_PROGRESS("In Progress", "Electrical work is currently underway", 3),
    COMPLETED("Completed", "Service completed and safety verified", 4),
    CANCELLED("Cancelled", "This appointment was cancelled", -1);

    val isActive: Boolean
        get() = this != COMPLETED && this != CANCELLED

    val progressFraction: Float
        get() = when (this) {
            REQUESTED -> 0.2f
            CONFIRMED -> 0.4f
            DISPATCHED -> 0.65f
            IN_PROGRESS -> 0.85f
            COMPLETED -> 1.0f
            CANCELLED -> 0f
        }

    fun nextStatus(): JobStatus? = when (this) {
        REQUESTED -> CONFIRMED
        CONFIRMED -> DISPATCHED
        DISPATCHED -> IN_PROGRESS
        IN_PROGRESS -> COMPLETED
        COMPLETED, CANCELLED -> null
    }

    companion object {
        val trackableSteps: List<JobStatus> = listOf(
            REQUESTED, CONFIRMED, DISPATCHED, IN_PROGRESS, COMPLETED
        )

        fun fromName(raw: String): JobStatus =
            entries.firstOrNull { it.name == raw } ?: REQUESTED
    }
}

enum class QuoteProjectType(
    val label: String,
    val baseMin: Int,
    val baseMax: Int,
    val perUnitMin: Int,
    val perUnitMax: Int,
    val unitLabel: String
) {
    FULL_WIRING("Full Wiring", 14000, 22000, 1200, 1900, "points/rooms"),
    PANEL_UPGRADE("Panel Upgrade", 3500, 6500, 650, 1100, "circuits"),
    LIGHTING_SETUP("Lighting Plan", 2500, 4500, 350, 700, "fixtures"),
    INVERTER_BACKUP("Inverter / UPS", 2800, 5000, 500, 900, "lines"),
    EV_CHARGER("EV Charger", 4500, 7500, 1200, 2000, "chargers"),
    COMMERCIAL("Commercial Job", 9000, 16000, 1500, 2400, "zones"),
    CUSTOM("Custom Work", 1500, 3000, 400, 800, "points");

    fun estimateRange(units: Int, propertyMultiplier: Float): Pair<Int, Int> {
        val safeUnits = units.coerceIn(1, 50)
        val min = ((baseMin + (safeUnits - 1) * perUnitMin) * propertyMultiplier).toInt()
        val max = ((baseMax + (safeUnits - 1) * perUnitMax) * propertyMultiplier).toInt()
        return roundToHundred(min) to roundToHundred(max)
    }

    private fun roundToHundred(value: Int): Int = ((value + 50) / 100) * 100

    companion object {
        fun fromName(raw: String): QuoteProjectType =
            entries.firstOrNull { it.name == raw } ?: FULL_WIRING
    }
}

enum class PropertyType(val label: String, val multiplier: Float) {
    APARTMENT("Apartment", 1.0f),
    INDEPENDENT_HOME("House / Villa", 1.2f),
    OFFICE("Office", 1.35f),
    SHOP("Shop / Store", 1.25f);

    companion object {
        fun fromName(raw: String): PropertyType =
            entries.firstOrNull { it.name == raw } ?: APARTMENT
    }
}

enum class QuoteStatus(val label: String) {
    PENDING("Awaiting Review"),
    ESTIMATED("Quote Ready"),
    APPROVED("Approved"),
    DECLINED("Declined");

    companion object {
        fun fromName(raw: String): QuoteStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class BookingFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

object TimeSlots {
    val available: List<String> = listOf(
        "09:00 – 12:00",
        "12:00 – 15:00",
        "15:00 – 18:00",
        "18:00 – 20:30"
    )
}

object CurrencyFormatter {
    fun formatInr(amount: Int): String {
        val s = amount.toString()
        if (s.length <= 3) return "₹$s"
        val lastThree = s.takeLast(3)
        val rest = s.dropLast(3)
        val grouped = rest.reversed().chunked(2).joinToString(",").reversed()
        return "₹$grouped,$lastThree"
    }

    fun formatRange(min: Int, max: Int): String = "${formatInr(min)} – ${formatInr(max)}"
}
