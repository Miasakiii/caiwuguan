package com.caiwuguan

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.caiwuguan.ai.deepseek.ApiKeyManager
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ApiKeyManagerTest {

    private lateinit var context: Context
    private lateinit var manager: ApiKeyManager

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("api_key_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        manager = ApiKeyManager(context)
        manager.clearApiKey()
    }

    @After
    fun tearDown() {
        manager.clearApiKey()
    }

    @Test
    fun saveGetAndClearRoundTrip() {
        assertTrue(manager.saveApiKey("sk-test-123"))
        assertTrue(manager.hasApiKey())
        assertEquals("sk-test-123", manager.getApiKey())

        manager.clearApiKey()
        assertFalse(manager.hasApiKey())
        assertNull(manager.getApiKey())
    }

    @Test
    fun blankKeyIsRejected() {
        assertFalse(manager.saveApiKey("   "))
        assertFalse(manager.hasApiKey())
    }

    @Test
    fun corruptedCiphertextFailsClosedAndClearsCredentials() {
        assertTrue(manager.saveApiKey("sk-test-123"))
        context.getSharedPreferences("api_key_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("ciphertext", "not-base64")
            .commit()

        assertNull(manager.getApiKey())
        assertFalse(manager.hasApiKey())
    }
}
