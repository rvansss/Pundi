package id.pundi.app.ui.importer

import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.pundi.app.R
import id.pundi.app.ui.theme.PundiTheme

/** D2-22 (Figma 15:1823). "Isi manual" membuka Catat Cepat; "Pilih gambar lain" memakai pemilih foto sistem (tanpa izin). */
@Composable
fun UnreadableReceiptScreen(
    onClose: () -> Unit,
    onIsiManual: () -> Unit,
    onGambarBaru: () -> Unit,
    viewModel: UnreadableReceiptViewModel = hiltViewModel(),
) {
    val failed by viewModel.failed.collectAsStateWithLifecycle()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        viewModel.onImagePicked(uri, onGambarBaru)
    }
    UnreadableReceiptContent(
        failed, onClose, onIsiManual,
        onPilihGambar = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
    )
}

@Composable
fun UnreadableReceiptContent(failed: Boolean, onClose: () -> Unit, onIsiManual: () -> Unit, onPilihGambar: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.height(56.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                    IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                        Icon(painterResource(R.drawable.ic_close), stringResource(R.string.membaca_tutup))
                    }
                }
                Text(
                    stringResource(R.string.membaca_header),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f).padding(end = 40.dp),
                    textAlign = TextAlign.Center,
                )
            }
            Column(
                Modifier.weight(1f).padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Thumbnail()
                Text(
                    stringResource(R.string.tidakterbaca_judul),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    stringResource(R.string.tidakterbaca_isi),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                if (failed) {
                    Text(stringResource(R.string.tidakterbaca_gagal), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                }
                Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(R.string.tidakterbaca_tip1, R.string.tidakterbaca_tip2, R.string.tidakterbaca_tip3).forEach {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(painterResource(R.drawable.ic_check), null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Text(stringResource(it), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Button(onClick = onIsiManual, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.tidakterbaca_isi_manual), style = MaterialTheme.typography.labelLarge)
                }
                FilledTonalButton(onClick = onPilihGambar, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.tidakterbaca_pilih_lain), style = MaterialTheme.typography.labelLarge)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_lock), null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(stringResource(R.string.tidakterbaca_gambar_dihapus), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun Thumbnail() {
    Box(Modifier.size(width = 136.dp, height = 168.dp)) {
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp, modifier = Modifier.size(width = 120.dp, height = 156.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)) {
                Icon(painterResource(R.drawable.ic_receipt), null, Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                listOf(64, 48, 72).forEach { Box(Modifier.size(width = it.dp, height = 6.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(3.dp))) }
            }
        }
        Box(
            Modifier.offset(x = 96.dp, y = 128.dp).size(40.dp).background(PundiTheme.colors.dangerContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Icon(painterResource(R.drawable.ic_alert), null, Modifier.size(20.dp), tint = PundiTheme.colors.statusDanger) }
    }
}

@Preview(name = "Terang", showBackground = true, heightDp = 800)
@Preview(name = "Gelap", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, heightDp = 800)
@Composable
private fun UnreadablePreview() = PundiTheme { UnreadableReceiptContent(false, {}, {}, {}) }
