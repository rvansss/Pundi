package id.pundi.app.ui.budget

import id.pundi.app.domain.model.Category
import id.pundi.app.domain.repository.PeriodSettingsRepository
import id.pundi.app.domain.usecase.CopyPreviousPeriodBudgets
import id.pundi.app.domain.usecase.SetBudgetLimit
import id.pundi.app.testing.FakeBudgetRepository
import id.pundi.app.testing.FakeCategoryRepository
import id.pundi.app.ui.components.KeypadKey
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetEditViewModelTest {
    private val makan = Category("c1", "Makan", "restaurant", "#E6ECE4")
    private val hiburan = Category("c2", "Hiburan", "music_note", "#E6ECE4")
    private val clock = Clock.fixed(Instant.parse("2026-11-15T03:00:00Z"), ZoneOffset.UTC)
    private val repo = FakeBudgetRepository()
    private val settings = object : PeriodSettingsRepository {
        override val startDay = flowOf(1)
        override suspend fun setStartDay(day: Int) = Unit
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private fun vm() = BudgetEditViewModel(
        repo, FakeCategoryRepository(listOf(makan, hiburan)), settings,
        SetBudgetLimit(repo), CopyPreviousPeriodBudgets(repo), clock,
    )

    private fun BudgetEditViewModel.type(id: String, vararg digits: Int) = digits.forEach { onKey(id, KeypadKey.Digit(it)) }

    @Test fun `draf awal dari batas periode berjalan`() {
        repo.limits["2026-11" to "c1"] = 900_000
        val s = vm().uiState.value
        assertEquals("2026-11", s.period?.key)
        assertEquals(900_000L, s.limitOf("c1"))
        assertEquals(900_000L, s.total)
    }

    @Test fun `ubah nominal memperbarui total`() {
        repo.limits["2026-11" to "c1"] = 900_000
        val vm = vm()
        vm.type("c2", 2, 0, 0)
        vm.onKey("c2", KeypadKey.TripleZero)
        assertEquals(200_000L, vm.uiState.value.limitOf("c2"))
        assertEquals(1_100_000L, vm.uiState.value.total)
    }

    @Test fun `simpan hanya menulis yang berubah dan 0 menghapus`() = runTest {
        repo.limits["2026-11" to "c1"] = 900_000
        repo.limits["2026-11" to "c2"] = 50_000
        val vm = vm()
        repeat(5) { vm.onKey("c2", KeypadKey.Backspace) }
        vm.type("c1", 0)
        vm.save()
        assertEquals(BudgetEditEvent.Saved, vm.events.first())
        assertEquals(9_000_000L, repo.limits["2026-11" to "c1"])
        assertEquals(null, repo.limits["2026-11" to "c2"])
    }

    @Test fun `salin bulan lalu mengisi draf`() = runTest {
        repo.limits["2026-10" to "c1"] = 870_000
        val vm = vm()
        vm.copyPreviousMonth()
        assertEquals(BudgetEditEvent.CopyDone, vm.events.first())
        assertEquals(870_000L, vm.uiState.value.limitOf("c1"))
    }

    @Test fun `salin bulan lalu tanpa data memberi tahu`() = runTest {
        val vm = vm()
        vm.copyPreviousMonth()
        assertEquals(BudgetEditEvent.CopyEmpty, vm.events.first())
        assertEquals(0L, vm.uiState.value.total)
    }
}
