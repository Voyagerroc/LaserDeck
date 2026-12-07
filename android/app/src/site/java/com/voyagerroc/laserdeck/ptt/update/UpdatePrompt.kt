package com.voyagerroc.laserdeck.ptt.update

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.voyagerroc.laserdeck.ptt.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Site dağıtımı (yan yükleme): yeni sürüm var mı diye sorar ve varsa şeridi
 * gösterir.
 *
 * Kurulumu uygulama YAPMAZ: APK bağlantısı sisteme devredilir, indirmeyi ve
 * kurmayı Android'in kendi yükleyicisi yapar.
 *
 * Savunma: uygulama Play'den kurulmuşsa (installer == com.android.vending)
 * denetim hiç çalışmaz — Play kurulumunu Play dışına yönlendirmek yasak.
 *
 * Ağ yoksa ya da istek düşerse hiçbir şey olmaz — sessizce vazgeçilir.
 */
object UpdatePrompt {
    fun start(
        activity: Activity,
        scope: CoroutineScope,
        banner: View,
        text: TextView,
        button: Button,
        dismiss: TextView
    ) {
        if (!InstallSource.allowsSelfUpdate(InstallSource.installerOf(activity))) {
            banner.visibility = View.GONE
            return
        }
        scope.launch {
            val checker = UpdateChecker(activity)
            val update = withContext(Dispatchers.IO) {
                runCatching { checker.check() }.getOrNull()
            } ?: return@launch

            text.text = activity.getString(R.string.update_available, update.versionName)
            banner.visibility = View.VISIBLE
            button.setOnClickListener {
                runCatching {
                    activity.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse(update.apkUrl))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }.onFailure {
                    Toast.makeText(activity, R.string.update_failed, Toast.LENGTH_SHORT).show()
                }
            }
            dismiss.setOnClickListener {
                checker.dismiss(update.versionCode)
                banner.visibility = View.GONE
            }
        }
    }
}
