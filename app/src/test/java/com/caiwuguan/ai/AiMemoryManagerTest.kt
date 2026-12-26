package com.caiwuguan.ai

import com.caiwuguan.data.db.dao.MerchantCategoryDao
import com.caiwuguan.data.db.dao.UserPreferenceDao
import com.caiwuguan.data.db.entity.MerchantCategoryEntity
import com.caiwuguan.data.db.entity.UserPreferenceEntity
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.repository.BillRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class AiMemoryManagerTest {

    private lateinit var userPreferenceDao: UserPreferenceDao
    private lateinit var merchantCategoryDao: MerchantCategoryDao
    private lateinit var billRepository: BillRepository
    private lateinit var manager: AiMemoryManager

    @Before
    fun setup() {
        userPreferenceDao = mockk(relaxed = true)
        merchantCategoryDao = mockk(relaxed = true)
        billRepository = mockk(relaxed = true)
        manager = AiMemoryManager(userPreferenceDao, merchantCategoryDao, billRepository)
    }

    @Test
    fun `latest merchant category wins`() = runTest {
        every { merchantCategoryDao.getRecent(100) } returns flowOf(
            listOf(
                MerchantCategoryEntity(id = 2, merchant = "星巴克", category = "FOOD", learnedAt = 200L),
                MerchantCategoryEntity(id = 1, merchant = "星巴克", category = "SHOPPING", learnedAt = 100L)
            )
        )

        val aliases = manager.getCategoryAliases()

        assertEquals(Category.FOOD, aliases["星巴克"])
    }

    @Test
    fun `focus categories accumulate and deduplicate`() = runTest {
        every { userPreferenceDao.getAll() } returns flowOf(
            listOf(
                UserPreferenceEntity(
                    key = AiMemoryManager.PREF_FOCUS_CATEGORIES,
                    value = "餐饮",
                    learnedAt = 1L
                )
            )
        )
        coEvery { userPreferenceDao.upsert(any()) } returns Unit

        manager.learnFromMessage("我关注交通和购物，也关注餐饮")

        coVerify {
            userPreferenceDao.upsert(
                match {
                    it.key == AiMemoryManager.PREF_FOCUS_CATEGORIES &&
                        it.value == "餐饮|交通|购物"
                }
            )
        }
    }
}
