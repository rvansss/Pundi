package id.pundi.app.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import id.pundi.app.R

/** Tab bottom navigation. Ikon sementara berupa vector drawable sederhana; ganti dengan ikon Figma nanti. */
enum class PundiTab(val route: String, @StringRes val label: Int, @DrawableRes val icon: Int) {
    Beranda("beranda", R.string.nav_beranda, R.drawable.ic_nav_beranda),
    Riwayat("riwayat", R.string.nav_riwayat, R.drawable.ic_nav_riwayat),
    Anggaran("anggaran", R.string.nav_anggaran, R.drawable.ic_nav_anggaran),
    Laporan("laporan", R.string.nav_laporan, R.drawable.ic_nav_laporan),
}

object PundiRoute {
    const val CATAT = "catat"
    const val ATUR_ANGGARAN = "anggaran/atur"
    const val KELOLA_KATEGORI = "kategori/kelola"
    const val MEMBACA_BUKTI = "impor/membaca"
    const val KONFIRMASI_IMPOR = "impor/konfirmasi"
    const val KOTAK_MASUK = "impor/kotak-masuk"
    const val TIDAK_TERBACA = "impor/tidak-terbaca"
    const val IMPOR_OTOMATIS = "impor/pengaturan"
    const val BERHASIL_IMPOR = "impor/berhasil/{id}"

    fun berhasilImpor(id: String) = "impor/berhasil/$id"

    const val DETAIL = "detail/{id}"

    fun detail(id: String) = "detail/$id"

    const val EDIT = "edit/{id}"

    fun edit(id: String) = "edit/$id"
}
