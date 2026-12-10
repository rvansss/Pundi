package id.pundi.app.importer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SharedTextTest {
    private fun extract(action: String? = ACTION_SEND, mime: String? = MIME_TEXT_PLAIN, text: CharSequence? = "Transfer Rp 25.000") =
        extractSharedText(action, mime, text)

    @Test fun teksValid_lolosDenganSpasiTepiDibuang() = assertEquals("Transfer Rp 25.000", extract(text = "  Transfer Rp 25.000\n"))

    @Test fun aksiSelainSend_ditolak() {
        assertNull(extract(action = "android.intent.action.VIEW"))
        assertNull(extract(action = null))
    }

    @Test fun mimeSelainTextPlain_ditolak() {
        assertNull(extract(mime = "image/png"))
        assertNull(extract(mime = "text/html"))
        assertNull(extract(mime = null))
    }

    @Test fun kosongAtauNull_ditolak() {
        assertNull(extract(text = null))
        assertNull(extract(text = "   \n "))
    }

    @Test fun batasPanjang_tepatLolos_lebihDitolak() {
        assertEquals(MAX_SHARED_TEXT_LENGTH, extract(text = "a".repeat(MAX_SHARED_TEXT_LENGTH))?.length)
        assertNull(extract(text = "a".repeat(MAX_SHARED_TEXT_LENGTH + 1)))
    }

    @Test fun charSequenceNonString_diterima() = assertEquals("x", extract(text = StringBuilder("x")))
}

class SharedImageTest {
    @org.junit.Test
    fun image_dikenali() {
        org.junit.Assert.assertTrue(isSharedImage(ACTION_SEND, "image/png", true))
        org.junit.Assert.assertTrue(isSharedImage(ACTION_SEND, "image/*", true))
    }

    @org.junit.Test
    fun selain_image_atau_tanpa_uri_ditolak() {
        org.junit.Assert.assertFalse(isSharedImage(ACTION_SEND, "text/plain", true))
        org.junit.Assert.assertFalse(isSharedImage(ACTION_SEND, "image/png", false))
        org.junit.Assert.assertFalse(isSharedImage("android.intent.action.VIEW", "image/png", true))
        org.junit.Assert.assertFalse(isSharedImage(ACTION_SEND, null, true))
    }
}
