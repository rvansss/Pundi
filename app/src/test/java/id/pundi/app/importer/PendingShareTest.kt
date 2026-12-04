package id.pundi.app.importer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PendingShareTest {
    @Test fun consume_mengambilLaluMengosongkan() {
        val p = PendingShare()
        assertNull(p.consume())
        p.offer("abc")
        assertEquals("abc", p.text.value)
        assertEquals("abc", p.consume())
        assertNull(p.text.value)
        assertNull(p.consume())
    }

    @Test fun offerBaru_menggantikanYangLama() {
        val p = PendingShare()
        p.offer("lama")
        p.offer("baru")
        assertEquals("baru", p.consume())
    }
}
