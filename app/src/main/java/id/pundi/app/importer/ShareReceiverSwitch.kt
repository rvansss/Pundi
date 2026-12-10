package id.pundi.app.importer

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Menyalakan/mematikan Pundi di menu Bagikan (pengaturan "Terima bukti dari share"). */
interface ShareReceiverSwitch {
    fun setEnabled(enabled: Boolean)
}

/** Mengaktifkan/menonaktifkan [ShareReceiverActivity] lewat PackageManager; tanpa izin tambahan, proses tidak dimatikan. */
class PackageShareReceiverSwitch @Inject constructor(
    @ApplicationContext private val context: Context,
) : ShareReceiverSwitch {
    override fun setEnabled(enabled: Boolean) {
        val state = if (enabled) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        context.packageManager.setComponentEnabledSetting(
            ComponentName(context, ShareReceiverActivity::class.java), state, PackageManager.DONT_KILL_APP,
        )
    }
}
