package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppPreferencesRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches KPK PIFRA`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("KPK PIFRA", appName)
    }

    @Test
    fun `url validation accepts valid https and placeholder urls`() {
        assertTrue(AppPreferencesRepository.isValidHttpUrl("https://m.pifra.gov.pk/DDOALV#"))
        assertTrue(AppPreferencesRepository.isValidHttpUrl("https://example.gov.pk/pos?code={code}"))
        assertFalse(AppPreferencesRepository.isValidHttpUrl("ftp://example.gov.pk"))
        assertFalse(AppPreferencesRepository.isValidHttpUrl("not-a-url"))
    }
}
