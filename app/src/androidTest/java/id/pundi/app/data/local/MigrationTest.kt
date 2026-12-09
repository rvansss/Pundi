package id.pundi.app.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    @Test
    fun migrate2To3_addsImportQueueWithCategorySetNull() {
        helper.createDatabase(DB_NAME, 2).apply {
            execSQL(
                "INSERT INTO category (id, name, icon, color_hex, type, sort_order, is_default, " +
                    "archived_at, created_at, updated_at, deleted_at) " +
                    "VALUES ('c1','Transport','commute','#7A9E7E','EXPENSE',0,0,NULL,1,1,NULL)",
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(DB_NAME, 3, true, MIGRATION_2_3)

        db.execSQL("PRAGMA foreign_keys = ON")
        db.execSQL(
            "INSERT INTO import_queue (id, amount, merchant, occurred_at, source, suggested_category_id, " +
                "confidence, status, transaction_id, created_at, updated_at) " +
                "VALUES ('i1',25000,'Ojek online',1,'EWALLET','c1',88,'PENDING',NULL,1,1)",
        )
        db.execSQL("DELETE FROM category WHERE id = 'c1'")
        db.query("SELECT amount, suggested_category_id FROM import_queue WHERE id = 'i1'").use {
            it.moveToFirst()
            assertEquals(25_000L, it.getLong(0))
            assertTrue(it.isNull(1))
        }
    }

    @Test
    fun migrate3To4_existingTransactionsBecomeManual() {
        helper.createDatabase(DB_NAME, 3).apply {
            execSQL(
                "INSERT INTO category (id, name, icon, color_hex, type, sort_order, is_default, " +
                    "archived_at, created_at, updated_at, deleted_at) " +
                    "VALUES ('c1','Makan','restaurant','#7A9E7E','EXPENSE',0,0,NULL,1,1,NULL)",
            )
            execSQL(
                "INSERT INTO `transaction` (id, amount, type, category_id, note, occurred_at, " +
                    "created_at, updated_at, deleted_at) VALUES ('t1',25000,'EXPENSE','c1',NULL,1,1,1,NULL)",
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(DB_NAME, 4, true, MIGRATION_3_4)

        db.query("SELECT amount, source FROM `transaction` WHERE id = 't1'").use {
            it.moveToFirst()
            assertEquals(25_000L, it.getLong(0))
            assertEquals("MANUAL", it.getString(1))
        }
    }

    @Test
    fun migrate4To5_merchantRuleCascadesWithCategory() {
        helper.createDatabase(DB_NAME, 4).apply {
            execSQL(
                "INSERT INTO category (id, name, icon, color_hex, type, sort_order, is_default, " +
                    "archived_at, created_at, updated_at, deleted_at) " +
                    "VALUES ('c1','Makan','restaurant','#7A9E7E','EXPENSE',0,0,NULL,1,1,NULL)",
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(DB_NAME, 5, true, MIGRATION_4_5)

        db.execSQL("PRAGMA foreign_keys = ON")
        db.execSQL("INSERT INTO merchant_rule VALUES ('warung bu sri','c1',1,1)")
        db.execSQL("DELETE FROM category WHERE id = 'c1'")
        db.query("SELECT COUNT(*) FROM merchant_rule").use {
            it.moveToFirst()
            assertEquals(0L, it.getLong(0))
        }
    }

    private companion object {
        const val DB_NAME = "migration-test"
    }
}
