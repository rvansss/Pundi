package id.pundi.app.ui.history

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextField
import androidx.compose.material3.FilterChip
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.pundi.app.R
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.TransactionSource
import id.pundi.app.domain.model.DayGroup
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.ui.components.categoryIconRes
import id.pundi.app.ui.theme.PundiTheme
import id.pundi.app.util.formatRupiah
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

@Composable
fun HistoryScreen(
    onTransactionClick: (String) -> Unit,
    onAddTransaction: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryContent(state, viewModel::onQueryChange, viewModel::onCategorySelected, viewModel::onSourceSelected, viewModel::onMonthSelected, onTransactionClick, onAddTransaction)
}

/** Layar Riwayat (Figma D2-10): pencarian, filter kategori, ringkasan bulan, daftar per hari. */
@Composable
fun HistoryContent(
    state: HistoryUiState,
    onQueryChange: (String) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onSourceSelected: (TransactionSource?) -> Unit,
    onMonthSelected: (YearMonth) -> Unit,
    onTransactionClick: (String) -> Unit,
    onAddTransaction: () -> Unit,
) {
    val zone = remember { ZoneId.systemDefault() }
    val monthsFull = stringArrayResource(R.array.bulan_lengkap).toList()
    val monthsShort = stringArrayResource(R.array.bulan_singkat).toList()
    val dayNames = stringArrayResource(R.array.hari_singkat).toList()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.nav_riwayat),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            )
        }
        if (!state.showEmptyState) item { SearchField(state.query, onQueryChange) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MonthFilter(state, monthsFull, onMonthSelected)
                CategoryFilter(state.categoryOptions, state.selectedCategoryId, onCategorySelected)
                SourceFilter(state.selectedSource, onSourceSelected)
            }
        }
        if (state.showEmptyState) {
            item {
                EmptyHistory(monthLabel(state.selectedMonth, state.today, monthsFull), onAddTransaction)
            }
        } else {
            item { SummaryCard(state.summary, monthsFull) }
        }
        if (state.groups.isEmpty() && state.hasActiveFilter) {
            item {
                Text(
                    stringResource(R.string.history_tidak_ada_hasil),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                )
            }
        }
        items(state.groups, key = { it.date.toEpochDay() }) { group ->
            DaySection(group, dayHeader(group.date, state.today, dayNames, monthsShort), zone, onTransactionClick)
        }
    }
}

@Composable
private fun EmptyHistory(monthName: String, onAdd: () -> Unit) {
    var showGuide by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(modifier = Modifier.size(132.dp)) {
            Box(
                modifier = Modifier.size(120.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(R.drawable.ic_receipt), contentDescription = null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Box(
                modifier = Modifier.size(40.dp).align(Alignment.BottomEnd).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(R.drawable.ic_nav_catat), contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
        Text(stringResource(R.string.history_kosong_judul, monthName), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Text(
            stringResource(R.string.history_kosong_isi),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onAdd, shape = CircleShape, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text(stringResource(R.string.history_catat), style = MaterialTheme.typography.labelLarge)
        }
        OutlinedButton(onClick = { showGuide = true }, shape = CircleShape, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text(stringResource(R.string.history_cara_bagikan), style = MaterialTheme.typography.labelLarge)
        }
    }
    if (showGuide) {
        AlertDialog(
            onDismissRequest = { showGuide = false },
            title = { Text(stringResource(R.string.history_cara_bagikan_judul)) },
            text = { Text(stringResource(R.string.history_cara_bagikan_isi)) },
            confirmButton = { TextButton(onClick = { showGuide = false }) { Text(stringResource(R.string.history_cara_bagikan_tutup)) } },
        )
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = { Text(stringResource(R.string.history_cari)) },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun MonthFilter(state: HistoryUiState, monthsFull: List<String>, onSelected: (YearMonth) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        FilterChip(
            selected = true,
            onClick = { expanded = true },
            label = { Text(monthLabel(state.selectedMonth, state.today, monthsFull)) },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            state.monthOptions.forEach { month ->
                DropdownMenuItem(
                    text = { Text(monthLabel(month, state.today, monthsFull)) },
                    onClick = { onSelected(month); expanded = false },
                )
            }
        }
    }
}

@Composable
private fun CategoryFilter(options: List<Category>, selectedId: String?, onSelected: (String?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val selected = options.firstOrNull { it.id == selectedId }
    Box {
        FilterChip(
            selected = selectedId != null,
            onClick = { expanded = true },
            label = { Text(selected?.name ?: stringResource(R.string.history_kategori)) },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.history_semua_kategori)) },
                onClick = { onSelected(null); expanded = false },
            )
            options.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category.name) },
                    onClick = { onSelected(category.id); expanded = false },
                )
            }
        }
    }
}

