package id.pundi.app.ui.report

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
import id.pundi.app.domain.model.Report
import id.pundi.app.domain.model.ReportMode
import id.pundi.app.domain.model.ReportRange
import id.pundi.app.domain.usecase.previousReportRange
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

private fun previewState(total: Long, change: Int?) = ReportUiState(
    ReportMode.BULANAN,
    ReportRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)),
    canGoNext = false,
    report = Report(
        ReportMode.BULANAN, ReportRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)),
        total, 1_260_000, change, if (total == 0L) 0 else 58_300, emptyList(), emptyList(),
    ),
)

@Preview(name = "Laporan terang", showBackground = true, heightDp = 640)
@Preview(name = "Laporan gelap", showBackground = true, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ReportPreview() = PundiTheme { ReportContent(previewState(1_108_000, -12), {}, {}, {}) }

@Preview(name = "Laporan kosong", showBackground = true, heightDp = 640)
@Composable
private fun ReportEmptyPreview() = PundiTheme { ReportContent(previewState(0, null), {}, {}, {}) }
