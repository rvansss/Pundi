package id.pundi.app.domain.usecase

import id.pundi.app.data.repository.FakeMerchantRuleDao
import id.pundi.app.data.repository.MerchantRuleRepositoryImpl
import id.pundi.app.domain.model.Category
import id.pundi.app.testing.FakeCategoryRepository
import java.time.Clock
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SuggestCategoryTest {
    private val categories = FakeCategoryRepository(
        listOf(Category("c1", "Makan", "i", "#000000"), Category("c2", "Transport", "i", "#000000")),
    )
    private val rules = MerchantRuleRepositoryImpl(FakeMerchantRuleDao(), Clock.systemUTC())
    private val suggest = SuggestCategory(rules, categories)

    @Test fun aturanAdaDanAktif() = runBlocking {
        rules.remember("warung bu sri", "c1")
        assertEquals("c1", suggest("  WARUNG  Bu Sri. "))
    }

    @Test fun kategoriDiarsipkanMenghasilkanNull() = runBlocking {
        rules.remember("warung bu sri", "c1")
        categories.setArchived("c1", true)
        assertNull(suggest("warung bu sri"))
    }

    @Test fun merchantTakDikenalAtauNullMenghasilkanNull() = runBlocking {
        assertNull(suggest("tidak ada"))
        assertNull(suggest(null))
    }

    @Test fun rememberMenimpaAturanLama() = runBlocking {
        rules.remember("gojek", "c1")
        rules.remember("Gojek", "c2")
        assertEquals("c2", suggest("gojek"))
    }
}
