package com.example.data

import android.content.Context
import android.content.SharedPreferences

class AppPreferences private constructor(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("gatemate_prefs", Context.MODE_PRIVATE)

    companion object {
        @Volatile
        private var INSTANCE: AppPreferences? = null

        fun getInstance(context: Context): AppPreferences {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppPreferences(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    var appName: String
        get() = prefs.getString("app_name", "GateMate") ?: "GateMate"
        set(value) = prefs.edit().putString("app_name", value).apply()

    var versionLabel: String
        get() = prefs.getString("version_label", "v1.0") ?: "v1.0"
        set(value) = prefs.edit().putString("version_label", value).apply()

    var footerBrandingText: String
        get() = prefs.getString("footer_branding_text", "Developed by - Er. Sam") ?: "Developed by - Er. Sam"
        set(value) = prefs.edit().putString("footer_branding_text", value).apply()

    var ownerPasswordSec: String
        get() = prefs.getString("owner_password", "9999") ?: "9999"
        set(value) = prefs.edit().putString("owner_password", value).apply()

    var developerPasswordSec: String
        get() = prefs.getString("developer_password", "Samuel@7077") ?: "Samuel@7077"
        set(value) = prefs.edit().putString("developer_password", value).apply()

    var globalTenantPasswordSec: String
        get() = prefs.getString("global_tenant_password", "0000") ?: "0000"
        set(value) = prefs.edit().putString("global_tenant_password", value).apply()

    var themeColorIndex: Int
        get() = prefs.getInt("theme_color_index", 0) // 0: Blue, 1: Slate, 2: Emerald, 3: Orange, 4: Purple/Red
        set(value) = prefs.edit().putInt("theme_color_index", value).apply()

    var logoImageIndex: Int
        get() = prefs.getInt("logo_image_index", 0) // 0: Business, 1: Apartment, 2: Home, 3: Key, 4: Shield
        set(value) = prefs.edit().putInt("logo_image_index", value).apply()

    var statusLabel1: String
        get() = prefs.getString("status_label_1", "WILL COME LATE") ?: "WILL COME LATE"
        set(value) = prefs.edit().putString("status_label_1", value).apply()

    var statusLabel2: String
        get() = prefs.getString("status_label_2", "I WILL CLOSE DOOR") ?: "I WILL CLOSE DOOR"
        set(value) = prefs.edit().putString("status_label_2", value).apply()

    var statusLabel3: String
        get() = prefs.getString("status_label_3", "OUT OF TOWN") ?: "OUT OF TOWN"
        set(value) = prefs.edit().putString("status_label_3", value).apply()

    var statusLabel4: String
        get() = prefs.getString("status_label_4", "WON'T COME TODAY") ?: "WON'T COME TODAY"
        set(value) = prefs.edit().putString("status_label_4", value).apply()

    var statusLabel5: String
        get() = prefs.getString("status_label_5", "NO UPDATE") ?: "NO UPDATE"
        set(value) = prefs.edit().putString("status_label_5", value).apply()

    var lastPopupDate: String
        get() = prefs.getString("last_popup_date", "") ?: ""
        set(value) = prefs.edit().putString("last_popup_date", value).apply()
}
