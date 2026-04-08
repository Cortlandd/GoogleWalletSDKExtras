package com.google.wallet.sdk.extras

/**
 * Abstraction for a local registry of saved Google Wallet passes.
 *
 * Implementations are responsible for persisting the set of pass keys
 * across application restarts. The keys should be deterministic strings
 * (for example, a combination of customer ID, policy type and policy ID)
 * that uniquely identify each pass. The registry only reflects passes
 * that have been marked as saved by your application. It does not query
 * Google Wallet for authoritative state.
 */
interface LocalPassStore {

    /**
     * Returns `true` if the pass identified by [id] has been marked as
     * saved locally. Returns `false` otherwise.
     */
    fun hasSavedPass(id: String): Boolean

    /**
     * Marks the pass identified by [id] as saved. Implementations should
     * persist this information immediately.
     */
    fun markSavedPass(id: String)

    /**
     * Removes any record of the pass identified by [id] from the store.
     */
    fun removeSavedPass(id: String)

    /**
     * Clears all recorded pass identifiers from the store.
     */
    fun clearAll()
}