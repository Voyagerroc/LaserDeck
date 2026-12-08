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
 * - values/ (varsayilan / yedek dil, Ingilizce) ile values-en/ birebir ayni
 *   olmali: values-en yalnizca dil listesinde Ingilizce, Turkceden once gelen
 *   ama birinci dili desteklenmeyen cihazda Turkceye dusmeyi onlemek icin var.
 * - values-tr/ (Turkce) ayni anahtar kumesine sahip olmali (eksik ceviri =
 *   karisik dil).
 * - Bicim yer tutuculari (%1$s, %2$d ...) dillerde ayni olmali; aksi halde
 *   getString(...) calisma zamaninda cokebilir.
 * - Yedek dil gercekten Ingilizce olmali: values/ icinde Turkce harf yok,
 *   values-tr/ icinde var.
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
    fun englishDefaultAndValuesEnAreIdentical() {
        assertEquals(load("values"), load("values-en"))
    }

    @Test
    fun turkishHasExactlyTheSameKeys() {
        val en = load("values")
        val tr = load("values-tr")
        assertEquals("eksik TR: ${en.keys - tr.keys}, fazla TR: ${tr.keys - en.keys}", en.keys, tr.keys)
    }

    @Test
    fun placeholdersMatchAcrossLanguages() {
        val en = load("values")
        val tr = load("values-tr")
        val bad = en.keys.filter { placeholders(en.getValue(it)) != placeholders(tr[it].orEmpty()) }
        assertTrue("yer tutucu uyusmazligi: $bad", bad.isEmpty())
    }

    @Test
    fun fallbackLanguageIsEnglish() {
        val turkishLetters = Regex("[çğıöşüÇĞİÖŞÜ]")
        val leaked = load("values").filterValues { turkishLetters.containsMatchIn(it) }.keys
        assertTrue("values/ icinde Turkce metin: $leaked", leaked.isEmpty())
        assertEquals("BOŞTA", load("values-tr").getValue("status_idle"))
        assertEquals("IDLE", load("values").getValue("status_idle"))
    }
}
