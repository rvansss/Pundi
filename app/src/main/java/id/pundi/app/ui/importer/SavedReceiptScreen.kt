package id.pundi.app.ui.importer

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
import id.pundi.app.ui.theme.PundiTheme
import id.pundi.app.util.formatRupiah

/**
 * D2-06 Berhasil Dicatat. Tanpa sisa anggaran kategori, tautan Kotak Masuk (T-066),
 * dan tawaran "ingat merchant ini" (T-067).
 */
@Composable
fun SavedReceiptScreen(
    onDetail: (String) -> Unit,
    onDone: () -> Unit,
    viewModel: SavedReceiptViewModel = hiltViewModel(),
) {
    val item by viewModel.item.collectAsStateWithLifecycle()
    SavedReceiptContent(item, onDetail = { onDetail(viewModel.id) }, onDone = onDone)
}

@Composable
fun SavedReceiptContent(item: HistoryItem?, onDetail: () -> Unit, onDone: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.statusBarsPadding().navigationBarsPadding().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier.size(72.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(36.dp),
                    )
                }
                Text(
                    stringResource(R.string.berhasil_judul),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() },
                )
                if (item != null) {
                    Text(
                        item.transaction.amount.formatRupiah(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    val note = item.transaction.note?.takeIf { it.isNotBlank() }
                    Text(
                        if (note == null) item.category.name else stringResource(R.string.berhasil_ringkasan, item.category.name, note),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            OutlinedButton(onClick = onDetail, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text(stringResource(R.string.berhasil_lihat_detail))
            }
            Button(onClick = onDone, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text(stringResource(R.string.berhasil_selesai))
            }
        }
    }
}

@Preview(name = "Terang", showBackground = true)
@Preview(name = "Gelap", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun SavedReceiptPreview() {
    val item = HistoryItem(
        Transaction("t1", 45_000, TransactionType.EXPENSE, "c1", "Warung Bu Sri", 0, 0, 0),
        Category("c1", "Makan", "restaurant", "#4F7A5C"),
    )
    PundiTheme { SavedReceiptContent(item, onDetail = {}, onDone = {}) }
}
