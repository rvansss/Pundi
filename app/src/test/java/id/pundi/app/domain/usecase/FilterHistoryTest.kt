package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionSource
import id.pundi.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class FilterHistoryTest {
    private val makan = Category("c1", "Makan & Minum", "restaurant", "#000000")
    private val transport = Category("c2", "Transportasi", "directions_car", "#000000")

    private fun item(id: String, cat: Category, note: String?, source: TransactionSource = TransactionSource.MANUAL) =
        HistoryItem(Transaction(id, 1_000, TransactionType.EXPENSE, cat.id, note, 0, 0, 0, source), cat)

    private val items = listOf(
        item("a", makan, "Warung Bu Sri"),
        item("b", transport, "Ojek online"),
        item("c", makan, null, TransactionSource.SHARE),
    )

    private fun ids(query: String = "", categoryId: String? = null, source: TransactionSource? = null) =
        filterItems(items, query, categoryId, source).map { it.transaction.id }

    @Test
    fun tanpaFilter_semuaDanUrutanTetap() = assertEquals(listOf("a", "b", "c"), ids())

    @Test
    fun cocokCatatan_tanpaMembedakanHurufBesar() = assertEquals(listOf("a"), ids("warung"))

    @Test
    fun cocokNamaKategori() = assertEquals(listOf("a", "c"), ids("makan"))

    @Test
    fun spasiTepiDiabaikan_queryKosongBerarti_semua() {
        assertEquals(listOf("b"), ids("  ojek  "))
        assertEquals(listOf("a", "b", "c"), ids("   "))
    }

    @Test
    fun filterKategori() = assertEquals(listOf("b"), ids(categoryId = "c2"))

    @Test
    fun filterSumber() {
        assertEquals(listOf("c"), ids(source = TransactionSource.SHARE))
        assertEquals(listOf("a", "b"), ids(source = TransactionSource.MANUAL))
    }

    @Test
    fun sumberBerlakuBersamaKategori() = assertEquals(listOf("c"), ids(categoryId = "c1", source = TransactionSource.SHARE))

    @Test
    fun queryDanKategoriBerlakuBersama() {
        assertEquals(listOf("a"), ids("warung", "c1"))
        assertEquals(emptyList<String>(), ids("warung", "c2"))
    }
}
