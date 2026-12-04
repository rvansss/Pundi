package id.pundi.app.ui.category

import id.pundi.app.domain.model.Category
import id.pundi.app.domain.repository.PeriodSettingsRepository
import id.pundi.app.domain.usecase.AddCategory
import id.pundi.app.domain.usecase.ArchiveCategory
import id.pundi.app.domain.usecase.ReorderCategories
import id.pundi.app.domain.usecase.UnarchiveCategory
import id.pundi.app.testing.FakeBudgetRepository
import id.pundi.app.testing.FakeCategoryRepository
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class KelolaKategoriViewModelTest {
    private val a = Category("a", "A", "restaurant", "#E6ECE4")
    private val b = Category("b", "B", "wifi", "#E6ECE4")
    private val c = Category("c", "C", "music_note", "#E6ECE4")
    private val clock = Clock.fixed(Instant.parse("2026-11-15T03:00:00Z"), ZoneOffset.UTC)
    private val budgets = FakeBudgetRepository()
    private val settings = object : PeriodSettingsRepository {
        override val startDay = flowOf(1)
        override suspend fun setStartDay(day: Int) = Unit
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()


    private fun vm(repo: FakeCategoryRepository) = KelolaKategoriViewModel(
        repo, budgets, settings, ArchiveCategory(repo), UnarchiveCategory(repo), ReorderCategories(repo), AddCategory(repo), clock,
    ).also { v -> kotlinx.coroutines.GlobalScope.launch(Dispatchers.Main) { v.uiState.collect { } } }

    private fun ids(list: List<id.pundi.app.domain.model.ManagedCategory>) = list.map { it.category.id }

    @Test fun `daftar terpisah aktif dan diarsipkan`() {
        val v = vm(FakeCategoryRepository(listOf(a, b, c), archivedIds = setOf("b")))
        assertEquals(listOf("a", "c"), ids(v.uiState.value.active))
        assertEquals(listOf("b"), ids(v.uiState.value.archived))
    }

    @Test fun `arsip dan pulihkan`() {
        val v = vm(FakeCategoryRepository(listOf(a, b)))
        v.onArchive("b")
        assertEquals(listOf("b"), ids(v.uiState.value.archived))
        v.onUnarchive("b")
        assertEquals(listOf("a", "b"), ids(v.uiState.value.active))
    }

    @Test fun `arsip kategori terakhir ditolak`() = runTest {
        val v = vm(FakeCategoryRepository(listOf(a)))
        v.onArchive("a")
        assertEquals(KelolaKategoriEvent.LastActive, v.events.first())
        assertEquals(listOf("a"), ids(v.uiState.value.active))
    }

    @Test fun `reorder memanggil repo`() {
        val repo = FakeCategoryRepository(listOf(a, b, c))
        val v = vm(repo)
        v.onReorder(listOf("c", "a", "b"))
        assertEquals(listOf("c", "a", "b"), ids(v.uiState.value.active))
    }

    @Test fun `subjudul anggaran dari batas periode berjalan`() {
        budgets.limits["2026-11" to "a"] = 900_000
        val s = vm(FakeCategoryRepository(listOf(a, b))).uiState.value
        assertEquals(900_000L, s.limitOf("a"))
        assertEquals(0L, s.limitOf("b"))
    }

    @Test fun `sheet baru default lalu ganti ikon dan warna`() {
        val v = vm(FakeCategoryRepository(listOf(a)))
        assertEquals(null, v.uiState.value.newCategory)
        v.onTambahKategori()
        assertEquals("home", v.uiState.value.newCategory?.icon)
        v.onIconSelected("wifi")
        v.onColorSelected("#F5DEDA")
        assertEquals("wifi", v.uiState.value.newCategory?.icon)
        assertEquals("#F5DEDA", v.uiState.value.newCategory?.colorHex)
    }

    @Test fun `nama kosong dan duplikat memberi error`() {
        val v = vm(FakeCategoryRepository(listOf(a)))
        v.onTambahKategori()
        v.onSimpanNew()
        assertEquals(NameError.Empty, v.uiState.value.newCategory?.error)
        v.onNameChange("a")
        assertEquals(null, v.uiState.value.newCategory?.error)
        v.onSimpanNew()
        assertEquals(NameError.Duplicate, v.uiState.value.newCategory?.error)
    }

    @Test fun `simpan sukses menutup sheet dan kategori muncul`() = runTest {
        val v = vm(FakeCategoryRepository(listOf(a)))
        v.onTambahKategori()
        v.onNameChange("Kos")
        v.onSimpanNew()
        assertEquals(KelolaKategoriEvent.Added, v.events.first())
        assertEquals(null, v.uiState.value.newCategory)
        assertEquals(listOf("a", "new-1"), ids(v.uiState.value.active))
    }
}
