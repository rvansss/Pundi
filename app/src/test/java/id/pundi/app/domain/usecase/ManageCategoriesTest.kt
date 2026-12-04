package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.Category
import id.pundi.app.testing.FakeCategoryRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ManageCategoriesTest {
    private val a = Category("a", "A", "i", "#000000")
    private val b = Category("b", "B", "i", "#000000")
    private val c = Category("c", "C", "i", "#000000")

    private fun ids(repo: FakeCategoryRepository) = runBlocking { repo.observeAll().first().map { it.category.id } }

    @Test fun arsipkan_kategoriJadiTidakAktif_riwayatTetap() = runBlocking {
        val repo = FakeCategoryRepository(listOf(a, b))
        assertEquals(ArchiveCategoryResult.Done, ArchiveCategory(repo)("a"))
        assertEquals(listOf("b"), repo.observeActive().first().map { it.id })
        assertEquals(listOf("a", "b"), ids(repo))
    }

    @Test fun arsipkan_kategoriAktifTerakhirDitolak() = runBlocking {
        val repo = FakeCategoryRepository(listOf(a, b), archivedIds = setOf("b"))
        assertEquals(ArchiveCategoryResult.LastActive, ArchiveCategory(repo)("a"))
        assertEquals(listOf("a"), repo.observeActive().first().map { it.id })
    }

    @Test fun arsipkan_takDikenal_notFound_sudahArsip_done() = runBlocking {
        val repo = FakeCategoryRepository(listOf(a, b), archivedIds = setOf("b"))
        assertEquals(ArchiveCategoryResult.NotFound, ArchiveCategory(repo)("zzz"))
        assertEquals(ArchiveCategoryResult.Done, ArchiveCategory(repo)("b"))
    }

    @Test fun pulihkan_kembaliAktif() = runBlocking {
        val repo = FakeCategoryRepository(listOf(a, b), archivedIds = setOf("b"))
        UnarchiveCategory(repo)("b")
        assertEquals(listOf("a", "b"), repo.observeActive().first().map { it.id })
    }

    @Test fun urutkan_menyusunUlangKategoriAktif() = runBlocking {
        val repo = FakeCategoryRepository(listOf(a, b, c))
        ReorderCategories(repo)(listOf("c", "a", "b"))
        assertEquals(listOf("c", "a", "b"), ids(repo))
    }

    @Test fun urutkan_idTakDikenalDiabaikan_yangTakDisebutDipertahankan_arsipDiabaikan() = runBlocking {
        val repo = FakeCategoryRepository(listOf(a, b, c), archivedIds = setOf("b"))
        ReorderCategories(repo)(listOf("c", "zzz", "b", "c"))
        assertEquals(listOf("c", "a", "b"), ids(repo))
    }
}
