package id.pundi.app.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** v1 → v2: tabel `budget` (T-030). */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `budget` (" +
                "`id` TEXT NOT NULL, " +
                "`category_id` TEXT NOT NULL, " +
                "`period_key` TEXT NOT NULL, " +
                "`amount_limit` INTEGER NOT NULL, " +
                "`alert_80_sent` INTEGER NOT NULL, " +
                "`alert_100_sent` INTEGER NOT NULL, " +
                "`created_at` INTEGER NOT NULL, " +
                "`updated_at` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`), " +
                "FOREIGN KEY(`category_id`) REFERENCES `category`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE RESTRICT )",
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_budget_category_id_period_key` " +
                "ON `budget` (`category_id`, `period_key`)",
        )
    }
}
