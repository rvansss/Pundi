package id.pundi.app.ui.category

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import id.pundi.app.R
import id.pundi.app.domain.usecase.CATEGORY_COLOR_HEXES
import id.pundi.app.domain.usecase.CATEGORY_ICON_KEYS
import id.pundi.app.ui.components.categoryIconRes
import id.pundi.app.ui.theme.PundiTheme

class KategoriBaruActions(
    val onNameChange: (String) -> Unit,
    val onIconSelected: (String) -> Unit,
    val onColorSelected: (String) -> Unit,
    val onSimpan: () -> Unit,
    val onDismiss: () -> Unit,
)

/** Sheet "Kategori baru" (Figma D2-15): nama, ikon 6x2, warna 5 swatch. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KategoriBaruSheet(state: NewCategoryState, actions: KategoriBaruActions) {
    ModalBottomSheet(onDismissRequest = actions.onDismiss) {
        Column(
            Modifier.padding(horizontal = 20.dp).padding(bottom = 16.dp).navigationBarsPadding().imePadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.kategori_baru_judul), style = MaterialTheme.typography.titleMedium)
            Label(stringResource(R.string.kategori_baru_nama))
            OutlinedTextField(
                value = state.name,
                onValueChange = actions.onNameChange,
                singleLine = true,
                isError = state.error != null,
                supportingText = state.error?.let {
                    { Text(stringResource(if (it == NameError.Duplicate) R.string.kategori_baru_duplikat else R.string.kategori_baru_kosong)) }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Label(stringResource(R.string.kategori_baru_ikon))
            CATEGORY_ICON_KEYS.chunked(6).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    row.forEach { key ->
                        val selected = key == state.icon
                        val cd = stringResource(R.string.kategori_baru_ikon_cd, CATEGORY_ICON_KEYS.indexOf(key) + 1)
                        Box(
                            Modifier.size(48.dp).selectable(selected, role = Role.RadioButton) { actions.onIconSelected(key) }
                                .semantics { contentDescription = cd }
                                .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(14.dp))
                                .then(if (selected) Modifier.border(BorderStroke(2.dp, MaterialTheme.colorScheme.primary), RoundedCornerShape(14.dp)) else Modifier),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(painterResource(categoryIconRes(key)), null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
            Label(stringResource(R.string.kategori_baru_warna))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val fallback = MaterialTheme.colorScheme.surfaceVariant
                CATEGORY_COLOR_HEXES.forEachIndexed { i, hex ->
                    val selected = hex == state.colorHex
                    // Hex palet datang dari domain (data kategori), bukan warna layar.
                    val color = remember(hex, fallback) { runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(fallback) }
                    val cd = stringResource(R.string.kategori_baru_warna_cd, i + 1)
                    Box(
                        Modifier.size(48.dp).selectable(selected, role = Role.RadioButton) { actions.onColorSelected(hex) }.semantics { contentDescription = cd },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier.size(36.dp).background(color, CircleShape)
                                .then(if (selected) Modifier.border(BorderStroke(2.dp, MaterialTheme.colorScheme.primary), CircleShape) else Modifier),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) Icon(painterResource(R.drawable.ic_check), null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
            Button(onClick = actions.onSimpan, modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(56.dp)) {
                Text(stringResource(R.string.kategori_baru_simpan))
            }
        }
    }
}

@Composable
private fun Label(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
