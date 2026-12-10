package id.pundi.app.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import id.pundi.app.domain.repository.ImportSettings
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ImportSettingsRepositoryTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private fun repo() = ImportSettingsRepositoryImpl(
        PreferenceDataStoreFactory.create { File(tmp.root, "s.preferences_pb") },
    )

    @Test fun bawaan_simpanOtomatisMatiSisanyaMenyala() = runBlocking {
        assertEquals(ImportSettings(acceptShare = true, autoSave = false, rememberMerchant = true, deleteImage = true), repo().settings.first())
    }

    @Test fun setiapPengaturanTersimpanTerpisah() = runBlocking {
        val r = repo()
        r.setAutoSave(true)
        assertEquals(ImportSettings(autoSave = true), r.settings.first())
        r.setAcceptShare(false)
        r.setRememberMerchant(false)
        r.setDeleteImage(false)
        assertEquals(ImportSettings(acceptShare = false, autoSave = true, rememberMerchant = false, deleteImage = false), r.settings.first())
    }
}
