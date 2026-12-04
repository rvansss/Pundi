package id.pundi.app.data.local

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class TransactionDaoTest {
    private lateinit var db: PundiDatabase

    @Before
    fun setUp() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(ctx, PundiDatabase::class.java).build()
        runBlocking {
            db.categoryDao().insert(
                CategoryEntity("c1", "Makan", "restaurant", "#7A9E7E", "EXPENSE", 0, true, null, 1, 1),
            )
        }
    }

    @After
    fun tearDown() = db.close()

    private fun tx(id: String, amount: Long, at: Long) =
        TransactionEntity(id, amount, "EXPENSE", "c1", null, at, at, at)

    @Test
    fun insertAndQueryRange_sumsLong() = runBlocking {
        val dao = db.transactionDao()
        dao.upsert(tx("a", 25_000, 100))
        dao.upsert(tx("b", 3_000_000_000L, 200))
        dao.upsert(tx("c", 1_000, 300))
        assertEquals(listOf("b", "a"), dao.observeBetween(0, 300).first().map { it.id })
        assertEquals(3_000_025_000L, dao.observeTotal("EXPENSE", 0, 300).first())
    }

    @Test
    fun softDelete_hidesAndRestoreBringsBack() = runBlocking {
        val dao = db.transactionDao()
        dao.upsert(tx("a", 25_000, 100))
        dao.softDelete("a", 500)
        assertNull(dao.getById("a"))
        assertEquals(0L, dao.observeTotal("EXPENSE", 0, 1000).first())
        dao.restore("a", 600)
        assertEquals(25_000L, dao.getById("a")?.amount)
    }

    @Test
    fun observeAllWithCategory_newestFirst_withCategory_excludesSoftDeleted() = runBlocking {
        val dao = db.transactionDao()
        dao.upsert(tx("old", 1_000, 100))
        dao.upsert(tx("new", 2_000, 300))
        dao.upsert(tx("gone", 3_000, 200))
        dao.softDelete("gone", 500)
        val rows = dao.observeAllWithCategory().first()
        assertEquals(listOf("new", "old"), rows.map { it.transaction.id })
        assertEquals("Makan", rows.first().category.name)
    }

    @Test
    fun observeWithCategory_returnsItemThenNullAfterSoftDelete() = runBlocking {
        val dao = db.transactionDao()
        dao.upsert(tx("a", 25_000, 100))
        assertEquals("Makan", dao.observeWithCategory("a").first()?.category?.name)
        dao.softDelete("a", 500)
        assertNull(dao.observeWithCategory("a").first())
    }

    @Test
    fun activeCategories_excludeArchivedAndDeleted() = runBlocking {
        val dao = db.categoryDao()
        dao.insert(CategoryEntity("c2", "Arsip", "i", "#000000", "EXPENSE", 1, false, 5, 1, 1))
        dao.insert(CategoryEntity("c3", "Hapus", "i", "#000000", "EXPENSE", 2, false, null, 1, 1, 5))
        assertEquals(listOf("c1"), dao.observeActive().first().map { it.id })
    }

    @Test
    fun expenseByCategory_sumsPerCategory_inRange_excludesIncomeAndDeleted() = runBlocking {
        val dao = db.transactionDao()
        db.categoryDao().insert(CategoryEntity("c2", "Transport", "i", "#000000", "EXPENSE", 1, true, null, 1, 1))
        dao.upsert(tx("a", 25_000, 100))
        dao.upsert(tx("b", 3_000_000_000L, 150))
        dao.upsert(tx("c", 7_000, 200).copy(categoryId = "c2"))
        dao.upsert(tx("out", 9_000, 300)) // di luar rentang (batas atas eksklusif)
        dao.upsert(tx("inc", 5_000, 120).copy(type = "INCOME"))
        dao.upsert(tx("del", 4_000, 130))
        dao.softDelete("del", 500)
        val rows = dao.observeExpenseByCategory(100, 300).first().associate { it.categoryId to it.total }
        assertEquals(mapOf("c1" to 3_000_025_000L, "c2" to 7_000L), rows)
    }

    @Test
    fun maxSortOrder_returnsHighestSortOrder() = runBlocking {
        val dao = db.categoryDao()
        assertEquals(0, dao.maxSortOrder())
        dao.insert(CategoryEntity("c9", "Z", "i", "#000000", "EXPENSE", 7, false, null, 1, 1))
        assertEquals(7, dao.maxSortOrder())
    }

    @Test
    fun observeAll_includesArchived_excludesDeleted_andReorderAndArchiveWork() = runBlocking {
        val dao = db.categoryDao()
        dao.insert(CategoryEntity("c2", "B", "i", "#000000", "EXPENSE", 1, false, null, 1, 1))
        dao.insert(CategoryEntity("c3", "C", "i", "#000000", "EXPENSE", 2, false, null, 1, 1, 5))
        dao.reorder(listOf("c2", "c1"), now = 10)
        assertEquals(listOf("c2", "c1"), dao.observeAll().first().map { it.id })
        dao.setArchivedAt("c2", 20, now = 20)
        assertEquals(listOf("c1"), dao.observeActive().first().map { it.id })
        assertEquals(listOf("c2", "c1"), dao.observeAll().first().map { it.id })
        dao.setArchivedAt("c2", null, now = 30)
        assertEquals(listOf("c2", "c1"), dao.observeActive().first().map { it.id })
    }
}
