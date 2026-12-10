package id.pundi.app.ui.budget

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.pundi.app.R
import id.pundi.app.domain.model.BudgetLine
import id.pundi.app.domain.model.BudgetOverview
import id.pundi.app.domain.model.BudgetPeriod
import id.pundi.app.domain.model.BudgetStatus
import id.pundi.app.domain.model.Category
import id.pundi.app.ui.components.categoryIconRes
import id.pundi.app.ui.theme.PundiTheme
import id.pundi.app.util.formatRupiah
import java.time.LocalDate

@Composable
fun BudgetScreen(onAturAnggaran: () -> Unit, viewModel: BudgetViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BudgetContent(state, onAturAnggaran)
}

/** Layar Anggaran (Figma D2-08): donut sisa, Terpakai + Aman/hari, daftar kategori. */
@Composable
fun BudgetContent(state: BudgetUiState, onAturAnggaran: () -> Unit) {
    val overview = state.overview
    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(R.string.nav_anggaran),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = 16.dp),
        )
        when {
            overview == null -> Unit
            state.isEmpty -> BudgetEmpty(onAturAnggaran)
            else -> Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BudgetDonut(overview)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(stringResource(R.string.budget_terpakai), overview.totalSpent.formatRupiah(), Modifier.weight(1f))
                    StatCard(stringResource(R.string.budget_aman_per_hari), overview.safePerDay.formatRupiah(), Modifier.weight(1f))
                }
                CategoryCard(overview.lines, onAturAnggaran)
            }
        }
    }
}

@Composable
private fun BudgetEmpty(onAturAnggaran: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.budget_kosong_judul), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Text(
            stringResource(R.string.budget_kosong_isi),
            style = MaterialTheme.typography.bodyMedium,
            color = PundiTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onAturAnggaran, modifier = Modifier.height(48.dp)) { Text(stringResource(R.string.budget_atur_anggaran)) }
    }
}

@Composable
private fun BudgetDonut(overview: BudgetOverview) {
    val track = MaterialTheme.colorScheme.surface
    val arc = MaterialTheme.colorScheme.primary
    val fraction = if (overview.totalLimit > 0) (overview.totalSpent.toFloat() / overview.totalLimit).coerceIn(0f, 1f) else 0f
    val remaining = (overview.totalLimit - overview.totalSpent).coerceAtLeast(0)
    val month = stringArrayResource(R.array.bulan_lengkap)[overview.period.start.monthValue - 1].uppercase()
    val description = stringResource(R.string.budget_donut_cd, remaining.formatRupiah(), overview.totalLimit.formatRupiah(), month)
    Box(modifier = Modifier.size(212.dp).semantics(mergeDescendants = true) { contentDescription = description }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 22.dp.toPx()
            val inset = stroke / 2
            val size = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(track, 0f, 360f, false, Offset(inset, inset), size, style = Stroke(stroke))
            drawArc(arc, -90f, 360f * fraction, false, Offset(inset, inset), size, style = Stroke(stroke, cap = StrokeCap.Butt))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clearAndSetSemantics { }) {
            Box(Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_nav_anggaran), null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Text(remaining.formatRupiah(), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 8.dp))
            Text(
                stringResource(R.string.budget_sisa_dari, overview.totalLimit.formatRupiah()),
                style = MaterialTheme.typography.bodySmall,
                color = PundiTheme.colors.textSecondary,
            )
            Text(month, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = PundiTheme.colors.textSecondary)
            Text(value, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun CategoryCard(lines: List<BudgetLine>, onAturAnggaran: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.budget_per_kategori), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                TextButton(onClick = onAturAnggaran, modifier = Modifier.height(48.dp)) { Text(stringResource(R.string.budget_atur)) }
            }
            lines.forEach { BudgetLineRow(it) }
        }
    }
}

