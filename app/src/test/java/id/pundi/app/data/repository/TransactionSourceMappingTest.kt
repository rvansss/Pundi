package id.pundi.app.data.repository

import id.pundi.app.domain.model.TransactionSource
import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionSourceMappingTest {
    @Test fun nilaiDikenal_dipetakanApaAdanya() {
        assertEquals(TransactionSource.MANUAL, "MANUAL".toTransactionSource())
        assertEquals(TransactionSource.SHARE, "SHARE".toTransactionSource())
    }

    @Test fun nilaiTakDikenal_dianggapManual() {
        assertEquals(TransactionSource.MANUAL, "OCR_LAMA".toTransactionSource())
    }
}
