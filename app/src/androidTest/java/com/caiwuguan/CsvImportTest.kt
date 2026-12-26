package com.caiwuguan

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.caiwuguan.data.db.dao.BillDao
import com.caiwuguan.data.db.database.AppDatabase
import com.caiwuguan.data.importer.AlipayCsvImporter
import com.caiwuguan.data.importer.ImportResult
import com.caiwuguan.data.importer.WechatCsvImporter
import com.caiwuguan.data.parser.CategoryClassifier
import com.caiwuguan.data.repository.BillRepositoryImpl
import com.caiwuguan.data.repository.DeduplicationRepositoryImpl
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.model.Deduplicator
import com.caiwuguan.domain.model.PaymentSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.nio.charset.Charset

@RunWith(AndroidJUnit4::class)
class CsvImportTest {

    private lateinit var database: AppDatabase
    private lateinit var billDao: BillDao
    private lateinit var wechatImporter: WechatCsvImporter
    private lateinit var alipayImporter: AlipayCsvImporter

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        billDao = database.billDao()
        val categoryClassifier = CategoryClassifier()
        val deduplicator = Deduplicator(DeduplicationRepositoryImpl(billDao))
        val billRepository = BillRepositoryImpl(billDao)
        wechatImporter = WechatCsvImporter(billRepository, categoryClassifier, deduplicator)
        alipayImporter = AlipayCsvImporter(billRepository, categoryClassifier, deduplicator)
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun wechatImporterHandlesUtf8BomAndPersistsTransactionId() = runTest {
        val row = "2026-01-02 03:04:05,商户消费,星巴克,拿铁,支出,32.50,零钱,支付成功,WX-UTF8-1,商户单号,备注"

        val result = wechatImporter.import(
            wechatCsv(listOf(row), charset = Charsets.UTF_8, bom = true)
        )

        assertEquals(ImportResult.Success(1, 0, 0, 0), result)
        val stored = billDao.findByTransactionId("WECHAT", "WX-UTF8-1")
        assertNotNull(stored)
        assertEquals(3250L, stored!!.amount)
        assertEquals(BillType.EXPENSE.name, stored.type)
        assertEquals(Category.FOOD.name, stored.category)
        assertEquals("星巴克", stored.merchant)
        assertEquals(PaymentSource.WECHAT.name, stored.source)
    }

    @Test
    fun wechatImporterHandlesGbk() = runTest {
        val row = "2026-02-03 04:05:06,商户消费,肯德基,套餐,支出,38.50,零钱,支付成功,WX-GBK-1,商户单号,备注"

        val result = wechatImporter.import(
            wechatCsv(listOf(row), charset = Charset.forName("GBK"))
        )

        assertEquals(ImportResult.Success(1, 0, 0, 0), result)
        val stored = billDao.findByTransactionId("WECHAT", "WX-GBK-1")
        assertNotNull(stored)
        assertEquals(3850L, stored!!.amount)
        assertEquals(Category.FOOD.name, stored.category)
    }

    @Test
    fun alipayImporterHandlesUtf8AndGbk() = runTest {
        val utf8Row = "2026-03-04 05:06:07,交通出行,滴滴,快车,支出,25.50,支付宝,交易成功,ALI-UTF8-1,商家单号,备注"
        val gbkRow = "2026-03-04 05:06:08,餐饮美食,肯德基,套餐,支出,45.00,支付宝,交易成功,ALI-GBK-1,商家单号,备注"

        val utf8Result = alipayImporter.import(
            alipayCsv(listOf(utf8Row), charset = Charsets.UTF_8, bom = true)
        )
        val gbkResult = alipayImporter.import(
            alipayCsv(listOf(gbkRow), charset = Charset.forName("GBK"))
        )

        assertEquals(ImportResult.Success(1, 0, 0, 0), utf8Result)
        assertEquals(ImportResult.Success(1, 0, 0, 0), gbkResult)
        assertEquals(
            Category.TRANSPORT.name,
            billDao.findByTransactionId("ALIPAY", "ALI-UTF8-1")!!.category
        )
        assertEquals(
            Category.FOOD.name,
            billDao.findByTransactionId("ALIPAY", "ALI-GBK-1")!!.category
        )
        assertEquals(2, billDao.getAllBills().first().size)
    }

    @Test
    fun repeatedImportCountsExactDuplicateAndKeepsOneBill() = runTest {
        val row = "2026-04-05 06:07:08,商户消费,星巴克,咖啡,支出,16.00,零钱,支付成功,WX-REPEAT-1,商户单号,备注"
        val csv = wechatCsv(listOf(row)).readBytes()

        val first = wechatImporter.import(csv.inputStream())
        val second = wechatImporter.import(csv.inputStream())

        assertEquals(ImportResult.Success(1, 0, 0, 0), first)
        assertEquals(ImportResult.Success(0, 1, 0, 0), second)
        assertEquals(1, billDao.getAllBills().first().size)
    }

    @Test
    fun failedAndSkippedRowsAreCountedSeparately() = runTest {
        val rows = listOf(
            "2026-05-06 07:08:09,商户消费,星巴克,咖啡,支出,12.00,零钱,支付成功,WX-OK,,",
            "不是日期,商户消费,星巴克,咖啡,支出,13.00,零钱,支付成功,WX-BAD-DATE,,",
            "2026-05-06 07:08:11,商户消费,星巴克,咖啡,支出,不是金额,零钱,支付成功,WX-BAD-AMOUNT,,",
            "2026-05-06 07:08:12,商户消费,星巴克,咖啡,支出,14.00,零钱,待支付,WX-PENDING,,",
            "2026-05-06 07:08:13,零钱提现,零钱,提现,支出,15.00,零钱,支付成功,WX-SPECIAL,,",
            ",,,,,,,,"
        )

        val result = wechatImporter.import(wechatCsv(rows))

        assertEquals(ImportResult.Success(1, 0, 2, 3), result)
        assertEquals(1, billDao.getAllBills().first().size)
    }

    private fun wechatCsv(
        rows: List<String>,
        charset: Charset = Charsets.UTF_8,
        bom: Boolean = false
    ): InputStream {
        val metadata = (1..16).joinToString("") { "合成微信元数据-$it\n" }
        val csv = buildString {
            append(metadata)
            append("交易时间,交易类型,交易对方,商品,收/支,金额(元),支付方式,当前状态,交易单号,商户单号,备注")
            append('\n')
            rows.forEach {
                append(it)
                append('\n')
            }
        }
        return withBom(csv.toByteArray(charset), bom)
    }

    private fun alipayCsv(
        rows: List<String>,
        charset: Charset = Charsets.UTF_8,
        bom: Boolean = false
    ): InputStream {
        val csv = buildString {
            append("合成支付宝说明\n")
            append("合成账单信息\n")
            append("交易时间,交易分类,交易对方,商品说明,收/支,金额,收/付款方式,交易状态,交易单号,商家订单号,备注")
            append('\n')
            rows.forEach {
                append(it)
                append('\n')
            }
        }
        return withBom(csv.toByteArray(charset), bom)
    }

    private fun withBom(bytes: ByteArray, bom: Boolean): InputStream =
        if (bom) {
            ByteArrayInputStream(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) + bytes)
        } else {
            bytes.inputStream()
        }
}
