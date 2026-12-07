package com.voyagerroc.laserdeck.ptt.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Dil kaynaklarinin tutarliligi. Gradle birim testleri modul klasorunden
 * (android/app) calisir; dosyalar oradan okunur.
 *
 * - values/ (varsayilan, Turkce) ile values-tr/ birebir ayni olmali: values-tr
 *   yalnizca "Turkce + English" dil listeli cihazda Ingilizceye dusmeyi
 *   onlemek icin var.
 * - values-en/ ayni anahtar kumesine sahip olmali (eksik ceviri = karisik dil).
 * - Bicim yer tutuculari (%1$s, %2$d ...) dillerde ayni olmali; aksi halde
 *   getString(...) calisma zamaninda cokebilir.
 */
class StringResourcesTest {

    private fun load(dir: String): Map<String, String> {
        val f = File("src/main/res/$dir/strings.xml")
        assertTrue("bulunamadi: ${f.absolutePath}", f.isFile)
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(f)
        val nodes = doc.getElementsByTagName("string")
        return (0 until nodes.length).associate { i ->
            val e = nodes.item(i)
            e.attributes.getNamedItem("name").nodeValue to e.textContent
        }
    }

    private fun placeholders(s: String): List<String> =
        Regex("""%(\d+\$)?[sdf]""").findAll(s).map { it.value }.sorted().toList()

    @Test
    fun turkishDefaultAndValuesTrAreIdentical() {
        assertEquals(load("values"), load("values-tr"))
    }

    @Test
    fun englishHasExactlyTheSameKeys() {
        val tr = load("values")
        val en = load("values-en")
        assertEquals("eksik EN: ${tr.keys - en.keys}, fazla EN: ${en.keys - tr.keys}", tr.keys, en.keys)
    }

    @Test
    fun placeholdersMatchAcrossLanguages() {
        val tr = load("values")
        val en = load("values-en")
        val bad = tr.keys.filter { placeholders(tr.getValue(it)) != placeholders(en[it].orEmpty()) }
        assertTrue("yer tutucu uyusmazligi: $bad", bad.isEmpty())
    }
}
