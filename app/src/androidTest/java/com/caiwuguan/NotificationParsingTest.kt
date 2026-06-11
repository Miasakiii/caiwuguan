package com.caiwuguan

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.caiwuguan.data.parser.AlipayParser
import com.caiwuguan.data.parser.BankAppParser
import com.caiwuguan.data.parser.CategoryClassifier
import com.caiwuguan.data.parser.ParseResult
import com.caiwuguan.data.parser.ParserRegistry
import com.caiwuguan.data.parser.WechatParser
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
            "微信支付收款¥25.00",
            "com.tencent.mm"
        )

        assertTrue("应该成功解析", result is ParseResult.Success)
        val success = result as ParseResult.Success
        assertEquals(2500L, success.amount)
    }

    @Test
    fun wechatReceiptNotification() {
        val result = wechatParser.parse(
            "你已成功收款¥100.00",
            "com.tencent.mm"
        )

        assertTrue("应该成功解析", result is ParseResult.Success)
        val success = result as ParseResult.Success
        assertEquals(10000L, success.amount)
    }

    @Test
    fun alipayPaymentNotification() {
        val result = alipayParser.parse(
            "你有一笔消费¥38.50 美团外卖",
            "com.eg.android.AlipayGphone"
        )

        assertTrue("应该成功解析", result is ParseResult.Success)
        val success = result as ParseResult.Success
        assertEquals(3850L, success.amount)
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
    }

    @Test
    fun registryRoutesToWechat() {
        val result = parserRegistry.parse(
            "微信支付收款¥10.00",
            "com.tencent.mm"
        )

        assertTrue("应该路由到微信解析器", result is ParseResult.Success)
    }

    @Test
    fun registryRoutesToAlipay() {
        val result = parserRegistry.parse(
            "你有一笔消费¥50.00",
            "com.eg.android.AlipayGphone"
        )

        assertTrue("应该路由到支付宝解析器", result is ParseResult.Success)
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
            "你收到一条消息",
            "com.tencent.mm"
        )

        assertTrue("非支付通知应该被忽略", result is ParseResult.Ignore)
    }

    @Test
    fun handleEmptyAmount() {
        val result = wechatParser.parse(
            "微信支付",
            "com.tencent.mm"
        )

        assertTrue("无金额应该被忽略", result is ParseResult.Failure)
    }

    @Test
    fun handleZeroAmount() {
        val result = wechatParser.parse(
            "微信支付¥0.00",
            "com.tencent.mm"
        )

        assertTrue("零金额应该被忽略", result is ParseResult.Ignore)
    }
}
