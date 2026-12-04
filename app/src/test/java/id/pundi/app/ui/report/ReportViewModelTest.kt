package id.pundi.app.ui.report

import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.ReportMode
import id.pundi.app.domain.model.ReportRange
import id.pundi.app.domain.repository.HistoryRepository
import id.pundi.app.domain.usecase.ObserveReport
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReportViewModelTest {
    // Minggu, 15 Nov 2026 (pekan 9–15 Nov).
    private val clock = Clock.fixed(Instant.parse("2026-11-15T03:00:00Z"), ZoneOffset.UTC)
    private val history = object : HistoryRepository {
        override fun observeItems(): Flow<List<HistoryItem>> = flowOf(emptyList())
        override fun observeItem(id: String): Flow<HistoryItem?> = flowOf(null)
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private fun newVm() = ReportViewModel(ObserveReport(history, clock), clock)

    private fun kotlinx.coroutines.test.TestScope.vm() = newVm().also { v -> backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { v.uiState.collect { } } }

    private val nov = ReportRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30))

    @Test fun `default bulanan bulan berjalan`() = runTest {
        val s = vm().uiState.value
        assertEquals(ReportMode.BULANAN, s.mode)
        assertEquals(nov, s.range)
        assertFalse(s.canGoNext)
        assertEquals(0L, s.report?.total)
    }

    @Test fun `ganti mode ke mingguan`() = runTest {
        val v = vm()
        v.onModeChange(ReportMode.MINGGUAN)
        assertEquals(ReportRange(LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 15)), v.uiState.value.range)
    }

    @Test fun `sebelumnya lalu berikutnya`() = runTest {
        val v = vm()
        v.onPrevious()
        assertEquals(ReportRange(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)), v.uiState.value.range)
        assertTrue(v.uiState.value.canGoNext)
        v.onNext()
        assertEquals(nov, v.uiState.value.range)
    }

    @Test fun `berikutnya tidak bergerak ke masa depan`() = runTest {
        val v = vm()
        v.onNext()
        assertEquals(nov, v.uiState.value.range)
        v.onModeChange(ReportMode.MINGGUAN)
        v.onNext()
        assertEquals(LocalDate.of(2026, 11, 9), v.uiState.value.range.start)
    }

    @Test fun `label periode`() {
        assertEquals("November 2026", periodLabel(ReportMode.BULANAN, nov))
        assertEquals("16–22 Nov 2026", periodLabel(ReportMode.MINGGUAN, ReportRange(LocalDate.of(2026, 11, 16), LocalDate.of(2026, 11, 22))))
        assertEquals("30 Nov–6 Des 2026", periodLabel(ReportMode.MINGGUAN, ReportRange(LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 6))))
        assertEquals("28 Des 2026–3 Jan 2027", periodLabel(ReportMode.MINGGUAN, ReportRange(LocalDate.of(2026, 12, 28), LocalDate.of(2027, 1, 3))))
        assertEquals("Oktober", monthName(LocalDate.of(2026, 10, 5)))
    }
}
