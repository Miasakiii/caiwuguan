package com.caiwuguan.data.importer

import com.caiwuguan.data.parser.CategoryClassifier
import com.caiwuguan.domain.model.Bill
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.model.Deduplicator
import com.caiwuguan.domain.model.DuplicateCheckResult
import com.caiwuguan.domain.model.PaymentSource
import com.caiwuguan.domain.repository.BillRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.nio.charset.Charset

class AlipayCsvImporterTest {

    private lateinit var billRepository: BillRepository
    private lateinit var deduplicator: Deduplicator
    private lateinit var importer: AlipayCsvImporter

    @Before
    fun setup() {
        billRepository = mockk()
        deduplicator = mockk()
        coEvery { deduplicator.check(any()) } returns DuplicateCheckResult.Unique()
        coEvery { billRepository.insertBill(any()) } returns 8L
        importer = AlipayCsvImporter(billRepository, CategoryClassifier(), deduplicator)
    }

    @Test
    fun `utf8 bom reordered header and quoted fields are imported`() = runTest {
        val header = "交易单号,金额,收/支,商品说明,交易对方,交易状态,交易分类,交易时间"
        val row = "\"ALI-1\",\"99.90\",支出,\"午餐\n套餐\",\"美团,外卖\",交易成功,餐饮美食,2026-01-02 03:04:05"
        val captured = slot<Bill>()
        coEvery { billRepository.insertBill(capture(captured)) } returns 8L

        val result = importer.import(
            alipayCsv(listOf(row), header = header, charset = Charsets.UTF_8, bom = true)
        )

        assertEquals(ImportResult.Success(1, 0, 0, 0), result)
        assertEquals(9990L, captured.captured.amount)
        assertEquals(BillType.EXPENSE, captured.captured.type)
        assertEquals(Category.FOOD, captured.captured.category)
        assertEquals("美团,外卖", captured.captured.merchant)
        assertEquals("午餐\n套餐", captured.captured.description)
        assertEquals(PaymentSource.ALIPAY, captured.captured.source)
        assertEquals("ALI-1", captured.captured.transactionId)
    }

    @Test
    fun `gbk file is detected and imported`() = runTest {
        val row = "2026-02-03 04:05:06,交通出行,滴滴,快车,支出,25.50,支付宝,交易成功,ALI-GBK,商家单号,备注"

        val result = importer.import(
            alipayCsv(listOf(row), charset = Charset.forName("GBK"))
        )

        assertEquals(ImportResult.Success(1, 0, 0, 0), result)
        val captured = slot<Bill>()
        coVerify(exactly = 1) { billRepository.insertBill(capture(captured)) }
        assertEquals(2550L, captured.captured.amount)
        assertEquals(Category.TRANSPORT, captured.captured.category)
        assertEquals("ALI-GBK", captured.captured.transactionId)
    }

    @Test
    fun `invalid rows fail while pending special and blank rows are skipped`() = runTest {
        val rows = listOf(
            "2026-03-04 05:06:07,餐饮美食,星巴克,咖啡,支出,12.00,支付宝,交易成功,ALI-OK,,",
            "不是日期,餐饮美食,星巴克,咖啡,支出,13.00,支付宝,交易成功,ALI-BAD-DATE,,",
            "2026-03-04 05:06:09,餐饮美食,星巴克,咖啡,支出,不是金额,支付宝,交易成功,ALI-BAD-AMOUNT,,",
            "2026-03-04 05:06:10,餐饮美食,星巴克,咖啡,支出,14.00,支付宝,待付款,ALI-PENDING,,",
            "2026-03-04 05:06:11,转账,张三,转账,支出,15.00,支付宝,交易成功,ALI-SPECIAL,,",
            ",,,,,,,"
        )

        val result = importer.import(alipayCsv(rows))

        assertEquals(ImportResult.Success(1, 0, 2, 3), result)
    }

    @Test
    fun `insert minus one is counted as duplicate`() = runTest {
        coEvery { billRepository.insertBill(any()) } returns -1L
        val row = "2026-04-05 06:07:08,餐饮美食,星巴克,咖啡,支出,16.00,支付宝,交易成功,ALI-IGNORED,,"

        val result = importer.import(alipayCsv(listOf(row)))

        assertEquals(ImportResult.Success(0, 1, 0, 0), result)
    }

    @Test
    fun `invalid header returns error`() = runTest {
        val result = importer.import("不是,支付宝,表头\n1,2,3\n".byteInputStream())

        assertTrue(result is ImportResult.Error)
    }

    private fun alipayCsv(
        rows: List<String>,
        header: String = "交易时间,交易分类,交易对方,商品说明,收/支,金额,收/付款方式,交易状态,交易单号,商家订单号,备注",
        charset: Charset = Charsets.UTF_8,
        bom: Boolean = false
    ): InputStream {
        val metadata = "合成支付宝说明\n合成账单信息\n"
        val csv = buildString {
            append(metadata)
            append(header)
            append('\n')
            rows.forEach {
                append(it)
                append('\n')
            }
        }
        val bytes = csv.toByteArray(charset)
        return if (bom) {
            ByteArrayInputStream(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) + bytes)
        } else {
            bytes.inputStream()
        }
    }
}
