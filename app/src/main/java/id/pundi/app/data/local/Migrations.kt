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

/** v2 → v3: tabel `import_queue` antrean Share-to-Pundi (T-066). */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `import_queue` (" +
                "`id` TEXT NOT NULL, `amount` INTEGER NOT NULL, `merchant` TEXT, " +
                "`occurred_at` INTEGER NOT NULL, `source` TEXT NOT NULL, " +
                "`suggested_category_id` TEXT, `confidence` INTEGER NOT NULL, " +
                "`status` TEXT NOT NULL, `transaction_id` TEXT, " +
                "`created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`), " +
                "FOREIGN KEY(`suggested_category_id`) REFERENCES `category`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE SET NULL )",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_import_queue_suggested_category_id` " +
                "ON `import_queue` (`suggested_category_id`)",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_import_queue_status` ON `import_queue` (`status`)")
    }
}

/** v3 → v4: kolom `source` transaksi (MANUAL/SHARE) untuk filter Sumber (T-066b). */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `transaction` ADD COLUMN `source` TEXT NOT NULL DEFAULT 'MANUAL'")
    }
}

/** v4 → v5: tabel `merchant_rule` aturan merchant → kategori (T-067). */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `merchant_rule` (" +
                "`merchant_key` TEXT NOT NULL, `category_id` TEXT NOT NULL, " +
                "`created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, " +
                "PRIMARY KEY(`merchant_key`), " +
                "FOREIGN KEY(`category_id`) REFERENCES `category`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_merchant_rule_category_id` ON `merchant_rule` (`category_id`)")
    }
}
