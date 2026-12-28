package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.voltCareDataStore: DataStore<Preferences> by preferencesDataStore(name = "voltcare_settings")

data class BusinessSettings(
    val whatsappNumber: String = DEFAULT_WHATSAPP,
    val countryCode: String = DEFAULT_COUNTRY_CODE,
    val businessName: String = DEFAULT_BUSINESS_NAME,
    val technicianDefault: String = DEFAULT_TECHNICIAN,
    val ownerModeEnabled: Boolean = false
) {
    val fullDialNumber: String
        get() = "$countryCode${whatsappNumber.filter { it.isDigit() }}"

    val displayNumber: String
        get() {
            val digits = whatsappNumber.filter { it.isDigit() }
            return if (digits.length == 10) {
                "+$countryCode ${digits.substring(0, 5)} ${digits.substring(5)}"
            } else {
                "+$countryCode $digits"
            }
        }

    companion object {
        const val DEFAULT_WHATSAPP = "7760633707"
        const val DEFAULT_COUNTRY_CODE = "91"
        const val DEFAULT_BUSINESS_NAME = "VoltCare Electricals"
        const val DEFAULT_TECHNICIAN = "Lead Electrician"
    }
}

class SettingsStore(private val context: Context) {
    private object Keys {
        val WHATSAPP_NUMBER = stringPreferencesKey("whatsapp_number")
        val COUNTRY_CODE = stringPreferencesKey("country_code")
        val BUSINESS_NAME = stringPreferencesKey("business_name")
        val TECHNICIAN_DEFAULT = stringPreferencesKey("technician_default")
        val OWNER_MODE = booleanPreferencesKey("owner_mode_enabled")
    }

    val settingsFlow: Flow<BusinessSettings> = context.voltCareDataStore.data.map { prefs ->
        BusinessSettings(
            whatsappNumber = prefs[Keys.WHATSAPP_NUMBER]?.ifBlank { BusinessSettings.DEFAULT_WHATSAPP }
                ?: BusinessSettings.DEFAULT_WHATSAPP,
            countryCode = prefs[Keys.COUNTRY_CODE]?.ifBlank { BusinessSettings.DEFAULT_COUNTRY_CODE }
                ?: BusinessSettings.DEFAULT_COUNTRY_CODE,
            businessName = prefs[Keys.BUSINESS_NAME]?.ifBlank { BusinessSettings.DEFAULT_BUSINESS_NAME }
                ?: BusinessSettings.DEFAULT_BUSINESS_NAME,
            technicianDefault = prefs[Keys.TECHNICIAN_DEFAULT]?.ifBlank { BusinessSettings.DEFAULT_TECHNICIAN }
                ?: BusinessSettings.DEFAULT_TECHNICIAN,
            ownerModeEnabled = prefs[Keys.OWNER_MODE] ?: false
        )
    }

    suspend fun saveBusinessProfile(
        whatsappNumber: String,
        countryCode: String,
        businessName: String,
        technicianDefault: String
    ) {
        val cleanedPhone = whatsappNumber.filter { it.isDigit() }.ifBlank { BusinessSettings.DEFAULT_WHATSAPP }
        val cleanedCc = countryCode.filter { it.isDigit() }.ifBlank { BusinessSettings.DEFAULT_COUNTRY_CODE }
        context.voltCareDataStore.edit { prefs ->
            prefs[Keys.WHATSAPP_NUMBER] = cleanedPhone
            prefs[Keys.COUNTRY_CODE] = cleanedCc
            prefs[Keys.BUSINESS_NAME] = businessName.trim().ifBlank { BusinessSettings.DEFAULT_BUSINESS_NAME }
            prefs[Keys.TECHNICIAN_DEFAULT] = technicianDefault.trim().ifBlank { BusinessSettings.DEFAULT_TECHNICIAN }
        }
    }

    suspend fun setOwnerMode(enabled: Boolean) {
        context.voltCareDataStore.edit { prefs ->
            prefs[Keys.OWNER_MODE] = enabled
        }
    }
}
