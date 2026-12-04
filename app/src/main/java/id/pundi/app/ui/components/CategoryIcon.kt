package id.pundi.app.ui.components

import androidx.annotation.DrawableRes
import id.pundi.app.R

/** Kunci ikon kategori (kolom `icon`) ke drawable. Kunci tak dikenal memakai ikon "lainnya". */
@DrawableRes
fun categoryIconRes(key: String): Int = when (key) {
    "restaurant" -> R.drawable.ic_cat_restaurant
    "directions_car" -> R.drawable.ic_cat_directions_car
    "shopping_bag" -> R.drawable.ic_cat_shopping_bag
    "music_note" -> R.drawable.ic_cat_music_note
    "wifi" -> R.drawable.ic_cat_wifi
    "home" -> R.drawable.ic_nav_beranda
    "receipt" -> R.drawable.ic_receipt
    "wallet" -> R.drawable.ic_nav_anggaran
    "person" -> R.drawable.ic_cat_person
    "cloud" -> R.drawable.ic_cat_cloud
    "mail" -> R.drawable.ic_cat_mail
    "sparkle" -> R.drawable.ic_cat_sparkle
    else -> R.drawable.ic_cat_more_horiz
}
