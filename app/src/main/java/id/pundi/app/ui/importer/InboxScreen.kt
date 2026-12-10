package id.pundi.app.ui.importer

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import id.pundi.app.domain.model.ImportItem
import id.pundi.app.domain.model.ImportSource
import id.pundi.app.domain.model.ImportStatus
import id.pundi.app.ui.budget.CategoryBadge
import id.pundi.app.ui.theme.PundiTheme
import id.pundi.app.util.formatRupiah
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val MINUTE = 60_000L
private const val HOUR = 60 * MINUTE
private val dateFormat = DateTimeFormatter.ofPattern("d MMM, HH.mm", Locale("id", "ID"))
private const val CHIP_SUGGESTIONS = 2

/** D2-07 (Figma 7:1057). */
@Composable
fun InboxScreen(onBack: () -> Unit, viewModel: InboxViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    InboxContent(
        state, System.currentTimeMillis(), onBack, viewModel::onCategoryChosen, viewModel::onApprove,
        viewModel::onDismiss, viewModel::onApproveConfident, viewModel::onUndo,
    )
}

@Composable
fun InboxContent(
    state: InboxUiState,
    now: Long,
    onBack: () -> Unit,
    onCategoryChosen: (itemId: String, categoryId: String) -> Unit,
    onApprove: (String) -> Unit,
    onDismiss: (String) -> Unit,
    onApproveConfident: () -> Unit,
    onUndo: (String) -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.height(56.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.inbox_kembali))
                    }
                }
                Text(
                    stringResource(R.string.inbox_judul),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f).padding(end = 40.dp),
                    textAlign = TextAlign.Center,
                )
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.inbox_dari_share),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PundiTheme.colors.textSecondary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    stringResource(R.string.inbox_menunggu, state.pendingCount),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.background(PundiTheme.colors.accentContainer, CircleShape).padding(horizontal = 10.dp, vertical = 2.dp),
                )
            }
            if (state.rows.isEmpty() && state.autoSaved.isEmpty()) {
                Text(
                    stringResource(R.string.inbox_kosong),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PundiTheme.colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(32.dp),
                )
            } else {
                LazyColumn(Modifier.weight(1f), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp)) {
                    items(state.rows, key = { it.item.id }) { row ->
                        InboxCard(row, state.categories, now, onCategoryChosen, onApprove, onDismiss)
                    }
                    items(state.autoSaved, key = { "auto-" + it.item.id }) { row ->
                        InboxCard(row, state.categories, now, onCategoryChosen, onApprove, onDismiss, autoSaved = true, onUndo = onUndo)
                    }
                }
            }
            Button(
                onClick = onApproveConfident,
                enabled = state.confidentCount > 0,
                modifier = Modifier.fillMaxWidth().padding(20.dp).heightIn(min = 52.dp),
            ) { Text(stringResource(R.string.inbox_setujui_yakin, state.confidentCount), style = MaterialTheme.typography.labelLarge) }
        }
    }
}

