package id.pundi.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import id.pundi.app.domain.repository.ImportSettings
import id.pundi.app.domain.repository.ImportSettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ImportSettingsRepositoryImpl @Inject constructor(
    private val store: DataStore<Preferences>,
) : ImportSettingsRepository {
    override val settings: Flow<ImportSettings> = store.data.map {
        val d = ImportSettings()
        ImportSettings(
            acceptShare = it[ACCEPT_SHARE] ?: d.acceptShare,
            autoSave = it[AUTO_SAVE] ?: d.autoSave,
            rememberMerchant = it[REMEMBER_MERCHANT] ?: d.rememberMerchant,
            deleteImage = it[DELETE_IMAGE] ?: d.deleteImage,
        )
    }

    override suspend fun setAcceptShare(value: Boolean) = set(ACCEPT_SHARE, value)

    override suspend fun setAutoSave(value: Boolean) = set(AUTO_SAVE, value)

    override suspend fun setRememberMerchant(value: Boolean) = set(REMEMBER_MERCHANT, value)

    override suspend fun setDeleteImage(value: Boolean) = set(DELETE_IMAGE, value)

    private suspend fun set(key: Preferences.Key<Boolean>, value: Boolean) {
        store.edit { it[key] = value }
    }

    private companion object {
        val ACCEPT_SHARE = booleanPreferencesKey("import_accept_share")
        val AUTO_SAVE = booleanPreferencesKey("import_auto_save")
        val REMEMBER_MERCHANT = booleanPreferencesKey("import_remember_merchant")
        val DELETE_IMAGE = booleanPreferencesKey("import_delete_image")
    }
}
