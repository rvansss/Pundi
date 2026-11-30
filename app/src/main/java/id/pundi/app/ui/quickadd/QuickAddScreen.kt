package id.pundi.app.ui.quickadd

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import id.pundi.app.ui.components.Keypad
import id.pundi.app.ui.components.KeypadKey
import id.pundi.app.ui.theme.PundiTheme
import id.pundi.app.util.formatRupiah
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun QuickAddScreen(
    onClose: () -> Unit,
    onSaved: () -> Unit,
    onSaveFailed: () -> Unit,
    viewModel: QuickAddViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                QuickAddEvent.Saved -> onSaved()
                QuickAddEvent.Failed -> onSaveFailed()
            }
        }
    }
    QuickAddContent(
        state = state,
        onClose = onClose,
        onKey = viewModel::onKey,
        onCategorySelected = viewModel::onCategorySelected,
        onDateChanged = viewModel::onDateChanged,
        onNoteChanged = viewModel::onNoteChanged,
        onSave = viewModel::onSave,
    )
}

/** Layar Catat Cepat (Figma D2-02). Stateless. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickAddContent(
    state: QuickAddUiState,
    onClose: () -> Unit,
    onKey: (KeypadKey) -> Unit,
    onCategorySelected: (String) -> Unit,
    onDateChanged: (Long) -> Unit,
    onNoteChanged: (String) -> Unit,
    onSave: () -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    val zone = remember { ZoneId.systemDefault() }
    val monthNames = stringArrayResource(R.array.bulan_singkat).toList()
    val label = remember(state.occurredAt, monthNames) {
        dateLabel(Instant.ofEpochMilli(state.occurredAt).atZone(zone).toLocalDate(), LocalDate.now(zone), monthNames)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
    ) {
        Column(modifier = Modifier.weight(1f).statusBarsPadding()) {
            Box(modifier = Modifier.fillMaxWidth().height(48.dp)) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.padding(start = 16.dp).align(Alignment.CenterStart),
                ) {
                    Icon(
                        painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.quickadd_tutup),
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                Text(
                    text = stringResource(R.string.quickadd_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            Text(
                text = stringResource(R.string.quickadd_nominal),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            )
            Text(
                text = state.amount.formatRupiah(),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.categories.forEach { category ->
                    CategoryChip(category, selected = category.id == state.selectedCategoryId) {
                        onCategorySelected(category.id)
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InfoChip(
                    icon = R.drawable.ic_calendar,
                    text = if (label.isToday) stringResource(R.string.quickadd_hari_ini, label.text) else label.text,
                    modifier = Modifier.weight(1f),
                    onClick = { showDatePicker = true },
                )
                InfoChip(
                    icon = R.drawable.ic_edit,
                    text = state.note.ifBlank { stringResource(R.string.quickadd_tambah_catatan) },
                    modifier = Modifier.weight(1f),
                    onClick = { showNoteDialog = true },
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ) {
            Column(
                modifier = Modifier.navigationBarsPadding().padding(horizontal = 20.dp).padding(top = 14.dp, bottom = 20.dp),
            ) {
                Text(
                    text = stringResource(R.string.quickadd_bagikan),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                )
                Keypad(onKey = onKey)
                Button(
                    onClick = onSave,
                    enabled = state.canSave,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    Text(stringResource(R.string.quickadd_simpan), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    if (showDatePicker) {
        DatePickerSheet(
            initialMillis = Instant.ofEpochMilli(state.occurredAt).atZone(zone).toLocalDate().toPickerMillis(),
            onDismiss = { showDatePicker = false },
            onConfirm = {
                onDateChanged(withPickedDate(state.occurredAt, it, zone))
                showDatePicker = false
            },
        )
    }
    if (showNoteDialog) {
        NoteDialog(
            initial = state.note,
            onDismiss = { showNoteDialog = false },
            onConfirm = {
                onNoteChanged(it)
                showNoteDialog = false
            },
        )
    }
}

@Composable
private fun CategoryChip(category: Category, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .height(34.dp)
            .clip(CircleShape)
            .background(if (selected) colors.onPrimary else colors.onPrimary.copy(alpha = 0.18f))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = category.name,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) colors.primary else colors.onPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun InfoChip(icon: Int, text: String, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.onPrimary.copy(alpha = 0.18f))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = colors.onPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DatePickerSheet(initialMillis: Long, onDismiss: () -> Unit, onConfirm: (Long) -> Unit) {
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { pickerState.selectedDateMillis?.let(onConfirm) },
                enabled = pickerState.selectedDateMillis != null,
            ) { Text(stringResource(R.string.quickadd_selesai)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.quickadd_batal)) } },
    ) {
        DatePicker(state = pickerState)
    }
}

@Composable
private fun NoteDialog(initial: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.quickadd_catatan)) },
        text = { OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true) },
        confirmButton = { TextButton(onClick = { onConfirm(text) }) { Text(stringResource(R.string.quickadd_selesai)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.quickadd_batal)) } },
    )
}

@Preview(name = "Catat Cepat terang", showBackground = true, heightDp = 800)
@Preview(name = "Catat Cepat gelap", showBackground = true, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun QuickAddPreview() {
    PundiTheme {
        QuickAddContent(
            state = QuickAddUiState(
                amount = 45_000,
                categories = listOf(
                    Category("1", "Makan & Minum", "restaurant", "#DDE8DC"),
                    Category("2", "Transportasi", "directions_car", "#F6EBD8"),
                    Category("3", "Belanja", "shopping_bag", "#F6EBD8"),
                    Category("4", "Hiburan", "music_note", "#E6ECE4"),
                ),
                selectedCategoryId = "1",
                occurredAt = System.currentTimeMillis(),
            ),
            onClose = {}, onKey = {}, onCategorySelected = {}, onDateChanged = {}, onNoteChanged = {}, onSave = {},
        )
    }
}
