package com.voyagerroc.laserdeck.ptt.files

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream

class TransferIntegrityTest {

    private fun hex(b: ByteArray) = b.joinToString("") { "%02x".format(it) }

    @Test
    fun `sha256 matches known vectors`() {
        assertEquals(
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            hex(TransferIntegrity.sha256(ByteArrayInputStream(ByteArray(0))))
        )
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            hex(TransferIntegrity.sha256(ByteArrayInputStream("abc".toByteArray())))
        )
    }

    @Test
    fun `streamed digest equals chunked incremental digest`() {
        // Gönderen akışı tek seferde, alan taraf parça parça özetler; ikisi aynı olmalı.
        val data = ByteArray(300_000) { (it * 31 + 7).toByte() }
        val whole = TransferIntegrity.sha256(ByteArrayInputStream(data))
        val md = TransferIntegrity.newDigest()
        data.toList().chunked(2048).forEach { md.update(it.toByteArray()) }
        assertTrue(TransferIntegrity.verify(whole, md.digest()))
    }

    @Test
    fun `single flipped bit is rejected`() {
        val data = ByteArray(4096) { it.toByte() }
        val expected = TransferIntegrity.sha256(ByteArrayInputStream(data))
        data[1234] = (data[1234].toInt() xor 0x01).toByte()
        val actual = TransferIntegrity.sha256(ByteArrayInputStream(data))
        assertFalse(TransferIntegrity.verify(expected, actual))
    }

    @Test
    fun `wrong digest length is rejected`() {
        val d = TransferIntegrity.sha256(ByteArrayInputStream("x".toByteArray()))
        assertFalse(TransferIntegrity.verify(d.copyOf(31), d.copyOf(31)))
        assertFalse(TransferIntegrity.verify(ByteArray(0), ByteArray(0)))
        assertTrue(TransferIntegrity.verify(d, d.copyOf()))
    }

    @Test
    fun `peer supplied names cannot escape the folder`() {
        assertEquals("_.._etc_passwd", TransferIntegrity.sanitizeName("/../etc/passwd"))
        assertEquals("x.jpg", TransferIntegrity.sanitizeName("..x.jpg"))
        assertEquals("foto.jpg", TransferIntegrity.sanitizeName(""))
        assertEquals("foto.jpg", TransferIntegrity.sanitizeName("..."))
        assertEquals(80, TransferIntegrity.sanitizeName("a".repeat(500)).length)
        assertEquals("f_t_.png", TransferIntegrity.sanitizeName("fötü.png").let { it })
    }
}
