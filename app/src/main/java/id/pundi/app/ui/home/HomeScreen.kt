package id.pundi.app.ui.home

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.pundi.app.R
import id.pundi.app.domain.model.BudgetOverview
import id.pundi.app.domain.model.BudgetPeriod
import id.pundi.app.domain.model.BudgetStatus
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.Greeting
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.HomeSummary
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.ui.history.TransactionRow
import id.pundi.app.ui.theme.PundiTheme
import id.pundi.app.util.formatRupiah
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun HomeScreen(
    onCatat: () -> Unit,
    onAnggaran: () -> Unit,
    onLaporan: () -> Unit,
    onLihatSemua: () -> Unit,
    onAturAnggaran: () -> Unit,
    onTransactionClick: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(state, onCatat, onAnggaran, onLaporan, onLihatSemua, onAturAnggaran, onTransactionClick)
}

/** Layar Beranda (Figma D2-01, versi sederhana): salam, hero sisa anggaran, aksi cepat, transaksi terakhir. */
@Composable
fun HomeContent(
    state: HomeUiState,
    onCatat: () -> Unit,
    onAnggaran: () -> Unit,
    onLaporan: () -> Unit,
    onLihatSemua: () -> Unit,
    onAturAnggaran: () -> Unit,
    onTransactionClick: (String) -> Unit,
) {
    val summary = state.summary
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            stringResource(
                when (summary?.greeting ?: Greeting.PAGI) {
                    Greeting.PAGI -> R.string.home_salam_pagi
                    Greeting.SIANG -> R.string.home_salam_siang
                    Greeting.SORE -> R.string.home_salam_sore
                    Greeting.MALAM -> R.string.home_salam_malam
                },
            ),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 16.dp),
        )
        if (summary == null) return@Column
        if (summary.budget == null) HeroEmpty(onAturAnggaran) else Hero(summary.budget)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickAction(painterResource(R.drawable.ic_nav_catat), stringResource(R.string.home_aksi_catat), onCatat, Modifier.weight(1f))
            QuickAction(painterResource(R.drawable.ic_nav_anggaran), stringResource(R.string.nav_anggaran), onAnggaran, Modifier.weight(1f))
            QuickAction(painterResource(R.drawable.ic_nav_laporan), stringResource(R.string.nav_laporan), onLaporan, Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.home_terakhir), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            TextButton(onClick = onLihatSemua, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.home_lihat_semua)) }
        }
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
            if (summary.recent.isEmpty()) {
                Text(
                    stringResource(R.string.home_belum_transaksi),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PundiTheme.colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                )
            } else {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    summary.recent.forEach { TransactionRow(it, state.zone, onClick = { onTransactionClick(it.transaction.id) }) }
                }
            }
        }
    }
}

@Composable
private fun Hero(budget: BudgetOverview) {
    val onHero = MaterialTheme.colorScheme.onPrimary
    val month = stringArrayResource(R.array.bulan_lengkap)[budget.period.start.monthValue - 1]
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.primary, contentColor = onHero) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.home_sisa_anggaran, month), style = MaterialTheme.typography.bodySmall)
            Text(budget.remaining.formatRupiah(), style = MaterialTheme.typography.displaySmall)
            Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(onHero.copy(alpha = 0.3f))) {
                Box(Modifier.fillMaxWidth(budget.spentFraction).height(8.dp).clip(CircleShape).background(onHero))
            }
            Row(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.home_terpakai, budget.totalSpent.formatRupiah()), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                Text(stringResource(R.string.home_hari_lagi, budget.daysLeft), style = MaterialTheme.typography.bodySmall)
            }
            Text(
                if (budget.status == BudgetStatus.TERLAMPAUI) {
                    stringResource(R.string.home_terlampaui)
                } else {
                    stringResource(R.string.home_aman_per_hari, budget.safePerDay.formatRupiah())
                },
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.background(onHero.copy(alpha = 0.2f), CircleShape).padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun HeroEmpty(onAturAnggaran: () -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.home_kosong_judul), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.home_kosong_isi), style = MaterialTheme.typography.bodySmall)
            Button(
                onClick = onAturAnggaran,
                modifier = Modifier.heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onPrimary, contentColor = MaterialTheme.colorScheme.primary),
            ) { Text(stringResource(R.string.budget_atur_anggaran)) }
        }
    }
}

@Composable
private fun QuickAction(icon: Painter, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier.heightIn(min = 48.dp), shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
        Column(
            Modifier.clickable(role = Role.Button, onClick = onClick).padding(vertical = 12.dp).fillMaxWidth().semantics(mergeDescendants = true) { },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(icon, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

private fun previewSummary(empty: Boolean = false): HomeSummary {
    val zone = ZoneId.systemDefault()
    fun item(id: String, note: String, cat: Category, amount: Long, h: Int) = HistoryItem(
        Transaction(id, amount, TransactionType.EXPENSE, cat.id, note, LocalDate.now().atTime(h, 15).atZone(zone).toInstant().toEpochMilli(), 0, 0),
        cat,
    )
    val makan = Category("1", "Makan & Minum", "restaurant", "#E6ECE4")
    val transport = Category("2", "Transportasi", "directions_car", "#F6EBD8")
    return HomeSummary(
        Greeting.SORE,
        if (empty) null else BudgetOverview(
            BudgetPeriod("2026-11", LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)),
            emptyList(), 2_000_000, 1_108_000, BudgetStatus.AMAN, 12, 74_000,
        ),
        if (empty) emptyList() else listOf(item("a", "Warung Bu Sri", makan, 45_000, 12), item("b", "Bensin", transport, 25_000, 8), item("c", "Kopi susu", makan, 18_000, 7)),
    )
}

@Composable
private fun Preview(empty: Boolean) = PundiTheme {
    HomeContent(HomeUiState(previewSummary(empty)), {}, {}, {}, {}, {}, {})
}

@Preview(name = "Beranda terang", showBackground = true, heightDp = 800)
@Preview(name = "Beranda gelap", showBackground = true, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomePreview() = Preview(empty = false)

@Preview(name = "Beranda kosong", showBackground = true, heightDp = 800)
@Composable
private fun HomeEmptyPreview() = Preview(empty = true)
