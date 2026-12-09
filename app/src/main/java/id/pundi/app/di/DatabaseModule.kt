package id.pundi.app.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import id.pundi.app.data.local.CategorySeedCallback
import id.pundi.app.data.local.MIGRATION_1_2
import id.pundi.app.data.local.MIGRATION_2_3
import id.pundi.app.data.local.MIGRATION_3_4
import id.pundi.app.data.local.MIGRATION_4_5
import id.pundi.app.data.local.PundiDatabase
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun providePundiDatabase(@ApplicationContext context: Context): PundiDatabase =
        Room.databaseBuilder(context, PundiDatabase::class.java, "pundi.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
            .addCallback(CategorySeedCallback(context))
            .build()
}
