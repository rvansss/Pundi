package id.pundi.app.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.pundi.app.R
import id.pundi.app.ui.theme.PundiTheme

/** Tombol pada keypad Catat Cepat. Penanganan nilai (nominal) ada di ViewModel, bukan di sini. */
sealed interface KeypadKey {
    data class Digit(val value: Int) : KeypadKey
    data object TripleZero : KeypadKey
    data object Backspace : KeypadKey
}

private val KeyHeight = 54.dp
private val KeyGap = 8.dp
private val RowGap = 2.dp

/** Keypad 3x4 (1-9, 000, 0, hapus) dari Figma D2-02. Stateless: hanya meneruskan ketukan. */
@Composable
fun Keypad(onKey: (KeypadKey) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(RowGap)) {
        listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9)).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
                row.forEach { d -> TextKey(d.toString(), onClick = { onKey(KeypadKey.Digit(d)) }) }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
            TextKey("000", onClick = { onKey(KeypadKey.TripleZero) })
            TextKey("0", onClick = { onKey(KeypadKey.Digit(0)) })
            KeyBox(onClick = { onKey(KeypadKey.Backspace) }) {
                Icon(
                    painter = painterResource(R.drawable.ic_backspace),
                    contentDescription = stringResource(R.string.keypad_hapus),
                )
            }
        }
    }
}

@Composable
private fun RowScope.TextKey(label: String, onClick: () -> Unit) {
    KeyBox(onClick = onClick) {
        Text(text = label, style = PundiTheme.textStyles.numpad)
    }
}

@Composable
private fun RowScope.KeyBox(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(KeyHeight)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Preview(name = "Keypad terang", showBackground = true)
@Preview(name = "Keypad gelap", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun KeypadPreview() {
    PundiTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Keypad(onKey = {}, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
        }
    }
}