@Composable
internal fun statusColor(status: BudgetStatus): Color = when (status) {
    BudgetStatus.AMAN -> PundiTheme.colors.statusSafe
    BudgetStatus.WASPADA -> PundiTheme.colors.statusWarning
    BudgetStatus.TERLAMPAUI -> PundiTheme.colors.statusDanger
}

@Composable
private fun BudgetLineRow(line: BudgetLine) {
    val color = statusColor(line.status)
    val statusLabel = stringResource(
        when (line.status) {
            BudgetStatus.AMAN -> R.string.budget_status_aman
            BudgetStatus.WASPADA -> R.string.budget_status_waspada
            BudgetStatus.TERLAMPAUI -> R.string.budget_status_terlampaui
        },
    )
    val detail = stringResource(R.string.budget_dari, line.spent.formatRupiah(), line.limit.formatRupiah())
    val name = if (line.isArchived) stringResource(R.string.kategori_nama_disembunyikan, line.category.name) else line.category.name
    val cd = stringResource(R.string.budget_baris_cd, name, line.percent, statusLabel, detail)
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp).semantics(mergeDescendants = true) { contentDescription = cd },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryBadge(line.category)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(name, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(stringResource(R.string.budget_persen, line.percent), style = MaterialTheme.typography.labelLarge, color = color)
            }
            Text(detail, style = MaterialTheme.typography.bodySmall, color = PundiTheme.colors.textSecondary)
            val fill = (line.percent.coerceIn(0, 100)) / 100f
            Box(Modifier.padding(top = 4.dp).fillMaxWidth().height(4.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
                Box(Modifier.fillMaxWidth(fill).height(4.dp).clip(CircleShape).background(color))
            }
        }
    }
}

@Composable
internal fun CategoryBadge(category: Category) {
    val fallback = MaterialTheme.colorScheme.surfaceVariant
    // color_hex adalah data kategori buatan pengguna, bukan warna layar; hex tak valid jatuh ke warna tema.
    val background = remember(category.colorHex, fallback) {
        runCatching { Color(android.graphics.Color.parseColor(category.colorHex)) }.getOrDefault(fallback)
    }
    Box(Modifier.size(40.dp).clip(CircleShape).background(background), contentAlignment = Alignment.Center) {
        Icon(painterResource(categoryIconRes(category.icon)), null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface)
    }
}

private fun previewOverview(): BudgetOverview {
    fun cat(id: String, name: String, icon: String) = Category(id, name, icon, "#E6ECE4")
    fun line(c: Category, spent: Long, limit: Long, status: BudgetStatus) = BudgetLine(c, limit, spent, (spent * 100 / limit).toInt(), status)
    return BudgetOverview(
        BudgetPeriod("2026-11", LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)),
        listOf(
            line(cat("1", "Hiburan", "music_note"), 208_000, 200_000, BudgetStatus.TERLAMPAUI),
            line(cat("2", "Transportasi", "directions_car"), 255_000, 300_000, BudgetStatus.WASPADA),
            line(cat("3", "Makan & Minum", "restaurant"), 585_000, 900_000, BudgetStatus.AMAN),
            line(cat("4", "Belanja", "shopping_bag"), 60_000, 200_000, BudgetStatus.AMAN),
        ),
        totalLimit = 2_000_000, totalSpent = 1_108_000, status = BudgetStatus.AMAN, daysLeft = 12, safePerDay = 74_000,
    )
}

@Preview(name = "Anggaran terang", showBackground = true, heightDp = 800)
@Preview(name = "Anggaran gelap", showBackground = true, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BudgetPreview() {
    PundiTheme { BudgetContent(BudgetUiState(previewOverview()), onAturAnggaran = {}) }
}

@Preview(name = "Anggaran kosong", showBackground = true, heightDp = 800)
@Composable
private fun BudgetEmptyPreview() {
    PundiTheme { BudgetContent(BudgetUiState(previewOverview().copy(lines = emptyList())), onAturAnggaran = {}) }
}
