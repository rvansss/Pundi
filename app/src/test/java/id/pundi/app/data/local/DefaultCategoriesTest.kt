package id.pundi.app.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultCategoriesTest {
    private val list = defaultCategories(now = 1_000L) { it.key }

    @Test
    fun enamKategoriAktifBerurutan() {
        assertEquals(6, list.size)
        assertEquals((0..5).toList(), list.map { it.sortOrder })
        assertEquals(
            listOf("makan_minum", "transportasi", "belanja", "hiburan", "internet_pulsa", "lainnya"),
            list.map { it.name },
        )
    }

    @Test
    fun semuaBawaanPengeluaranTanpaArsipAtauHapus() {
        assertTrue(list.all { it.isDefault && it.type == "EXPENSE" })
        assertTrue(list.all { it.archivedAt == null && it.deletedAt == null })
        assertTrue(list.all { it.createdAt == 1_000L && it.updatedAt == 1_000L })
    }

    @Test
    fun idUnikDanStabil() {
        assertEquals(6, list.map { it.id }.toSet().size)
        assertEquals(list.map { it.id }, defaultCategories(now = 9L) { it.key }.map { it.id })
    }
}
