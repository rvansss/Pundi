package id.pundi.app.domain.util

import org.junit.Assert.assertEquals
import org.junit.Test

class NormalizeMerchantTest {
    @Test fun trimHurufKecilLipatSpasi() = assertEquals("warung bu sri", normalizeMerchant("  WARUNG   Bu\tSri "))
    @Test fun tandaBacaTepiDibuangTengahTetap() {
        assertEquals("warung bu sri", normalizeMerchant("  WARUNG  Bu Sri. "))
        assertEquals("kfc - sudirman", normalizeMerchant("*KFC - Sudirman!!"))
    }
    @Test fun kosongBerartiTanpaKunci() {
        assertEquals("", normalizeMerchant(""))
        assertEquals("", normalizeMerchant("  .,- "))
    }
}
