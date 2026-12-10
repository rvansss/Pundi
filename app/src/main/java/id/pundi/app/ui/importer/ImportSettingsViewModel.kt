package id.pundi.app.ui.importer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.repository.CategoryRepository
import id.pundi.app.domain.repository.ImportSettings
import id.pundi.app.domain.repository.ImportSettingsRepository
import id.pundi.app.domain.repository.MerchantRuleRepository
import id.pundi.app.importer.ShareReceiverSwitch
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Satu baris daftar Aturan Merchant: nama merchant (huruf awal besar) → nama kategori. */
data class MerchantRuleRow(val merchant: String, val categoryName: String)

data class ImportSettingsUiState(
    val settings: ImportSettings = ImportSettings(),
    val rules: List<MerchantRuleRow> = emptyList(),
)

/** D2-09. Aturan yang kategorinya sudah tidak aktif tidak ditampilkan (tidak akan disarankan juga). */
@HiltViewModel
class ImportSettingsViewModel @Inject constructor(
    private val settings: ImportSettingsRepository,
    rules: MerchantRuleRepository,
    categories: CategoryRepository,
    private val shareSwitch: ShareReceiverSwitch,
) : ViewModel() {
    val uiState: StateFlow<ImportSettingsUiState> =
        combine(settings.settings, rules.observeAll(), categories.observeActive()) { s, all, active ->
            val names = active.associate { it.id to it.name }
            ImportSettingsUiState(
                s,
                all.mapNotNull { r -> names[r.categoryId]?.let { MerchantRuleRow(r.merchantKey.titleCase(), it) } },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ImportSettingsUiState())

    fun onAcceptShare(value: Boolean) = viewModelScope.launch {
        settings.setAcceptShare(value)
        shareSwitch.setEnabled(value)
    }

    fun onAutoSave(value: Boolean) = viewModelScope.launch { settings.setAutoSave(value) }

    fun onRememberMerchant(value: Boolean) = viewModelScope.launch { settings.setRememberMerchant(value) }

    fun onDeleteImage(value: Boolean) = viewModelScope.launch { settings.setDeleteImage(value) }
}

private fun String.titleCase() =
    split(' ').joinToString(" ") { w -> w.replaceFirstChar { it.titlecase(Locale("id", "ID")) } }
