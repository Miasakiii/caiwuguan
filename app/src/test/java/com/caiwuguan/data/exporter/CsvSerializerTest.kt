package com.caiwuguan.data.exporter

import com.caiwuguan.data.importer.CsvDocumentReader
import com.caiwuguan.domain.model.Bill
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.model.PaymentSource
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class CsvSerializerTest {

    @Test
    fun `empty export keeps header and trailing newline contract`() {
        assertEquals("交易时间,交易类型,分类,商户,金额(元),来源,备注\n", CsvSerializer.serialize(emptyList()))
    }

    @Test
    fun `serializes amount date source and escaped fields without changing format`() {
        val timestamp = 1718500000000L
        val date = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            .format(Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()))
        val bill = Bill(
            amount = 123456L,
            type = BillType.EXPENSE,
            category = Category.FOOD,
            merchant = "星巴克,\"A\"",
            description = "第一行\n第二行",
            source = PaymentSource.WECHAT,
            timestamp = timestamp
        )

        val expected = "交易时间,交易类型,分类,商户,金额(元),来源,备注\n" +
            "$date,支出,餐饮,\"星巴克,\"\"A\"\"\",1234.56,微信,\"第一行\n第二行\"\n"

        assertEquals(expected, CsvSerializer.serialize(listOf(bill)))
    }

    @Test
    fun `serialized multiline records can be read back by csv document reader`() {
        val bill = Bill(
            amount = 1L,
            type = BillType.INCOME,
            category = Category.OTHER,
            merchant = "张三",
            description = "第一行\r\n第二行",
            source = PaymentSource.ALIPAY,
            timestamp = 0L
        )
        val csv = CsvSerializer.serialize(listOf(bill))

        val document = CsvDocumentReader.read(csv.byteInputStream()) { fields ->
            fields.firstOrNull() == "交易时间"
        }

        assertEquals(2, document.records.size)
        assertEquals("0.01", document.records[1].fields[4])
        assertEquals("支付宝", document.records[1].fields[5])
        assertEquals("第一行\r\n第二行", document.records[1].fields[6])
    }

    @Test
    fun `escapeField doubles quotes and quotes carriage returns`() {
        assertEquals("\"a\rb\"", CsvSerializer.escapeField("a\rb"))
        assertEquals("\"a\"\"b\"", CsvSerializer.escapeField("a\"b"))
        assertEquals("plain", CsvSerializer.escapeField("plain"))
    }
}
