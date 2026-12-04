package id.pundi.app.ui.category

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.pundi.app.R
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.ManagedCategory
import id.pundi.app.ui.budget.CategoryBadge
import id.pundi.app.ui.theme.PundiTheme
import id.pundi.app.util.formatRupiah

private val RowHeight = 64.dp

@Composable
fun KelolaKategoriScreen(
    onBack: () -> Unit,
    onMessage: (String) -> Unit,
    viewModel: KelolaKategoriViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lastActive = stringResource(R.string.kategori_minimal_satu)
    val added = stringResource(R.string.kategori_ditambahkan)
    LaunchedEffect(viewModel) {
        viewModel.events.collect {
            when (it) {
                KelolaKategoriEvent.LastActive -> onMessage(lastActive)
                KelolaKategoriEvent.Added -> onMessage(added)
            }
        }
    }
    val newActions = KategoriBaruActions(
        viewModel::onNameChange, viewModel::onIconSelected, viewModel::onColorSelected, viewModel::onSimpanNew, viewModel::onDismissNew,
    )
    KelolaKategoriContent(state, onBack, viewModel::onTambahKategori, viewModel::onArchive, viewModel::onUnarchive, viewModel::onReorder, newActions)
}

/** Layar Kelola Kategori (Figma D2-14): urutan lewat tekan-lama + geser, ketuk untuk menyembunyikan. */
@Composable
fun KelolaKategoriContent(
    state: KelolaKategoriUiState,
    onBack: () -> Unit,
    onTambahKategori: () -> Unit,
    onArchive: (String) -> Unit,
    onUnarchive: (String) -> Unit,
    onReorder: (List<String>) -> Unit,
    newActions: KategoriBaruActions,
) {
    var confirm by remember { mutableStateOf<Category?>(null) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
            Surface(Modifier.align(Alignment.CenterStart), shape = CircleShape, color = MaterialTheme.colorScheme.surface) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.detail_kembali))
                }
            }
            Text(stringResource(R.string.kategori_judul), style = MaterialTheme.typography.titleMedium)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.kategori_petunjuk), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                ReorderableList(state, onTap = { confirm = it }, onReorder = onReorder)
            }
            if (state.archived.isNotEmpty()) {
                Text(stringResource(R.string.kategori_disembunyikan), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        state.archived.forEach { m ->
                            Row(Modifier.fillMaxWidth().height(RowHeight), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                CategoryBadge(m.category)
                                Column(Modifier.weight(1f)) {
                                    Text(m.category.name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        stringResource(if (m.isDefault) R.string.kategori_bawaan else R.string.kategori_kustom),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                TextButton(onClick = { onUnarchive(m.category.id) }, modifier = Modifier.height(48.dp)) {
                                    Text(stringResource(R.string.kategori_tampilkan))
                                }
                            }
                        }
                    }
                }
            }
        }
        Button(
            onClick = onTambahKategori,
            modifier = Modifier.fillMaxWidth().padding(20.dp).navigationBarsPadding().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
        ) { Text(stringResource(R.string.kategori_tambah)) }
    }
    state.newCategory?.let { KategoriBaruSheet(it, newActions) }
    confirm?.let { c ->
        AlertDialog(
            onDismissRequest = { confirm = null },
            title = { Text(stringResource(R.string.kategori_sembunyikan_judul, c.name)) },
            text = { Text(stringResource(R.string.kategori_sembunyikan_isi)) },
            confirmButton = { TextButton(onClick = { onArchive(c.id); confirm = null }) { Text(stringResource(R.string.kategori_sembunyikan)) } },
            dismissButton = { TextButton(onClick = { confirm = null }) { Text(stringResource(R.string.kategori_batal)) } },
        )
    }
}

/** Daftar aktif dengan tinggi baris tetap; baris yang diseret bertukar tempat saat melewati setengah tinggi. */
@Composable
private fun ReorderableList(state: KelolaKategoriUiState, onTap: (Category) -> Unit, onReorder: (List<String>) -> Unit) {
    var order by remember(state.active) { mutableStateOf(state.active) }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var offset by remember { mutableFloatStateOf(0f) }
    val rowPx = with(LocalDensity.current) { RowHeight.toPx() }
    val naik = stringResource(R.string.kategori_naikkan)
    val turun = stringResource(R.string.kategori_turunkan)

    fun move(from: Int, to: Int) {
        if (to !in order.indices) return
        order = order.toMutableList().apply { add(to, removeAt(from)) }
    }

    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        order.forEachIndexed { _, m ->
            key(m.category.id) {
                val id = m.category.id
                val limit = state.limitOf(id)
                val subtitle = when {
                    limit > 0 -> stringResource(R.string.kategori_anggaran_bulan, limit.formatRupiah())
                    m.isDefault -> stringResource(R.string.kategori_bawaan)
                    else -> stringResource(R.string.kategori_belum_anggaran)
                }
                val dragging = draggingId == id
                Row(
                    Modifier.fillMaxWidth().height(RowHeight)
                        .graphicsLayer { translationY = if (dragging) offset else 0f; shadowElevation = if (dragging) 8f else 0f }
                        .pointerInput(id) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = { draggingId = id; offset = 0f },
                                onDrag = { change, amount ->
                                    change.consume()
                                    offset += amount.y
                                    val i = order.indexOfFirst { it.category.id == id }
                                    if (offset > rowPx / 2 && i < order.lastIndex) { move(i, i + 1); offset -= rowPx }
                                    else if (offset < -rowPx / 2 && i > 0) { move(i, i - 1); offset += rowPx }
                                },
                                onDragEnd = { draggingId = null; offset = 0f; onReorder(order.map { it.category.id }) },
                                onDragCancel = { draggingId = null; offset = 0f; order = state.active },
                            )
                        }
                        .semantics {
                            // Alternatif aksesibilitas untuk seret.
                            val i = order.indexOfFirst { it.category.id == id }
                            customActions = buildList {
                                if (i > 0) add(CustomAccessibilityAction(naik) { move(i, i - 1); onReorder(order.map { it.category.id }); true })
                                if (i < order.lastIndex) add(CustomAccessibilityAction(turun) { move(i, i + 1); onReorder(order.map { it.category.id }); true })
                            }
                        }
                        .clickable(role = Role.Button, onClickLabel = stringResource(R.string.kategori_sembunyikan)) { onTap(m.category) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CategoryBadge(m.category)
                    Column(Modifier.weight(1f)) {
                        Text(m.category.name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(painterResource(R.drawable.ic_chevron_right), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private fun cat(id: String, name: String, icon: String) = ManagedCategory(Category(id, name, icon, "#E6ECE4"), isArchived = false, isDefault = true)

@Preview(name = "Kelola kategori terang", showBackground = true, heightDp = 800)
@Preview(name = "Kelola kategori gelap", showBackground = true, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun KelolaKategoriPreview() {
    PundiTheme {
        KelolaKategoriContent(
            KelolaKategoriUiState(
                active = listOf(cat("1", "Makan & Minum", "restaurant"), cat("2", "Transportasi", "directions_car"), cat("3", "Hiburan", "music_note")),
                archived = listOf(cat("9", "Tagihan", "more")),
                limits = mapOf("1" to 900_000L, "2" to 300_000L),
            ),
            {}, {}, {}, {}, {}, KategoriBaruActions({}, {}, {}, {}, {}),
        )
    }
}
