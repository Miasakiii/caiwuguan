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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.nio.charset.Charset

class WechatCsvImporterTest {

    private lateinit var billRepository: BillRepository
    private lateinit var deduplicator: Deduplicator
    private lateinit var importer: WechatCsvImporter

    @Before
    fun setup() {
        billRepository = mockk()
        deduplicator = mockk()
        coEvery { deduplicator.check(any()) } returns DuplicateCheckResult.Unique()
        coEvery { billRepository.insertBill(any()) } returns 7L
        importer = WechatCsvImporter(billRepository, CategoryClassifier(), deduplicator)
    }

    @Test
    fun `utf8 bom reordered header and quoted fields are imported`() = runTest {
        val header = "交易单号,金额（元）,收/支,商品,交易对方,当前状态,交易类型,交易时间"
        val row = "\"TXN-1\",\"1,234.56\",支出,\"拿铁\n中杯\",\"星巴克,浦东店\",支付成功,商户消费,2026-01-02 03:04:05"
        val captured = slot<Bill>()
        coEvery { billRepository.insertBill(capture(captured)) } returns 7L

        val result = importer.import(
            wechatCsv(listOf(row), header = header, charset = Charsets.UTF_8, bom = true)
        )

        assertEquals(ImportResult.Success(1, 0, 0, 0), result)
        assertEquals(123456L, captured.captured.amount)
        assertEquals(BillType.EXPENSE, captured.captured.type)
        assertEquals(Category.FOOD, captured.captured.category)
        assertEquals("星巴克,浦东店", captured.captured.merchant)
        assertEquals("拿铁\n中杯", captured.captured.description)
        assertEquals(PaymentSource.WECHAT, captured.captured.source)
        assertEquals("TXN-1", captured.captured.transactionId)
    }

    @Test
    fun `gbk file is detected and imported`() = runTest {
        val row = "2026-02-03 04:05:06,商户消费,肯德基,套餐,支出,38.50,零钱,支付成功,TXN-GBK,商家单号,备注"

        val result = importer.import(
            wechatCsv(listOf(row), charset = Charset.forName("GBK"))
        )

        assertEquals(ImportResult.Success(1, 0, 0, 0), result)
        val captured = slot<Bill>()
        coVerify(exactly = 1) { billRepository.insertBill(capture(captured)) }
        assertEquals(3850L, captured.captured.amount)
        assertEquals(Category.FOOD, captured.captured.category)
        assertEquals("TXN-GBK", captured.captured.transactionId)
    }

    @Test
    fun `invalid rows fail while pending special and blank rows are skipped`() = runTest {
        val rows = listOf(
            "2026-03-04 05:06:07,商户消费,星巴克,咖啡,支出,12.00,零钱,支付成功,TXN-OK,,",
            "不是日期,商户消费,星巴克,咖啡,支出,13.00,零钱,支付成功,TXN-BAD-DATE,,",
            "2026-03-04 05:06:09,商户消费,星巴克,咖啡,支出,不是金额,零钱,支付成功,TXN-BAD-AMOUNT,,",
            "2026-03-04 05:06:10,商户消费,星巴克,咖啡,支出,14.00,零钱,待支付,TXN-PENDING,,",
            "2026-03-04 05:06:11,零钱提现,零钱,提现,支出,15.00,零钱,支付成功,TXN-SPECIAL,,",
            ",,,,,,,,"
        )

        val result = importer.import(wechatCsv(rows))

        assertEquals(ImportResult.Success(1, 0, 2, 3), result)
    }

    @Test
    fun `insert minus one is counted as duplicate`() = runTest {
        coEvery { billRepository.insertBill(any()) } returns -1L
        val row = "2026-04-05 06:07:08,商户消费,星巴克,咖啡,支出,16.00,零钱,支付成功,TXN-IGNORED,,"

        val result = importer.import(wechatCsv(listOf(row)))

        assertEquals(ImportResult.Success(0, 1, 0, 0), result)
    }

    @Test
    fun `deduplicator duplicate does not call insert`() = runTest {
        coEvery { deduplicator.check(any()) } returns DuplicateCheckResult.Duplicate(
            DuplicateCheckResult.MatchType.EXACT,
            9L
        )
        val row = "2026-04-05 06:07:08,商户消费,星巴克,咖啡,支出,16.00,零钱,支付成功,TXN-DUP,,"

        val result = importer.import(wechatCsv(listOf(row)))

        assertEquals(ImportResult.Success(0, 1, 0, 0), result)
        coVerify(exactly = 0) { billRepository.insertBill(any()) }
    }

    @Test
    fun `cancellation exception is rethrown`() = runTest {
        coEvery { billRepository.insertBill(any()) } throws CancellationException("cancelled")
        val row = "2026-04-05 06:07:08,商户消费,星巴克,咖啡,支出,16.00,零钱,支付成功,TXN-CANCEL,,"

        val thrown = runCatching { importer.import(wechatCsv(listOf(row))) }.exceptionOrNull()

        assertTrue(thrown is CancellationException)
    }

    @Test
    fun `invalid header returns error`() = runTest {
        val result = importer.import("不是,微信,表头\n1,2,3\n".byteInputStream())

        assertTrue(result is ImportResult.Error)
    }

    private fun wechatCsv(
        rows: List<String>,
        header: String = "交易时间,交易类型,交易对方,商品,收/支,金额(元),支付方式,当前状态,交易单号,商户单号,备注",
        charset: Charset = Charsets.UTF_8,
        bom: Boolean = false
    ): InputStream {
        val metadata = (1..16).joinToString("") { "合成元数据-$it\n" }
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
