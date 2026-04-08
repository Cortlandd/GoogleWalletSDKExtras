package com.google.wallet.sdk.extras

import android.content.Context
import androidx.test.core.app.ApplicationProvider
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

    private lateinit var store: LocalPassStore
    private lateinit var enhancements: GoogleWalletEnhancements

    @Before
    fun setUp() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val prefs = context.getSharedPreferences("test_wallet_store", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        store = SharedPreferencesPassStore(prefs)
        enhancements = GoogleWalletEnhancements(store)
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
}