@Composable
private fun InboxCard(
    row: InboxRow,
    categories: List<Category>,
    now: Long,
    onCategoryChosen: (String, String) -> Unit,
    onApprove: (String) -> Unit,
    onDismiss: (String) -> Unit,
    autoSaved: Boolean = false,
    onUndo: (String) -> Unit = {},
) {
    val item = row.item
    val name = item.merchant ?: stringResource(R.string.inbox_tanpa_nama)
    Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.width(16.dp).fillMaxHeight().padding(top = 4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.size(12.dp).background(if (autoSaved) PundiTheme.colors.statusSafe else MaterialTheme.colorScheme.primary, CircleShape))
            Box(Modifier.width(2.dp).weight(1f).background(MaterialTheme.colorScheme.outline))
        }
        Column(Modifier.weight(1f).padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(R.string.inbox_label, sourceLabel(item.source), timeLabel(item.createdAt, now)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (row.category != null) {
                            CategoryBadge(row.category)
                        } else {
                            Box(Modifier.size(40.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape), contentAlignment = Alignment.Center) {
                                Icon(painterResource(R.drawable.ic_cat_sparkle), null, Modifier.size(20.dp))
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(name, style = MaterialTheme.typography.labelLarge)
                            if (row.category != null) {
                                Text(
                                    stringResource(R.string.inbox_kategori_yakin, row.category.name, item.confidence),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PundiTheme.colors.textSecondary,
                                )
                            } else {
                                Text(stringResource(R.string.inbox_kategori_belum), style = MaterialTheme.typography.bodySmall, color = PundiTheme.colors.statusWarning)
                            }
                        }
                        Text(item.amount.formatRupiah(), style = MaterialTheme.typography.labelLarge)
                    }
                    if (!autoSaved && row.category == null) CategoryChips(categories, onPick = { onCategoryChosen(item.id, it) })
                    if (autoSaved) {
                        val undoCd = stringResource(R.string.inbox_urungkan_cd, name)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(painterResource(R.drawable.ic_check), null, Modifier.size(18.dp), tint = PundiTheme.colors.statusSafe)
                            Text(stringResource(R.string.inbox_tersimpan_otomatis), style = MaterialTheme.typography.bodySmall, color = PundiTheme.colors.statusSafe)
                            TextButton(onClick = { onUndo(item.id) }, modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = undoCd }) {
                                Text(stringResource(R.string.inbox_urungkan), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    } else {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)) {
                            RoundAction(R.drawable.ic_close, stringResource(R.string.inbox_abaikan_cd, name), filled = false, enabled = true) { onDismiss(item.id) }
                            RoundAction(R.drawable.ic_check, stringResource(R.string.inbox_setujui_cd, name), filled = true, enabled = row.canApprove) { onApprove(item.id) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryChips(categories: List<Category>, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        categories.take(CHIP_SUGGESTIONS).forEach { Chip(it.name) { onPick(it.id) } }
        Box {
            Chip(stringResource(R.string.inbox_pilih)) { open = true }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                categories.forEach { c -> DropdownMenuItem(text = { Text(c.name) }, onClick = { open = false; onPick(c.id) }) }
            }
        }
    }
}

@Composable
private fun Chip(text: String, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
        Text(text, style = MaterialTheme.typography.labelMedium, modifier = Modifier.heightIn(min = 36.dp).padding(horizontal = 12.dp, vertical = 8.dp))
    }
}

@Composable
private fun RoundAction(icon: Int, description: String, filled: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val container = when {
        !filled -> MaterialTheme.colorScheme.surface
        enabled -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    Surface(
        onClick = onClick, enabled = enabled, shape = CircleShape, color = container,
        border = if (filled) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.size(48.dp).semantics { contentDescription = description },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), null, Modifier.size(18.dp), tint = if (filled && enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun sourceLabel(source: ImportSource) = stringResource(
    when (source) {
        ImportSource.EWALLET -> R.string.inbox_sumber_ewallet
        ImportSource.MBANKING -> R.string.inbox_sumber_mbanking
        ImportSource.UNKNOWN -> R.string.inbox_sumber_lain
    },
)

@Composable
private fun timeLabel(at: Long, now: Long): String {
    val age = (now - at).coerceAtLeast(0)
    return when {
        age < MINUTE -> stringResource(R.string.inbox_waktu_baru)
        age < HOUR -> stringResource(R.string.inbox_waktu_menit, (age / MINUTE).toInt())
        age < 24 * HOUR -> stringResource(R.string.inbox_waktu_jam, (age / HOUR).toInt())
        else -> dateFormat.format(Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault()))
    }
}

@Preview(name = "Terang", showBackground = true, heightDp = 800)
@Preview(name = "Gelap", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, heightDp = 800)
@Composable
private fun InboxPreview() {
    val transport = Category("c2", "Transportasi", "directions_car", "#F6EBD8")
    val kos = Category("c3", "Kos", "home", "#E6ECE4")
    fun item(id: String, merchant: String, amount: Long, src: ImportSource, conf: Int, cat: String?, ago: Long) =
        ImportItem(id, amount, merchant, 0, src, cat, conf, ImportStatus.PENDING, null, 1_000_000 - ago, 0)
    val state = InboxUiState(
        rows = listOf(
            InboxRow(item("1", "Ojek online", 25_000, ImportSource.EWALLET, 88, "c2", 10 * MINUTE), transport),
            InboxRow(item("2", "Transfer ke Andi", 150_000, ImportSource.MBANKING, 40, null, HOUR), null),
        ),
        autoSaved = listOf(InboxRow(item("3", "Minimarket", 32_500, ImportSource.EWALLET, 96, "c2", 20 * HOUR), transport)),
        categories = listOf(kos, transport),
    )
    PundiTheme { InboxContent(state, 1_000_000, {}, { _, _ -> }, {}, {}, {}, {}) }
}
