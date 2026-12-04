package id.pundi.app.ui.report

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.pundi.app.R
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.CategoryShare
import id.pundi.app.domain.model.Report
import id.pundi.app.domain.model.ReportBucket
import id.pundi.app.domain.model.ReportMode
import id.pundi.app.domain.model.ReportRange
import id.pundi.app.domain.usecase.previousReportRange
import id.pundi.app.ui.budget.CategoryBadge
import id.pundi.app.ui.theme.PundiTheme
import id.pundi.app.util.formatRupiah
import java.time.LocalDate
import kotlin.math.abs

@Composable
fun ReportScreen(viewModel: ReportViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ReportContent(state, viewModel::onModeChange, viewModel::onPrevious, viewModel::onNext)
}

/** Layar Laporan (Figma D2-13, bagian atas): mode, periode, total + perbandingan + rata-rata. */
@Composable
fun ReportContent(state: ReportUiState, onModeChange: (ReportMode) -> Unit, onPrevious: () -> Unit, onNext: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(R.string.nav_laporan), style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        )
        ModeToggle(state.mode, onModeChange)
        PeriodPicker(periodLabel(state.mode, state.range), state.canGoNext, onPrevious, onNext)
        state.report?.let { report ->
            TotalCard(report, state)
            if (report.total > 0L) {
                BarsCard(report, state.today)
                if (report.categories.isNotEmpty()) CategoriesCard(report.categories)
            }
            if (report.total == 0L) {
                Text(
                    stringResource(R.string.laporan_kosong), style = MaterialTheme.typography.bodyMedium,
                    color = PundiTheme.colors.textSecondary, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                )
            }
        }
    }
}

@Composable
private fun ModeToggle(mode: ReportMode, onModeChange: (ReportMode) -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
        Row(Modifier.padding(4.dp)) {
            listOf(ReportMode.MINGGUAN to R.string.laporan_mingguan, ReportMode.BULANAN to R.string.laporan_bulanan).forEach { (m, label) ->
                val selected = m == mode
                Box(
                    Modifier.weight(1f).height(48.dp).background(if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                        .selectable(selected, role = Role.Tab) { onModeChange(m) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        stringResource(label), style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.primary else PundiTheme.colors.textSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun PeriodPicker(label: String, canGoNext: Boolean, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrevious, modifier = Modifier.size(48.dp)) {
            Icon(painterResource(R.drawable.ic_chevron_right), stringResource(R.string.laporan_sebelumnya), Modifier.graphicsLayer { rotationZ = 180f })
        }
        Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        IconButton(onClick = onNext, enabled = canGoNext, modifier = Modifier.size(48.dp)) {
            Icon(painterResource(R.drawable.ic_chevron_right), stringResource(R.string.laporan_berikutnya))
        }
    }
}

@Composable
private fun TotalCard(report: Report, state: ReportUiState) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.laporan_total), style = MaterialTheme.typography.bodySmall, color = PundiTheme.colors.textSecondary)
            Text(report.total.formatRupiah(), style = MaterialTheme.typography.headlineMedium)
            report.changePercent?.let { Comparison(it, previousName(state)) }
            Text(
                stringResource(R.string.laporan_rata_rata, report.averagePerDay.formatRupiah()),
                style = MaterialTheme.typography.bodySmall, color = PundiTheme.colors.textSecondary,
            )
        }
    }
}

@Composable
private fun previousName(state: ReportUiState): String =
    if (state.mode == ReportMode.BULANAN) monthName(previousReportRange(state.mode, state.range).start) else stringResource(R.string.laporan_pekan_lalu)

