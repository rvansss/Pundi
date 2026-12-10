package id.pundi.app.ui.importer

import id.pundi.app.data.repository.FakeMerchantRuleDao
import id.pundi.app.data.repository.MerchantRuleRepositoryImpl
import id.pundi.app.domain.model.Category
import id.pundi.app.importer.ShareReceiverSwitch
import id.pundi.app.testing.FakeCategoryRepository
import id.pundi.app.testing.FakeImportSettingsRepository
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ImportSettingsViewModelTest {
    private val makan = Category("c1", "Makan & Minum", "restaurant", "#DDE8DC")
    private val transport = Category("c2", "Transportasi", "directions_car", "#F6EBD8")
    private val categories = FakeCategoryRepository(listOf(makan, transport))
    private val dao = FakeMerchantRuleDao()
    private val rules = MerchantRuleRepositoryImpl(dao, Clock.fixed(Instant.ofEpochMilli(1), ZoneOffset.UTC))
    private val settings = FakeImportSettingsRepository()
    private val shareSwitch = object : ShareReceiverSwitch {
        val calls = mutableListOf<Boolean>()
        override fun setEnabled(enabled: Boolean) { calls += enabled }
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel() = ImportSettingsViewModel(settings, rules, categories, shareSwitch).also { vm ->
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    }

    @Test
    fun aturanDitampilkanDenganNamaKategoriDanHurufAwalBesar_kategoriNonaktifDisembunyikan() = runTest {
        rules.remember("warung bu sri", "c1")
        rules.remember("ojek online", "c2")
        categories.setArchived("c2", true)
        assertEquals(listOf(MerchantRuleRow("Warung Bu Sri", "Makan & Minum")), viewModel().uiState.value.rules)
    }

    @Test
    fun togglePengaturan_tersimpanDanTampilDiState() = runTest {
        val vm = viewModel()
        assertEquals(false, vm.uiState.value.settings.autoSave)
        vm.onAutoSave(true)
        vm.onRememberMerchant(false)
        vm.onAcceptShare(false)
        vm.onDeleteImage(false)
        val s = vm.uiState.value.settings
        assertEquals(listOf(true, false, false, false), listOf(s.autoSave, s.rememberMerchant, s.acceptShare, s.deleteImage))
    }

    @Test
    fun terimaShare_mengaktifkanDanMenonaktifkanPenerima() = runTest {
        val vm = viewModel()
        vm.onAcceptShare(false)
        vm.onAcceptShare(true)
        assertEquals(listOf(false, true), shareSwitch.calls)
        assertEquals(true, vm.uiState.value.settings.acceptShare)
    }
}
