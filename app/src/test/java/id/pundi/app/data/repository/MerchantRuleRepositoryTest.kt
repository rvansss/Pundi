package id.pundi.app.data.repository

import id.pundi.app.data.local.MerchantRuleDao
import id.pundi.app.data.local.MerchantRuleEntity
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FakeMerchantRuleDao : MerchantRuleDao {
    val rules = mutableMapOf<String, String>()
    override suspend fun categoryIdFor(key: String) = rules[key]
    override suspend fun upsert(key: String, categoryId: String, now: Long) { rules[key] = categoryId }
    override fun observeAll() = kotlinx.coroutines.flow.flow { emit(rules.map { (k, c) -> MerchantRuleEntity(k, c, 0, 0) }) }
}

class MerchantRuleRepositoryTest {
    private val dao = FakeMerchantRuleDao()
    private val repo = MerchantRuleRepositoryImpl(dao, Clock.fixed(Instant.ofEpochMilli(1), ZoneOffset.UTC))

    @Test fun rememberMenyimpanKunciTernormalisasiDanMenimpa() = runBlocking {
        repo.remember("  Warung Bu Sri. ", "c1")
        assertEquals("c1", repo.categoryFor("WARUNG bu  sri"))
        repo.remember("warung bu sri", "c2")
        assertEquals(mapOf("warung bu sri" to "c2"), dao.rules)
    }

    @Test fun merchantNullKosongAtauTakDikenalMenghasilkanNull() = runBlocking {
        repo.remember(" .. ", "c1")
        assertEquals(emptyMap<String, String>(), dao.rules)
        assertNull(repo.categoryFor(null))
        assertNull(repo.categoryFor("  "))
        assertNull(repo.categoryFor("tidak ada"))
    }
}
