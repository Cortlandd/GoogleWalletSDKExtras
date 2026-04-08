package com.google.wallet.sdk.extras

/**
 * High‑level API for managing the local state of GoogleWallet passes. This
 * class wraps a [LocalPassStore] to provide convenience methods for
 * registering passes as saved, removing them, clearing the registry and
 * checking whether a pass has been saved locally.
 *
 * The underlying store determines how and where the state is persisted. The
 * included [SharedPreferencesPassStore] implementation uses Android
 * `SharedPreferences` for simple persistence. You can implement your own
 * [LocalPassStore] backed by a database, `DataStore` or other mechanism if
 * needed.
 */
class GoogleWalletEnhancements(private val store: LocalPassStore) {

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
}
