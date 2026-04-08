package com.google.wallet.sdk.extras

import android.content.SharedPreferences

/**
 * A simple [LocalPassStore] implementation backed by Android
 * [SharedPreferences]. Pass identifiers are stored as a single `StringSet`
 * under the key defined by [key].
 *
 * This store provides a lightweight, portable solution for persisting pass
 * state without requiring a backend. It is suitable for applications that
 * only need to remember passes added via the local app. If the user
 * clears the app’s data, the recorded pass identifiers will be lost.
 */
class SharedPreferencesPassStore(
    private val prefs: SharedPreferences,
    private val key: String = DEFAULT_KEY,
) : LocalPassStore {

    override fun hasSavedPass(id: String): Boolean {
        val set = prefs.getStringSet(key, emptySet())
        return set?.contains(id) == true
    }

    override fun markSavedPass(id: String) {
        val set: MutableSet<String> = prefs.getStringSet(key, emptySet())
            ?.toMutableSet() ?: mutableSetOf()
        if (set.add(id)) {
            prefs.edit().putStringSet(key, set).apply()
        }
    }

    override fun removeSavedPass(id: String) {
        val set: MutableSet<String> = prefs.getStringSet(key, emptySet())
            ?.toMutableSet() ?: return
        if (set.remove(id)) {
            prefs.edit().putStringSet(key, set).apply()
        }
    }

    override fun clearAll() {
        prefs.edit().remove(key).apply()
    }

    companion object {
        /** Default SharedPreferences key under which pass identifiers are stored. */
        const val DEFAULT_KEY: String = "google_wallet_saved_passes"
    }
}