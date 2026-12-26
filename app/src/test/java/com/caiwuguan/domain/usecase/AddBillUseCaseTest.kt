package com.caiwuguan.domain.usecase

import com.caiwuguan.ai.AiHelper
import com.caiwuguan.data.parser.ParseResult
import com.caiwuguan.domain.model.Bill
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.model.Deduplicator
import com.caiwuguan.domain.model.DuplicateCheckResult
import com.caiwuguan.domain.model.MerchantCategory
import com.caiwuguan.domain.model.PaymentSource
import com.caiwuguan.domain.repository.BillRepository
import com.caiwuguan.domain.repository.MerchantCategoryRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class AddBillUseCaseTest {

    private lateinit var billRepository: BillRepository
    private lateinit var merchantCategoryRepository: MerchantCategoryRepository
    private lateinit var aiHelper: AiHelper
    private lateinit var deduplicator: Deduplicator
    private lateinit var useCase: AddBillUseCase

    @Before
    fun setup() {
        billRepository = mockk(relaxed = true)
        merchantCategoryRepository = mockk(relaxed = true)
        aiHelper = mockk(relaxed = true)
        deduplicator = mockk(relaxed = true)
        useCase = AddBillUseCase(
            billRepository = billRepository,
            merchantCategoryRepository = merchantCategoryRepository,
            aiHelper = aiHelper,
            deduplicator = deduplicator
        )
    }

    // ========== executeFromParse ==========

    @Test
    fun `executeFromParse inserts bill when unique`() = runTest {
        // Arrange
        val parseResult = ParseResult.Success(
            amount = 3200L,
            type = BillType.EXPENSE,
            merchant = "星巴克",
            source = PaymentSource.WECHAT,
            transactionId = "TXN001"
        )
        coEvery { deduplicator.check(any()) } returns DuplicateCheckResult.Unique("无重复")
        coEvery { merchantCategoryRepository.getFavoriteCategory("星巴克") } returns "FOOD"
        coEvery { billRepository.insertBill(any()) } returns 1L

        // Act
        val result = useCase.executeFromParse(parseResult, "微信支付¥32.00", "com.tencent.mm")

        // Assert
        assertTrue(result is AddBillResult.Success)
        assertEquals(1L, (result as AddBillResult.Success).billId)
        coVerify { billRepository.insertBill(match { it.amount == 3200L && it.merchant == "星巴克" }) }
    }

    @Test
    fun `executeFromParse returns duplicate when duplicate detected`() = runTest {
        // Arrange
        val parseResult = ParseResult.Success(
            amount = 1000L,
            type = BillType.EXPENSE,
            merchant = "肯德基",
            source = PaymentSource.WECHAT
        )
        coEvery { deduplicator.check(any()) } returns DuplicateCheckResult.Duplicate(
            DuplicateCheckResult.MatchType.EXACT, existingBillId = 42L
        )

        // Act
        val result = useCase.executeFromParse(parseResult, "微信支付¥10.00", "com.tencent.mm")

        // Assert
        assertTrue(result is AddBillResult.Duplicate)
        assertEquals(42L, (result as AddBillResult.Duplicate).existingBillId)
        coVerify(exactly = 0) { billRepository.insertBill(any()) }
    }

    @Test
    fun `executeFromParse learns new merchant category from AI`() = runTest {
        // Arrange
        val parseResult = ParseResult.Success(
            amount = 5000L,
            type = BillType.EXPENSE,
            merchant = "未知商户ABC",
            source = PaymentSource.ALIPAY
        )
        coEvery { deduplicator.check(any()) } returns DuplicateCheckResult.Unique("无重复")
        coEvery { merchantCategoryRepository.getFavoriteCategory("未知商户ABC") } returns null
        every { aiHelper.suggestCategory("未知商户ABC") } returns Category.SHOPPING
        coEvery { merchantCategoryRepository.insert(any()) } returns 1L
        coEvery { billRepository.insertBill(any()) } returns 1L

        // Act
        val result = useCase.executeFromParse(parseResult, "支付宝消费¥50.00", "com.eg.android.AlipayGphone")

        // Assert
        assertTrue(result is AddBillResult.Success)
        verify { aiHelper.suggestCategory("未知商户ABC") }
        coVerify {
            merchantCategoryRepository.insert(match {
                it.merchant == "未知商户ABC" && it.category == Category.SHOPPING
            })
        }
    }

    @Test
    fun `executeFromParse uses existing merchant category without calling AI`() = runTest {
        // Arrange
        val parseResult = ParseResult.Success(
            amount = 2500L,
            type = BillType.EXPENSE,
            merchant = "星巴克",
            source = PaymentSource.WECHAT
        )
        coEvery { deduplicator.check(any()) } returns DuplicateCheckResult.Unique("无重复")
        coEvery { merchantCategoryRepository.getFavoriteCategory("星巴克") } returns "FOOD"
        coEvery { billRepository.insertBill(any()) } returns 1L

        // Act
        useCase.executeFromParse(parseResult, "微信支付¥25.00", "com.tencent.mm")

        // Assert
        verify(exactly = 0) { aiHelper.suggestCategory(any()) }
        coVerify { billRepository.insertBill(match { it.category == Category.FOOD }) }
    }

    @Test
    fun `executeFromParse defaults to OTHER when merchant is blank`() = runTest {
        // Arrange
        val parseResult = ParseResult.Success(
            amount = 1000L,
            type = BillType.EXPENSE,
            merchant = "",
            source = PaymentSource.WECHAT
        )
        coEvery { deduplicator.check(any()) } returns DuplicateCheckResult.Unique("无重复")
        coEvery { billRepository.insertBill(any()) } returns 1L

        // Act
        val result = useCase.executeFromParse(parseResult, "微信支付¥10.00", "com.tencent.mm")

        // Assert
        assertTrue(result is AddBillResult.Success)
        coVerify { billRepository.insertBill(match { it.category == Category.OTHER }) }
    }

    @Test
    fun `executeFromParse preserves parsed category when merchant is blank`() = runTest {
        // Arrange
        val parseResult = ParseResult.Success(
            amount = 800000L,
            type = BillType.INCOME,
            category = Category.SALARY,
            merchant = "",
            source = PaymentSource.BANK_ICBC
        )
        coEvery { deduplicator.check(any()) } returns DuplicateCheckResult.Unique("无重复")
        coEvery { billRepository.insertBill(any()) } returns 1L

        // Act
        val result = useCase.executeFromParse(parseResult, "工资入账8000.00", "com.icbc")

        // Assert
        assertTrue(result is AddBillResult.Success)
        coVerify {
            billRepository.insertBill(match {
                it.category == Category.SALARY && it.type == BillType.INCOME
            })
        }
    }

    @Test
    fun `executeFromParse prefers parsed non-OTHER category before rule engine`() = runTest {
        // Arrange
        val parseResult = ParseResult.Success(
            amount = 20000L,
            type = BillType.INCOME,
            category = Category.RED_PACKET,
            merchant = "张三",
            source = PaymentSource.WECHAT
        )
        coEvery { deduplicator.check(any()) } returns DuplicateCheckResult.Unique("无重复")
        coEvery { merchantCategoryRepository.getFavoriteCategory("张三") } returns null
        coEvery { merchantCategoryRepository.insert(any()) } returns 1L
        coEvery { billRepository.insertBill(any()) } returns 2L

        // Act
        val result = useCase.executeFromParse(parseResult, "收到张三的红包200.00", "com.tencent.mm")

        // Assert
        assertTrue(result is AddBillResult.Success)
        verify(exactly = 0) { aiHelper.suggestCategory(any()) }
        coVerify {
            billRepository.insertBill(match { it.category == Category.RED_PACKET })
        }
    }

    @Test
    fun `executeFromParse marks bill as auto recorded`() = runTest {
        // Arrange
        val parseResult = ParseResult.Success(
            amount = 1000L,
            type = BillType.EXPENSE,
            merchant = "测试",
            source = PaymentSource.WECHAT
        )
        coEvery { deduplicator.check(any()) } returns DuplicateCheckResult.Unique("无重复")
        coEvery { merchantCategoryRepository.getFavoriteCategory(any()) } returns null
        every { aiHelper.suggestCategory(any()) } returns Category.OTHER
        coEvery { billRepository.insertBill(any()) } returns 1L

        // Act
        useCase.executeFromParse(parseResult, "text", "com.tencent.mm")

        // Assert
        coVerify { billRepository.insertBill(match { it.isAutoRecorded == true }) }
    }

    // ========== executeManual ==========

    @Test
    fun `executeManual inserts bill with correct fields`() = runTest {
        // Arrange
        coEvery { billRepository.insertBill(any()) } returns 5L

        // Act
        val result = useCase.executeManual(
            amount = 8800L,
            type = BillType.EXPENSE,
            category = Category.FOOD,
            merchant = "海底捞",
            description = "朋友聚餐",
            source = PaymentSource.ALIPAY
        )

        // Assert
        assertTrue(result is AddBillResult.Success)
        assertEquals(5L, (result as AddBillResult.Success).billId)
        coVerify {
            billRepository.insertBill(match {
                it.amount == 8800L &&
                it.type == BillType.EXPENSE &&
                it.category == Category.FOOD &&
                it.merchant == "海底捞" &&
                it.description == "朋友聚餐" &&
                it.source == PaymentSource.ALIPAY &&
                it.isAutoRecorded == false
            })
        }
    }

    @Test
    fun `executeManual does not call deduplicator`() = runTest {
        // Arrange
        coEvery { billRepository.insertBill(any()) } returns 1L

        // Act
        useCase.executeManual(
            amount = 1000L,
            type = BillType.EXPENSE,
            category = Category.OTHER,
            merchant = "测试",
            description = "",
            source = PaymentSource.CASH
        )

        // Assert
        coVerify(exactly = 0) { deduplicator.check(any()) }
    }

    @Test
    fun `executeManual does not call AI or merchant learning`() = runTest {
        // Arrange
        coEvery { billRepository.insertBill(any()) } returns 1L

        // Act
        useCase.executeManual(
            amount = 1000L,
            type = BillType.INCOME,
            category = Category.SALARY,
            merchant = "公司",
            description = "工资",
            source = PaymentSource.BANK_ICBC
        )

        // Assert
        verify(exactly = 0) { aiHelper.suggestCategory(any()) }
        coVerify(exactly = 0) { merchantCategoryRepository.insert(any()) }
    }
}
