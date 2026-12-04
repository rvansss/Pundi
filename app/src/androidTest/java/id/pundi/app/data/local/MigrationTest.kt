package id.pundi.app.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        PundiDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory(),
    )

    @Test
    fun migrate1To2_keepsDataAndAddsBudgetTable() {
        helper.createDatabase(DB_NAME, 1).apply {
            execSQL(
                "INSERT INTO category (id, name, icon, color_hex, type, sort_order, is_default, " +
                    "archived_at, created_at, updated_at, deleted_at) " +
                    "VALUES ('c1','Makan','restaurant','#7A9E7E','EXPENSE',0,1,NULL,1,1,NULL)",
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(DB_NAME, 2, true, MIGRATION_1_2)

        db.query("SELECT name FROM category WHERE id = 'c1'").use {
            it.moveToFirst()
            assertEquals("Makan", it.getString(0))
        }
        db.execSQL(
            "INSERT INTO budget (id, category_id, period_key, amount_limit, alert_80_sent, " +
                "alert_100_sent, created_at, updated_at) VALUES ('b1','c1','2026-12',500000,0,0,1,1)",
        )
        db.query("SELECT amount_limit FROM budget WHERE id = 'b1'").use {
            it.moveToFirst()
            assertEquals(500_000L, it.getLong(0))
        }
    }

    private companion object {
        const val DB_NAME = "migration-test"
    }
}
