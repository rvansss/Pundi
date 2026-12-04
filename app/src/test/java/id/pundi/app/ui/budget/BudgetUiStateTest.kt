package id.pundi.app.ui.budget

import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.ManagedCategory
import id.pundi.app.domain.usecase.buildBudgetOverview
import id.pundi.app.domain.usecase.budgetPeriodFor
import java.time.LocalDate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetUiStateTest {
    private val today = LocalDate.of(2026, 12, 4)
    private val period = budgetPeriodFor(today, 1)
    private val makan = Category("c1", "Makan", "restaurant", "#7A9E7E")

    @Test fun memuat_belumKosong() = assertFalse(BudgetUiState().isEmpty)

    @Test fun tanpaBaris_kosong() {
        val o = buildBudgetOverview(period, today, listOf(ManagedCategory(makan, isArchived = false, isDefault = false)), emptyMap(), emptyMap())
        assertTrue(BudgetUiState(o).isEmpty)
    }

    @Test fun adaBaris_tidakKosong() {
        val o = buildBudgetOverview(period, today, listOf(ManagedCategory(makan, isArchived = false, isDefault = false)), mapOf("c1" to 100_000L), emptyMap())
        assertFalse(BudgetUiState(o).isEmpty)
    }
}
