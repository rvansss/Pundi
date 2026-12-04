package id.pundi.app.ui.edit

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.pundi.app.R
import id.pundi.app.domain.model.Category
import id.pundi.app.ui.components.Keypad
import id.pundi.app.ui.components.KeypadKey
import id.pundi.app.ui.detail.DetailViewModel
import id.pundi.app.ui.history.formatFullDate
import id.pundi.app.ui.history.formatTime
import id.pundi.app.ui.quickadd.DatePickerSheet
import id.pundi.app.ui.quickadd.toPickerMillis
import id.pundi.app.ui.quickadd.withPickedDate
import id.pundi.app.ui.quickadd.withPickedTime
import id.pundi.app.ui.theme.PundiTheme
import id.pundi.app.util.formatRupiah
import java.time.Instant
import java.time.ZoneId

@Composable
fun EditTransactionScreen(
    onClose: () -> Unit,
    onSaved: () -> Unit,
    onSaveFailed: () -> Unit,
    viewModel: EditTransactionViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                EditEvent.Saved -> onSaved()
                EditEvent.Failed -> onSaveFailed()
            }
        }
    }
    EditTransactionContent(
        state = state,
        onClose = onClose,
        onKey = viewModel::onKey,
        onCategorySelected = viewModel::onCategorySelected,
        onDateChanged = viewModel::onDateChanged,
        onNoteChanged = viewModel::onNoteChanged,
        onSave = viewModel::onSave,
    )
}

/** Layar Ubah Transaksi (Figma D2-12). Nominal diubah lewat sheet keypad; stateless. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditTransactionContent(
    state: EditUiState,
    onClose: () -> Unit,
    onKey: (KeypadKey) -> Unit,
    onCategorySelected: (String) -> Unit,
    onDateChanged: (Long) -> Unit,
    onNoteChanged: (String) -> Unit,
    onSave: () -> Unit,
) {
    val zone = remember { ZoneId.systemDefault() }
    var showKeypad by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        Box(modifier = Modifier.fillMaxWidth().height(48.dp)) {
            IconButton(onClick = onClose, modifier = Modifier.padding(start = 16.dp).align(Alignment.CenterStart)) {
                Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.quickadd_tutup))
            }
            Text(stringResource(R.string.edit_title), style = MaterialTheme.typography.labelLarge, modifier = Modifier.align(Alignment.Center))
        }

        if (state.notFound) {
            Text(
                stringResource(R.string.detail_tidak_ditemukan),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
            )
        } else if (state.loaded) {
            val date = remember(state.occurredAt) { Instant.ofEpochMilli(state.occurredAt).atZone(zone).toLocalDate() }
            val dayNames = stringArrayResource(R.array.hari_singkat).toList()
            val monthNames = stringArrayResource(R.array.bulan_singkat).toList()

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).clickable(role = Role.Button) { showKeypad = true },
                ) {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(R.string.edit_nominal), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(state.amount.formatRupiah(), style = MaterialTheme.typography.displayLarge)
                    }
                }

                FieldLabel(stringResource(R.string.edit_kategori))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.categories.forEach { c ->
                        CategoryOption(c, selected = c.id == state.selectedCategoryId) { onCategorySelected(c.id) }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FieldLabel(stringResource(R.string.edit_tanggal))
                        FieldBox(formatFullDate(date, dayNames, monthNames), R.drawable.ic_calendar) { showDatePicker = true }
                    }
                    Column(modifier = Modifier.width(110.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FieldLabel(stringResource(R.string.edit_jam))
                        FieldBox(formatTime(state.occurredAt, zone), null) { showTimePicker = true }
                    }
                }

                FieldLabel(stringResource(R.string.edit_catatan))
                OutlinedTextField(
                    value = state.note,
                    onValueChange = onNoteChanged,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    trailingIcon = { Icon(painterResource(R.drawable.ic_edit), contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Button(
                onClick = onSave,
                enabled = state.canSave,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp).height(52.dp),
            ) {
                Text(stringResource(R.string.edit_simpan), style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (showKeypad) KeypadSheet(state.amount, onKey) { showKeypad = false }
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
    if (showTimePicker) {
        TimePickerDialog(
            occurredAt = state.occurredAt,
            zone = zone,
            onDismiss = { showTimePicker = false },
            onConfirm = { hour, minute ->
                onDateChanged(withPickedTime(state.occurredAt, hour, minute, zone))
                showTimePicker = false
            },
        )
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun FieldBox(text: String, icon: Int?, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(role = Role.Button, onClick = onClick),
    ) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), maxLines = 1)
            if (icon != null) Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun CategoryOption(category: Category, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = CircleShape,
        color = if (selected) colors.primary else colors.surface,
        border = if (selected) null else BorderStroke(1.dp, colors.outline),
        modifier = Modifier.clip(CircleShape).clickable(role = Role.RadioButton, onClick = onClick),
    ) {
        Text(
            category.name,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) colors.onPrimary else colors.onSurface,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KeypadSheet(amount: Long, onKey: (KeypadKey) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp).navigationBarsPadding()) {
            Text(
                amount.formatRupiah(),
                style = MaterialTheme.typography.displayMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            )
            Keypad(onKey = onKey)
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.quickadd_selesai)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(occurredAt: Long, zone: ZoneId, onDismiss: () -> Unit, onConfirm: (Int, Int) -> Unit) {
    val time = remember(occurredAt) { Instant.ofEpochMilli(occurredAt).atZone(zone).toLocalTime() }
    val pickerState = rememberTimePickerState(initialHour = time.hour, initialMinute = time.minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { TimePicker(state = pickerState) },
        confirmButton = { TextButton(onClick = { onConfirm(pickerState.hour, pickerState.minute) }) { Text(stringResource(R.string.quickadd_selesai)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.quickadd_batal)) } },
    )
}

@Preview(name = "Ubah terang", showBackground = true, heightDp = 800)
@Preview(name = "Ubah gelap", showBackground = true, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun EditPreview() {
    PundiTheme {
        EditTransactionContent(
            state = EditUiState(
                loaded = true,
                amount = 32_500,
                categories = listOf(
                    Category("1", "Makan", "restaurant", "#DDE8DC"),
                    Category("2", "Transportasi", "directions_car", "#F6EBD8"),
                    Category("3", "Belanja", "shopping_bag", "#F6EBD8"),
                ),
                selectedCategoryId = "3",
                occurredAt = System.currentTimeMillis(),
                note = "Sabun & camilan",
            ),
            onClose = {}, onKey = {}, onCategorySelected = {}, onDateChanged = {}, onNoteChanged = {}, onSave = {},
        )
    }
}
