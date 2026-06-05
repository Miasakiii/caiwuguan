package com.caiwuguan

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.caiwuguan.data.parser.AlipayParser
import com.caiwuguan.data.parser.BankAppParser
import com.caiwuguan.data.parser.CategoryClassifier
import com.caiwuguan.data.parser.ParseResult
import com.caiwuguan.data.parser.ParserRegistry
import com.caiwuguan.data.parser.WechatParser
import com.caiwuguan.util.AmountExtractor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 通知解析端到端测试
 * 测试各解析器的解析正确性
 */
@RunWith(AndroidJUnit4::class)
class NotificationParsingTest {

    private lateinit var wechatParser: WechatParser
    private lateinit var alipayParser: AlipayParser
    private lateinit var bankAppParser: BankAppParser
    private lateinit var categoryClassifier: CategoryClassifier
    private lateinit var parserRegistry: ParserRegistry

    @Before
    fun setup() {
        categoryClassifier = CategoryClassifier()
        wechatParser = WechatParser(categoryClassifier)
        alipayParser = AlipayParser(categoryClassifier)
        bankAppParser = BankAppParser(categoryClassifier)
        parserRegistry = ParserRegistry(wechatParser, alipayParser, bankAppParser)
    }

    // ========== 微信支付测试 ==========

    @Test
    fun wechatPaymentNotification() {
        val result = wechatParser.parse(
            "微信支付",
            "微信支付收款¥25.00"
        )

        assertTrue("应该成功解析", result is ParseResult.Success)
        val success = result as ParseResult.Success
        assertEquals(2500L, success.bill.amount)
        assertTrue("应该是支出", success.bill.isExpense)
    }

    @Test
    fun wechatReceiptNotification() {
        val result = wechatParser.parse(
            "微信支付",
            "你已成功收款¥100.00"
        )

        assertTrue("应该成功解析", result is ParseResult.Success)
        val success = result as ParseResult.Success
        assertEquals(10000L, success.bill.amount)
        assertTrue("应该是收入", !success.bill.isExpense)
    }

    // ========== 支付宝测试 ==========

    @Test
    fun alipayPaymentNotification() {
        val result = alipayParser.parse(
            "支付宝",
            "你有一笔消费¥38.50 美团外卖"
        )

        assertTrue("应该成功解析", result is ParseResult.Success)
        val success = result as ParseResult.Success
        assertEquals(3850L, success.bill.amount)
    }

    @Test
    fun alipayTransferNotification() {
        val result = alipayParser.parse(
            "支付宝",
            "你已成功转账¥200.00给张三"
        )

        assertTrue("应该成功解析", result is ParseResult.Success)
        val success = result as ParseResult.Success
        assertEquals(20000L, success.bill.amount)
    }

    // ========== 银行 App 测试 ==========

    @Test
    fun bankIcbcConsumption() {
        val result = bankAppParser.parse(
            "com.icbc",
            "工商银行：您尾号1234的账户消费¥158.00，余额¥10000.00"
        )

        assertTrue("应该成功解析", result is ParseResult.Success)
        val success = result as ParseResult.Success
        assertEquals(15800L, success.bill.amount)
    }

    // ========== 分类器测试 ==========

    @Test
    fun classifyRestaurants() {
        assertEquals("餐饮", categoryClassifier.classify("星巴克").category)
        assertEquals("餐饮", categoryClassifier.classify("肯德基").category)
        assertEquals("餐饮", categoryClassifier.classify("美团外卖").category)
    }

    @Test
    fun classifyTransport() {
        assertEquals("交通", categoryClassifier.classify("滴滴出行").category)
        assertEquals("交通", categoryClassifier.classify("中国铁路").category)
    }

    @Test
    fun classifyShopping() {
        assertEquals("购物", categoryClassifier.classify("淘宝").category)
        assertEquals("购物", categoryClassifier.classify("京东").category)
    }

    // ========== 注册表路由测试 ==========

    @Test
    fun registryRoutesToWechat() {
        val result = parserRegistry.parse(
            "com.tencent.mm",
            "微信支付收款¥10.00"
        )

        assertTrue("应该路由到微信解析器", result is ParseResult.Success)
    }

    @Test
    fun registryRoutesToAlipay() {
        val result = parserRegistry.parse(
            "com.eg.android.AlipayGphone",
            "你有一笔消费¥50.00"
        )

        assertTrue("应该路由到支付宝解析器", result is ParseResult.Success)
    }

    @Test
    fun registryIgnoresUnknownApp() {
        val result = parserRegistry.parse(
            "com.unknown.app",
            "some notification"
        )

        assertTrue("未知应用应该被忽略", result is ParseResult.Ignore)
    }

    // ========== 边界情况测试 ==========

    @Test
    fun ignoreNonPaymentNotification() {
        val result = wechatParser.parse(
            "微信",
            "你收到一条消息"
        )

        assertTrue("非支付通知应该被忽略", result is ParseResult.Ignore)
    }

    @Test
    fun handleEmptyAmount() {
        val result = wechatParser.parse(
            "微信支付",
            "微信支付"
        )

        assertTrue("无金额应该被忽略", result is ParseResult.Ignore)
    }

    @Test
    fun handleZeroAmount() {
        val result = wechatParser.parse(
            "微信支付",
            "微信支付¥0.00"
        )

        assertTrue("零金额应该被忽略", result is ParseResult.Ignore)
    }
}
