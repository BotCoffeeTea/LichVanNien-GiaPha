package com.lichvannien.giapha.util

import org.junit.Assert.assertTrue
import org.junit.Test

class ExportUtilsTest {
    @Test
    fun buildPrintHtml_escapesTheDocumentTitle() {
        val html = ExportUtils.buildPrintHtml("Văn khấn <Tết> & Lễ", "<p>Nội dung</p>")
        assertTrue(html.contains("<title>Văn khấn &lt;Tết&gt; &amp; Lễ</title>"))
        assertTrue(html.contains("<body><p>Nội dung</p></body>"))
    }
}
