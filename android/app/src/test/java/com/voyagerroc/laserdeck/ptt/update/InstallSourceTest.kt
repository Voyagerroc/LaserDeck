package com.voyagerroc.laserdeck.ptt.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InstallSourceTest {

    @Test
    fun `play store install never self-updates`() {
        assertTrue(InstallSource.isFromPlay("com.android.vending"))
        assertFalse(InstallSource.allowsSelfUpdate("com.android.vending"))
    }

    @Test
    fun `sideload, adb and unknown installers may use the site updater`() {
        // Paket yükleyici (dosyadan kurulum), adb (null) ve başka mağazalar.
        listOf(null, "com.google.android.packageinstaller", "com.android.shell", "com.example.store")
            .forEach { installer ->
                assertFalse(InstallSource.isFromPlay(installer))
                assertTrue(InstallSource.allowsSelfUpdate(installer))
            }
    }

    @Test
    fun `match is exact, not prefix`() {
        assertFalse(InstallSource.isFromPlay("com.android.vending.fake"))
        assertFalse(InstallSource.isFromPlay("COM.ANDROID.VENDING"))
    }
}
