package com.example

import com.example.core.AppUpdateManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateManagerTest {

    @Test
    fun normalizeRepoSlug_handlesFullUrlAndPlainSlug() {
        assertEquals("owner/hedi-bank", AppUpdateManager.normalizeRepoSlug("owner/hedi-bank"))
        assertEquals("owner/hedi-bank", AppUpdateManager.normalizeRepoSlug("https://github.com/owner/hedi-bank"))
        assertEquals("owner/hedi-bank", AppUpdateManager.normalizeRepoSlug("https://github.com/owner/hedi-bank.git/"))
        assertEquals("", AppUpdateManager.normalizeRepoSlug("just-a-word"))
        assertEquals("", AppUpdateManager.normalizeRepoSlug("   "))
    }

    @Test
    fun isNewerVersion_comparesNumericSegmentsAccurately() {
        assertTrue(AppUpdateManager.isNewerVersion("v1.1", "1.0"))
        assertTrue(AppUpdateManager.isNewerVersion("v1.0.1", "1.0"))
        assertTrue(AppUpdateManager.isNewerVersion("v2.0.0", "1.9.9"))
        assertFalse(AppUpdateManager.isNewerVersion("v1.0", "1.0"))
        assertFalse(AppUpdateManager.isNewerVersion("v1.0.0", "1.0"))
        assertFalse(AppUpdateManager.isNewerVersion("v0.9", "1.0"))
        assertFalse(AppUpdateManager.isNewerVersion("beta", "1.0"))
    }
}
