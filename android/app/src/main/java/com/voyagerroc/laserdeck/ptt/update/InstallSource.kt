package com.voyagerroc.laserdeck.ptt.update

import android.content.Context
import android.os.Build

/**
 * Uygulamayı hangi yükleyicinin kurduğu.
 *
 * Play sürümü (play flavor) zaten sürüm denetimi içermez. Bu sınıf ikinci bir
 * savunma hattıdır: site sürümü bir şekilde Play üzerinden kurulmuş görünürse
 * (ör. yanlış AAB yüklendi) uygulama içi güncelleme yine de ÇALIŞMAZ.
 */
object InstallSource {

    const val PLAY_STORE = "com.android.vending"

    /** Saf karar: Play'den kurulduysa uygulama kendini güncellememeli. */
    fun isFromPlay(installer: String?): Boolean = installer == PLAY_STORE

    /** Play dışından (yan yükleme/adb/bilinmeyen) kurulduysa güncelleme denetimine izin. */
    fun allowsSelfUpdate(installer: String?): Boolean = !isFromPlay(installer)

    /** Yükleyici paket adını okur; okunamazsa null (bilinmiyor). */
    fun installerOf(context: Context): String? = runCatching {
        val pm = context.packageManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            pm.getInstallSourceInfo(context.packageName).installingPackageName
        } else {
            @Suppress("DEPRECATION")
            pm.getInstallerPackageName(context.packageName)
        }
    }.getOrNull()
}
