package id.pundi.app.ui.importer

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.pundi.app.R
import id.pundi.app.domain.model.BudgetLine
import id.pundi.app.domain.model.BudgetStatus
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.ui.budget.statusColor
import id.pundi.app.ui.theme.PundiTheme
import id.pundi.app.util.formatRupiah

/** D2-06 Berhasil Dicatat (Figma 7:1004). Tanpa tombol "Tinjau N transaksi lain" (Kotak Masuk, T-066). */
@Composable
fun SavedReceiptScreen(onBeranda: () -> Unit, onKotakMasuk: () -> Unit, viewModel: SavedReceiptViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SavedReceiptContent(state, onBeranda, onKotakMasuk)
}

@Composable
fun SavedReceiptContent(state: SavedReceiptUiState, onBeranda: () -> Unit, onKotakMasuk: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.statusBarsPadding().navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 56.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(painterResource(R.drawable.ill_berhasil_dicatat), contentDescription = null, modifier = Modifier.size(200.dp))
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.berhasil_judul),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { heading() },
            )
            state.item?.let { item ->
                Text(
                    item.transaction.amount.formatRupiah(),
                    style = MaterialTheme.typography.displayLarge.copy(letterSpacing = (-0.5).sp),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                val note = item.transaction.note?.takeIf { it.isNotBlank() }
                Text(
                    (if (note == null) item.category.name else stringResource(R.string.berhasil_ringkasan, item.category.name, note)).uppercase(),
                    style = MaterialTheme.typography.bodySmall.copy(letterSpacing = 1.sp),
                    color = PundiTheme.colors.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }
            state.budget?.let {
                Spacer(Modifier.height(8.dp))
                BudgetLeftCard(it)
            }
            Spacer(Modifier.weight(1f))
            Button(onClick = onBeranda, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text(stringResource(R.string.berhasil_kembali_beranda), style = MaterialTheme.typography.labelLarge)
            }
            if (state.pendingCount > 0) {
                FilledTonalButton(onClick = onKotakMasuk, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                    Text(stringResource(R.string.berhasil_tinjau_lain, state.pendingCount), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

/** Sisa anggaran (tidak negatif) dan persen sisanya, dibulatkan ke bawah. */
internal data class BudgetLeft(val amount: Long, val percent: Int)

internal fun budgetLeft(line: BudgetLine): BudgetLeft {
    val left = (line.limit - line.spent).coerceAtLeast(0)
    return BudgetLeft(left, if (line.limit > 0) (left * 100 / line.limit).toInt() else 0)
}

@Composable
private fun BudgetLeftCard(line: BudgetLine) {
    val (left, leftPercent) = budgetLeft(line)
    val color = statusColor(line.status)
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.semantics(mergeDescendants = true) {}.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.berhasil_sisa_anggaran, line.category.name),
                    style = MaterialTheme.typography.bodySmall,
                    color = PundiTheme.colors.textSecondary,
                    modifier = Modifier.weight(1f),
                )
                Text(stringResource(R.string.budget_persen, leftPercent), style = MaterialTheme.typography.labelMedium, color = color)
            }
            Text(
                stringResource(R.string.budget_dari, left.formatRupiah(), line.limit.formatRupiah()),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
                Box(Modifier.fillMaxWidth(leftPercent / 100f).height(8.dp).clip(CircleShape).background(color))
            }
        }
    }
}

@Preview(name = "Terang", showBackground = true, heightDp = 800)
@Preview(name = "Gelap", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, heightDp = 800)
@Composable
private fun SavedReceiptPreview() {
    val category = Category("c1", "Makan & Minum", "restaurant", "#4F7A5C")
    val state = SavedReceiptUiState(
        HistoryItem(Transaction("t1", 45_000, TransactionType.EXPENSE, "c1", "Warung Bu Sri", 0, 0, 0), category),
        BudgetLine(category, limit = 900_000, spent = 585_000, percent = 65, status = BudgetStatus.AMAN),
        pendingCount = 2,
    )
    PundiTheme { SavedReceiptContent(state, onBeranda = {}, onKotakMasuk = {}) }
}
