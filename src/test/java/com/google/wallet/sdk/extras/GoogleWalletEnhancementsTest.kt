package com.google.wallet.sdk.extras

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Unit tests for [GoogleWalletEnhancements] using Robolectric to provide
 * an Android `Context`. These tests verify that the library correctly
 * records, queries and clears saved pass identifiers.
 */
@RunWith(RobolectricTestRunner::class)
class GoogleWalletEnhancementsTest {

    private lateinit var context: Context
    private lateinit var store: LocalPassStore
    private lateinit var enhancements: GoogleWalletEnhancements

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        val prefs = context.getSharedPreferences("test_wallet_store", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        store = SharedPreferencesPassStore(prefs)
        enhancements = GoogleWalletEnhancements(store)

        context.getSharedPreferences(
            GoogleWalletEnhancements.DEFAULT_PREFERENCES_NAME,
            Context.MODE_PRIVATE,
        ).edit().clear().commit()
    }

    @Test
    fun `markPassSaved and hasSavedPassLocally should record and report a saved pass`() {
        val passKey = "customer123:auto:policyABC"
        assertFalse(enhancements.hasSavedPassLocally(passKey))
        enhancements.markPassSaved(passKey)
        assertTrue(enhancements.hasSavedPassLocally(passKey))
    }

    @Test
    fun `removePass should delete a saved pass`() {
        val passKey = "customer123:auto:policyABC"
        enhancements.markPassSaved(passKey)
        assertTrue(enhancements.hasSavedPassLocally(passKey))
        enhancements.removePass(passKey)
        assertFalse(enhancements.hasSavedPassLocally(passKey))
    }

    @Test
    fun `clearAll should remove all saved passes`() {
        val passKey1 = "customer123:auto:policyABC"
        val passKey2 = "customer123:home:policyDEF"
        enhancements.markPassSaved(passKey1)
        enhancements.markPassSaved(passKey2)
        assertTrue(enhancements.hasSavedPassLocally(passKey1))
        assertTrue(enhancements.hasSavedPassLocally(passKey2))
        enhancements.clearAll()
        assertFalse(enhancements.hasSavedPassLocally(passKey1))
        assertFalse(enhancements.hasSavedPassLocally(passKey2))
    }

    @Test
    fun `context constructor should use SharedPreferences defaults`() {
        val passKey = "customer123:auto:policyABC"
        val contextBackedEnhancements = GoogleWalletEnhancements(context)

        assertFalse(contextBackedEnhancements.hasSavedPassLocally(passKey))
        contextBackedEnhancements.markPassSaved(passKey)
        assertTrue(contextBackedEnhancements.hasSavedPassLocally(passKey))

        val persistedValues = context.getSharedPreferences(
            GoogleWalletEnhancements.DEFAULT_PREFERENCES_NAME,
            Context.MODE_PRIVATE,
        ).getStringSet(SharedPreferencesPassStore.DEFAULT_KEY, emptySet())

        assertEquals(setOf(passKey), persistedValues)
    }

    @Test
    fun `sharedPreferences constructor should use the provided preferences`() {
        val passKey = "customer123:auto:policyABC"
        val preferencesName = "direct_wallet_store"
        val prefs = context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
        prefs.edit().clear().commit()

        val prefsBackedEnhancements = GoogleWalletEnhancements(prefs)

        prefsBackedEnhancements.markPassSaved(passKey)

        val persistedValues = prefs.getStringSet(
            SharedPreferencesPassStore.DEFAULT_KEY,
            emptySet(),
        )

        assertEquals(setOf(passKey), persistedValues)
        assertTrue(prefsBackedEnhancements.hasSavedPassLocally(passKey))
    }

    @Test
    fun `context constructor should respect custom SharedPreferences configuration`() {
        val passKey = "customer123:auto:policyABC"
        val preferencesName = "custom_wallet_store"
        val preferencesKey = "custom_saved_passes"
        context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE).edit().clear().commit()

        val contextBackedEnhancements = GoogleWalletEnhancements(
            context = context,
            preferencesName = preferencesName,
            preferencesKey = preferencesKey,
        )

        contextBackedEnhancements.markPassSaved(passKey)

        val persistedValues = context.getSharedPreferences(
            preferencesName,
            Context.MODE_PRIVATE,
        ).getStringSet(preferencesKey, emptySet())

        assertEquals(setOf(passKey), persistedValues)
    }
}
