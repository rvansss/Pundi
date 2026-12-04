package id.pundi.app.ui.detail

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.pundi.app.R
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.ui.components.categoryIconRes
import id.pundi.app.ui.history.formatFullDate
import id.pundi.app.ui.history.formatSigned
import id.pundi.app.ui.history.formatTime
import id.pundi.app.ui.theme.PundiTheme
import java.time.Instant
import java.time.ZoneId

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onDeleted: (String) -> Unit,
    onDeleteFailed: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is DetailEvent.Deleted -> onDeleted(event.id)
                DetailEvent.DeleteFailed -> onDeleteFailed()
            }
        }
    }
    DetailContent(state, onBack, onEdit, viewModel::onDelete)
}

/**
 * Layar Detail Transaksi (Figma D2-11): kartu ringkas + baris kategori/tanggal/jam/catatan.
 * Badge impor, keyakinan baca, dampak anggaran, serta tombol Hapus/Ubah menyusul di tugas masing-masing.
 */
@Composable
fun DetailContent(state: DetailUiState, onBack: () -> Unit, onEdit: (String) -> Unit, onDelete: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding(),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(48.dp)) {
            IconButton(onClick = onBack, modifier = Modifier.padding(start = 16.dp).align(Alignment.CenterStart)) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.detail_kembali))
            }
            Text(
                stringResource(R.string.detail_title),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        when (state) {
            DetailUiState.Loading -> Unit
            DetailUiState.NotFound -> Text(
                stringResource(R.string.detail_tidak_ditemukan),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
            )
            is DetailUiState.Found -> FoundContent(state.item, onEdit, onDelete)
        }
    }
}

@Composable
private fun FoundContent(item: HistoryItem, onEdit: (String) -> Unit, onDelete: () -> Unit) {
    val zone = remember { ZoneId.systemDefault() }
    val tx = item.transaction
    val date = remember(tx.occurredAt) { Instant.ofEpochMilli(tx.occurredAt).atZone(zone).toLocalDate() }
    val dayNames = stringArrayResource(R.array.hari_singkat).toList()
    val monthNames = stringArrayResource(R.array.bulan_singkat).toList()

    Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CategoryAvatar(item.category)
                Text(tx.note ?: item.category.name, style = MaterialTheme.typography.titleMedium)
                Text(formatSigned(tx.amount, tx.type), style = MaterialTheme.typography.displayMedium)
            }
        }
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                InfoRow(stringResource(R.string.detail_kategori), item.category.name)
                InfoRow(stringResource(R.string.detail_tanggal), formatFullDate(date, dayNames, monthNames))
                InfoRow(stringResource(R.string.detail_jam), formatTime(tx.occurredAt, zone))
                tx.note?.let { InfoRow(stringResource(R.string.detail_catatan), it) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            FilledTonalButton(
                onClick = onDelete,
                shape = CircleShape,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.error,
                ),
                modifier = Modifier.weight(1f).height(52.dp),
            ) {
                Text(stringResource(R.string.detail_hapus), style = MaterialTheme.typography.labelLarge)
            }
            Button(onClick = { onEdit(tx.id) }, shape = CircleShape, modifier = Modifier.weight(1f).height(52.dp)) {
                Text(stringResource(R.string.detail_ubah), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End, modifier = Modifier.padding(start = 16.dp))
    }
}

@Composable
private fun CategoryAvatar(category: Category) {
    val fallback = MaterialTheme.colorScheme.surfaceVariant
    // color_hex adalah data kategori buatan pengguna, bukan warna layar; hex tak valid jatuh ke warna tema.
    val background = remember(category.colorHex, fallback) {
        runCatching { Color(android.graphics.Color.parseColor(category.colorHex)) }.getOrDefault(fallback)
    }
    Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(background), contentAlignment = Alignment.Center) {
        Icon(painterResource(categoryIconRes(category.icon)), contentDescription = null, modifier = Modifier.size(28.dp), tint = MaterialTheme.colorScheme.onSurface)
    }
}

@Preview(name = "Detail terang", showBackground = true, heightDp = 800)
@Preview(name = "Detail gelap", showBackground = true, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DetailPreview() {
    val cat = Category("c", "Belanja", "shopping_bag", "#F6EBD8")
    val tx = Transaction("t", 32_500, TransactionType.EXPENSE, "c", "Sabun & camilan", System.currentTimeMillis(), 0, 0)
    PundiTheme { DetailContent(DetailUiState.Found(HistoryItem(tx, cat)), onBack = {}, onEdit = {}, onDelete = {}) }
}
