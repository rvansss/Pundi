package id.pundi.app.ui.importer

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.pundi.app.R
import id.pundi.app.domain.repository.ImportSettings
import id.pundi.app.ui.theme.PundiTheme

/** D2-09 (Figma 7:1303). Warna gradien kartu pengantar diambil dari tema (primary), bukan hex Figma. */
@Composable
fun ImportSettingsScreen(onBack: () -> Unit, viewModel: ImportSettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ImportSettingsContent(
        state, onBack, viewModel::onAcceptShare, viewModel::onAutoSave, viewModel::onRememberMerchant, viewModel::onDeleteImage,
    )
}

@Composable
fun ImportSettingsContent(
    state: ImportSettingsUiState,
    onBack: () -> Unit,
    onAcceptShare: (Boolean) -> Unit,
    onAutoSave: (Boolean) -> Unit,
    onRememberMerchant: (Boolean) -> Unit,
    onDeleteImage: (Boolean) -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.height(56.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.impor_kembali))
                    }
                }
                Text(
                    stringResource(R.string.impor_judul),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f).padding(end = 40.dp),
                    textAlign = TextAlign.Center,
                )
            }
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                IntroCard()
                SectionLabel(R.string.impor_label_pengaturan)
                Card {
                    val s = state.settings
                    ToggleRow(R.string.impor_terima_judul, R.string.impor_terima_isi, s.acceptShare, onAcceptShare)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ToggleRow(R.string.impor_simpan_judul, R.string.impor_simpan_isi, s.autoSave, onAutoSave)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ToggleRow(R.string.impor_ingat_judul, R.string.impor_ingat_isi, s.rememberMerchant, onRememberMerchant)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ToggleRow(R.string.impor_hapus_judul, R.string.impor_hapus_isi, s.deleteImage, onDeleteImage)
                }
                SectionLabel(R.string.impor_label_aturan)
                Card {
                    if (state.rules.isEmpty()) {
                        Text(stringResource(R.string.impor_aturan_kosong), style = MaterialTheme.typography.bodyMedium, color = PundiTheme.colors.textSecondary)
                    }
                    state.rules.forEachIndexed { i, rule ->
                        if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Row(Modifier.heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(rule.merchant, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                            Text(stringResource(R.string.impor_aturan_panah, rule.categoryName), style = MaterialTheme.typography.bodyMedium, color = PundiTheme.colors.textSecondary)
                        }
                    }
                }
                Row(Modifier.padding(horizontal = 4.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.impor_privasi), style = MaterialTheme.typography.bodySmall, color = PundiTheme.colors.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun IntroCard() {
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    Column(
        Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(primary, primary.copy(alpha = 0.65f))), RoundedCornerShape(24.dp)).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(painterResource(R.drawable.ic_receipt), null, Modifier.size(40.dp).background(onPrimary.copy(alpha = 0.18f), CircleShape).padding(10.dp), tint = onPrimary)
        Text(stringResource(R.string.impor_intro_judul), style = MaterialTheme.typography.titleMedium, color = onPrimary)
        Text(stringResource(R.string.impor_intro_isi), style = MaterialTheme.typography.bodySmall, color = onPrimary.copy(alpha = 0.9f))
        Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(R.string.impor_langkah1, R.string.impor_langkah2, R.string.impor_langkah3).forEach {
                Text(
                    stringResource(it), style = MaterialTheme.typography.bodySmall, color = onPrimary, textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).background(onPrimary.copy(alpha = 0.18f), CircleShape).padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(res: Int) = Text(
    stringResource(res), style = MaterialTheme.typography.bodySmall.copy(letterSpacing = 1.sp), color = PundiTheme.colors.textSecondary,
    modifier = Modifier.padding(start = 4.dp, top = 4.dp),
)

@Composable
private fun Card(content: @Composable () -> Unit) = Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) { content() }
}

@Composable
private fun ToggleRow(title: Int, subtitle: Int, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(checked, role = Role.Switch, onValueChange = onChange),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.labelLarge)
            Text(stringResource(subtitle), style = MaterialTheme.typography.bodySmall, color = PundiTheme.colors.textSecondary)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Preview(name = "Terang", showBackground = true, heightDp = 900)
@Preview(name = "Gelap", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, heightDp = 900)
@Composable
private fun ImportSettingsPreview() {
    val state = ImportSettingsUiState(
        ImportSettings(autoSave = false),
        listOf(MerchantRuleRow("Warung Bu Sri", "Makan & Minum"), MerchantRuleRow("Ojek Online", "Transportasi")),
    )
    PundiTheme { ImportSettingsContent(state, {}, {}, {}, {}, {}) }
}
