package id.pundi.app.data.repository

import id.pundi.app.data.local.ImportQueueDao
import id.pundi.app.data.local.ImportQueueEntity
import id.pundi.app.domain.model.ImportSource
import id.pundi.app.domain.model.ImportStatus
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private class FakeImportQueueDao : ImportQueueDao {
    val rows = MutableStateFlow<List<ImportQueueEntity>>(emptyList())
    override suspend fun insert(item: ImportQueueEntity) { rows.value = rows.value + item }
    override fun observePending() =
        rows.map { r -> r.filter { it.status == "PENDING" }.sortedByDescending { it.createdAt } }
    override suspend fun get(id: String) = rows.value.firstOrNull { it.id == id }
    override fun observeAutoSaved(since: Long) =
        rows.map { r -> r.filter { it.status == "AUTO_SAVED" && it.updatedAt >= since }.sortedByDescending { it.updatedAt } }
    override fun observePendingCount() = rows.map { r -> r.count { it.status == "PENDING" } }
    override suspend fun transition(id: String, from: String, to: String, now: Long): Int {
        if (rows.value.firstOrNull { it.id == id }?.status != from) return 0
        rows.value = rows.value.map { if (it.id == id) it.copy(status = to, updatedAt = now) else it }
        return 1
    }
    override suspend fun setStatus(id: String, status: String, transactionId: String?, now: Long) {
        rows.value = rows.value.map {
            if (it.id == id) it.copy(status = status, transactionId = transactionId, updatedAt = now) else it
        }
    }
}

class ImportQueueRepositoryTest {
    private val dao = FakeImportQueueDao()
    private val repo = ImportQueueRepositoryImpl(dao, Clock.fixed(Instant.ofEpochMilli(1_000), ZoneOffset.UTC))

    private suspend fun enqueue(confidence: Int = 88) =
        repo.enqueue(25_000L, "Ojek online", 500L, ImportSource.EWALLET, "c1", confidence)

    @Test fun enqueueMasukPendingDanTerhitung() = runBlocking {
        val id = enqueue()
        val item = repo.observePending().first().single()
        assertEquals(id, item.id)
        assertEquals(25_000L, item.amount)
        assertEquals(ImportSource.EWALLET, item.source)
        assertEquals(ImportStatus.PENDING, item.status)
        assertEquals(1_000L, item.createdAt)
        assertEquals(1, repo.observePendingCount().first())
        assertEquals(item, repo.get(id))
        assertNull(repo.get("tidak-ada"))
    }

    @Test fun setujuiMenyimpanTransaksiDanKeluarDariPending() = runBlocking {
        val id = enqueue()
        repo.setStatus(id, ImportStatus.CONFIRMED, "t1")
        assertEquals(emptyList<Any>(), repo.observePending().first())
        assertEquals(0, repo.observePendingCount().first())
        assertEquals("t1", dao.rows.value.single().transactionId)
    }

    @Test fun abaikanTanpaTransaksi() = runBlocking {
        val id = enqueue()
        repo.setStatus(id, ImportStatus.DISMISSED)
        assertEquals("DISMISSED", dao.rows.value.single().status)
        assertNull(dao.rows.value.single().transactionId)
    }

    @Test fun autoSavedTidakTerhitungMenunggu() = runBlocking {
        repo.enqueue(10_000L, null, 1L, ImportSource.MBANKING, null, 95, ImportStatus.AUTO_SAVED, "t9")
        assertEquals(0, repo.observePendingCount().first())
    }

    @Test fun keyakinanDibatasi0Sampai100() = runBlocking {
        enqueue(confidence = 140)
        enqueue(confidence = -5)
        assertEquals(listOf(100, 0), dao.rows.value.map { it.confidence })
    }

    @Test fun sumberTidakDikenalJadiUnknown() = runBlocking {
        enqueue()
        dao.rows.value = dao.rows.value.map { it.copy(source = "QRIS_LAMA") }
        assertEquals(ImportSource.UNKNOWN, repo.observePending().first().single().source)
    }
}
