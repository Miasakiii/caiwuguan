package com.caiwuguan

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.caiwuguan.data.parser.AlipayParser
import com.caiwuguan.data.parser.BankAppParser
import com.caiwuguan.data.parser.ParseResult
import com.caiwuguan.data.parser.ParserRegistry
import com.caiwuguan.data.parser.WechatParser
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.model.PaymentSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotificationParsingTest {

    private lateinit var wechatParser: WechatParser
    private lateinit var alipayParser: AlipayParser
    private lateinit var bankAppParser: BankAppParser
    private lateinit var parserRegistry: ParserRegistry

    @Before
    fun setup() {
        wechatParser = WechatParser()
        alipayParser = AlipayParser()
        bankAppParser = BankAppParser()
        parserRegistry = ParserRegistry(wechatParser, alipayParser, bankAppParser)
    }

    @Test
    fun wechatPaymentNotification() {
        val result = wechatParser.parse(
            "你已成功向「星巴克」付款 ¥25.00",
            "com.tencent.mm"
        )

        assertTrue("应该成功解析", result is ParseResult.Success)
        val success = result as ParseResult.Success
        assertEquals(2500L, success.amount)
        assertEquals(BillType.EXPENSE, success.type)
        assertEquals("星巴克", success.merchant)
        assertEquals(Category.OTHER, success.category)
        assertEquals(PaymentSource.WECHAT, success.source)
    }

    @Test
    fun wechatStandaloneReceiptNotification() {
        val result = wechatParser.parse(
            "微信支付收款¥100.00",
            "com.tencent.mm"
        )

        assertTrue("单独收款通知应该成功解析", result is ParseResult.Success)
        val success = result as ParseResult.Success
        assertEquals(10000L, success.amount)
        assertEquals(BillType.INCOME, success.type)
        assertEquals("", success.merchant)
        assertEquals(Category.OTHER, success.category)
        assertEquals(PaymentSource.WECHAT, success.source)
    }

    @Test
    fun alipayConsumptionNotification() {
        val result = alipayParser.parse(
            "你有一笔消费¥38.50 美团外卖",
            "com.eg.android.AlipayGphone"
        )

        assertTrue("单独消费通知应该成功解析", result is ParseResult.Success)
        val success = result as ParseResult.Success
        assertEquals(3850L, success.amount)
        assertEquals(BillType.EXPENSE, success.type)
        assertEquals("美团外卖", success.merchant)
        assertEquals(Category.OTHER, success.category)
        assertEquals(PaymentSource.ALIPAY, success.source)
    }

    @Test
    fun alipayTransferNotification() {
        val result = alipayParser.parse(
            "你已成功转账¥200.00给张三",
            "com.eg.android.AlipayGphone"
        )

        assertTrue("应该成功解析", result is ParseResult.Success)
        val success = result as ParseResult.Success
        assertEquals(20000L, success.amount)
        assertEquals(BillType.EXPENSE, success.type)
        assertEquals(Category.TRANSFER, success.category)
        assertEquals(PaymentSource.ALIPAY, success.source)
    }

    @Test
    fun bankIcbcConsumption() {
        val result = bankAppParser.parse(
            "工商银行：您尾号1234的账户消费¥158.00，余额¥10000.00",
            "com.icbc"
        )

        assertTrue("应该成功解析", result is ParseResult.Success)
        val success = result as ParseResult.Success
        assertEquals(15800L, success.amount)
        assertEquals(BillType.EXPENSE, success.type)
        assertEquals(Category.OTHER, success.category)
        assertEquals(PaymentSource.BANK_ICBC, success.source)
    }

    @Test
    fun registryRoutesToWechat() {
        val result = parserRegistry.parse(
            "微信支付收款¥10.00",
            "com.tencent.mm"
        )

        assertTrue("应该路由到微信解析器", result is ParseResult.Success)
        assertEquals(BillType.INCOME, (result as ParseResult.Success).type)
    }

    @Test
    fun registryRoutesToAlipay() {
        val result = parserRegistry.parse(
            "你有一笔消费¥50.00",
            "com.eg.android.AlipayGphone"
        )

        assertTrue("应该路由到支付宝解析器", result is ParseResult.Success)
        assertEquals(BillType.EXPENSE, (result as ParseResult.Success).type)
    }

    @Test
    fun registryIgnoresUnknownApp() {
        val result = parserRegistry.parse(
            "some notification",
            "com.unknown.app"
        )

        assertTrue("未知应用应该被忽略", result is ParseResult.Ignore)
    }

    @Test
    fun ignoreNonPaymentNotification() {
        val result = wechatParser.parse(
            "你收到一条消息 ¥25.00",
            "com.tencent.mm"
        )

        assertTrue("非支付通知应该解析失败", result is ParseResult.Failure)
    }

    @Test
    fun handleEmptyAmount() {
        val result = wechatParser.parse(
            "微信支付",
            "com.tencent.mm"
        )

        assertTrue("无金额应该解析失败", result is ParseResult.Failure)
    }

    @Test
    fun handleZeroAmount() {
        val wechatResult = wechatParser.parse("微信支付¥0.00", "com.tencent.mm")
        val alipayResult = alipayParser.parse("消费¥0.00", "com.eg.android.AlipayGphone")

        assertTrue("微信零金额应返回 Success，由服务过滤", wechatResult is ParseResult.Success)
        assertEquals(0L, (wechatResult as ParseResult.Success).amount)
        assertTrue("支付宝零金额应返回 Success，由服务过滤", alipayResult is ParseResult.Success)
        assertEquals(0L, (alipayResult as ParseResult.Success).amount)
    }

    @Test
    fun specialInvestmentNotificationsRemainIgnored() {
        val wechatResult = wechatParser.parse("理财通收益到账 ¥1.20", "com.tencent.mm")
        val alipayResult = alipayParser.parse("余额宝收益到账 ¥0.50", "com.eg.android.AlipayGphone")

        assertTrue(wechatResult is ParseResult.Ignore)
        assertTrue(alipayResult is ParseResult.Ignore)
    }
}
