package id.pundi.app.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/** Mengisi kategori bawaan sekali, saat database dibuat pertama kali (pemasangan baru). */
class CategorySeedCallback(private val context: Context) : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        val now = System.currentTimeMillis()
        defaultCategories(now) { context.getString(it.nameRes) }.forEach { c ->
            val values = ContentValues().apply {
                put("id", c.id)
                put("name", c.name)
                put("icon", c.icon)
                put("color_hex", c.colorHex)
                put("type", c.type)
                put("sort_order", c.sortOrder)
                put("is_default", if (c.isDefault) 1 else 0)
                put("created_at", c.createdAt)
                put("updated_at", c.updatedAt)
            }
            db.insert("category", SQLiteDatabase.CONFLICT_IGNORE, values)
        }
    }
}
