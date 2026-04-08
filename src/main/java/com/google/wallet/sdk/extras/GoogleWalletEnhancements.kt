package com.google.wallet.sdk.extras

import android.content.Context

/**
 * High‑level API for managing the local state of GoogleWallet passes. This
 * class wraps a [LocalPassStore] to provide convenience methods for
 * registering passes as saved, removing them, clearing the registry and
 * checking whether a pass has been saved locally.
 *
 * By default, this class can be initialized with an Android [Context], which
 * creates a [SharedPreferencesPassStore] automatically. For advanced use
 * cases, you can still inject a custom [LocalPassStore] backed by a database,
 * `DataStore`, encrypted storage or any other persistence layer.
 */
class GoogleWalletEnhancements(private val store: LocalPassStore) {

    constructor(
        context: Context,
        preferencesName: String = DEFAULT_PREFERENCES_NAME,
        preferencesKey: String = SharedPreferencesPassStore.DEFAULT_KEY,
    ) : this(
        SharedPreferencesPassStore(
            prefs = context.applicationContext.getSharedPreferences(
                preferencesName,
                Context.MODE_PRIVATE,
            ),
            key = preferencesKey,
        ),
    )

    /**
     * Returns `true` if the pass identified by [passKey] has been marked as
     * saved locally. This method does not query Google Wallet and therefore
     * cannot guarantee that the pass currently exists in the user’s wallet.
     */
    fun hasSavedPassLocally(passKey: String): Boolean = store.hasSavedPass(passKey)

    /**
     * Marks the pass identified by [passKey] as saved. Call this after a
     * successful invocation of `PayClient.savePasses(...)` or
     * `savePassesJwt(...)` to record that the user has added the pass to their
     * wallet via your application.
     */
    fun markPassSaved(passKey: String) {
        store.markSavedPass(passKey)
    }

    /**
     * Removes the record of the pass identified by [passKey] from the local
     * registry. Call this when the user removes the pass through your
     * application’s UI.
     */
    fun removePass(passKey: String) {
        store.removeSavedPass(passKey)
    }

    /**
     * Clears all recorded pass identifiers from the local registry. Use this
     * method with care as it will reset the saved state for all passes.
     */
    fun clearAll() {
        store.clearAll()
    }

    companion object {
        /** Default SharedPreferences file name used by the Context constructor. */
        const val DEFAULT_PREFERENCES_NAME: String = "google_wallet_sdk_extras"
    }
}