@Composable
private fun SourceFilter(selected: TransactionSource?, onSelected: (TransactionSource?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        FilterChip(
            selected = selected != null,
            onClick = { expanded = true },
            label = { Text(stringResource(selected.labelRes())) },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            listOf(null, TransactionSource.MANUAL, TransactionSource.SHARE).forEach { source ->
                DropdownMenuItem(
                    text = { Text(stringResource(if (source == null) R.string.history_semua_sumber else source.labelRes())) },
                    onClick = { onSelected(source); expanded = false },
                )
            }
        }
    }
}

private fun TransactionSource?.labelRes() = when (this) {
    null -> R.string.history_sumber
    TransactionSource.MANUAL -> R.string.history_sumber_manual
    TransactionSource.SHARE -> R.string.history_sumber_bagikan
}

@Composable
private fun SummaryCard(summary: MonthSummary, monthsFull: List<String>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                stringResource(R.string.history_total_bulan, monthsFull[summary.monthNumber - 1]),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                summary.expenseTotal.formatRupiah(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Text(
            stringResource(R.string.history_jumlah_transaksi, summary.count),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun DaySection(group: DayGroup, header: DayHeader, zone: ZoneId, onTransactionClick: (String) -> Unit) {
    val title = when (header.relative) {
        RelativeDay.Today -> stringResource(R.string.history_hari_ini, header.text)
        RelativeDay.Yesterday -> stringResource(R.string.history_kemarin, header.text)
        RelativeDay.Other -> header.text
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            Text((-group.expenseTotal).formatRupiah(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                group.items.forEach { TransactionRow(it, zone, onClick = { onTransactionClick(it.transaction.id) }) }
            }
        }
    }
}

@Composable
internal fun TransactionRow(item: HistoryItem, zone: ZoneId, onClick: () -> Unit) {
    val tx = item.transaction
    val title = tx.note ?: item.category.name
    val time = formatTime(tx.occurredAt, zone)
    val subtitle = if (tx.note != null) "${item.category.name} · $time" else time
    val signed = formatSigned(tx.amount, tx.type)

    Row(
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CategoryBadge(item.category)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(signed, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun CategoryBadge(category: Category) {
    val fallback = MaterialTheme.colorScheme.surfaceVariant
    // color_hex adalah data kategori buatan pengguna, bukan warna layar; hex tak valid jatuh ke warna tema.
    val background = remember(category.colorHex, fallback) {
        runCatching { Color(android.graphics.Color.parseColor(category.colorHex)) }.getOrDefault(fallback)
    }
    Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(background), contentAlignment = Alignment.Center) {
        Icon(painterResource(categoryIconRes(category.icon)), contentDescription = null, modifier = Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onSurface)
    }
}

@Preview(name = "Riwayat kosong", showBackground = true, heightDp = 800)
@Composable
private fun HistoryEmptyPreview() {
    val today = LocalDate.now()
    PundiTheme {
        HistoryContent(
            HistoryUiState(today, YearMonth.from(today), listOf(YearMonth.from(today)), MonthSummary(today.monthValue, 0, 0)),
            onQueryChange = {}, onCategorySelected = {}, onSourceSelected = {}, onMonthSelected = {}, onTransactionClick = {}, onAddTransaction = {},
        )
    }
}

@Preview(name = "Riwayat terang", showBackground = true, heightDp = 800)
@Preview(name = "Riwayat gelap", showBackground = true, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HistoryPreview() {
    val today = LocalDate.now()
    val zone = ZoneId.systemDefault()
    fun item(id: String, note: String?, cat: Category, amount: Long, hour: Int) = HistoryItem(
        Transaction(id, amount, TransactionType.EXPENSE, cat.id, note, today.atTime(hour, 41).atZone(zone).toInstant().toEpochMilli(), 0, 0),
        cat,
    )
    val makan = Category("1", "Makan & Minum", "restaurant", "#DDE8DC")
    val transport = Category("2", "Transportasi", "directions_car", "#F6EBD8")
    val items = listOf(item("a", "Warung Bu Sri", makan, 45_000, 12), item("b", null, transport, 25_000, 8))
    PundiTheme {
        HistoryContent(
            HistoryUiState(
                today = today,
                selectedMonth = YearMonth.from(today),
                monthOptions = listOf(YearMonth.from(today)),
                summary = MonthSummary(today.monthValue, 70_000, 2),
                groups = listOf(DayGroup(today, items, 70_000, 0)),
                categoryOptions = listOf(makan, transport),
            ),
            onQueryChange = {},
            onCategorySelected = {},
            onSourceSelected = {},
            onMonthSelected = {},
            onTransactionClick = {},
            onAddTransaction = {},
        )
    }
}
