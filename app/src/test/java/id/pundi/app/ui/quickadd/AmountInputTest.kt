package id.pundi.app.ui.quickadd

import id.pundi.app.ui.components.KeypadKey
import org.junit.Assert.assertEquals
import org.junit.Test

class AmountInputTest {
    private fun Long.digit(d: Int) = applyKey(KeypadKey.Digit(d))

    @Test
    fun angkaBerurutanMembentukNominal() {
        assertEquals(45_000L, 0L.digit(4).digit(5).digit(0).digit(0).digit(0))
    }

    @Test
    fun nolDiAwalTidakMengubahNominal() {
        assertEquals(0L, 0L.digit(0))
        assertEquals(0L, 0L.applyKey(KeypadKey.TripleZero))
    }

    @Test
    fun tombol000MengalikanSeribu() {
        assertEquals(45_000L, 45L.applyKey(KeypadKey.TripleZero))
    }

    @Test
    fun hapusMembuangDigitTerakhirSampaiNol() {
        assertEquals(4L, 45L.applyKey(KeypadKey.Backspace))
        assertEquals(0L, 4L.applyKey(KeypadKey.Backspace))
        assertEquals(0L, 0L.applyKey(KeypadKey.Backspace))
    }

    @Test
    fun batasMaksimumTidakDilewati() {
        assertEquals(999_999_999L, 999_999_999L.digit(1))
        assertEquals(999_999_000L, 999_999L.applyKey(KeypadKey.TripleZero))
        assertEquals(1_000_000L, 1_000_000L.applyKey(KeypadKey.TripleZero))
        assertEquals(999_999_990L, 99_999_999L.digit(0))
    }
}
