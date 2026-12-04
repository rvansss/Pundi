package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.BudgetStatus.AMAN
import id.pundi.app.domain.model.BudgetStatus.TERLAMPAUI
import id.pundi.app.domain.model.BudgetStatus.WASPADA
import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetStatusTest {
    @Test fun belumTerpakai_aman() = assertEquals(AMAN, budgetStatus(0, 500_000))

    @Test fun tepat79Persen_aman() = assertEquals(AMAN, budgetStatus(79_999, 100_000))

    @Test fun tepat80Persen_waspada() = assertEquals(WASPADA, budgetStatus(80_000, 100_000))

    @Test fun tepat99Persen_waspada() = assertEquals(WASPADA, budgetStatus(99_999, 100_000))

    @Test fun tepat100Persen_terlampaui() = assertEquals(TERLAMPAUI, budgetStatus(100_000, 100_000))

    @Test fun diAtas100Persen_terlampaui() = assertEquals(TERLAMPAUI, budgetStatus(250_000, 100_000))

    @Test fun batasKecilTidakMembulatkanKeAtas() {
        // 79,9% dari 1.001 tidak boleh dibulatkan ke 80%.
        assertEquals(AMAN, budgetStatus(800, 1_001))
        assertEquals(WASPADA, budgetStatus(801, 1_001))
    }

    @Test fun nominalBesarTanpaOverflowDouble() {
        assertEquals(WASPADA, budgetStatus(2_400_000_000L, 3_000_000_000L))
        assertEquals(AMAN, budgetStatus(2_399_999_999L, 3_000_000_000L))
    }

    @Test fun batasNolAtauNegatif() {
        assertEquals(AMAN, budgetStatus(0, 0))
        assertEquals(TERLAMPAUI, budgetStatus(1, 0))
        assertEquals(TERLAMPAUI, budgetStatus(1, -5))
    }

    @Test fun persenDibulatkanKeBawah() {
        assertEquals(0, budgetPercent(0, 100_000))
        assertEquals(79, budgetPercent(79_999, 100_000))
        assertEquals(80, budgetPercent(80_000, 100_000))
        assertEquals(250, budgetPercent(250_000, 100_000))
        assertEquals(0, budgetPercent(5, 0))
    }
}
