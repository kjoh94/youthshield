package com.youthshield.app.policy

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object PolicyManager {
    private const val PREFS_NAME = "youthshield_prefs"
    private const val KEY_BLOCKING_ENABLED = "blocking_enabled"
    private const val KEY_PIN_HASH = "pin_hash"
    private const val KEY_ICON_HIDDEN = "icon_hidden"
    private const val KEY_BLOCKED_PACKAGES = "blocked_packages"

    private val DEFAULT_BLOCKED = setOf("com.google.android.youtube")

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_BLOCKED_PACKAGES)) {
            prefs.edit {
                putStringSet(KEY_BLOCKED_PACKAGES, DEFAULT_BLOCKED)
                putBoolean(KEY_BLOCKING_ENABLED, true)
            }
        }
    }

    var isBlockingEnabled: Boolean
        get() = prefs.getBoolean(KEY_BLOCKING_ENABLED, true)
        set(value) = prefs.edit { putBoolean(KEY_BLOCKING_ENABLED, value) }

    var pinHash: String
        get() = prefs.getString(KEY_PIN_HASH, "") ?: ""
        set(value) = prefs.edit { putString(KEY_PIN_HASH, value) }

    val isPinSet: Boolean
        get() = pinHash.isNotEmpty()

    var isIconHidden: Boolean
        get() = prefs.getBoolean(KEY_ICON_HIDDEN, false)
        set(value) = prefs.edit { putBoolean(KEY_ICON_HIDDEN, value) }

    fun getBlockedPackages(): Set<String> {
        return prefs.getStringSet(KEY_BLOCKED_PACKAGES, DEFAULT_BLOCKED)
            ?: DEFAULT_BLOCKED
    }

    fun hashPin(pin: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        return digest.digest(pin.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }

    fun verifyPin(input: String): Boolean {
        return hashPin(input) == pinHash
    }
}
