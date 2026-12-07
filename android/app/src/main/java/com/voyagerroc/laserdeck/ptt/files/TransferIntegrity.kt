package com.voyagerroc.laserdeck.ptt.files

import java.io.InputStream
import java.security.MessageDigest

/**
 * Fotoğraf aktarımının bütünlük kuralları. Saf işlevler: Android'e dokunmaz,
 * JVM testinde doğrudan sınanır (TransferIntegrityTest).
 *
 * Gönderen, dosyanın SHA-256 özetini teklifle birlikte yollar; alan taraf
 * gelen baytların özetini çıkarır ve ikisi BİREBİR aynı değilse dosyayı atar.
 */
object TransferIntegrity {

    const val DIGEST_BYTES = 32
    const val DEFAULT_NAME = "foto.jpg"
    private const val MAX_NAME = 80

    fun newDigest(): MessageDigest = MessageDigest.getInstance("SHA-256")

    /** Akışın tamamının SHA-256 özeti. Akışı kapatmaz. */
    fun sha256(input: InputStream): ByteArray {
        val md = newDigest()
        val buf = ByteArray(64 * 1024)
        while (true) {
            val n = input.read(buf)
            if (n <= 0) break
            md.update(buf, 0, n)
        }
        return md.digest()
    }

    /**
     * Alınan dosya kabul edilir mi: beklenen özet tam 32 bayt olmalı ve
     * hesaplananla sabit zamanlı karşılaştırmada eşleşmeli.
     */
    fun verify(expected: ByteArray, actual: ByteArray): Boolean =
        expected.size == DIGEST_BYTES && actual.size == DIGEST_BYTES &&
                MessageDigest.isEqual(expected, actual)

    /** Karşı taraftan gelen ad dosya sistemine yön veremesin. */
    fun sanitizeName(name: String): String =
        name.replace(Regex("[^A-Za-z0-9._-]"), "_")
            .trimStart('.')
            .take(MAX_NAME)
            .ifBlank { DEFAULT_NAME }
}
