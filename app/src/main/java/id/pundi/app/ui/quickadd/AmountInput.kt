package id.pundi.app.ui.quickadd

import id.pundi.app.domain.usecase.AddTransaction
import id.pundi.app.ui.components.KeypadKey

/** Menerapkan satu ketukan keypad pada nominal (Rupiah, Long). Murni, tanpa state. */
fun Long.applyKey(key: KeypadKey): Long = when (key) {
    is KeypadKey.Digit -> (this * 10 + key.value).takeIf { it <= AddTransaction.MAX_AMOUNT } ?: this
    KeypadKey.TripleZero -> if (this == 0L) 0L else (this * 1_000).takeIf { it <= AddTransaction.MAX_AMOUNT } ?: this
    KeypadKey.Backspace -> this / 10
}
