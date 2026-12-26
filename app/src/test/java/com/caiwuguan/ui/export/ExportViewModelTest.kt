package com.caiwuguan.ui.export

import android.content.Context
import android.net.Uri
import com.caiwuguan.data.exporter.CsvExporter
import com.caiwuguan.domain.model.Bill
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.model.PaymentSource
import com.caiwuguan.domain.repository.BillRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class ExportViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private lateinit var context: Context
    private lateinit var repository: BillRepository
    private lateinit var exporter: CsvExporter
    private lateinit var viewModel: ExportViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        context = mockk()
        repository = mockk()
        exporter = mockk()
        every { context.applicationContext } returns context
        viewModel = ExportViewModel(repository, exporter)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `export month range ends at last millisecond of selected month`() = runBlocking {
        val bill = Bill(
            amount = 1000L,
            type = BillType.EXPENSE,
            category = Category.FOOD,
            merchant = "测试",
            source = PaymentSource.CASH,
            timestamp = 1000L
        )
        val uri = mockk<Uri>()
        every { repository.getBillsByDateRange(any(), any()) } returns flowOf(listOf(bill))
        coEvery { exporter.exportToCsv(any(), any()) } returns uri
        viewModel.selectMonth(2026, 12)

        viewModel.exportToCsv(context)
        withTimeout(2_000) {
            viewModel.exportState.first { it is ExportState.Success }
        }

        val start = slot<Long>()
        val end = slot<Long>()
        coVerify { repository.getBillsByDateRange(capture(start), capture(end)) }
        val expectedStart = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val expectedEnd = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MONTH, 1)
        }.timeInMillis - 1L
        assertEquals(expectedStart, start.captured)
        assertEquals(expectedEnd, end.captured)
        assertTrue(viewModel.exportState.value is ExportState.Success)
    }
}