@Composable
private fun Comparison(percent: Int, previous: String) {
    val saving = percent < 0
    val text = when {
        percent < 0 -> stringResource(R.string.laporan_lebih_hemat, abs(percent), previous)
        percent > 0 -> stringResource(R.string.laporan_lebih_boros, percent, previous)
        else -> stringResource(R.string.laporan_sama, previous)
    }
    val container = if (saving || percent == 0) MaterialTheme.colorScheme.primaryContainer else PundiTheme.colors.dangerContainer
    val content = if (saving || percent == 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    Row(
        Modifier.background(container, CircleShape).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (percent != 0) Icon(painterResource(if (saving) R.drawable.ic_trending_down else R.drawable.ic_trending_up), null, Modifier.size(16.dp), tint = content)
        Text(text, style = MaterialTheme.typography.labelMedium, color = content)
    }
}

@Composable
private fun BarsCard(report: Report, today: LocalDate) {
    val weekly = report.mode == ReportMode.MINGGUAN
    val highlight = highlightIndex(report.buckets, today)
    val max = report.buckets.maxOfOrNull { it.total } ?: 0L
    val todayBucket = report.buckets.firstOrNull { today >= it.range.start && today <= it.range.end }
    val title = stringResource(if (weekly) R.string.laporan_per_hari else R.string.laporan_per_minggu)
    val labels = report.buckets.map { bucketLabel(report.mode, it.range) }
    val items = report.buckets.indices.map {
        stringResource(R.string.laporan_grafik_item, labels[it], report.buckets[it].total.formatRupiah())
    }
    val cd = title + ": " + items.joinToString("; ")
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                // Ringkasan hanya untuk periode yang memuat hari ini; selain itu disembunyikan.
                todayBucket?.let {
                    Text(
                        stringResource(if (weekly) R.string.laporan_hari_ini else R.string.laporan_minggu_ini, it.total.formatRupiah()),
                        style = MaterialTheme.typography.bodySmall, color = PundiTheme.colors.textSecondary,
                    )
                }
            }
            Row(Modifier.fillMaxWidth().height(176.dp).clearAndSetSemantics { contentDescription = cd }, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                report.buckets.forEachIndexed { i, b ->
                    val on = i == highlight
                    Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.Bottom, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            formatCompact(b.total), style = MaterialTheme.typography.labelSmall, maxLines = 1,
                            color = if (on) MaterialTheme.colorScheme.primary else PundiTheme.colors.textSecondary,
                        )
                        Box(
                            Modifier.padding(top = 4.dp).fillMaxWidth(0.8f).widthIn(max = 44.dp).height(barHeightDp(b.total, max).dp)
                                .background(
                                    when {
                                        on -> MaterialTheme.colorScheme.primary
                                        b.total > 0 -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    RoundedCornerShape(10.dp),
                                ),
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth().clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                labels.forEach { Text(it, Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = PundiTheme.colors.textSecondary, textAlign = TextAlign.Center, maxLines = 1) }
            }
        }
    }
}

@Composable
private fun CategoriesCard(categories: List<CategoryShare>) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.laporan_per_kategori), style = MaterialTheme.typography.labelLarge)
            categories.forEach { share ->
                val amount = share.total.formatRupiah()
                val cd = stringResource(R.string.laporan_kategori_cd, share.category.name, amount, share.percent)
                Row(
                    Modifier.fillMaxWidth().semantics(mergeDescendants = true) { contentDescription = cd },
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    CategoryBadge(share.category)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(share.category.name, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(amount, style = MaterialTheme.typography.labelLarge)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.weight(1f).height(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
                                Box(Modifier.fillMaxWidth(share.percent.coerceIn(0, 100) / 100f).height(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                            }
                            Text(stringResource(R.string.budget_persen, share.percent), style = MaterialTheme.typography.bodySmall, color = PundiTheme.colors.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

private fun previewState(total: Long, change: Int?) = ReportUiState(
    ReportMode.BULANAN,
    ReportRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)),
    canGoNext = false,
    today = LocalDate.of(2026, 11, 17),
    report = Report(
        ReportMode.BULANAN, ReportRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)),
        total, 1_260_000, change, if (total == 0L) 0 else 58_300,
        if (total == 0L) emptyList() else listOf(312_000L, 365_000L, 431_000L, 0L, 0L).zip(listOf(1 to 7, 8 to 14, 15 to 21, 22 to 28, 29 to 30)) { t, d ->
            ReportBucket(ReportRange(LocalDate.of(2026, 11, d.first), LocalDate.of(2026, 11, d.second)), t)
        },
        if (total == 0L) emptyList() else listOf(
            CategoryShare(Category("1", "Makan & Minum", "restaurant", "#E6ECE4"), 585_000, 53),
            CategoryShare(Category("2", "Transportasi", "directions_car", "#F6EBD8"), 255_000, 23),
        ),
    ),
)

@Preview(name = "Laporan terang", showBackground = true, heightDp = 1000)
@Preview(name = "Laporan gelap", showBackground = true, heightDp = 1000, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ReportPreview() = PundiTheme { ReportContent(previewState(1_108_000, -12), {}, {}, {}) }

@Preview(name = "Laporan kosong", showBackground = true, heightDp = 1000)
@Composable
private fun ReportEmptyPreview() = PundiTheme { ReportContent(previewState(0, null), {}, {}, {}) }
