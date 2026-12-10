package id.pundi.app.ui.importer

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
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
import id.pundi.app.ui.theme.PundiTheme

/** D2-04. Hasil baca menuju D2-05 (Konfirmasi), simpan otomatis ke D2-06, atau D2-22 bila tidak terbaca. */
@Composable
fun ReadingReceiptScreen(
    onClose: () -> Unit,
    onSelesai: () -> Unit,
    onTersimpanOtomatis: (transactionId: String) -> Unit,
    onTidakTerbaca: () -> Unit,
    viewModel: ReadingReceiptViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentSelesai by rememberUpdatedState(onSelesai)
    val currentTersimpan by rememberUpdatedState(onTersimpanOtomatis)
    val currentTidakTerbaca by rememberUpdatedState(onTidakTerbaca)
    LaunchedEffect(state) {
        when (val s = state) {
            is ReadingReceiptState.Selesai -> currentSelesai()
            is ReadingReceiptState.TersimpanOtomatis -> currentTersimpan(s.transactionId)
            ReadingReceiptState.TidakTerbaca -> currentTidakTerbaca()
            ReadingReceiptState.Membaca -> Unit
        }
    }
    ReadingReceiptContent(onClose)
}

@Composable
fun ReadingReceiptContent(onClose: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.statusBarsPadding().navigationBarsPadding()) {
            Row(modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)) {
                IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                    Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.membaca_tutup))
                }
            }
            val progressCd = stringResource(R.string.membaca_cd)
            Column(
                modifier = Modifier.weight(1f).padding(horizontal = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator(modifier = Modifier.semantics { contentDescription = progressCd })
                Text(
                    stringResource(R.string.membaca_judul),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
                Text(
                    stringResource(R.string.membaca_isi),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Preview(name = "Terang", showBackground = true)
@Preview(name = "Gelap", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun ReadingReceiptPreview() {
    PundiTheme { ReadingReceiptContent(onClose = {}) }
}
