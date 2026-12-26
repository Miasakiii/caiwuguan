package com.caiwuguan.data.prefs

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.preferencesOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

class UserPrefsTest {

    @Test
    fun `auto record defaults to enabled when preference is absent`() = runTest {
        val enabled = flowOf(emptyPreferences()).mapAutoRecordEnabled().first()

        assertTrue(enabled)
    }

    @Test
    fun `auto record respects stored disabled value`() = runTest {
        val preferences = preferencesOf(UserPrefs.AUTO_RECORD_ENABLED to false)

        assertFalse(flowOf(preferences).mapAutoRecordEnabled().first())
    }

    @Test
    fun `auto record fails closed when DataStore read fails`() = runTest {
        val failing: Flow<Preferences> = flow { throw IOException("read failed") }

        assertFalse(failing.mapAutoRecordEnabled().first())
    }

    @Test
    fun `auto record does not swallow non IO failures`() = runTest {
        val failing: Flow<Preferences> = flow { throw IllegalStateException("unexpected") }

        try {
            failing.mapAutoRecordEnabled().first()
            fail("Expected IllegalStateException")
        } catch (e: IllegalStateException) {
            assertEquals("unexpected", e.message)
        }
    }

    @Test
    fun `auto AI insight defaults to disabled`() = runTest {
        assertFalse(flowOf(emptyPreferences()).mapAutoAiInsightEnabled().first())
    }

    @Test
    fun `auto AI insight respects stored enabled value`() = runTest {
        val preferences = preferencesOf(UserPrefs.AUTO_AI_INSIGHT_ENABLED to true)

        assertTrue(flowOf(preferences).mapAutoAiInsightEnabled().first())
    }

    @Test
    fun `auto AI insight fails closed when DataStore read fails`() = runTest {
        val failing: Flow<Preferences> = flow { throw IOException("read failed") }

        assertFalse(failing.mapAutoAiInsightEnabled().first())
    }

    private fun flowOf(value: Preferences): Flow<Preferences> = flow { emit(value) }
}
