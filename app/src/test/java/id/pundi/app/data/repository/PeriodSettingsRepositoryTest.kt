package id.pundi.app.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PeriodSettingsRepositoryTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private fun repo() = PeriodSettingsRepositoryImpl(
        PreferenceDataStoreFactory.create { File(tmp.root, "s.preferences_pb") },
    )

    @Test fun bawaanTanggal1() = runBlocking {
        assertEquals(1, repo().startDay.first())
    }

    @Test fun simpanDanBaca() = runBlocking {
        val r = repo()
        r.setStartDay(25)
        assertEquals(25, r.startDay.first())
    }

    @Test fun nilaiDiLuarRentangDibatasi() = runBlocking {
        val r = repo()
        r.setStartDay(31)
        assertEquals(28, r.startDay.first())
        r.setStartDay(0)
        assertEquals(1, r.startDay.first())
    }
}
