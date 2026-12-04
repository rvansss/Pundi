package id.pundi.app.domain.repository

import kotlinx.coroutines.flow.Flow

interface PeriodSettingsRepository {
    /** Tanggal mulai periode anggaran, 1–28 (bawaan 1). */
    val startDay: Flow<Int>

    /** Menyimpan [day]; nilai di luar 1–28 dibatasi ke rentang itu. */
    suspend fun setStartDay(day: Int)
}
