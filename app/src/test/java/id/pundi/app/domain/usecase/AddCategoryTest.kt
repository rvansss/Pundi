package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.Category
import id.pundi.app.testing.FakeCategoryRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AddCategoryTest {
    private val repo = FakeCategoryRepository(listOf(Category("a", "Makan & Minum", "restaurant", "#DDE8DC")))
    private val add = AddCategory(repo)
    private val icon = CATEGORY_ICON_KEYS.first()
    private val color = CATEGORY_COLOR_HEXES.first()

    @Test fun berhasil_namaDirapikan_tampilDiDaftarAktif() = runBlocking {
        val r = add("  Kos   Bulanan ", icon, color)
        assertTrue(r is AddCategoryResult.Added)
        val added = repo.observeActive().first().last()
        assertEquals("Kos Bulanan", added.name)
        assertEquals(icon, added.icon)
        assertEquals(color, added.colorHex)
    }

    @Test fun namaKosongAtauTerlaluPanjang_ditolak() = runBlocking {
        assertEquals(AddCategoryResult.InvalidName, add("   ", icon, color))
        assertEquals(AddCategoryResult.InvalidName, add("x".repeat(25), icon, color))
        assertTrue(add("x".repeat(24), icon, color) is AddCategoryResult.Added)
    }

    @Test fun namaSamaTanpaMembedakanHuruf_ditolak_termasukYangDiarsipkan() = runBlocking {
        assertEquals(AddCategoryResult.DuplicateName, add("makan & minum", icon, color))
        val r2 = FakeCategoryRepository(listOf(Category("b", "Tagihan", "wallet", "#F5DEDA")), archivedIds = setOf("b"))
        assertEquals(AddCategoryResult.DuplicateName, AddCategory(r2)("TAGIHAN", icon, color))
    }

    @Test fun ikonDanWarnaHarusDariPilihan() = runBlocking {
        assertEquals(AddCategoryResult.InvalidIcon, add("Baru", "tidak_ada", color))
        assertEquals(AddCategoryResult.InvalidColor, add("Baru", icon, "#123456"))
    }

    @Test fun pilihanTidakKosong_duabelasIkonLimaWarna() {
        assertEquals(12, CATEGORY_ICON_KEYS.size)
        assertEquals(5, CATEGORY_COLOR_HEXES.size)
    }
}
