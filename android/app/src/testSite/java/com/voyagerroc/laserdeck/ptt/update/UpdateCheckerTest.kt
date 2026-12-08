package com.voyagerroc.laserdeck.ptt.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Yalnızca site dağıtımında derlenir: UpdateChecker play flavor'da yoktur. */
class UpdateCheckerTest {

    private val origin = UpdateChecker.ORIGIN

    private fun body(code: Int, apk: String = "${origin}laserdeck-ptt-2.1.1.apk", name: String = "2.1.1") =
        """{"versionCode": $code, "versionName": "$name", "apk": "$apk", "notes": "n"}"""

    @Test
    fun `newer version from our origin is offered`() {
        val u = UpdateChecker.parse(body(15), currentCode = 14, dismissedCode = -1)
        assertNotNull(u)
        assertEquals(15, u!!.versionCode)
        assertEquals("2.1.1", u.versionName)
        assertEquals("n", u.notes)
    }

    @Test
    fun `same or older version is not offered`() {
        assertNull(UpdateChecker.parse(body(15), currentCode = 15, dismissedCode = -1))
        assertNull(UpdateChecker.parse(body(14), currentCode = 15, dismissedCode = -1))
    }

    @Test
    fun `dismissed version is not offered again`() {
        assertNull(UpdateChecker.parse(body(16), currentCode = 15, dismissedCode = 16))
        assertNotNull(UpdateChecker.parse(body(17), currentCode = 15, dismissedCode = 16))
    }

    @Test
    fun `foreign or malformed apk url is rejected`() {
        assertNull(UpdateChecker.parse(body(16, apk = "https://evil.example/x.apk"), 15, -1))
        assertNull(UpdateChecker.parse(body(16, apk = "http://laserdeck-ptt.voyagerroc.workers.dev/x.apk"), 15, -1))
        assertNull(UpdateChecker.parse(body(16, apk = "${origin}../x.apk"), 15, -1))
        assertNull(UpdateChecker.parse(body(16, apk = "${origin}index.html"), 15, -1))
        // Alt alan adı hilesi: köken önek olarak eşleşmeli, eğik çizgiyle bitmeli.
        assertNull(
            UpdateChecker.parse(body(16, apk = "https://laserdeck-ptt.voyagerroc.workers.dev.evil.example/x.apk"), 15, -1)
        )
    }

    @Test
    fun `broken json or missing fields yield null`() {
        assertNull(UpdateChecker.parse("not json", 1, -1))
        assertNull(UpdateChecker.parse("""{"versionCode": 99}""", 1, -1))
        assertNull(UpdateChecker.parse("""{"versionCode": "x", "versionName": "a", "apk": "b"}""", 1, -1))
        assertNull(UpdateChecker.parse("", 1, -1))
    }

    @Test
    fun `oversized body is rejected`() {
        val huge = body(16).dropLast(1) + ", \"pad\": \"" + "x".repeat(UpdateChecker.MAX_BYTES) + "\"}"
        assertNull(UpdateChecker.parse(huge, 15, -1))
    }

    @Test
    fun `version compare is strict`() {
        assertTrue(UpdateChecker.isNewer(15, 14))
        assertFalse(UpdateChecker.isNewer(14, 14))
        assertFalse(UpdateChecker.isNewer(13, 14))
        // Okunamayan sürüm Int.MAX_VALUE kabul edilir: hiçbir şey önerilmez.
        assertFalse(UpdateChecker.isNewer(Int.MAX_VALUE, Int.MAX_VALUE))
    }

    @Test
    fun `check interval is respected`() {
        assertFalse(UpdateChecker.dueForCheck(now = 1000L, lastCheck = 1000L))
        assertTrue(UpdateChecker.dueForCheck(now = UpdateChecker.CHECK_INTERVAL_MS + 1, lastCheck = 0L))
    }
}
