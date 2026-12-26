package com.caiwuguan.data.importer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.nio.charset.Charset

class CsvDocumentReaderTest {

    @Test
    fun `parses quoted commas newlines and escaped quotes`() {
        val csv = "\"交易时间\",\"备注\"\r\n" +
            "\"2026-01-02 03:04:05\",\"第一行\n第二行,他说\"\"你好\"\"\"\r\n"

        val document = CsvDocumentReader.read(csv.byteInputStream()) { fields ->
            fields.firstOrNull() == "交易时间"
        }

        assertEquals(Charsets.UTF_8, document.charset)
        assertEquals(0, document.headerIndex)
        assertEquals(2, document.records.size)
        assertEquals("第一行\n第二行,他说\"你好\"", document.records[1].fields[1])
    }

    @Test
    fun `strips utf8 bom before header validation`() {
        val csv = "\uFEFF交易时间,交易对方\n2026-01-02 03:04:05,星巴克\n"

        val document = CsvDocumentReader.read(csv.toByteArray(Charsets.UTF_8).inputStream()) { fields ->
            fields.firstOrNull() == "交易时间"
        }

        assertEquals("交易时间", document.header.fields[0])
        assertEquals(Charsets.UTF_8, document.charset)
    }

    @Test
    fun `detects gbk using strict decoder and valid header`() {
        val csv = "交易时间,交易对方\n2026-01-02 03:04:05,星巴克\n"
        val gbk = Charset.forName("GBK")

        val document = CsvDocumentReader.read(csv.toByteArray(gbk).inputStream()) { fields ->
            fields.firstOrNull() == "交易时间"
        }

        assertEquals(gbk, document.charset)
        assertEquals("星巴克", document.records[1].fields[1])
    }

    @Test
    fun `rejects file without valid header`() {
        val error = assertThrows(CsvDocumentReader.CsvReadException::class.java) {
            CsvDocumentReader.read("甲,乙\n1,2\n".byteInputStream()) { fields ->
                fields.firstOrNull() == "交易时间"
            }
        }

        assertTrue(error.message.orEmpty().contains("表头"))
    }

    @Test
    fun `rejects malformed quoted record`() {
        val error = assertThrows(CsvDocumentReader.CsvReadException::class.java) {
            CsvDocumentReader.read("\uFEFF交易时间,备注\n2026-01-02 03:04:05,\"未闭合".byteInputStream()) { fields ->
                fields.firstOrNull() == "交易时间"
            }
        }

        assertTrue(error.message.orEmpty().contains("引号未闭合"))
    }

    @Test
    fun `rejects invalid utf8 bytes when bom declares utf8`() {
        val bytes = byteArrayOf(
            0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte(),
            'T'.code.toByte(), 0xC3.toByte(), 0x28.toByte()
        )

        val error = assertThrows(CsvDocumentReader.CsvReadException::class.java) {
            CsvDocumentReader.read(ByteArrayInputStream(bytes)) { true }
        }

        assertTrue(error.message.orEmpty().contains("UTF-8"))
    }

    @Test
    fun `rejects utf16 bom instead of silently misdecoding`() {
        val bytes = byteArrayOf(0xFF.toByte(), 0xFE.toByte(), 0x00, 0x00)

        val error = assertThrows(CsvDocumentReader.CsvReadException::class.java) {
            CsvDocumentReader.read(ByteArrayInputStream(bytes)) { true }
        }

        assertTrue(error.message.orEmpty().contains("仅支持 UTF-8"))
    }
}
