package id.pundi.app.ui.importer

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.pundi.app.R
import id.pundi.app.domain.model.Category
import id.pundi.app.ui.components.categoryIconRes
import id.pundi.app.ui.theme.PundiTheme
import id.pundi.app.util.formatRupiah
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val timeFormat = DateTimeFormatter.ofPattern("d MMM yyyy · HH.mm", Locale("id", "ID"))

/** D2-05. Tanpa baris Sumber, toggle "Ingat", dan kotak sisa anggaran (T-066/T-067). */
@Composable
fun ConfirmReceiptScreen(
    onClose: () -> Unit,
    onSaved: (transactionId: String) -> Unit,
    onSaveFailed: () -> Unit,
    viewModel: ConfirmReceiptViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentClose by rememberUpdatedState(onClose)
    val currentSaved by rememberUpdatedState(onSaved)
    val currentFailed by rememberUpdatedState(onSaveFailed)
    LaunchedEffect(viewModel) {
        viewModel.events.collect {
            when (it) {
                is ConfirmReceiptEvent.Saved -> currentSaved(it.transactionId)
                ConfirmReceiptEvent.Failed -> currentFailed()
                ConfirmReceiptEvent.Closed -> currentClose()
            }
        }
    }
    ConfirmReceiptContent(
        state = state,
        onBack = viewModel::onIgnore,
        onNoteChange = viewModel::onNoteChange,
        onCategorySelected = viewModel::onCategorySelected,
        onRememberChange = viewModel::onRememberChange,
        onSave = viewModel::onSave,
        onIgnore = viewModel::onIgnore,
    )
}

@Composable
fun ConfirmReceiptContent(
    state: ConfirmReceiptUiState,
    onBack: () -> Unit,
    onNoteChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onRememberChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onIgnore: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.statusBarsPadding().navigationBarsPadding().padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.konfirmasi_kembali))
                }
                Text(
                    stringResource(R.string.konfirmasi_judul),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f).padding(end = 48.dp),
                    textAlign = TextAlign.Center,
                )
            }
            Row(
                modifier = Modifier.align(Alignment.CenterHorizontally)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(R.drawable.ic_cat_sparkle), contentDescription = null, modifier = Modifier.size(16.dp))
                Text(stringResource(R.string.konfirmasi_terdeteksi), style = MaterialTheme.typography.labelLarge)
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(stringResource(R.string.konfirmasi_nominal), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(state.amount.formatRupiah(), style = MaterialTheme.typography.displaySmall)
                    Text(
                        state.occurredAt.format(timeFormat),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.konfirmasi_merchant),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            state.merchant ?: stringResource(R.string.konfirmasi_merchant_kosong),
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                    OutlinedTextField(
                        value = state.note,
                        onValueChange = onNoteChange,
                        label = { Text(stringResource(R.string.konfirmasi_catatan)) },
                        singleLine = true,
                        trailingIcon = { Icon(painterResource(R.drawable.ic_edit), contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            CategoryCard(state, onCategorySelected)
            if (state.canRemember) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        stringResource(R.string.konfirmasi_ingat, state.merchant.orEmpty(), state.selectedCategory?.name.orEmpty()),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(checked = state.remember, onCheckedChange = onRememberChange)
                }
            }
            Box(modifier = Modifier.weight(1f))
            Button(
                onClick = onSave,
                enabled = state.canSave,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            ) { Text(stringResource(R.string.konfirmasi_simpan)) }
            TextButton(onClick = onIgnore, modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp)) {
                Text(stringResource(R.string.konfirmasi_abaikan))
            }
        }
    }
}

@Composable
private fun Card(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(modifier = modifier, shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) { content() }
}

@Composable
private fun CategoryCard(state: ConfirmReceiptUiState, onSelected: (String) -> Unit) {
    val selected = state.selectedCategory
    var open by remember { mutableStateOf(false) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                stringResource(R.string.konfirmasi_kategori),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier.size(44.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    selected?.let { Icon(painterResource(categoryIconRes(it.icon)), contentDescription = null, modifier = Modifier.size(24.dp)) }
                }
                Text(selected?.name.orEmpty(), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Text(
                    stringResource(R.string.konfirmasi_yakin, state.confidence),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Box {
                    val gantiCd = stringResource(R.string.konfirmasi_ganti_cd, selected?.name.orEmpty())
                    TextButton(
                        onClick = { open = true },
                        modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = gantiCd },
                    ) { Text(stringResource(R.string.konfirmasi_ganti)) }
                    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                        state.categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    open = false
                                    onSelected(category.id)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Terang", showBackground = true, widthDp = 360, heightDp = 800)
@Preview(name = "Gelap", showBackground = true, widthDp = 360, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ConfirmReceiptPreview() {
    val makan = Category("c1", "Makan & Minum", "restaurant", "#DDE8DC")
    PundiTheme {
        ConfirmReceiptContent(
            state = ConfirmReceiptUiState(
                amount = 45_000,
                confidence = 92,
                merchant = "Warung Bu Sri",
                occurredAt = LocalDateTime.of(2026, 11, 19, 12, 41),
                note = "Warung Bu Sri",
                categories = listOf(makan),
            ),
            onBack = {}, onNoteChange = {}, onCategorySelected = {}, onRememberChange = {}, onSave = {}, onIgnore = {},
        )
    }
}
