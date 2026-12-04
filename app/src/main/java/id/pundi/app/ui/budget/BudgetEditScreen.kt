package id.pundi.app.ui.budget

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.pundi.app.R
import id.pundi.app.domain.model.BudgetPeriod
import id.pundi.app.domain.model.Category
import id.pundi.app.ui.components.Keypad
import id.pundi.app.ui.components.KeypadKey
import id.pundi.app.ui.theme.PundiTheme
import id.pundi.app.util.formatRupiah
import java.time.LocalDate

@Composable
fun BudgetEditScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onMessage: (String) -> Unit,
    viewModel: BudgetEditViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val saveFailed = stringResource(R.string.budget_edit_gagal)
    val copyDone = stringResource(R.string.budget_edit_salin_berhasil)
    val copyEmpty = stringResource(R.string.budget_edit_salin_kosong)
    LaunchedEffect(viewModel) {
        viewModel.events.collect {
            when (it) {
                BudgetEditEvent.Saved -> onSaved()
                BudgetEditEvent.SaveFailed -> onMessage(saveFailed)
                BudgetEditEvent.CopyDone -> onMessage(copyDone)
                BudgetEditEvent.CopyEmpty -> onMessage(copyEmpty)
            }
        }
    }
    BudgetEditContent(state, onBack, viewModel::onKey, viewModel::copyPreviousMonth, viewModel::save)
}

/** Layar Atur Anggaran (Figma D2-16, cakupan minimal): total, batas per kategori via sheet keypad. */
@Composable
fun BudgetEditContent(
    state: BudgetEditUiState,
    onBack: () -> Unit,
    onKey: (String, KeypadKey) -> Unit,
    onCopyPrevious: () -> Unit,
    onSave: () -> Unit,
) {
    var editing by remember { mutableStateOf<Category?>(null) }
    val period = state.period
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
            Surface(Modifier.align(Alignment.CenterStart), shape = CircleShape, color = MaterialTheme.colorScheme.surface) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.detail_kembali))
                }
            }
            Text(stringResource(R.string.budget_edit_judul), style = MaterialTheme.typography.titleMedium)
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (period != null) TotalCard(state, period)
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.budget_per_kategori_singkat), style = MaterialTheme.typography.labelLarge)
                        Text(stringResource(R.string.budget_edit_ketuk), style = MaterialTheme.typography.bodySmall, color = PundiTheme.colors.textSecondary)
                    }
                    state.categories.forEach { c -> CategoryLimitRow(c, c.id in state.archivedIds, state.limitOf(c.id)) { editing = c } }
                }
            }
            TextButton(onClick = onCopyPrevious, modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp)) {
                Text(stringResource(R.string.budget_edit_salin))
            }
        }
        Button(
            onClick = onSave,
            enabled = period != null && !state.saving,
            modifier = Modifier.fillMaxWidth().padding(20.dp).navigationBarsPadding().height(56.dp),
        ) { Text(stringResource(R.string.budget_edit_simpan)) }
    }
    editing?.let { c ->
        LimitSheet(c.name, state.limitOf(c.id), { onKey(c.id, it) }) { editing = null }
    }
}

@Composable
private fun TotalCard(state: BudgetEditUiState, period: BudgetPeriod) {
    val months = stringArrayResource(R.array.bulan_lengkap)
    val short = stringArrayResource(R.array.bulan_singkat)
    val (s, e) = period.start to period.end
    val range = if (s.monthValue == e.monthValue && s.year == e.year) {
        stringResource(R.string.budget_edit_periode_satu_bulan, s.dayOfMonth, e.dayOfMonth, short[e.monthValue - 1], e.year)
    } else {
        stringResource(R.string.budget_edit_periode, s.dayOfMonth, short[s.monthValue - 1], e.dayOfMonth, short[e.monthValue - 1], e.year)
    }
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.budget_edit_total, months[s.monthValue - 1]), style = MaterialTheme.typography.bodySmall, color = PundiTheme.colors.textSecondary)
            Text(state.total.formatRupiah(), style = MaterialTheme.typography.headlineMedium)
            Text(
                stringResource(R.string.budget_edit_periode_mulai, range, state.startDay),
                style = MaterialTheme.typography.bodySmall,
                color = PundiTheme.colors.textSecondary,
            )
            if (state.total > 0) {
                Row(
                    Modifier.padding(top = 4.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape).padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(painterResource(R.drawable.ic_check), null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(stringResource(R.string.budget_edit_sudah_dibagi), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
    }
}

@Composable
private fun CategoryLimitRow(category: Category, archived: Boolean, limit: Long, onClick: () -> Unit) {
    val name = if (archived) stringResource(R.string.kategori_nama_disembunyikan, category.name) else category.name
    val value = if (limit > 0) limit.formatRupiah() else stringResource(R.string.budget_edit_belum_diatur)
    val cd = stringResource(R.string.budget_edit_baris_cd, name, value)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(role = Role.Button, onClickLabel = stringResource(R.string.budget_edit_ubah_batas), onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = cd }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryBadge(category)
        Text(name, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value, style = MaterialTheme.typography.labelLarge, color = if (limit > 0) MaterialTheme.colorScheme.onSurface else PundiTheme.colors.textSecondary)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LimitSheet(name: String, amount: Long, onKey: (KeypadKey) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp).navigationBarsPadding()) {
            Text(name, style = MaterialTheme.typography.labelLarge, color = PundiTheme.colors.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text(amount.formatRupiah(), style = MaterialTheme.typography.displayMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp))
            Keypad(onKey = onKey)
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.quickadd_selesai)) }
        }
    }
}

@Preview(name = "Atur anggaran terang", showBackground = true, heightDp = 800)
@Preview(name = "Atur anggaran gelap", showBackground = true, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BudgetEditPreview() {
    fun cat(id: String, name: String, icon: String) = Category(id, name, icon, "#E6ECE4")
    val cats = listOf(cat("1", "Makan & Minum", "restaurant"), cat("2", "Transportasi", "directions_car"), cat("3", "Hiburan", "music_note"), cat("4", "Lainnya", "more"))
    PundiTheme {
        BudgetEditContent(
            BudgetEditUiState(
                BudgetPeriod("2026-11", LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)), 1, cats,
                draft = mapOf("1" to 900_000L, "2" to 300_000L, "3" to 200_000L),
            ),
            onBack = {}, onKey = { _, _ -> }, onCopyPrevious = {}, onSave = {},
        )
    }
}
