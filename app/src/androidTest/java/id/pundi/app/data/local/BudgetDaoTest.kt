package id.pundi.app.data.local

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BudgetDaoTest {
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

    private fun budget(id: String, period: String, limit: Long) =
        BudgetEntity(id, "c1", period, limit, createdAt = 1, updatedAt = 1)

    @Test
    fun upsert_sameCategoryAndPeriod_replacesLimit() = runBlocking {
        val dao = db.budgetDao()
        dao.upsert(budget("b1", "2026-12", 500_000))
        dao.upsert(budget("b2", "2026-12", 3_000_000_000L))
        val rows = dao.observeByPeriod("2026-12").first()
        assertEquals(listOf("b2"), rows.map { it.id })
        assertEquals(3_000_000_000L, rows.single().amountLimit)
    }

    @Test
    fun observeByPeriod_filtersPeriod() = runBlocking {
        val dao = db.budgetDao()
        dao.upsert(budget("b1", "2026-11", 100_000))
        dao.upsert(budget("b2", "2026-12", 200_000))
        assertEquals(listOf("b2"), dao.observeByPeriod("2026-12").first().map { it.id })
        assertEquals(100_000L, dao.get("c1", "2026-11")?.amountLimit)
    }

    @Test
    fun alertFlags_defaultFalse_andCanBeSet() = runBlocking {
        val dao = db.budgetDao()
        dao.upsert(budget("b1", "2026-12", 100_000))
        assertTrue(dao.get("c1", "2026-12")!!.let { !it.alert80Sent && !it.alert100Sent })
        dao.setAlert80Sent("b1", true, 9)
        dao.setAlert100Sent("b1", true, 9)
        assertTrue(dao.get("c1", "2026-12")!!.let { it.alert80Sent && it.alert100Sent })
    }

    @Test
    fun delete_removesRow() = runBlocking {
        val dao = db.budgetDao()
        dao.upsert(budget("b1", "2026-12", 100_000))
        dao.delete("c1", "2026-12")
        assertNull(dao.get("c1", "2026-12"))
    }

    @Test(expected = SQLiteConstraintException::class)
    fun insert_unknownCategory_violatesForeignKey() {
        runBlocking {
            db.budgetDao().upsert(BudgetEntity("bx", "nope", "2026-12", 1, createdAt = 1, updatedAt = 1))
        }
    }
}
