package id.pundi.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import id.pundi.app.domain.repository.PeriodSettingsRepository
import id.pundi.app.domain.usecase.MIN_PERIOD_START_DAY
import id.pundi.app.domain.usecase.coercePeriodStartDay
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PeriodSettingsRepositoryImpl @Inject constructor(
    private val store: DataStore<Preferences>,
) : PeriodSettingsRepository {
    override val startDay: Flow<Int> =
        store.data.map { coercePeriodStartDay(it[KEY] ?: MIN_PERIOD_START_DAY) }

    override suspend fun setStartDay(day: Int) {
        store.edit { it[KEY] = coercePeriodStartDay(day) }
    }

    private companion object {
        val KEY = intPreferencesKey("period_start_day")
    }
}
