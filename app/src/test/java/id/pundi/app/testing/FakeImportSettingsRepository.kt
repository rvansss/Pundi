package id.pundi.app.testing

import id.pundi.app.domain.repository.ImportSettings
import id.pundi.app.domain.repository.ImportSettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow

class FakeImportSettingsRepository(initial: ImportSettings = ImportSettings()) : ImportSettingsRepository {
    private val state = MutableStateFlow(initial)
    override val settings = state

    override suspend fun setAcceptShare(value: Boolean) { state.value = state.value.copy(acceptShare = value) }
    override suspend fun setAutoSave(value: Boolean) { state.value = state.value.copy(autoSave = value) }
    override suspend fun setRememberMerchant(value: Boolean) { state.value = state.value.copy(rememberMerchant = value) }
    override suspend fun setDeleteImage(value: Boolean) { state.value = state.value.copy(deleteImage = value) }
}
